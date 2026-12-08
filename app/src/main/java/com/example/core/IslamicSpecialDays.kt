package com.example.core

import android.icu.util.IslamicCalendar
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.DailyWisdomItem
import java.util.Calendar

data class IslamicSpecialDay(
    val badge: String,
    val arabicGreeting: String,
    val title: String,
    val message: String,
    val hijriDateLabel: String,
    val isMajorOccasion: Boolean,
    val suggestedSurahNumber: Int? = null,
    val suggestedActionLabel: String? = null
)

object DailyQuotesCodec {
    private const val SEP = "||"

    fun encode(arabic: String, translation: String, reference: String): String {
        val cleanArabic = arabic.trim().replace(SEP, " ")
        val cleanTranslation = translation.trim().replace(SEP, " ")
        val cleanRef = reference.trim().replace(SEP, " ")
        return "$cleanArabic$SEP$cleanTranslation$SEP$cleanRef"
    }

    fun decode(raw: String): DailyWisdomItem? {
        val parts = raw.split(SEP)
        return when {
            parts.size >= 3 -> {
                val ar = parts[0].trim()
                val tr = parts[1].trim()
                val ref = parts[2].trim()
                if (ar.isBlank() && tr.isBlank()) null
                else DailyWisdomItem(
                    arabic = ar,
                    translation = tr.ifBlank { ar },
                    reference = ref.ifBlank { "AL MAQRA Daily Wisdom" }
                )
            }
            raw.trim().isNotBlank() -> DailyWisdomItem(
                arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيم",
                translation = raw.trim(),
                reference = "AL MAQRA Daily Wisdom"
            )
            else -> null
        }
    }

    fun resolveQuotes(customQuotes: List<String>): List<DailyWisdomItem> {
        val parsed = customQuotes.mapNotNull { decode(it) }
        return if (parsed.isNotEmpty()) parsed else AcademyCatalogDefaults.dailyWisdoms
    }

    fun toEncodedList(items: List<DailyWisdomItem>): List<String> {
        return items.take(20).map { encode(it.arabic, it.translation, it.reference) }
    }
}

/**
 * Computes today's Hijri date and generates authentic Islamic Special Day notes
 * for Jumu'ah, Eid al-Fitr, Eid al-Adha, Arafah, Ramadan, Ashura, Muharram,
 * Isra & Mi'raj, Mid-Sha'ban, and Sunnah days (Monday & Thursday).
 */
object IslamicSpecialDays {
    private val hijriMonths = listOf(
        "Muharram",
        "Safar",
        "Rabi' al-Awwal",
        "Rabi' al-Thani",
        "Jumada al-Awwal",
        "Jumada al-Thani",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhul Qa'dah",
        "Dhul Hijjah"
    )

