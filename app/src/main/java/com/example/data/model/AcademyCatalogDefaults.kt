package com.example.data.model

data class JuzMeta(
    val number: Int,
    val arabicName: String,
    val title: String,
    val surahRange: String
)

data class DailyWisdomItem(
    val arabic: String,
    val translation: String,
    val reference: String
)

object AcademyCatalogDefaults {
    const val OWNER_ADMIN_EMAIL = "muhammadkerala2165@gmail.com"

    val defaultCourses: List<Course> = listOf(
        Course(
            id = "tajweed_basics",
            title = "Tajweed Basics",
            arabicTitle = "تجويد القرآن للمبتدئين",
            category = "Tajweed & Recitation",
            mode = "online",
            level = "Beginner",
            languages = "English, Malayalam, Arabic, Urdu",
            schedule = "Mon, Wed, Fri • 8:30 PM",
            teacherName = "Al Shaikh Salman",
            overview = "A structured beginner-friendly course designed to help students master essential Tajweed rules, Makharij (articulation points), and confident Qur'an recitation step by step.",
            outcomes = listOf(
                "Accurate pronunciation of all 28 Arabic letters (Makharij)",
                "Apply Nun Sakinah, Tanween, and Meem Sakinah rules naturally",
                "Eliminate common elongation (Madd) and stopping errors"
            ),
            assessmentNote = "Every student attends a short teacher assessment before final course allocation so you begin at the ideal pace.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 1L
        ),
        Course(
            id = "tajweed_advanced",
            title = "Tajweed Advanced",
            arabicTitle = "إتقان أحكام التجويد",
            category = "Tajweed & Recitation",
            mode = "online",
            level = "Intermediate – Advanced",
            languages = "English, Arabic, Malayalam, Urdu",
            schedule = "Tue, Thu, Sat • 9:00 PM",
            teacherName = "Shaikh Ali Habibullah",
            overview = "Deep mastery of Sifaat al-Huroof, Tafkheem & Tarqeeq, Waqf & Ibtidaa, and practical applied recitation in Hafs 'an 'Asim.",
            outcomes = listOf(
                "Master permanent and temporary letter characteristics (Sifaat)",
                "Refine rules of Ra, Lam, and subtle Ghunnah timings",
                "Recite full Juz passages with consistent fluency and melody"
            ),
            assessmentNote = "Placement assessment evaluates current Tajweed fluency prior to batch assignment.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 2L
        ),
        Course(
            id = "quran_nazira",
            title = "Qur'an Nazira",
            arabicTitle = "تلاوة القرآن ناظرة",
            category = "Reading Fluency",
            mode = "both",
            level = "All Levels",
            languages = "English, Malayalam, Urdu, Arabic",
            schedule = "Mon – Thu • Flexible Slots",
            teacherName = "Ustadha Maryam K.",
            overview = "Complete sight-reading of the entire Holy Qur'an from Surah Al-Fatihah to Surah An-Nas under continuous live teacher correction.",
            outcomes = listOf(
                "Build steady, confident Mushaf sight-reading fluency",
                "Complete cover-to-cover recitation with teacher supervision",
                "Develop a sustainable daily Wird habit"
            ),
            assessmentNote = "Teacher evaluates reading speed and script familiarity before assigning your Nazira track.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 3L
        ),
        Course(
            id = "quran_hifz",
            title = "Qur'an Hifz",
            arabicTitle = "تحفيظ القرآن الكريم",
            category = "Memorization",
            mode = "both",
            level = "Structured Track",
            languages = "Arabic, English, Malayalam, Urdu",
            schedule = "Sun – Thu • Morning & Evening",
            teacherName = "Hafiz Ibrahim Rahmani",
            overview = "Methodical Qur'an memorization built on the three-pillar Sabaq (new lesson), Sabqi (recent), and Manzil (cumulative) retention method.",
            outcomes = listOf(
                "Structured daily memorization targets tailored to your schedule",
                "Dedicated 30-Juz milestone tracking and oral checkpoints",
                "Strong long-term retention through guided revision cycles"
            ),
            assessmentNote = "Every Hifz candidate completes a recitation readiness assessment before starting memorization.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 4L
        ),
        Course(
            id = "quran_daura",
            title = "Qur'an Daura",
            arabicTitle = "دورة مراجعة القرآن",
            category = "Intensive Review",
            mode = "online",
            level = "Advanced / Huffaz",
            languages = "Arabic, Urdu, Malayalam, English",
            schedule = "Daily Intensive • 6:00 AM / 8:00 PM",
            teacherName = "Shaikh Muhammad Al-Barakati",
            overview = "Intensive end-to-end Qur'an consolidation designed for Huffaz and advanced learners preparing for complete Khatm proficiency.",
            outcomes = listOf(
                "Complete full-Qur'an listening cycles with senior Huffaz",
                "Pinpoint Mutashabihat (similar verses) with precision",
                "Receive formal Daura completion evaluation"
            ),
            assessmentNote = "Entry recitation check determines your daily Juz target for the Daura cycle.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 5L
        ),
        Course(
            id = "recitation_correction",
            title = "Recitation Correction",
            arabicTitle = "تصحيح التلاوة",
            category = "Practical Correction",
            mode = "online",
            level = "All Levels",
            languages = "English, Malayalam, Arabic, Urdu",
            schedule = "Mon, Wed, Fri • 7:00 PM",
            teacherName = "Al Shaikh Salman",
            overview = "Focused ayah-by-ayah recitation correction targeting Surah Al-Fatihah, daily prayer Surahs, and Juz 'Amma.",
            outcomes = listOf(
                "Perfect Surah Al-Fatihah and essential Salah Surahs",
                "Eliminate hidden (Khafi) and clear (Jali) recitation mistakes",
                "Receive actionable weekly teacher feedback notes"
            ),
            assessmentNote = "Your teacher listens to Surah Al-Fatihah and a short passage during assessment to personalize your plan.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 6L
        ),
        Course(
            id = "revision_program",
            title = "Revision Program",
            arabicTitle = "برنامج المراجعة والتثبيت",
            category = "Retention & Muraja'ah",
            mode = "online",
            level = "Intermediate – Huffaz",
            languages = "English, Arabic, Malayalam, Urdu",
            schedule = "Flexible 3x / 5x Weekly",
            teacherName = "Hafiz Ibrahim Rahmani",
            overview = "Accountable Muraja'ah circles and 1-on-1 listening sessions to strengthen previously memorized Surahs and Juz.",
            outcomes = listOf(
                "Prevent forgetting with structured weekly revision calendars",
                "Track Juz-by-Juz accuracy scores and teacher notes",
                "Build lifelong consistency in Qur'an revision"
            ),
            assessmentNote = "Teacher assesses your current memorized portions to build a realistic Muraja'ah schedule.",
            groupFeeInr = 1000L,
            individualFeeInr = 1500L,
            freeTrialAvailable = true,
            active = true,
            sortOrder = 7L
        )
    )

