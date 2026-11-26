package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.HalaqahGroup
import com.example.data.model.Invitation
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.QuranBookmark
import com.example.data.model.StudyPlan
import com.example.data.model.Teacher
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AlMaqraRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val root = unwrapFirestoreErrorOrThrowCancellation(error)
            if (auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    suspend fun ensureUserProfileExists(): Result<UserProfile> {
        val currentUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = currentUser.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val isOwnerAdmin = currentUser.email.equals(AcademyCatalogDefaults.OWNER_ADMIN_EMAIL, ignoreCase = true) &&
                currentUser.isEmailVerified
            val adminDocExists = try {
                db.collection("admins").document(uid).get().await().exists()
            } catch (_: Exception) {
                false
            }
            val resolvedRole = if (isOwnerAdmin || adminDocExists) "admin" else "student"

            if (!snap.exists()) {
                val safeName = (currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Student")
                    .trim().take(80).ifBlank { "Student" }
                val referralCode = "MAQRA-${uid.take(6).uppercase()}"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to (currentUser.email ?: "").take(120),
                    "phone" to "",
                    "photoUrl" to (currentUser.photoUrl?.toString() ?: "").take(500),
                    "role" to resolvedRole,
                    "preferredLanguage" to "en",
                    "showProgressToGroup" to true,
                    "remindersEnabled" to true,
                    "dailyGoalMinutes" to 20L,
                    "todayReadingMinutes" to 0L,
                    "totalReadingMinutes" to 0L,
                    "streakDays" to 1L,
                    "attendedSessionsCount" to 0L,
                    "completedTestsCount" to 0L,
                    "referralCode" to referralCode,
                    "referralCreditsInr" to 0L,
                    "lastReadSurah" to 1L,
                    "lastReadAyah" to 1L,
                    "lastReadSurahName" to "Al-Fatihah",
                    "teacherNotesSummary" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                val created = docRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(id = uid, userId = uid, displayName = safeName, role = resolvedRole, referralCode = referralCode)
                Result.success(created)
            } else {
                val existingProfile = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(id = uid, userId = uid, role = resolvedRole)
                if (resolvedRole == "admin" && existingProfile.role != "admin") {
                    docRef.update(mapOf("role" to "admin", "updatedAt" to FieldValue.serverTimestamp())).await()
                    Result.success(existingProfile.copy(role = "admin"))
                } else {
                    Result.success(existingProfile)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observeActiveCourses(uid: String): Flow<List<Course>> =
        db.collection("courses")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "courses", uid)

    fun observeMyGroups(uid: String): Flow<List<HalaqahGroup>> =
        db.collection("groups")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap -> snap.toObjects(HalaqahGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "groups(my)", uid)

    fun observePublicGroups(uid: String): Flow<List<HalaqahGroup>> =
        db.collection("groups")
            .whereEqualTo("publicGroup", true)
            .snapshots()
            .map { snap -> snap.toObjects(HalaqahGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "groups(public)", uid)

    fun observeMyEnrollments(uid: String): Flow<List<Enrollment>> =
        db.collection("enrollments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "enrollments", uid)

    fun observeMyPayments(uid: String): Flow<List<PaymentRecord>> =
        db.collection("payments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", uid)

    fun observeAuthorizedLiveClasses(uid: String): Flow<List<LiveClass>> =
        db.collection("liveClasses")
            .whereArrayContains("authorizedStudentUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.scheduledAtMillis }
            }
            .logFirestoreErrors(OperationType.LIST, "liveClasses", uid)

    fun observeJuzProgress(uid: String): Flow<List<JuzProgress>> =
        db.collection("users").document(uid).collection("juzProgress")
            .snapshots()
            .map { snap ->
                snap.toObjects(JuzProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.juzNumber }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/juzProgress", uid)

    fun observeBookmarks(uid: String): Flow<List<QuranBookmark>> =
        db.collection("users").document(uid).collection("bookmarks")
            .snapshots()
            .map { snap ->
                snap.toObjects(QuranBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/bookmarks", uid)

    fun observeStudyPlans(uid: String): Flow<List<StudyPlan>> =
        db.collection("users").document(uid).collection("studyPlans")
            .snapshots()
            .map { snap ->
                snap.toObjects(StudyPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/studyPlans", uid)

    fun observeMyAssessments(uid: String): Flow<List<Assessment>> =
        db.collection("assessments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Assessment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "assessments", uid)

    fun observeMyCertificates(uid: String): Flow<List<Certificate>> =
        db.collection("certificates")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Certificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "certificates", uid)

    fun observeMyNotifications(uid: String): Flow<List<AppNotification>> =
        db.collection("notifications")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "notifications", uid)

    fun observeMyInvitations(uid: String): Flow<List<Invitation>> =
        db.collection("invitations")
            .whereEqualTo("referrerUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Invitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "invitations", uid)

    fun observeActiveTeachers(uid: String): Flow<List<Teacher>> =
        db.collection("teachers")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(Teacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "teachers", uid)

    fun observeAcademyConfig(uid: String): Flow<AcademyConfig> =
        db.collection("academyConfig").document("general")
            .snapshots()
            .map { snap ->
                snap.toObject(AcademyConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AcademyConfig()
            }
            .logFirestoreErrors(OperationType.GET, "academyConfig/general", uid)

    // --- Student Mutations ---

    suspend fun updatePersonalProfile(
        displayName: String,
        phone: String,
        preferredLanguage: String,
        dailyGoalMinutes: Long,
        showProgressToGroup: Boolean,
        remindersEnabled: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Name cannot be empty" }
            val cleanLang = if (preferredLanguage in listOf("en", "ar", "ml", "ur")) preferredLanguage else "en"
            val clampedGoal = dailyGoalMinutes.coerceIn(5L, 240L)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to phone.trim().take(30),
                    "preferredLanguage" to cleanLang,
                    "dailyGoalMinutes" to clampedGoal,
                    "showProgressToGroup" to showProgressToGroup,
                    "remindersEnabled" to remindersEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(languageCode: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            if (languageCode !in listOf("en", "ar", "ml", "ur")) return Result.success(Unit)
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredLanguage" to languageCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLastReadAndLogReading(
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        addMinutes: Long = 0L
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "lastReadSurah" to surahNumber.coerceIn(1, 114).toLong(),
                "lastReadAyah" to ayahNumber.coerceIn(1, 286).toLong(),
                "lastReadSurahName" to surahName.trim().take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (addMinutes > 0L) {
                updates["todayReadingMinutes"] = FieldValue.increment(addMinutes)
                updates["totalReadingMinutes"] = FieldValue.increment(addMinutes)
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveJuzProgress(
        juzNumber: Int,
        status: String,
        completionPercent: Long,
        memorizedSurahsCount: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = juzNumber.coerceIn(1, 30).toString()
        val path = "users/$uid/juzProgress/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("juzProgress").document(docId)
            val snap = docRef.get().await()
            val safeStatus = if (status in listOf("not_started", "in_progress", "completed")) status else "not_started"
            val clampedPct = completionPercent.coerceIn(0L, 100L)
            val clampedSurahs = memorizedSurahsCount.coerceIn(0L, 40L)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "juzNumber" to juzNumber.toLong(),
                        "status" to safeStatus,
                        "completionPercent" to clampedPct,
                        "memorizedSurahsCount" to clampedSurahs,
                        "teacherNotes" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "status" to safeStatus,
                        "completionPercent" to clampedPct,
                        "memorizedSurahsCount" to clampedSurahs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        arabicSnippet: String
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = "${surahNumber}_${ayahNumber}"
        val path = "users/$uid/bookmarks/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    mapOf(
                        "surahNumber" to surahNumber.toLong(),
                        "ayahNumber" to ayahNumber.toLong(),
                        "surahName" to surahName.take(80),
                        "arabicSnippet" to arabicSnippet.take(600),
                        "note" to "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitEnrollmentRequest(
        course: Course,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        preferredTiming: String,
        currentLevel: String,
        upiReference: String,
        notes: String
    ): Result<Pair<String, String>> {
        val uid = requireUserId()
        val enrollmentRef = db.collection("enrollments").document()
        val paymentRef = db.collection("payments").document()
        val notifRef = db.collection("notifications").document()
        val amountInr = when (feePlan) {
            "group" -> course.groupFeeInr
            "individual" -> course.individualFeeInr
            else -> 0L
        }
        val planLabel = when (feePlan) {
            "group" -> "Group Plan (₹${course.groupFeeInr}/mo)"
            "individual" -> "Individual Plan (₹${course.individualFeeInr}/mo)"
            else -> "Free Trial & Assessment"
        }
        val method = when {
            feePlan == "free_trial" -> "FREE_TRIAL"
            upiReference.isNotBlank() -> "UPI"
            else -> "WHATSAPP_CONFIRM"
        }
        return try {
            val cleanName = studentName.trim().take(80).ifBlank { "Student" }
            val enrollmentPayload = mapOf(
                "userId" to uid,
                "studentName" to cleanName,
                "studentPhone" to studentPhone.trim().take(30),
                "courseId" to course.id.take(128),
                "courseTitle" to course.title.take(100),
                "feePlan" to feePlan,
                "amountInr" to amountInr,
                "preferredTiming" to preferredTiming.trim().take(100),
                "currentLevel" to currentLevel.trim().take(60),
                "notes" to notes.trim().take(500),
                "status" to "pending_verification",
                "assessmentFeedback" to "",
                "allocatedGroupId" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            enrollmentRef.set(enrollmentPayload).await()

            val paymentPayload = mapOf(
                "userId" to uid,
                "studentName" to cleanName,
                "enrollmentId" to enrollmentRef.id,
                "courseId" to course.id.take(128),
                "courseTitle" to course.title.take(100),
                "planLabel" to planLabel.take(60),
                "amountInr" to amountInr,
                "method" to method,
                "upiReference" to upiReference.trim().take(80),
                "status" to "pending",
                "receiptNumber" to "",
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            paymentRef.set(paymentPayload).await()

            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Enrollment Submitted: ${course.title}".take(120),
                    "body" to "Status is Pending Verification. Please confirm via WhatsApp (9497577616) for teacher assessment scheduling.".take(500),
                    "category" to "enrollment",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(enrollmentRef.id to paymentRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "enrollments/${enrollmentRef.id}")
            Result.failure(e)
        }
    }

    suspend fun joinPublicGroup(group: HalaqahGroup): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "groups/${group.id}"
        return try {
            require(group.publicGroup) { "Only authorized admins can add students to private groups." }
            if (uid in group.memberUids) return Result.success(Unit)
            val newMembers = group.memberUids + uid
            db.collection("groups").document(group.id).update(
                mapOf(
                    "memberUids" to newMembers,
                    "memberCount" to (group.memberCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leavePublicGroup(group: HalaqahGroup): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "groups/${group.id}"
        return try {
            require(group.publicGroup) { "Contact your teacher or admin to change private Halaqah assignments." }
            if (uid !in group.memberUids) return Result.success(Unit)
            val newMembers = group.memberUids.filterNot { it == uid }
            db.collection("groups").document(group.id).update(
                mapOf(
                    "memberUids" to newMembers,
                    "memberCount" to (group.memberCount - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markLiveClassAttendance(liveClass: LiveClass): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "liveClasses/${liveClass.id}"
        return try {
            if (uid !in liveClass.authorizedStudentUids) {
                return Result.failure(IllegalStateException("Not authorized for this class"))
            }
            if (uid in liveClass.attendeeUids) return Result.success(Unit)
            val updatedAttendees = liveClass.attendeeUids + uid
            db.collection("liveClasses").document(liveClass.id).update(
                mapOf(
                    "attendeeUids" to updatedAttendees,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "attendedSessionsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            db.collection("notifications").document(notificationId).update(
                mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createStudyPlan(title: String, target: String, dailyMinutes: Long, totalDays: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("studyPlans").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120).ifBlank { "Daily Qur'an Wird" },
                    "targetDescription" to target.trim().take(300),
                    "dailyMinutes" to dailyMinutes.coerceIn(5L, 240L),
                    "completedDays" to 0L,
                    "totalDays" to totalDays.coerceIn(1L, 365L),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun incrementStudyPlanDay(plan: StudyPlan): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("studyPlans").document(plan.id)
        return try {
            val next = (plan.completedDays + 1L).coerceAtMost(plan.totalDays)
            docRef.update(
                mapOf(
                    "completedDays" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun logReferralInvitation(referrerName: String, referralCode: String, inviteeLabel: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("invitations").document()
        return try {
            docRef.set(
                mapOf(
                    "referrerUid" to uid,
                    "referrerName" to referrerName.trim().take(80).ifBlank { "Student" },
                    "referralCode" to referralCode.trim().take(40).ifBlank { "MAQRA-REF" },
                    "inviteeLabel" to inviteeLabel.trim().take(80),
                    "discountInr" to 250L,
                    "status" to "shared",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
