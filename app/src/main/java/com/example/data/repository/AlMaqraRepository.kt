package com.example.data.repository

import android.content.Context
import android.os.Build
import com.example.R
import com.example.core.OperationType
import com.example.core.QuranProgressTracker
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.ClassAttendanceLog
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.FeedbackEntry
import com.example.data.model.GroupMessage
import com.example.data.model.HalaqahGroup
import com.example.data.model.Invitation
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.LiveClassMessage
import com.example.data.model.PaymentRecord
import com.example.data.model.QuranBookmark
import com.example.data.model.StaffRoleRecord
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
            val normalizedEmail = currentUser.email?.trim()?.lowercase().orEmpty()
            val isOwnerAdmin = normalizedEmail == AcademyCatalogDefaults.OWNER_ADMIN_EMAIL.lowercase() &&
                currentUser.isEmailVerified
            val staffRecord = if (normalizedEmail.isNotBlank() && currentUser.isEmailVerified) {
                try {
                    db.collection("staffRoles").document(normalizedEmail).get().await()
                        .toObject(StaffRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } catch (_: Exception) {
                    null
                }
            } else null
            val adminDocExists = try {
                db.collection("admins").document(uid).get().await().exists()
            } catch (_: Exception) {
                false
            }
            val normalizedStaffRole = staffRecord
                ?.takeIf { it.active }
                ?.role
                ?.trim()
                ?.lowercase()
                ?.takeIf { it in listOf("co_admin", "hod", "teacher") }
            val resolvedRole = when {
                isOwnerAdmin || adminDocExists -> "admin"
                normalizedStaffRole != null -> normalizedStaffRole
                else -> "student"
            }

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
                if (existingProfile.role != resolvedRole) {
                    val safeName = existingProfile.displayName.trim().take(80)
                        .ifBlank { (currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Student").trim().take(80).ifBlank { "Student" } }
                    val safeLang = existingProfile.preferredLanguage.takeIf { it in listOf("en", "ar", "ml", "ur") } ?: "en"
                    val updates = mutableMapOf<String, Any>(
                        "role" to resolvedRole,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (existingProfile.displayName.isBlank()) updates["displayName"] = safeName
                    if (existingProfile.preferredLanguage !in listOf("en", "ar", "ml", "ur")) updates["preferredLanguage"] = safeLang
                    if (existingProfile.dailyGoalMinutes < 5L) updates["dailyGoalMinutes"] = 20L
                    if (existingProfile.lastReadSurah < 1L) updates["lastReadSurah"] = 1L
                    if (existingProfile.lastReadAyah < 1L) updates["lastReadAyah"] = 1L
                    docRef.update(updates).await()
                    Result.success(existingProfile.copy(role = resolvedRole, displayName = safeName, preferredLanguage = safeLang))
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

    suspend fun recordLoginEvent(displayName: String, email: String, role: String): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = currentUser.uid
        val nowMillis = System.currentTimeMillis()
        val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(120).ifBlank { "Android Device" }
        val androidVersion = "Android ${Build.VERSION.RELEASE}".take(40)
        val safeRole = if (role in listOf("student", "teacher", "hod", "co_admin", "admin")) role else "student"
        val safeName = displayName.trim().ifBlank { currentUser.displayName ?: email.substringBefore("@").ifBlank { "User" } }.take(100)
        val safeEmail = email.trim().ifBlank { currentUser.email.orEmpty() }.take(120)
        return try {
            val logRef = db.collection("loginLogs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "role" to safeRole,
                    "deviceModel" to deviceModel,
                    "androidVersion" to androidVersion,
                    "loggedInAtMillis" to nowMillis,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "lastLoginAtMillis" to nowMillis,
                        "lastLoginDevice" to deviceModel,
                        "loginCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (_: Exception) {
                // Best-effort profile login counter update
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "loginLogs")
            Result.failure(e)
        }
    }

    fun observeMyStaffRole(email: String, uid: String): Flow<StaffRoleRecord?> {
        val normalized = email.trim().lowercase()
        if (normalized.isBlank()) return kotlinx.coroutines.flow.flowOf(null)
        return db.collection("staffRoles").document(normalized)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(StaffRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                unwrapFirestoreErrorOrThrowCancellation(error)
                emit(null)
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

    fun observeGroupMessages(groupId: String, uid: String): Flow<List<GroupMessage>> =
        db.collection("groups").document(groupId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(GroupMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }
            .logFirestoreErrors(OperationType.LIST, "groups/$groupId/messages", uid)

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

    fun observeAuthorizedLiveClasses(uid: String): Flow<List<LiveClass>> {
        val authorizedFlow = db.collection("liveClasses")
            .whereArrayContains("authorizedStudentUids", uid)
            .snapshots()
            .map { snap -> snap.toObjects(LiveClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { emit(emptyList()) }
            .onStart { emit(emptyList()) }
        val publicFlow = db.collection("liveClasses")
            .whereEqualTo("isPublic", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.copy(isPublic = true) }
            }
            .catch { emit(emptyList()) }
            .onStart { emit(emptyList()) }
        return combine(authorizedFlow, publicFlow) { authList, pubList ->
            (pubList + authList).distinctBy { it.id }.sortedBy { it.scheduledAtMillis }
        }.logFirestoreErrors(OperationType.LIST, "liveClasses", uid)
    }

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

    suspend fun completeMandatoryOnboarding(
        gender: String,
        whatsappNumber: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanGender = gender.trim().let {
                when {
                    it.equals("Male", ignoreCase = true) -> "Male"
                    it.equals("Female", ignoreCase = true) -> "Female"
                    else -> ""
                }
            }
            require(cleanGender.isNotEmpty()) { "Please select Male or Female." }
            val cleanWa = whatsappNumber.trim().take(30)
            require(cleanWa.filter { it.isDigit() }.length >= 8) { "Please enter a valid WhatsApp number." }
            db.collection("users").document(uid).update(
                mapOf(
                    "gender" to cleanGender,
                    "whatsappNumber" to cleanWa,
                    "phone" to cleanWa,
                    "onboardingCompleted" to true,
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

    suspend fun updatePersonalProfile(
        displayName: String,
        phone: String,
        preferredLanguage: String,
        dailyGoalMinutes: Long,
        showProgressToGroup: Boolean,
        remindersEnabled: Boolean,
        country: String = "",
        dateOfBirth: String = "",
        gender: String = "",
        whatsappNumber: String = phone
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Name cannot be empty" }
            val cleanLang = if (preferredLanguage in listOf("en", "ar")) preferredLanguage else "en"
            val clampedGoal = dailyGoalMinutes.coerceIn(5L, 240L)
            val cleanPhone = phone.trim().take(30)
            val cleanWa = whatsappNumber.trim().ifBlank { cleanPhone }.take(30)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to cleanPhone,
                    "whatsappNumber" to cleanWa,
                    "preferredLanguage" to cleanLang,
                    "dailyGoalMinutes" to clampedGoal,
                    "showProgressToGroup" to showProgressToGroup,
                    "remindersEnabled" to remindersEnabled,
                    "country" to country.trim().take(60),
                    "dateOfBirth" to dateOfBirth.trim().take(30),
                    "gender" to gender.trim().take(30),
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

    suspend fun updateDailyGoal(unit: String, target: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanUnit = QuranProgressTracker.normalizeUnit(unit)
            val clampedTarget = QuranProgressTracker.clampDailyTarget(cleanUnit, target)
            db.collection("users").document(uid).update(
                mapOf(
                    "dailyGoalUnit" to cleanUnit,
                    "dailyGoalTarget" to clampedTarget,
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

    suspend fun updateKhatmTarget(
        targetDays: Long,
        applyAsDailyGoal: Boolean,
        preferredUnit: String = QuranProgressTracker.UNIT_PAGES
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val safeDays = QuranProgressTracker.clampKhatmDays(targetDays)
            val docRef = db.collection("users").document(uid)
            val existingStart = try {
                docRef.get().await().getLong("khatmStartDateMillis") ?: 0L
            } catch (_: Exception) {
                0L
            }
            val nowMs = System.currentTimeMillis()
            val updates = mutableMapOf<String, Any>(
                "khatmTargetDays" to safeDays,
                "khatmStartDateMillis" to if (existingStart > 0L) existingStart else nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (applyAsDailyGoal) {
                val cleanUnit = QuranProgressTracker.normalizeUnit(preferredUnit)
                updates["dailyGoalUnit"] = cleanUnit
                updates["dailyGoalTarget"] = QuranProgressTracker.recommendedDailyTargetForKhatm(safeDays, cleanUnit)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuranRecitationProgress(
        addVerses: Long = 0L,
        addPages: Long = 0L,
        surahNumber: Int? = null,
        ayahNumber: Int? = null,
        surahName: String? = null
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        if (addVerses <= 0L && addPages <= 0L) return Result.success(false)
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val nowMs = System.currentTimeMillis()
            val todayKey = QuranProgressTracker.todayDateKey(nowMs)
            val yesterdayKey = QuranProgressTracker.yesterdayDateKey(nowMs)

            val storedKey = snap.getString("dailyProgressDateKey").orEmpty()
            val oldTodayVerses = if (storedKey == todayKey) (snap.getLong("todayRecitedVerses") ?: 0L).coerceAtLeast(0L) else 0L
            val oldTodayPages = if (storedKey == todayKey) (snap.getLong("todayRecitedPages") ?: 0L).coerceAtLeast(0L) else 0L
            val oldStreak = (snap.getLong("streakDays") ?: 1L).coerceAtLeast(1L)
            val newStreak = when {
                storedKey == todayKey -> oldStreak
                storedKey == yesterdayKey -> oldStreak + 1L
                else -> oldStreak.coerceAtLeast(1L)
            }

            val deltaVerses = when {
                addVerses > 0L -> addVerses
                addPages > 0L -> QuranProgressTracker.pagesToVerses(addPages)
                else -> 0L
            }
            val newTodayVerses = (oldTodayVerses + deltaVerses).coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_VERSES)
            val derivedTodayPages = QuranProgressTracker.versesToPages(newTodayVerses)
            val newTodayPages = if (addPages > 0L) {
                (oldTodayPages + addPages).coerceAtLeast(derivedTodayPages).coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_PAGES)
            } else {
                maxOf(oldTodayPages, derivedTodayPages).coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_PAGES)
            }

            val oldKhatmVerses = (snap.getLong("khatmRecitedVerses") ?: 0L).coerceAtLeast(0L)
            val oldKhatmPages = (snap.getLong("khatmRecitedPages") ?: 0L).coerceAtLeast(0L)
            val oldKhatmDone = (snap.getLong("khatmCompletedCount") ?: 0L).coerceAtLeast(0L)
            val oldKhatmStart = (snap.getLong("khatmStartDateMillis") ?: 0L).coerceAtLeast(0L)

            val rawKhatmVerses = oldKhatmVerses + deltaVerses
            val rawKhatmPages = if (addPages > 0L) {
                maxOf(oldKhatmPages + addPages, QuranProgressTracker.versesToPages(rawKhatmVerses))
            } else {
                maxOf(oldKhatmPages, QuranProgressTracker.versesToPages(rawKhatmVerses))
            }

            val completedKhatm = rawKhatmVerses >= QuranProgressTracker.TOTAL_QURAN_VERSES ||
                rawKhatmPages >= QuranProgressTracker.TOTAL_QURAN_PAGES

            val finalKhatmVerses = if (completedKhatm) {
                (rawKhatmVerses % QuranProgressTracker.TOTAL_QURAN_VERSES).coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_VERSES)
            } else {
                rawKhatmVerses.coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_VERSES)
            }
            val finalKhatmPages = if (completedKhatm) {
                (rawKhatmPages % QuranProgressTracker.TOTAL_QURAN_PAGES).coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_PAGES)
            } else {
                rawKhatmPages.coerceIn(0L, QuranProgressTracker.TOTAL_QURAN_PAGES)
            }
            val finalKhatmDone = if (completedKhatm) (oldKhatmDone + 1L).coerceAtMost(1000L) else oldKhatmDone
            val finalKhatmStart = when {
                completedKhatm -> nowMs
                oldKhatmStart > 0L -> oldKhatmStart
                else -> nowMs
            }

            val updates = mutableMapOf<String, Any>(
                "todayRecitedVerses" to newTodayVerses,
                "todayRecitedPages" to newTodayPages,
                "dailyProgressDateKey" to todayKey,
                "streakDays" to newStreak,
                "khatmRecitedVerses" to finalKhatmVerses,
                "khatmRecitedPages" to finalKhatmPages,
                "khatmCompletedCount" to finalKhatmDone,
                "khatmStartDateMillis" to finalKhatmStart,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (surahNumber != null && ayahNumber != null && !surahName.isNullOrBlank()) {
                updates["lastReadSurah"] = surahNumber.coerceIn(1, 114).toLong()
                updates["lastReadAyah"] = ayahNumber.coerceIn(1, 286).toLong()
                updates["lastReadSurahName"] = surahName.trim().take(80)
            }
            docRef.update(updates).await()
            Result.success(completedKhatm)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetKhatmProgress(newTargetDays: Long? = null): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "khatmRecitedVerses" to 0L,
                "khatmRecitedPages" to 0L,
                "khatmStartDateMillis" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newTargetDays != null) {
                updates["khatmTargetDays"] = QuranProgressTracker.clampKhatmDays(newTargetDays)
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
        razorpayPaymentId: String,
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
        val cleanPayId = razorpayPaymentId.trim().take(100)
        val method = when {
            feePlan == "free_trial" -> "FREE_TRIAL"
            cleanPayId.isNotBlank() -> "RAZORPAY"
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
                "razorpayPaymentId" to cleanPayId,
                "upiReference" to "",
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
                    "body" to if (cleanPayId.isNotBlank()) {
                        "Razorpay Payment ($cleanPayId) received and queued for academy confirmation & teacher assessment scheduling."
                    } else {
                        "Status is Pending Verification. Complete payment via Razorpay or confirm on WhatsApp (9497577616) for teacher assessment scheduling."
                    }.take(500),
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

    suspend fun updateMyEnrollment(
        enrollmentId: String,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        amountInr: Long,
        preferredTiming: String,
        currentLevel: String,
        notes: String
    ): Result<Unit> {
        val path = "enrollments/$enrollmentId"
        return try {
            val safePlan = if (feePlan in listOf("free_trial", "group", "individual")) feePlan else "free_trial"
            db.collection("enrollments").document(enrollmentId).update(
                mapOf(
                    "studentName" to studentName.trim().ifBlank { "Student" }.take(80),
                    "studentPhone" to studentPhone.trim().take(30),
                    "feePlan" to safePlan,
                    "amountInr" to amountInr.coerceIn(0L, 100000L),
                    "preferredTiming" to preferredTiming.trim().take(100),
                    "currentLevel" to currentLevel.trim().take(60),
                    "notes" to notes.trim().take(500),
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

    suspend fun deleteMyEnrollment(enrollmentId: String): Result<Unit> {
        val path = "enrollments/$enrollmentId"
        return try {
            db.collection("enrollments").document(enrollmentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGroupProfile(
        groupId: String,
        name: String,
        arabicName: String,
        description: String,
        courseFocus: String,
        schedule: String,
        publicGroup: Boolean,
        avatarBase64: String,
        gender: String = "All"
    ): Result<Unit> {
        val path = "groups/$groupId"
        return try {
            val safeGender = if (gender in listOf("Male", "Female", "All")) gender else "All"
            db.collection("groups").document(groupId).update(
                mapOf(
                    "name" to name.trim().take(120),
                    "arabicName" to arabicName.trim().take(120),
                    "description" to description.trim().take(500),
                    "courseFocus" to courseFocus.trim().take(100),
                    "schedule" to schedule.trim().take(120),
                    "gender" to safeGender,
                    "publicGroup" to publicGroup,
                    "avatarBase64" to avatarBase64.take(250000),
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

    suspend fun sendGroupTextMessage(
        groupId: String,
        senderName: String,
        senderRole: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(2000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val safeRole = if (senderRole in listOf("student", "teacher", "hod", "co_admin", "admin")) senderRole else "student"
        val docRef = db.collection("groups").document(groupId).collection("messages").document()
        return try {
            docRef.set(
                mapOf(
                    "groupId" to groupId,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "Member" }.take(100),
                    "senderRole" to safeRole,
                    "type" to "text",
                    "text" to cleanText,
                    "audioBase64" to "",
                    "durationSeconds" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun sendGroupVoiceMessage(
        groupId: String,
        senderName: String,
        senderRole: String,
        audioBase64: String,
        durationSeconds: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (audioBase64.isBlank()) return Result.failure(IllegalArgumentException("Voice note is empty"))
        val safeRole = if (senderRole in listOf("student", "teacher", "hod", "co_admin", "admin")) senderRole else "student"
        val docRef = db.collection("groups").document(groupId).collection("messages").document()
        return try {
            docRef.set(
                mapOf(
                    "groupId" to groupId,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "Member" }.take(100),
                    "senderRole" to safeRole,
                    "type" to "voice",
                    "text" to "Voice message (${durationSeconds}s)",
                    "audioBase64" to audioBase64.take(450000),
                    "durationSeconds" to durationSeconds.coerceIn(1L, 120L),
                    "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteGroupMessage(groupId: String, messageId: String): Result<Unit> {
        val docRef = db.collection("groups").document(groupId).collection("messages").document(messageId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markLiveClassAttendance(liveClass: LiveClass): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "liveClasses/${liveClass.id}"
        return try {
            if (!liveClass.isPublic && uid !in liveClass.authorizedStudentUids) {
                return Result.failure(IllegalStateException("Private meeting — enrollment required to join."))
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

    fun observeClassAttendanceLogs(liveClassId: String, uid: String): Flow<List<ClassAttendanceLog>> =
        db.collection("liveClasses").document(liveClassId).collection("attendanceLogs")
            .snapshots()
            .map { snap ->
                snap.toObjects(ClassAttendanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.joinedAtMillis }
            }
            .logFirestoreErrors(OperationType.LIST, "liveClasses/$liveClassId/attendanceLogs", uid)

    fun observeClassMessages(liveClassId: String, uid: String): Flow<List<LiveClassMessage>> =
        db.collection("liveClasses").document(liveClassId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveClassMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }
            .logFirestoreErrors(OperationType.LIST, "liveClasses/$liveClassId/messages", uid)

    suspend fun joinAudioMeetingRoom(
        liveClass: LiveClass,
        userName: String,
        userEmail: String,
        role: String
    ): Result<Pair<String, Long>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeRole = if (role in listOf("student", "teacher", "hod", "co_admin", "admin")) role else "student"
        val nowMillis = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(nowMillis))
        val logRef = db.collection("liveClasses").document(liveClass.id).collection("attendanceLogs").document()
        return try {
            logRef.set(
                mapOf(
                    "liveClassId" to liveClass.id,
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Participant" }.take(100),
                    "userEmail" to userEmail.trim().take(120),
                    "role" to safeRole,
                    "joinedAtMillis" to nowMillis,
                    "joinedAtLabel" to timeLabel,
                    "leftAtMillis" to 0L,
                    "leftAtLabel" to "",
                    "durationMinutes" to 0L,
                    "status" to "in_room",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Automatically record user in liveClass.attendeeUids if authorized/public and not already recorded
            if ((liveClass.isPublic || uid in liveClass.authorizedStudentUids) && uid !in liveClass.attendeeUids) {
                try {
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
                } catch (_: Exception) {
                    // Best-effort aggregate counter; detailed attendanceLog already written
                }
            }
            Result.success(logRef.id to nowMillis)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logRef.path)
            Result.failure(e)
        }
    }

    suspend fun leaveAudioMeetingRoom(
        liveClassId: String,
        attendanceLogId: String,
        joinedAtMillis: Long
    ): Result<Unit> {
        if (attendanceLogId.isBlank()) return Result.success(Unit)
        val logRef = db.collection("liveClasses").document(liveClassId)
            .collection("attendanceLogs").document(attendanceLogId)
        val nowMillis = System.currentTimeMillis()
        val leftLabel = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(nowMillis))
        val elapsedMin = ((nowMillis - joinedAtMillis).coerceAtLeast(0L) / 60_000L).coerceIn(0L, 1440L)
        return try {
            logRef.update(
                mapOf(
                    "leftAtMillis" to nowMillis,
                    "leftAtLabel" to leftLabel,
                    "durationMinutes" to elapsedMin,
                    "status" to "completed",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, logRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendClassTextMessage(
        liveClassId: String,
        senderName: String,
        senderRole: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(2000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val safeRole = if (senderRole in listOf("student", "teacher", "hod", "co_admin", "admin")) senderRole else "student"
        val docRef = db.collection("liveClasses").document(liveClassId).collection("messages").document()
        return try {
            docRef.set(
                mapOf(
                    "liveClassId" to liveClassId,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "Participant" }.take(100),
                    "senderRole" to safeRole,
                    "type" to "text",
                    "text" to cleanText,
                    "audioBase64" to "",
                    "durationSeconds" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun sendClassVoiceMessage(
        liveClassId: String,
        senderName: String,
        senderRole: String,
        audioBase64: String,
        durationSeconds: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (audioBase64.isBlank()) return Result.failure(IllegalArgumentException("Audio clip is empty"))
        val safeRole = if (senderRole in listOf("student", "teacher", "hod", "co_admin", "admin")) senderRole else "student"
        val docRef = db.collection("liveClasses").document(liveClassId).collection("messages").document()
        return try {
            docRef.set(
                mapOf(
                    "liveClassId" to liveClassId,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "Participant" }.take(100),
                    "senderRole" to safeRole,
                    "type" to "voice",
                    "text" to "Mic audio (${durationSeconds}s)",
                    "audioBase64" to audioBase64.take(450000),
                    "durationSeconds" to durationSeconds.coerceIn(1L, 120L),
                    "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteClassMessage(liveClassId: String, messageId: String): Result<Unit> {
        val docRef = db.collection("liveClasses").document(liveClassId).collection("messages").document(messageId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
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

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            db.collection("notifications").document(notificationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearNotifications(notificationIds: List<String>): Result<Int> {
        var deleted = 0
        return try {
            notificationIds.forEach { id ->
                if (id.isNotBlank()) {
                    try {
                        db.collection("notifications").document(id).delete().await()
                        deleted++
                    } catch (_: Exception) {
                        // Continue clearing remaining notifications
                    }
                }
            }
            Result.success(deleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = currentUser.uid
        // Strictly enforce one referral link per email account using deterministic doc ID = uid
        val docRef = db.collection("invitations").document(uid)
        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val accountEmail = currentUser.email.orEmpty().trim().lowercase()
            val label = inviteeLabel.trim().ifBlank {
                if (accountEmail.isNotBlank()) "Official Referral Link ($accountEmail)" else "Official Referral Link"
            }.take(80)
            docRef.set(
                mapOf(
                    "referrerUid" to uid,
                    "referrerName" to referrerName.trim().take(80).ifBlank { "Student" },
                    "referralCode" to referralCode.trim().take(40).ifBlank { "MAQRA-REF" },
                    "inviteeLabel" to label,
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

    suspend fun submitFeedback(
        studentName: String,
        studentEmail: String,
        rating: Int,
        category: String,
        message: String
    ): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = currentUser.uid
        val docRef = db.collection("feedbacks").document()
        return try {
            val cleanMessage = message.trim().take(2000)
            require(cleanMessage.isNotEmpty()) { "Please write your feedback message." }
            val cleanName = studentName.trim()
                .ifBlank { currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Student" }
                .take(100)
            val cleanEmail = studentEmail.trim().ifBlank { currentUser.email.orEmpty() }.take(120)
            val cleanCategory = category.trim().ifBlank { "General" }.take(60)
            val safeRating = rating.coerceIn(1, 5).toLong()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to cleanName,
                    "studentEmail" to cleanEmail,
                    "rating" to safeRating,
                    "category" to cleanCategory,
                    "message" to cleanMessage,
                    "status" to "new",
                    "adminNote" to "",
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

    fun observeMyFeedbacks(uid: String): Flow<List<FeedbackEntry>> =
        db.collection("feedbacks")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(FeedbackEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "feedbacks(my)", uid)
}