    val defaultTeachers: List<Teacher> = listOf(
        Teacher(
            id = "teacher_salman",
            name = "Al Shaikh Salman",
            arabicName = "الشيخ سلمان",
            specialization = "Tajweed & Recitation Correction",
            languages = "English, Malayalam, Arabic",
            country = "India",
            bio = "Certified Qari specializing in structured Tajweed pedagogy for beginners and working professionals.",
            active = true
        ),
        Teacher(
            id = "teacher_ibrahim",
            name = "Hafiz Ibrahim Rahmani",
            arabicName = "الحافظ إبراهيم رحماني",
            specialization = "Qur'an Hifz & Muraja'ah",
            languages = "Urdu, Arabic, English",
            country = "Saudi Arabia",
            bio = "Experienced Hifz mentor guiding students through systematic Sabaq-Sabqi-Manzil memorization.",
            active = true
        ),
        Teacher(
            id = "teacher_ali",
            name = "Shaikh Ali Habibullah",
            arabicName = "الشيخ علي حبيب الله",
            specialization = "Advanced Tajweed & Daura",
            languages = "Arabic, English",
            country = "Saudi Arabia",
            bio = "Ijazah-holding scholar focused on Sifaat al-Huroof, Waqf mastery, and advanced Khatm review.",
            active = true
        ),
        Teacher(
            id = "teacher_maryam",
            name = "Ustadha Maryam K.",
            arabicName = "الأستاذة مريم",
            specialization = "Qur'an Nazira & Youth Track",
            languages = "Malayalam, English, Arabic",
            country = "India",
            bio = "Dedicated Nazira instructor helping women and young learners read fluently with confidence.",
            active = true
        )
    )

