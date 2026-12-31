package com.example.myapplication.data.access.freewindow

/**
 * Pure rules for "free day, then one activity per window". No Android dependencies, so it is unit-tested
 * on the JVM. Mirrors iOS FreeWindowLogic.swift: keep the two in step.
 *
 *  - First [FreeWindowConfig.firstWindowSeconds] after first open: the whole app is free.
 *  - After that: ONE activity for the whole app per [FreeWindowConfig.windowSeconds]. It is "claimed"
 *    when the child really starts it; until the window ends only that activity can be opened.
 *  - "now" never goes backwards (lastSeenAt high-water mark), so winding the clock back does nothing.
 */
data class FreeWindowState(
    val firstOpenAt: Long,          // epoch seconds
    val claimModuleId: String? = null,
    val claimedAt: Long? = null,
    val lastSeenAt: Long,
)

data class FreeWindowConfig(
    val firstWindowSeconds: Long = 24 * 3600L,
    val windowSeconds: Long = 24 * 3600L,
    val claimAfterSeconds: Long = 30L,
    /** A device clock further behind than this is treated as a bad clock jump, not someone dodging a window. */
    val maxClockRewindSeconds: Long = 30 * 24 * 3600L,
)

sealed class FreeWindowDecision {
    object Allow : FreeWindowDecision()
    /** Another activity already used today's free slot; [retryAt] is when the window ends. */
    data class Blocked(val retryAt: Long) : FreeWindowDecision()
}

data class ActiveClaim(val moduleId: String, val endsAt: Long)

object FreeWindowLogic {

    /** The later levels/units of an activity are the same activity as its free part, so they share one slot. */
    private val sameActivity = mapOf(
        "phonics_reading_premium" to "phonics_reading",
    )

    fun slot(moduleId: String): String = sameActivity[moduleId] ?: moduleId

    /** Letter Sounds is Phonics level 1, so picking Phonics also opens it (not the other way round). */
    private val alsoOpens = mapOf("phonics_reading" to "letter_phonics")

    fun fresh(now: Long) = FreeWindowState(firstOpenAt = now, lastSeenAt = now)

    /** Earliest first open, latest claim, highest last seen. Either side may be missing. */
    fun merge(a: FreeWindowState?, b: FreeWindowState?): FreeWindowState? {
        if (a == null) return b
        if (b == null) return a
        val winner = if ((a.claimedAt ?: Long.MIN_VALUE) >= (b.claimedAt ?: Long.MIN_VALUE)) a else b
        return FreeWindowState(
            firstOpenAt = minOf(a.firstOpenAt, b.firstOpenAt),
            claimModuleId = if (winner.claimedAt == null) null else winner.claimModuleId,
            claimedAt = winner.claimedAt,
            lastSeenAt = maxOf(a.lastSeenAt, b.lastSeenAt),
        )
    }

    fun effectiveNow(s: FreeWindowState, deviceNow: Long, c: FreeWindowConfig = FreeWindowConfig()): Long {
        if (s.lastSeenAt - deviceNow > c.maxClockRewindSeconds) return deviceNow
        return maxOf(deviceNow, s.lastSeenAt)
    }

    fun isInFreeDay(s: FreeWindowState, now: Long, c: FreeWindowConfig) =
        now < s.firstOpenAt + c.firstWindowSeconds

    fun freeDayEnd(s: FreeWindowState, c: FreeWindowConfig) = s.firstOpenAt + c.firstWindowSeconds

    fun activeClaim(s: FreeWindowState, now: Long, c: FreeWindowConfig): ActiveClaim? {
        val id = s.claimModuleId ?: return null
        val at = s.claimedAt ?: return null
        val end = at + c.windowSeconds
        return if (now < end) ActiveClaim(id, end) else null
    }

    /** May [moduleId] be opened now? Also returns the state to persist (lastSeenAt moved forward). */
    fun decide(s: FreeWindowState, rawModuleId: String, deviceNow: Long, c: FreeWindowConfig)
            : Pair<FreeWindowDecision, FreeWindowState> {
        val moduleId = slot(rawModuleId)
        val now = effectiveNow(s, deviceNow, c)
        val next = s.copy(lastSeenAt = now)
        if (isInFreeDay(next, now, c)) return FreeWindowDecision.Allow to next
        val claim = activeClaim(next, now, c)
        if (claim != null && claim.moduleId != moduleId && alsoOpens[claim.moduleId] != moduleId) {
            return FreeWindowDecision.Blocked(claim.endsAt) to next
        }
        return FreeWindowDecision.Allow to next
    }

    /** An activity was really started. Takes the window's free slot unless in the free day or already taken. */
    fun claim(s: FreeWindowState, rawModuleId: String, deviceNow: Long, c: FreeWindowConfig): FreeWindowState {
        val moduleId = slot(rawModuleId)
        val now = effectiveNow(s, deviceNow, c)
        val next = s.copy(lastSeenAt = now)
        if (isInFreeDay(next, now, c)) return next
        if (activeClaim(next, now, c) != null) return next
        return next.copy(claimModuleId = moduleId, claimedAt = now)
    }
}
