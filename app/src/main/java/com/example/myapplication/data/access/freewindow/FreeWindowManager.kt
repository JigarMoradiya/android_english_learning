package com.example.myapplication.data.access.freewindow

import android.content.Context
import android.util.Log
import com.example.myapplication.data.access.AppRemoteConfig
import com.example.myapplication.data.analytics.Analytics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FreeWindowManager"

/**
 * Runtime side of "free day, then one activity per window" (rules live in [FreeWindowLogic]).
 *
 * Flow: gate allows an activity -> [arm] (not counted yet) -> the child really starts it: claimed after
 * `claim_after_seconds` open, or when it records a session ([claimOnCompletion]) -> any other activity is
 * blocked until the window ends. Backing out early ([cancelArmed]) costs nothing.
 */
@Singleton
class FreeWindowManager @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val store = AccessStateStore(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Any()
    private val loaded = CompletableDeferred<Unit>()

    private var current: FreeWindowState? = null
    private val _state = MutableStateFlow<FreeWindowState?>(null)
    /** For the UI; null until the first load finishes. */
    val state: StateFlow<FreeWindowState?> = _state.asStateFlow()

    @Volatile private var blockStoreResolved = false
    private val persistMutex = Mutex()

    /** Set by AccessManager: false when the new model does not apply right now (premium, kill switch). */
    @Volatile var shouldCount: () -> Boolean = { true }

    private var armedModuleId: String? = null
    private var armJob: Job? = null

    init {
        // Local copy right away; Block Store (async) is merged in, and only then do we decide the
        // install is brand new. Otherwise a reinstall would start a fresh free day before Block Store replied.
        val local = store.loadLocal()
        synchronized(lock) { current = local; _state.value = local }
        scope.launch {
            val read = withTimeoutOrNull(BLOCK_STORE_TIMEOUT_MS) { store.loadBlockStore() }  // null = no answer yet
            val fromBlockStore = (read as? AccessStateStore.BlockStoreRead.Ok)?.state
            val merged = FreeWindowLogic.merge(local, fromBlockStore)
            val resolved = merged ?: FreeWindowLogic.fresh(nowSec()).also { Analytics.log(EVENT_STARTED) }
            synchronized(lock) { current = FreeWindowLogic.merge(current, resolved); _state.value = current }
            // No answer from Block Store: do NOT overwrite its copy with a fresh state. Keep asking.
            blockStoreResolved = read != null
            schedulePersist()
            loaded.complete(Unit)
            if (FreeWindowDebug.probe) debugProbe()
            if (read == null) retryBlockStore()
        }
    }

    /** Block Store was slow on first read (e.g. just after a reinstall): ask again, merge, then start saving to it. */
    private suspend fun retryBlockStore() {
        repeat(RETRY_COUNT) {
            delay(RETRY_DELAY_MS)
            val read = withTimeoutOrNull(BLOCK_STORE_TIMEOUT_MS) { store.loadBlockStore() } ?: return@repeat
            val state = (read as? AccessStateStore.BlockStoreRead.Ok)?.state
            synchronized(lock) {
                current = FreeWindowLogic.merge(current, state)
                _state.value = current
            }
            blockStoreResolved = true
            schedulePersist()
            return
        }
        // Still no answer: carry on with the local copy only; never wipe what Block Store may hold.
    }

    private suspend fun debugProbe() {
        FreeWindowDebug.claimModule?.let { claim(it) }
        val s = synchronized(lock) { current } ?: return
        val now = nowSec()
        val decision = check("zz_other")
        Log.w("FWPROBE", "firstOpenAgo=${now - s.firstOpenAt}s claim=${s.claimModuleId ?: "none"} " +
            "claimAgo=${s.claimedAt?.let { "${now - it}s" } ?: "-"} freeDayLeft=${freeDayRemaining()}s " +
            "decisionForOther=$decision nextFree=${secondsUntilNextFree()}s")
    }

    // ── Config ────────────────────────────────────────────────────────

    val isEnabled: Boolean get() = AppRemoteConfig.newAccessModelEnabled

    val config: FreeWindowConfig get() = AppRemoteConfig.freeWindowConfig()

    private fun nowSec() = System.currentTimeMillis() / 1000

    // ── Decisions ─────────────────────────────────────────────────────

    private suspend fun awaitLoaded() {
        if (!loaded.isCompleted) withTimeoutOrNull(LOAD_WAIT_MS) { loaded.await() }
    }

    /** May [moduleId] be opened right now? */
    suspend fun check(moduleId: String): FreeWindowDecision {
        awaitLoaded()
        synchronized(lock) {
            val s = current ?: return FreeWindowDecision.Allow      // nothing known yet: do not punish the child
            val (decision, next) = FreeWindowLogic.decide(s, moduleId, nowSec(), config)
            update(next)
            return decision
        }
    }

    /** The gate let an activity in. If it could take the slot, remember it and start the claim timer. */
    fun arm(moduleId: String) {
        synchronized(lock) {
            val s = current ?: return
            val cfg = config
            val now = FreeWindowLogic.effectiveNow(s, nowSec(), cfg)
            if (FreeWindowLogic.isInFreeDay(s, now, cfg)) return
            if (FreeWindowLogic.activeClaim(s, now, cfg)?.moduleId == FreeWindowLogic.slot(moduleId)) return
            armedModuleId = moduleId
            armJob?.cancel()
            armJob = scope.launch {
                delay(cfg.claimAfterSeconds * 1000)
                if (!shouldCount()) { cancelArmed(); return@launch }
                claim(armedModuleId ?: return@launch)
            }
        }
    }

    /** The child backed out (home or a menu appeared, or the app went to the background) before it counted. */
    fun cancelArmed() {
        synchronized(lock) {
            armJob?.cancel(); armJob = null; armedModuleId = null
        }
    }

    /** An activity recorded a session: count it now, without waiting for the timer. */
    fun claimOnCompletion(fallbackModuleId: String, durationSeconds: Int = Int.MAX_VALUE) {
        // A few seconds is an accidental open (phonics records one after 3s), not a start.
        if (durationSeconds < MIN_SESSION_SECONDS_TO_CLAIM || !shouldCount()) return
        claim(synchronized(lock) { armedModuleId } ?: fallbackModuleId)
    }

    private fun claim(moduleId: String) {
        val claimedNew: Boolean
        synchronized(lock) {
            armJob?.cancel(); armJob = null; armedModuleId = null
            val s = current ?: return
            val next = FreeWindowLogic.claim(s, moduleId, nowSec(), config)
            claimedNew = next.claimedAt != s.claimedAt
            update(next)
        }
        if (claimedNew) Analytics.log(EVENT_CLAIMED, "module" to moduleId)
    }

    private fun update(next: FreeWindowState) {
        if (next == current) return
        current = next
        _state.value = next
        schedulePersist()
    }

    /** Always writes the LATEST state, one write at a time, so an older write can never land after a newer one. */
    private fun schedulePersist() {
        scope.launch {
            persistMutex.withLock {
                val s = synchronized(lock) { current } ?: return@withLock
                store.saveLocal(s)
                if (blockStoreResolved) store.saveBlockStore(s)
            }
        }
    }

    // ── For the UI ────────────────────────────────────────────────────

    /** Seconds left in the free day (0 when it is over). */
    fun freeDayRemaining(): Long = synchronized(lock) {
        val s = current ?: return 0
        val cfg = config
        maxOf(0, FreeWindowLogic.freeDayEnd(s, cfg) - FreeWindowLogic.effectiveNow(s, nowSec(), cfg))
    }

    /** The activity that took today's free slot, or null when none has. */
    fun claimedModuleId(): String? = synchronized(lock) {
        val s = current ?: return null
        val cfg = config
        FreeWindowLogic.activeClaim(s, FreeWindowLogic.effectiveNow(s, nowSec(), cfg), cfg)?.moduleId
    }

    /** Seconds until the next free activity (0 when one is available now). */
    fun secondsUntilNextFree(): Long = synchronized(lock) {
        val s = current ?: return 0
        val cfg = config
        val now = FreeWindowLogic.effectiveNow(s, nowSec(), cfg)
        val claim = FreeWindowLogic.activeClaim(s, now, cfg) ?: return 0
        maxOf(0, claim.endsAt - now)
    }

    companion object {
        const val EVENT_STARTED = "free_window_started"
        const val EVENT_CLAIMED = "activity_claimed"
        const val EVENT_BLOCKED = "free_blocked"
        private const val BLOCK_STORE_TIMEOUT_MS = 3000L
        private const val LOAD_WAIT_MS = 3500L
        private const val RETRY_COUNT = 6
        private const val RETRY_DELAY_MS = 5000L
        /** Sessions shorter than this never take the slot. */
        const val MIN_SESSION_SECONDS_TO_CLAIM = 5
    }
}