    val defaultPublicGroups: List<HalaqahGroup> = listOf(
        HalaqahGroup(
            id = "group_tajweed_circle",
            name = "Evening Tajweed Halaqah",
            arabicName = "حلقة التجويد المسائية",
            teacherName = "Al Shaikh Salman",
            teacherBio = "Certified Qari specializing in Makharij and clear beginner-friendly recitation coaching.",
            courseFocus = "Tajweed Basics",
            language = "English & Malayalam",
            level = "Beginner",
            schedule = "Mon, Wed, Fri • 8:30 PM IST",
            publicGroup = true,
            memberUids = emptyList(),
            memberCount = 18L,
            maxMembers = 30L,
            progressPercent = 35L,
            announcements = listOf(
                "Please revise Surah Al-Fatihah and Makharij of throat letters before Wednesday's session.",
                "Weekly quiz on Nun Sakinah rules opens this Friday after class."
            ),
            latestUpdate = "Focus this week: Idgham with Ghunnah & practical recitation.",
            liveClassId = ""
        ),
        HalaqahGroup(
            id = "group_hifz_juz_amma",
            name = "Juz 'Amma Memorization Circle",
            arabicName = "حلقة حفظ جزء عمّ",
            teacherName = "Hafiz Ibrahim Rahmani",
            teacherBio = "Hifz specialist guiding systematic daily retention and peer revision.",
            courseFocus = "Qur'an Hifz",
            language = "Urdu & Arabic",
            level = "Beginner – Intermediate",
            schedule = "Sun – Thu • 7:30 PM IST",
            publicGroup = true,
            memberUids = emptyList(),
            memberCount = 24L,
            maxMembers = 40L,
            progressPercent = 62L,
            announcements = listOf(
                "Congratulations to everyone who completed Surah An-Naba revision!",
                "Prepare verses 1–20 of Surah An-Nazi'at for tomorrow's Halaqah."
            ),
            latestUpdate = "Juz 30 milestone checkpoint scheduled for Sunday.",
            liveClassId = ""
        ),
        HalaqahGroup(
            id = "group_nazira_morning",
            name = "Morning Nazira Fluency Circle",
            arabicName = "حلقة تلاوة الفجر",
            teacherName = "Ustadha Maryam K.",
            teacherBio = "Patient, encouraging Nazira instructor focused on smooth Mushaf fluency.",
            courseFocus = "Qur'an Nazira",
            language = "Malayalam & English",
            level = "All Levels",
            schedule = "Mon – Fri • 6:30 AM IST",
            publicGroup = true,
            memberUids = emptyList(),
            memberCount = 15L,
            maxMembers = 25L,
            progressPercent = 48L,
            announcements = listOf(
                "We are currently reading Juz 5 (Surah An-Nisa). Join 5 minutes early for warm-up."
            ),
            latestUpdate = "Consistent daily attendance award announced at month end.",
            liveClassId = ""
        )
    )

    val dailyWisdoms: List<DailyWisdomItem> = listOf(
        DailyWisdomItem(
            arabic = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            translation = "And recite the Qur'an with measured recitation.",
            reference = "Surah Al-Muzzammil 73:4"
        ),
        DailyWisdomItem(
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            translation = "The best among you are those who learn the Qur'an and teach it.",
            reference = "Sahih al-Bukhari 5027"
        ),
        DailyWisdomItem(
            arabic = "وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ فَهَلْ مِن مُّدَّكِرٍ",
            translation = "And We have certainly made the Qur'an easy for remembrance, so is there any who will remember?",
            reference = "Surah Al-Qamar 54:17"
        )
    )

