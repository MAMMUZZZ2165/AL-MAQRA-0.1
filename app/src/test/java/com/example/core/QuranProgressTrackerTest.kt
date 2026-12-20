package com.example.core

import com.example.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranProgressTrackerTest {

    @Test
    fun normalizeUnit_defaultsToVerses() {
        assertEquals(QuranProgressTracker.UNIT_PAGES, QuranProgressTracker.normalizeUnit("pages"))
        assertEquals(QuranProgressTracker.UNIT_PAGES, QuranProgressTracker.normalizeUnit("PAGES"))
        assertEquals(QuranProgressTracker.UNIT_VERSES, QuranProgressTracker.normalizeUnit("verses"))
        assertEquals(QuranProgressTracker.UNIT_VERSES, QuranProgressTracker.normalizeUnit("unknown"))
    }

    @Test
    fun clampDailyTarget_enforcesBounds() {
        assertEquals(1L, QuranProgressTracker.clampDailyTarget("pages", 0L))
        assertEquals(604L, QuranProgressTracker.clampDailyTarget("pages", 999L))
        assertEquals(1L, QuranProgressTracker.clampDailyTarget("verses", -5L))
        assertEquals(6236L, QuranProgressTracker.clampDailyTarget("verses", 10_000L))
    }

    @Test
    fun clampKhatmDays_enforcesBounds() {
        assertEquals(7L, QuranProgressTracker.clampKhatmDays(1L))
        assertEquals(30L, QuranProgressTracker.clampKhatmDays(30L))
        assertEquals(730L, QuranProgressTracker.clampKhatmDays(1000L))
    }

    @Test
    fun conversions_handleZeroAndFullQuran() {
        assertEquals(0L, QuranProgressTracker.pagesToVerses(0L))
        assertEquals(0L, QuranProgressTracker.versesToPages(0L))
        assertEquals(QuranProgressTracker.TOTAL_QURAN_VERSES, QuranProgressTracker.pagesToVerses(604L))
        assertEquals(QuranProgressTracker.TOTAL_QURAN_PAGES, QuranProgressTracker.versesToPages(6236L))
    }

    @Test
    fun recommendedDailyTargetForKhatm_roundsUpCorrectly() {
        assertEquals(21L, QuranProgressTracker.recommendedDailyTargetForKhatm(30L, "pages"))
        assertEquals(208L, QuranProgressTracker.recommendedDailyTargetForKhatm(30L, "verses"))
    }

    @Test
    fun resolveDailySnapshot_resetsProgressForStaleDate() {
        val now = 1_700_000_000_000L
        val profile = UserProfile(
            dailyGoalUnit = "verses",
            dailyGoalTarget = 20L,
            todayRecitedVerses = 15L,
            todayRecitedPages = 2L,
            dailyProgressDateKey = QuranProgressTracker.yesterdayDateKey(now),
            streakDays = 4L
        )
        val snapshot = QuranProgressTracker.resolveDailySnapshot(profile, now)
        assertEquals(0L, snapshot.completedToday)
        assertEquals(20L, snapshot.remainingToday)
        assertFalse(snapshot.isGoalAchieved)
        assertEquals(4L, snapshot.streakDays)
    }

    @Test
    fun resolveDailySnapshot_marksGoalAchievedWhenReached() {
        val now = 1_700_000_000_000L
        val profile = UserProfile(
            dailyGoalUnit = "verses",
            dailyGoalTarget = 20L,
            todayRecitedVerses = 25L,
            dailyProgressDateKey = QuranProgressTracker.todayDateKey(now),
            streakDays = 7L
        )
        val snapshot = QuranProgressTracker.resolveDailySnapshot(profile, now)
        assertEquals(25L, snapshot.completedToday)
        assertEquals(0L, snapshot.remainingToday)
        assertEquals(100, snapshot.progressPercent)
        assertTrue(snapshot.isGoalAchieved)
    }

    @Test
    fun resolveKhatmSnapshot_completesAtFullQuran() {
        val now = 1_700_000_000_000L
        val profile = UserProfile(
            khatmTargetDays = 30L,
            khatmStartDateMillis = now - (10L * 86_400_000L),
            khatmRecitedVerses = QuranProgressTracker.TOTAL_QURAN_VERSES,
            khatmRecitedPages = QuranProgressTracker.TOTAL_QURAN_PAGES,
            khatmCompletedCount = 2L
        )
        val snapshot = QuranProgressTracker.resolveKhatmSnapshot(profile, now)
        assertEquals(100, snapshot.overallPercent)
        assertEquals(0L, snapshot.remainingVerses)
        assertEquals(0L, snapshot.remainingPages)
        assertEquals(0L, snapshot.daysRemaining)
        assertEquals(30, snapshot.completedJuzCount)
        assertEquals(2L, snapshot.khatmCompletedCount)
    }
}