    fun resolveToday(
        adminCustomNote: String = "",
        adminCustomBadge: String = "",
        adminCustomTitle: String = "",
        adminCustomArabic: String = ""
    ): IslamicSpecialDay {
        val gregorian = Calendar.getInstance()
        val dayOfWeek = gregorian.get(Calendar.DAY_OF_WEEK)
        val islamic = IslamicCalendar()
        val hYear = islamic.get(IslamicCalendar.YEAR)
        val hMonth = islamic.get(IslamicCalendar.MONTH) // 0-based: 0=Muharram, 8=Ramadan, 9=Shawwal, 11=Dhul Hijjah
        val hDay = islamic.get(IslamicCalendar.DAY_OF_MONTH)
        val monthName = hijriMonths.getOrElse(hMonth) { "Hijri" }
        val hijriLabel = "$hDay $monthName $hYear AH"

        val base = when {
            // Eid al-Fitr (1-3 Shawwal)
            hMonth == 9 && hDay in 1..3 -> IslamicSpecialDay(
                badge = "EID AL-FITR",
                arabicGreeting = "عِيدُ فِطْرٍ مُبَارَك",
                title = "Eid al-Fitr Mubarak!",
                message = "TaqabbalAllahu minna wa minkum. May Allah accept your fasting, prayers, and Qur'an recitation and fill your home with barakah.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Day of Arafah (9 Dhul Hijjah)
            hMonth == 11 && hDay == 9 -> IslamicSpecialDay(
                badge = "DAY OF ARAFAH",
                arabicGreeting = "يَوْمُ عَرَفَة",
                title = "Blessed Day of Arafah",
                message = "The best day on which the sun rises. Increase your du'a, dhikr, Takbir, and recitation of the Holy Qur'an today.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Eid al-Adha (10-13 Dhul Hijjah)
            hMonth == 11 && hDay in 10..13 -> IslamicSpecialDay(
                badge = "EID AL-ADHA",
                arabicGreeting = "عِيدُ أَضْحَى مُبَارَك",
                title = "Eid al-Adha Mubarak!",
                message = "Allahu Akbar, Allahu Akbar, La ilaha illallah! Wishing all AL MAQRA students, teachers, and families a joyful and blessed Eid.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // First 10 Days of Dhul Hijjah (1-8)
            hMonth == 11 && hDay in 1..8 -> IslamicSpecialDay(
                badge = "TEN BLESSED DAYS",
                arabicGreeting = "عَشْرُ ذِي الْحِجَّة",
                title = "Blessed Days of Dhul Hijjah",
                message = "Good deeds in these ten days are most beloved to Allah. Dedicate extra time to Qur'an recitation, Tahmid, Tahlil, and Takbir.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Last 10 Nights of Ramadan (21-30)
            hMonth == 8 && hDay >= 21 -> IslamicSpecialDay(
                badge = "LAST 10 NIGHTS",
                arabicGreeting = "لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْر",
                title = "Seek Laylatul Qadr",
                message = "Maximize your Qur'an recitation, Qiyam, and sincere du'a during these sacred final nights of Ramadan.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true,
                suggestedSurahNumber = 97,
                suggestedActionLabel = "Read Surah Al-Qadr"
            )

            // Ramadan (1-20)
            hMonth == 8 -> IslamicSpecialDay(
                badge = "RAMADAN MUBARAK",
                arabicGreeting = "رَمَضَانُ مُبَارَك",
                title = "Ramadan Mubarak — Month of the Qur'an",
                message = "Day $hDay of Ramadan. Nurture your heart with daily Tajweed recitation and steady Juz progress.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Islamic New Year (1 Muharram)
            hMonth == 0 && hDay == 1 -> IslamicSpecialDay(
                badge = "HIJRI NEW YEAR",
                arabicGreeting = "عَامٌ هِجْرِيٌّ مُبَارَك",
                title = "Islamic New Year $hYear AH",
                message = "Begin the new Hijri year by renewing your intention (niyyah) for learning, memorizing, and living by the Book of Allah.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Tasu'a & Ashura (9-10 Muharram)
            hMonth == 0 && hDay in 9..10 -> IslamicSpecialDay(
                badge = "ASHURA",
                arabicGreeting = "يَوْمُ عَاشُورَاء",
                title = "Blessed Days of Muharram & Ashura",
                message = "Remember the Sunnah of fasting on the 9th and 10th of Muharram and spend peaceful moments reflecting on the Holy Qur'an.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Isra & Mi'raj (27 Rajab)
            hMonth == 6 && hDay == 27 -> IslamicSpecialDay(
                badge = "27 RAJAB",
                arabicGreeting = "سُبْحَانَ الَّذِي أَسْرَىٰ بِعَبْدِهِ",
                title = "Isra & Mi'raj Reflection",
                message = "A reminder of the gift of the five daily prayers and steadfast devotion to Allah.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true,
                suggestedSurahNumber = 17,
                suggestedActionLabel = "Read Surah Al-Isra"
            )

            // Mid-Sha'ban (15 Sha'ban)
            hMonth == 7 && hDay == 15 -> IslamicSpecialDay(
                badge = "15 SHA'BAN",
                arabicGreeting = "شَعْبَانُ الْمُبَارَك",
                title = "Mid-Sha'ban — Preparing for Ramadan",
                message = "Prepare your heart and daily Qur'an schedule as the blessed month of Ramadan draws near.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true
            )

            // Every Friday — Jumu'ah Mubarak!
            dayOfWeek == Calendar.FRIDAY -> IslamicSpecialDay(
                badge = "JUMU'AH MUBARAK",
                arabicGreeting = "جُمُعَةٌ مُبَارَكَة",
                title = "Jumu'ah Mubarak!",
                message = "Do not forget to recite Surah Al-Kahf today, send abundant Salawat upon Prophet Muhammad ﷺ, and make sincere du'a before Maghrib.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = true,
                suggestedSurahNumber = 18,
                suggestedActionLabel = "Read Surah Al-Kahf"
            )

            // Monday & Thursday — Sunnah Days
            dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY -> IslamicSpecialDay(
                badge = "SUNNAH DAY",
                arabicGreeting = "يَوْمٌ مُبَارَك",
                title = if (dayOfWeek == Calendar.MONDAY) "Blessed Monday Reminder" else "Blessed Thursday Reminder",
                message = "Deeds are presented to Allah on Mondays and Thursdays. Spend a few serene minutes reciting with Tajweed and reviewing your lesson.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = false,
                suggestedSurahNumber = 67,
                suggestedActionLabel = "Read Surah Al-Mulk"
            )

            else -> IslamicSpecialDay(
                badge = "DAILY NOTE",
                arabicGreeting = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيم",
                title = "Blessed Day for Qur'an Recitation",
                message = "Keep your daily connection with the Book of Allah alive — even a few verses recited with care and Tajweed bring immense barakah.",
                hijriDateLabel = hijriLabel,
                isMajorOccasion = false,
                suggestedSurahNumber = 36,
                suggestedActionLabel = "Read Surah Ya-Sin"
            )
        }

        val customNote = adminCustomNote.trim()
        val customBadge = adminCustomBadge.trim()
        val customTitle = adminCustomTitle.trim()
        val customArabic = adminCustomArabic.trim()
        val hasAnyOverride = customNote.isNotBlank() || customBadge.isNotBlank() || customTitle.isNotBlank() || customArabic.isNotBlank()
        return if (hasAnyOverride) {
            base.copy(
                badge = customBadge.ifBlank { if (customNote.isNotBlank()) "SPECIAL ACADEMY NOTE" else base.badge },
                arabicGreeting = customArabic.ifBlank { base.arabicGreeting },
                title = customTitle.ifBlank { base.title },
                message = customNote.ifBlank { base.message },
                isMajorOccasion = true
            )
        } else {
            base
        }
    }
}