    val thirtyJuzMeta: List<JuzMeta> = listOf(
        JuzMeta(1, "الم", "Alif Lam Meem", "Al-Fatihah 1 – Al-Baqarah 141"),
        JuzMeta(2, "سَيَقُولُ", "Sayaqool", "Al-Baqarah 142 – 252"),
        JuzMeta(3, "تِلْكَ الرُّسُلُ", "Tilkal Rusul", "Al-Baqarah 253 – Aal-E-Imran 92"),
        JuzMeta(4, "لَنْ تَنَالُوا", "Lan Tana Loo", "Aal-E-Imran 93 – An-Nisa 23"),
        JuzMeta(5, "وَالْمُحْصَنَاتُ", "Wal Mohsanat", "An-Nisa 24 – 147"),
        JuzMeta(6, "لَا يُحِبُّ اللَّهُ", "La Yuhibbullah", "An-Nisa 148 – Al-Ma'idah 81"),
        JuzMeta(7, "وَإِذَا سَمِعُوا", "Wa Iza Samiu", "Al-Ma'idah 82 – Al-An'am 110"),
        JuzMeta(8, "وَلَوْ أَنَّنَا", "Wa Lau Annana", "Al-An'am 111 – Al-A'raf 87"),
        JuzMeta(9, "قَالَ الْمَلَأُ", "Qalal Malao", "Al-A'raf 88 – Al-Anfal 40"),
        JuzMeta(10, "وَاعْلَمُوا", "Wa A'lamu", "Al-Anfal 41 – At-Tawbah 92"),
        JuzMeta(11, "يَعْتَذِرُونَ", "Yatazeroon", "At-Tawbah 93 – Hud 5"),
        JuzMeta(12, "وَمَا مِنْ دَابَّةٍ", "Wa Mamin Da'abat", "Hud 6 – Yusuf 52"),
        JuzMeta(13, "وَمَا أُبَرِّئُ", "Wa Ma Ubrioo", "Yusuf 53 – Ibrahim 52"),
        JuzMeta(14, "رُبَمَا", "Rubama", "Al-Hijr 1 – An-Nahl 128"),
        JuzMeta(15, "سُبْحَانَ الَّذِي", "Subhanallazi", "Al-Isra 1 – Al-Kahf 74"),
        JuzMeta(16, "قَالَ أَلَمْ", "Qal Alam", "Al-Kahf 75 – Ta-Ha 135"),
        JuzMeta(17, "اقْتَرَبَ", "Aqtarabo", "Al-Anbiya 1 – Al-Hajj 78"),
        JuzMeta(18, "قَدْ أَفْلَحَ", "Qadd Aflaha", "Al-Mu'minun 1 – Al-Furqan 20"),
        JuzMeta(19, "وَقَالَ الَّذِينَ", "Wa Qalallazina", "Al-Furqan 21 – An-Naml 55"),
        JuzMeta(20, "أَمَّنْ خَلَقَ", "A'man Khalaq", "An-Naml 56 – Al-Ankabut 45"),
        JuzMeta(21, "اتْلُ مَا أُوحِيَ", "Utlu Ma Oohi", "Al-Ankabut 46 – Al-Ahzab 30"),
        JuzMeta(22, "وَمَنْ يَقْنُتْ", "Wa Manyaqnut", "Al-Ahzab 31 – Ya-Sin 27"),
        JuzMeta(23, "وَمَا لِيَ", "Wa Mali", "Ya-Sin 28 – Az-Zumar 31"),
        JuzMeta(24, "فَمَنْ أَظْلَمُ", "Faman Azlam", "Az-Zumar 32 – Fussilat 46"),
        JuzMeta(25, "إِلَيْهِ يُرَدُّ", "Elahe Yuruddo", "Fussilat 47 – Al-Jathiyah 37"),
        JuzMeta(26, "حم", "Ha'a Meem", "Al-Ahqaf 1 – Adh-Dhariyat 30"),
        JuzMeta(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", "Adh-Dhariyat 31 – Al-Hadid 29"),
        JuzMeta(28, "قَدْ سَمِعَ اللَّهُ", "Qadd Sami Allah", "Al-Mujadila 1 – At-Tahrim 12"),
        JuzMeta(29, "تَبَارَكَ الَّذِي", "Tabarakallazi", "Al-Mulk 1 – Al-Mursalat 50"),
        JuzMeta(30, "عَمَّ", "Amma Yatasa'aloon", "An-Naba 1 – An-Nas 6")
    )
}
