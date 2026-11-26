package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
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
    val streakDays: Long = 1L,
    val attendedSessionsCount: Long = 0L,
    val completedTestsCount: Long = 0L,
    val referralCode: String = "",
    val referralCreditsInr: Long = 0L,
    val lastReadSurah: Long = 1L,
    val lastReadAyah: Long = 1L,
    val lastReadSurahName: String = "Al-Fatihah",
    val teacherNotesSummary: String = "",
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
    val title: String = "",
    val arabicTitle: String = "",
    val category: String = "",
    val mode: String = "online",
    val level: String = "Beginner",
    val languages: String = "English, Arabic, Malayalam, Urdu",
    val schedule: String = "",
    val teacherName: String = "",
    val overview: String = "",
    val outcomes: List<String> = emptyList(),
    val assessmentNote: String = "Every student attends a brief teacher assessment before final course allocation.",
    val groupFeeInr: Long = 1000L,
    val individualFeeInr: Long = 1500L,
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
    val name: String = "",
    val arabicName: String = "",
    val teacherName: String = "",
    val teacherBio: String = "",
    val courseFocus: String = "",
    val language: String = "English",
    val level: String = "Beginner",
    val schedule: String = "",
    val publicGroup: Boolean = true,
    val memberUids: List<String> = emptyList(),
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
    val method: String = "UPI",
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
    val courseId: String = "",
    val courseTitle: String = "",
    val groupId: String = "",
    val scheduledAtMillis: Long = 0L,
    val scheduledLabel: String = "",
    val durationMinutes: Long = 45L,
    val status: String = "upcoming",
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
    val upiId: String = "almaqra@upi",
    val upiPayeeName: String = "AL MAQRA Quran Academy",
    val assessmentNotice: String = "Every student attends a brief teacher assessment before final course allocation so you begin at the exact right level.",
    val referralRewardInr: Long = 250L,
    val publicConfig: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
