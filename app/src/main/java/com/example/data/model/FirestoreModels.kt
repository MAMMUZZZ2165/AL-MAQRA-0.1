package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StaffRoleRecord(
    @DocumentId val id: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "teacher", // "co_admin", "hod", "teacher"
    val secondaryRole: String = "", // optional second role ("co_admin", "hod", "teacher", or "")
    val active: Boolean = true,
    val specialization: String = "",
    val addedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun allRoles(): List<String> =
        listOf(role, secondaryRole)
            .map { it.trim().lowercase() }
            .filter { it in listOf("co_admin", "hod", "teacher") }
            .distinct()

    fun hasRole(target: String): Boolean =
        active && allRoles().any { it.equals(target, ignoreCase = true) }

    fun displayRoleLabel(): String = allRoles().joinToString(" + ") { r ->
        when (r) {
            "co_admin" -> "CO-ADMIN"
            "hod" -> "HOD"
            "teacher" -> "TEACHER"
            else -> r.uppercase()
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val role: String = "student",
    val preferredLanguage: String = "en",
    val showProgressToGroup: Boolean = true,
    val remindersEnabled: Boolean = true,
    val dailyGoalMinutes: Long = 20L,
    val todayReadingMinutes: Long = 0L,
    val totalReadingMinutes: Long = 0L,
    val dailyGoalUnit: String = "verses", // "verses" | "pages"
    val dailyGoalTarget: Long = 20L,
    val todayRecitedVerses: Long = 0L,
    val todayRecitedPages: Long = 0L,
    val dailyProgressDateKey: String = "",
    val khatmTargetDays: Long = 30L,
    val khatmStartDateMillis: Long = 0L,
    val khatmRecitedVerses: Long = 0L,
    val khatmRecitedPages: Long = 0L,
    val khatmCompletedCount: Long = 0L,
    val streakDays: Long = 1L,
    val attendedSessionsCount: Long = 0L,
    val completedTestsCount: Long = 0L,
    val referralCode: String = "",
    val referralCreditsInr: Long = 0L,
    val lastReadSurah: Long = 1L,
    val lastReadAyah: Long = 1L,
    val lastReadSurahName: String = "Al-Fatihah",
    val teacherNotesSummary: String = "",
    val country: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val whatsappNumber: String = "",
    val onboardingCompleted: Boolean = false,
    val assignedGroupIds: List<String> = emptyList(),
    val lastLoginAtMillis: Long = 0L,
    val lastLoginDevice: String = "",
    val loginCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JuzProgress(
    @DocumentId val id: String = "",
    val juzNumber: Long = 1L,
    val status: String = "not_started",
    val completionPercent: Long = 0L,
    val memorizedSurahsCount: Long = 0L,
    val teacherNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuranBookmark(
    @DocumentId val id: String = "",
    val surahNumber: Long = 1L,
    val ayahNumber: Long = 1L,
    val surahName: String = "",
    val arabicSnippet: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "default",
    val sender: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyPlan(
    @DocumentId val id: String = "",
    val title: String = "",
    val targetDescription: String = "",
    val dailyMinutes: Long = 20L,
    val completedDays: Long = 0L,
    val totalDays: Long = 30L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val courseCode: String = "",
    val title: String = "",
    val arabicTitle: String = "",
    val category: String = "",
    val mode: String = "online",
    val level: String = "Beginner",
    val languages: String = "English, Arabic",
    val schedule: String = "",
    val teacherName: String = "",
    val teacherEmail: String = "",
    val overview: String = "",
    val outcomes: List<String> = emptyList(),
    val assessmentNote: String = "Every student attends a brief teacher assessment before final course allocation.",
    val groupFeeInr: Long = 1000L,
    val individualFeeInr: Long = 1500L,
    val showGroupFee: Boolean = true,
    val showIndividualFee: Boolean = true,
    val freeTrialAvailable: Boolean = true,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HalaqahGroup(
    @DocumentId val id: String = "",
    val groupCode: String = "",
    val name: String = "",
    val arabicName: String = "",
    val description: String = "",
    val avatarBase64: String = "",
    val teacherName: String = "",
    val teacherEmail: String = "",
    val teacherBio: String = "",
    val courseFocus: String = "",
    val language: String = "English",
    val level: String = "Beginner",
    val schedule: String = "",
    val gender: String = "All", // "Male", "Female", "All"
    val publicGroup: Boolean = true,
    val memberUids: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val memberCount: Long = 0L,
    val maxMembers: Long = 30L,
    val progressPercent: Long = 0L,
    val announcements: List<String> = emptyList(),
    val latestUpdate: String = "",
    val liveClassId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupMessage(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "student",
    val type: String = "text", // "text" | "voice"
    val text: String = "",
    val audioBase64: String = "",
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentPhone: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val feePlan: String = "free_trial",
    val amountInr: Long = 0L,
    val preferredTiming: String = "",
    val currentLevel: String = "Beginner",
    val notes: String = "",
    val status: String = "pending_verification",
    val assessmentFeedback: String = "",
    val allocatedGroupId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val enrollmentId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val planLabel: String = "",
    val amountInr: Long = 0L,
    val method: String = "RAZORPAY",
    val razorpayPaymentId: String = "",
    val upiReference: String = "",
    val status: String = "pending",
    val receiptNumber: String = "",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveClass(
    @DocumentId val id: String = "",
    val title: String = "",
    val teacherName: String = "",
    val teacherEmail: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val groupId: String = "",
    val groupCode: String = "",
    val gender: String = "All", // "Male", "Female", "All"
    val scheduledAtMillis: Long = 0L,
    val scheduledLabel: String = "",
    val durationMinutes: Long = 45L,
    val status: String = "upcoming",
    @get:PropertyName("isPublic")
    @set:PropertyName("isPublic")
    var isPublic: Boolean = false,
    val authorizedStudentUids: List<String> = emptyList(),
    val attendeeUids: List<String> = emptyList(),
    val meetLink: String = "",
    val updateNotice: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Assessment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val teacherName: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val recommendedCourse: String = "",
    val levelAssigned: String = "",
    val scorePercent: Long = 0L,
    val feedback: String = "",
    val status: String = "scheduled",
    val scheduledLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val courseTitle: String = "",
    val certificateNumber: String = "",
    val issuedDateLabel: String = "",
    val teacherName: String = "",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "announcement",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invitation(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referrerName: String = "",
    val referralCode: String = "",
    val inviteeLabel: String = "",
    val discountInr: Long = 250L,
    val status: String = "shared",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val name: String = "",
    val arabicName: String = "",
    val email: String = "",
    val specialization: String = "",
    val languages: String = "",
    val country: String = "India",
    val bio: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AcademyConfig(
    @DocumentId val id: String = "general",
    val academyName: String = "AL MAQRA",
    val whatsappNumber: String = "9497577616",
    val razorpayMerchantName: String = "AL MAQRA Qur'an Academy",
    val razorpayKeyId: String = "",
    val razorpayPaymentLink: String = "",
    val specialDayNote: String = "",
    val specialDayBadge: String = "",
    val specialDayTitle: String = "",
    val specialDayArabic: String = "",
    val customDailyQuotes: List<String> = emptyList(),
    val assessmentNotice: String = "Every student will attend a teacher assessment/interview before course allocation. The teacher will recommend the appropriate course based on the student's current level to avoid repeating previously learned lessons.",
    val referralRewardInr: Long = 250L,
    val publicConfig: Boolean = true,
    val quranEnabled: Boolean = true,
    val selfLearningEnabled: Boolean = false,
    val kidsQaidaEnabled: Boolean = false,
    val specialDayEnabled: Boolean = true,
    val dailyQuotesEnabled: Boolean = true,
    val whatsappChannelUrl: String = "https://chat.whatsapp.com/KO6snCbqcA86GkQZMfrg4f?s=cl&p=a&iam=2",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoginLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "student",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val loggedInAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassAttendanceLog(
    @DocumentId val id: String = "",
    val liveClassId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val role: String = "student",
    val joinedAtMillis: Long = 0L,
    val joinedAtLabel: String = "",
    val leftAtMillis: Long = 0L,
    val leftAtLabel: String = "",
    val durationMinutes: Long = 0L,
    val status: String = "in_room", // in_room, completed
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveClassMessage(
    @DocumentId val id: String = "",
    val liveClassId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "student",
    val type: String = "text", // text, voice
    val text: String = "",
    val audioBase64: String = "",
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedbackEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val rating: Long = 5L,
    val category: String = "General",
    val message: String = "",
    val status: String = "new", // "new" | "reviewed"
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
