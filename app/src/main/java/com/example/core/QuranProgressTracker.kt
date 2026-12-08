package com.example.core

import com.example.data.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object QuranProgressTracker {

    const val UNIT_VERSES = "verses"
    const val UNIT_PAGES = "pages"

    const val TOTAL_QURAN_VERSES = 6236L
    const val TOTAL_QURAN_PAGES = 604L
    const val TOTAL_QURAN_JUZ = 30
    const val TOTAL_QURAN_SURAHS = 114

    const val MIN_DAILY_VERSES = 1L
    const val MAX_DAILY_VERSES = 6236L
    const val MIN_DAILY_PAGES = 1L
    const val MAX_DAILY_PAGES = 604L

    const val MIN_KHATM_DAYS = 7L
    const val MAX_KHATM_DAYS = 730L

    data class DailyRecitationSnapshot(
        val unit: String,
        val target: Long,
        val completedToday: Long,
        val todayVerses: Long,
        val todayPages: Long,
        val progressFraction: Float,
        val progressPercent: Int,
        val remainingToday: Long,
        val isGoalAchieved: Boolean,
        val streakDays: Long
    ) {
        val unitLabel: String get() = if (unit == UNIT_PAGES) "Pages" else "Verses"
        val unitSingular: String get() = if (unit == UNIT_PAGES) "Page" else "Verse"
        val displayCountLabel: String get() = "$completedToday / $target $unitLabel"
    }

    data class KhatmPlanSnapshot(
        val targetDays: Long,
        val recitedVerses: Long,
        val recitedPages: Long,
        val remainingVerses: Long,
        val remainingPages: Long,
        val overallFraction: Float,
        val overallPercent: Int,
        val currentJuz: Int,
        val completedJuzCount: Int,
        val requiredPagesPerDay: Long,
        val requiredVersesPerDay: Long,
        val daysElapsed: Long,
        val daysRemaining: Long,
        val estimatedCompletionDateLabel: String,
        val khatmCompletedCount: Long
    )

    data class KhatmPreset(
        val days: Long,
        val title: String,
        val paceSummary: String
    )

    val khatmPresets: List<KhatmPreset> = listOf(
        KhatmPreset(30L, "30 Days", "1 Juz • 20 pages/day"),
        KhatmPreset(60L, "60 Days", "½ Juz • 10 pages/day"),
        KhatmPreset(90L, "90 Days", "⅓ Juz • 7 pages/day"),
        KhatmPreset(180L, "6 Months", "3–4 pages/day"),
        KhatmPreset(365L, "1 Year", "2 pages • 17 verses/day")
    )

    val versePresets: List<Long> = listOf(10L, 20L, 50L, 100L, 200L)
    val pagePresets: List<Long> = listOf(1L, 2L, 4L, 10L, 20L)

    fun normalizeUnit(unit: String): String =
        if (unit.equals(UNIT_PAGES, ignoreCase = true)) UNIT_PAGES else UNIT_VERSES

    fun clampDailyTarget(unit: String, target: Long): Long =
        if (normalizeUnit(unit) == UNIT_PAGES) {
            target.coerceIn(MIN_DAILY_PAGES, MAX_DAILY_PAGES)
        } else {
            target.coerceIn(MIN_DAILY_VERSES, MAX_DAILY_VERSES)
        }

    fun clampKhatmDays(days: Long): Long = days.coerceIn(MIN_KHATM_DAYS, MAX_KHATM_DAYS)

    fun pagesToVerses(pages: Long): Long {
        if (pages <= 0L) return 0L
        return ((pages * TOTAL_QURAN_VERSES) + (TOTAL_QURAN_PAGES / 2L)) / TOTAL_QURAN_PAGES
    }

    fun versesToPages(verses: Long): Long {
        if (verses <= 0L) return 0L
        return ((verses * TOTAL_QURAN_PAGES) / TOTAL_QURAN_VERSES).coerceIn(0L, TOTAL_QURAN_PAGES)
    }

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun yesterdayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun recommendedDailyTargetForKhatm(targetDays: Long, unit: String): Long {
        val safeDays = clampKhatmDays(targetDays).toDouble()
        return if (normalizeUnit(unit) == UNIT_PAGES) {
            ceil(TOTAL_QURAN_PAGES.toDouble() / safeDays).toLong().coerceIn(MIN_DAILY_PAGES, MAX_DAILY_PAGES)
        } else {
            ceil(TOTAL_QURAN_VERSES.toDouble() / safeDays).toLong().coerceIn(MIN_DAILY_VERSES, MAX_DAILY_VERSES)
        }
    }

    fun formatCompletionDate(daysFromNow: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, daysFromNow.coerceIn(0L, 3650L).toInt())
        }
        return SimpleDateFormat("MMM dd, yyyy", Locale.US).format(cal.time)
    }

    fun resolveDailySnapshot(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyRecitationSnapshot {
        val unit = normalizeUnit(profile.dailyGoalUnit)
        val target = clampDailyTarget(unit, profile.dailyGoalTarget.takeIf { it > 0L } ?: if (unit == UNIT_PAGES) 2L else 20L)
        val isToday = profile.dailyProgressDateKey == todayDateKey(nowMillis)
        val todayVerses = if (isToday) profile.todayRecitedVerses.coerceIn(0L, TOTAL_QURAN_VERSES) else 0L
        val derivedPagesFromVerses = versesToPages(todayVerses)
        val todayPages = if (isToday) {
            maxOf(profile.todayRecitedPages.coerceIn(0L, TOTAL_QURAN_PAGES), derivedPagesFromVerses)
        } else {
            0L
        }
        val completed = if (unit == UNIT_PAGES) todayPages else todayVerses
        val fraction = (completed.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        val pct = (fraction * 100f).toInt().coerceIn(0, 100)
        return DailyRecitationSnapshot(
            unit = unit,
            target = target,
            completedToday = completed,
            todayVerses = todayVerses,
            todayPages = todayPages,
            progressFraction = fraction,
            progressPercent = pct,
            remainingToday = (target - completed).coerceAtLeast(0L),
            isGoalAchieved = completed >= target,
            streakDays = profile.streakDays.coerceAtLeast(1L)
        )
    }

    fun resolveKhatmSnapshot(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): KhatmPlanSnapshot {
        val targetDays = clampKhatmDays(profile.khatmTargetDays.takeIf { it > 0L } ?: 30L)
        val recitedVerses = profile.khatmRecitedVerses.coerceIn(0L, TOTAL_QURAN_VERSES)
        val derivedPages = versesToPages(recitedVerses)
        val recitedPages = maxOf(profile.khatmRecitedPages.coerceIn(0L, TOTAL_QURAN_PAGES), derivedPages)

        val verseFraction = recitedVerses.toFloat() / TOTAL_QURAN_VERSES.toFloat()
        val pageFraction = recitedPages.toFloat() / TOTAL_QURAN_PAGES.toFloat()
        val overallFraction = maxOf(verseFraction, pageFraction).coerceIn(0f, 1f)
        val overallPercent = (overallFraction * 100f).toInt().coerceIn(0, 100)

        val remainingVerses = (TOTAL_QURAN_VERSES - recitedVerses).coerceAtLeast(0L)
        val remainingPages = (TOTAL_QURAN_PAGES - recitedPages).coerceAtLeast(0L)

        val completedJuzCount = ((overallFraction * TOTAL_QURAN_JUZ).toInt()).coerceIn(0, TOTAL_QURAN_JUZ)
        val currentJuz = (completedJuzCount + 1).coerceIn(1, TOTAL_QURAN_JUZ)

        val dayMs = 86_400_000L
        val startMs = profile.khatmStartDateMillis.takeIf { it > 0L } ?: nowMillis
        val daysElapsed = ((nowMillis - startMs).coerceAtLeast(0L) / dayMs).coerceAtMost(targetDays)
        val daysRemaining = (targetDays - daysElapsed).coerceAtLeast(1L)

        val requiredPagesPerDay = if (remainingPages <= 0L) {
            0L
        } else {
            ceil(remainingPages.toDouble() / daysRemaining.toDouble()).toLong().coerceAtLeast(1L)
        }
        val requiredVersesPerDay = if (remainingVerses <= 0L) {
            0L
        } else {
            ceil(remainingVerses.toDouble() / daysRemaining.toDouble()).toLong().coerceAtLeast(1L)
        }

        val daily = resolveDailySnapshot(profile, nowMillis)
        val projectedDaysFromPace = when {
            remainingVerses <= 0L || remainingPages <= 0L -> 0L
            daily.unit == UNIT_PAGES && daily.target > 0L ->
                ceil(remainingPages.toDouble() / daily.target.toDouble()).toLong()
            daily.unit == UNIT_VERSES && daily.target > 0L ->
                ceil(remainingVerses.toDouble() / daily.target.toDouble()).toLong()
            else -> daysRemaining
        }
        val effectiveDaysToFinish = minOf(daysRemaining, projectedDaysFromPace.coerceAtLeast(1L))
            .takeIf { remainingVerses > 0L } ?: 0L

        return KhatmPlanSnapshot(
            targetDays = targetDays,
            recitedVerses = recitedVerses,
            recitedPages = recitedPages,
            remainingVerses = remainingVerses,
            remainingPages = remainingPages,
            overallFraction = overallFraction,
            overallPercent = overallPercent,
            currentJuz = currentJuz,
            completedJuzCount = completedJuzCount,
            requiredPagesPerDay = requiredPagesPerDay,
            requiredVersesPerDay = requiredVersesPerDay,
            daysElapsed = daysElapsed,
            daysRemaining = if (remainingVerses <= 0L) 0L else daysRemaining,
            estimatedCompletionDateLabel = formatCompletionDate(
                if (remainingVerses <= 0L) 0L else daysRemaining,
                nowMillis
            ),
            khatmCompletedCount = profile.khatmCompletedCount.coerceAtLeast(0L)
        )
    }
}
