package com.example.myapplication.data.access.freewindow

import org.junit.Assert.*
import org.junit.Test

class FreeWindowLogicTest {
    private val c = FreeWindowConfig()
    private val h = 3600L
    private val t0 = 1_000_000L

    private fun allowed(s: FreeWindowState, id: String, now: Long) =
        FreeWindowLogic.decide(s, id, now, c).first == FreeWindowDecision.Allow

    @Test fun freeDayAllowsEverything_andIgnoresClaims() {
        var s = FreeWindowLogic.fresh(t0)
        s = FreeWindowLogic.claim(s, "a", t0 + h, c)
        assertNull(s.claimModuleId)
        assertTrue(allowed(s, "b", t0 + 23 * h))
    }

    @Test fun afterFreeDay_oneActivityPerWindow() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        assertTrue(allowed(s, "a", day2))
        s = FreeWindowLogic.claim(s, "a", day2, c)
        assertTrue(allowed(s, "a", day2 + h))                    // same activity again
        val d = FreeWindowLogic.decide(s, "b", day2 + h, c).first
        assertEquals(FreeWindowDecision.Blocked(day2 + 24 * h), d)
        s = FreeWindowLogic.claim(s, "b", day2 + 2 * h, c)       // second claim ignored
        assertEquals("a", s.claimModuleId)
    }

    @Test fun phonicsPickAlsoOpensLetterSounds() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        s = FreeWindowLogic.claim(s, "phonics_reading", day2, c)
        assertTrue(allowed(s, "letter_phonics", day2 + h))        // Letter Sounds is phonics level 1
    }

    @Test fun letterSoundsPickDoesNotOpenAllPhonics() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        s = FreeWindowLogic.claim(s, "letter_phonics", day2, c)
        assertFalse(allowed(s, "phonics_reading", day2 + h))
        assertFalse(allowed(s, "phonics_reading_premium", day2 + h))
    }

    @Test fun windowExpires() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        s = FreeWindowLogic.claim(s, "a", day2, c)
        assertTrue(allowed(s, "b", day2 + 24 * h))
        s = FreeWindowLogic.claim(s, "b", day2 + 24 * h, c)
        assertEquals("b", s.claimModuleId)
    }

    @Test fun clockRewindIsIgnored() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        s = FreeWindowLogic.claim(s, "a", day2, c)
        s = FreeWindowLogic.decide(s, "a", day2 + 5 * h, c).second   // lastSeen moves to +5h
        assertFalse(allowed(s, "b", day2 + h))                       // clock wound back 4h: still blocked
        assertFalse(allowed(s, "b", t0))                             // wound back to before first open
    }

    @Test fun badClockJumpRecovers() {
        var s = FreeWindowLogic.fresh(t0)
        s = s.copy(lastSeenAt = t0 + 365 * 24 * h)                   // clock was set a year ahead once
        assertEquals(t0 + 26 * h, FreeWindowLogic.effectiveNow(s, t0 + 26 * h, c))
    }

    @Test fun mergeKeepsSurvivor() {
        val old = FreeWindowState(t0, "a", t0 + 30 * h, t0 + 31 * h)
        val fresh = FreeWindowLogic.fresh(t0 + 40 * h)
        val m = FreeWindowLogic.merge(old, fresh)!!
        assertEquals(t0, m.firstOpenAt)
        assertEquals("a", m.claimModuleId)
        assertEquals(t0 + 40 * h, m.lastSeenAt)
        assertEquals(old, FreeWindowLogic.merge(old, null))
        assertNull(FreeWindowLogic.merge(null, null))
    }

    @Test fun laterLevelsShareTheActivitySlot() {
        var s = FreeWindowLogic.fresh(t0)
        val day2 = t0 + 25 * h
        s = FreeWindowLogic.claim(s, "phonics_reading", day2, c)
        assertTrue(allowed(s, "phonics_reading_premium", day2 + h))
        assertFalse(allowed(s, "grammar_nouns", day2 + h))
        s = FreeWindowLogic.fresh(t0)
        s = FreeWindowLogic.claim(s, "phonics_reading_premium", day2, c)
        assertEquals("phonics_reading", s.claimModuleId)
        assertTrue(allowed(s, "phonics_reading", day2 + h))
    }
}
