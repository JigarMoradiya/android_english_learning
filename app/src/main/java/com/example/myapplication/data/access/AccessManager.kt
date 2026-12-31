package com.example.myapplication.data.access

import android.util.Log
import com.example.myapplication.data.access.freewindow.FreeWindowDebug
import com.example.myapplication.data.access.freewindow.FreeWindowDecision
import com.example.myapplication.data.access.freewindow.FreeWindowManager
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AccessManager"

/**
 * DEVELOPER MODE — bypasses all access gates so every module is reachable while testing.
 * Every module behaves as if the user has an active premium subscription.
 * Tied to debug builds, so it is always off in release builds.
 */
private val DEV_MODE = com.example.myapplication.BuildConfig.DEBUG

/**
 * The single source of truth for access control.
 *
 * Every ViewModel calls [checkAccess] — no screen ever talks to
 * Firebase or RevenueCat directly.
 *
 * Usage in ViewModel:
 *   val result = accessManager.checkAccess(ModuleID.COLORING_ALPHABETS)
 *   when (result) {
 *       is AccessResult.Allowed           -> launch activity
 *       is AccessResult.DailyLimitReached -> show "come back tomorrow" dialog
 *       is AccessResult.SubscribeRequired -> show paywall
 *   }
 */
@Singleton
class AccessManager @Inject constructor(
    private val dailyLimitManager: DailyLimitManager,
    private val freeWindowManager: FreeWindowManager,
) {

    init {
        freeWindowManager.shouldCount = { usesFreeWindow }
    }

    // ── User state ────────────────────────────────────────────────────

    private val _userState = MutableStateFlow<UserAccessState>(UserAccessState.Free)
    val userState: StateFlow<UserAccessState> = _userState.asStateFlow()

    val isDevMode: Boolean get() = DEV_MODE && !FreeWindowDebug.forceRealRules

    /**
     * True when the "free day, then one activity per window" model decides access for this user
     * (not premium, not dev-bypassed, and the Remote Config kill switch is on).
     */
    val usesFreeWindow: Boolean
        get() = !isDevMode && !_userState.value.isPremium && freeWindowManager.isEnabled

    /** The gate let [moduleId] in: remember it so it can claim the free slot once really started. */
    /** Covered by the phonics plan, so it has no limit and never uses up the free activity. */
    fun isPhonicsUnlocked(moduleId: String) =
        _userState.value is UserAccessState.Phonics && moduleId in ModuleID.PHONICS_PLAN

    fun armFreeWindow(moduleId: String) {
        if (!isPhonicsUnlocked(moduleId)) freeWindowManager.arm(moduleId)
    }

    /** The activity that took today's free slot, or null when none has. */
    fun claimedModuleId(): String? = freeWindowManager.claimedModuleId()

    /** Seconds left in the free day (0 when over). */
    fun freeDayRemainingSeconds(): Long = freeWindowManager.freeDayRemaining()

    /** Seconds until the next free activity (0 when one is available now). */
    fun secondsUntilNextFree(): Long = freeWindowManager.secondsUntilNextFree()

    /** The child left the activity before it counted (home / age menu / app backgrounded). */
    fun cancelArmedFreeWindow() = freeWindowManager.cancelArmed()

    /** Called by RevenueCatManager whenever the customer's entitlements change. */
    fun updateUserState(state: UserAccessState) {
        Log.d(TAG, "updateUserState → $state")
        _userState.value = state
    }

    // ── Access check ──────────────────────────────────────────────────

    /**
     * Checks whether the current user can access [moduleId].
     *
     * This is a suspend function because FREE_LIMITED modules require
     * reading the daily counter from DataStore.
     */
    suspend fun checkAccess(moduleId: String): AccessResult {
        if (isPhonicsUnlocked(moduleId)) return AccessResult.Allowed

        if (usesFreeWindow) {
            return when (freeWindowManager.check(moduleId)) {
                is FreeWindowDecision.Allow -> AccessResult.Allowed
                is FreeWindowDecision.Blocked -> AccessResult.DailyLimitReached(remaining = 0)
            }
        }
        val config = AccessConfig.get(moduleId)
            ?: run {
                Log.w(TAG, "checkAccess → moduleId='$moduleId' not in AccessConfig, allowing by default")
                return AccessResult.Allowed
            }
        Log.d(TAG, "checkAccess → config='$config'")
        val state = _userState.value
        Log.d(TAG, "checkAccess → moduleId='$moduleId' | level=${config.accessLevel} | userState=${Gson().toJson(state)}")

        // Developer mode — treat everything as premium
        if (isDevMode) {
            Log.w(TAG, "checkAccess → ALLOWED (DEV_MODE is ON — disable before release!)")
            return AccessResult.Allowed
        }

        // Premium users bypass all restrictions
        if (state.isPremium) {
            Log.d(TAG, "checkAccess → ALLOWED (premium user)")
            return AccessResult.Allowed
        }

        val result = when (config.accessLevel) {

            AccessLevel.FREE -> {
                if (!dailyLimitManager.hasAttemptsLeft()) {
                    return AccessResult.DailyLimitReached(remaining = 0)
                }
                AccessResult.Allowed
            }

            AccessLevel.FREE_LIMITED -> {
                if (!dailyLimitManager.hasAttemptsLeft()) {
                    return AccessResult.DailyLimitReached(remaining = 0)
                }
                AccessResult.Allowed
            }

            AccessLevel.PREMIUM -> AccessResult.SubscribeRequired
        }

        Log.d(TAG, "checkAccess → RESULT: $result")
        return result
    }

    /** Call this when the user is allowed into any activity. */
    suspend fun recordAttempt(moduleId: String, durationSeconds: Int = Int.MAX_VALUE) {
        val state = _userState.value
        if (state.isPremium || isPhonicsUnlocked(moduleId)) return
        if (usesFreeWindow) {
            freeWindowManager.claimOnCompletion(moduleId, durationSeconds)
            return
        }
        val config = AccessConfig.get(moduleId)
        if (config == null) {
            // Unknown / empty moduleId — count for all non-premium users
            dailyLimitManager.recordModulePlayed(moduleId)
            return
        }
        when (config.accessLevel) {
            AccessLevel.FREE, AccessLevel.FREE_LIMITED -> {
                dailyLimitManager.recordModulePlayed(moduleId)
            }
            else -> Unit
        }
        Log.d(TAG, "recordAttempt → moduleId='$moduleId' | state=$state")
    }

    /** Returns global remaining activity slots today for FREE_LIMITED modules. */
    suspend fun remainingAttempts(moduleId: String): Int {
        val config = AccessConfig.get(moduleId) ?: return Int.MAX_VALUE
        if (config.accessLevel != AccessLevel.FREE_LIMITED) return Int.MAX_VALUE
        val state = _userState.value
        if (state.isPremium) return Int.MAX_VALUE
        return dailyLimitManager.remainingAttempts()
    }
}

// ── Result types ──────────────────────────────────────────────────────────────

sealed class AccessResult {

    /** User can proceed. */
    object Allowed : AccessResult()

    /**
     * User has hit their daily free limit.
     *
     * @param remaining Always 0 — for future use.
     */
    data class DailyLimitReached(
        val remaining: Int
    ) : AccessResult()

    /** Module requires an active subscription. Show paywall. */
    object SubscribeRequired : AccessResult()
}
