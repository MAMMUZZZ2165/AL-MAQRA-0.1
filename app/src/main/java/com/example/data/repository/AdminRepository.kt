package com.example.data.repository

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
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun <T> Flow<T>.logAdminErrors(path: String): Flow<T> = catch { error ->
        val root = unwrapFirestoreErrorOrThrowCancellation(error)
        if (auth.currentUser != null) {
            handleFirestoreError(root, OperationType.LIST, path)
        }
        throw error
    }

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAdminErrors("users")

    fun observeAllCourses(): Flow<List<Course>> =
        db.collection("courses").snapshots()
            .map { snap ->
                snap.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logAdminErrors("courses")

    fun observeAllGroups(): Flow<List<HalaqahGroup>> =
        db.collection("groups").snapshots()
            .map { it.toObjects(HalaqahGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAdminErrors("groups")

    fun observeAllEnrollments(): Flow<List<Enrollment>> =
        db.collection("enrollments").snapshots()
            .map { snap ->
                snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("enrollments")

    fun observeAllPayments(): Flow<List<PaymentRecord>> =
        db.collection("payments").snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("payments")

    fun observeAllLiveClasses(): Flow<List<LiveClass>> =
        db.collection("liveClasses").snapshots()
            .map { snap ->
                snap.toObjects(LiveClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.scheduledAtMillis }
            }
            .logAdminErrors("liveClasses")

    fun observeAllTeachers(): Flow<List<Teacher>> =
        db.collection("teachers").snapshots()
            .map { it.toObjects(Teacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAdminErrors("teachers")

    fun observeAllAssessments(): Flow<List<Assessment>> =
        db.collection("assessments").snapshots()
            .map { snap ->
                snap.toObjects(Assessment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("assessments")

    fun observeAllCertificates(): Flow<List<Certificate>> =
        db.collection("certificates").snapshots()
            .map { snap ->
                snap.toObjects(Certificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("certificates")

    fun observeAllInvitations(): Flow<List<Invitation>> =
        db.collection("invitations").snapshots()
            .map { snap ->
                snap.toObjects(Invitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("invitations")

    fun observeAllNotifications(): Flow<List<AppNotification>> =
        db.collection("notifications").snapshots()
            .map { snap ->
                snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("notifications")

    suspend fun seedAcademyCatalogIfEmpty(): Result<Unit> {
        return try {
            val existingCourses = db.collection("courses").limit(1).get().await()
            if (existingCourses.isEmpty) {
                AcademyCatalogDefaults.defaultCourses.forEach { course ->
                    db.collection("courses").document(course.id).set(
                        mapOf(
                            "title" to course.title,
                            "arabicTitle" to course.arabicTitle,
                            "category" to course.category,
                            "mode" to course.mode,
                            "level" to course.level,
                            "languages" to course.languages,
                            "schedule" to course.schedule,
                            "teacherName" to course.teacherName,
                            "overview" to course.overview,
                            "outcomes" to course.outcomes,
                            "assessmentNote" to course.assessmentNote,
                            "groupFeeInr" to course.groupFeeInr,
                            "individualFeeInr" to course.individualFeeInr,
                            "freeTrialAvailable" to course.freeTrialAvailable,
                            "active" to true,
                            "sortOrder" to course.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val existingTeachers = db.collection("teachers").limit(1).get().await()
            if (existingTeachers.isEmpty) {
                AcademyCatalogDefaults.defaultTeachers.forEach { teacher ->
                    db.collection("teachers").document(teacher.id).set(
                        mapOf(
                            "name" to teacher.name,
                            "arabicName" to teacher.arabicName,
                            "specialization" to teacher.specialization,
                            "languages" to teacher.languages,
                            "country" to teacher.country,
                            "bio" to teacher.bio,
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val existingGroups = db.collection("groups").limit(1).get().await()
            if (existingGroups.isEmpty) {
                AcademyCatalogDefaults.defaultPublicGroups.forEach { group ->
                    db.collection("groups").document(group.id).set(
                        mapOf(
                            "name" to group.name,
                            "arabicName" to group.arabicName,
                            "teacherName" to group.teacherName,
                            "teacherBio" to group.teacherBio,
                            "courseFocus" to group.courseFocus,
                            "language" to group.language,
                            "level" to group.level,
                            "schedule" to group.schedule,
                            "publicGroup" to group.publicGroup,
                            "memberUids" to group.memberUids,
                            "memberCount" to group.memberCount,
                            "maxMembers" to group.maxMembers,
                            "progressPercent" to group.progressPercent,
                            "announcements" to group.announcements,
                            "latestUpdate" to group.latestUpdate,
                            "liveClassId" to group.liveClassId,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val configDoc = db.collection("academyConfig").document("general").get().await()
            if (!configDoc.exists()) {
                val cfg = AcademyConfig()
                db.collection("academyConfig").document("general").set(
                    mapOf(
                        "academyName" to cfg.academyName,
                        "whatsappNumber" to cfg.whatsappNumber,
                        "upiId" to cfg.upiId,
                        "upiPayeeName" to cfg.upiPayeeName,
                        "assessmentNotice" to cfg.assessmentNotice,
                        "referralRewardInr" to cfg.referralRewardInr,
                        "publicConfig" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedAcademyCatalog")
            Result.failure(e)
        }
    }

    suspend fun verifyOrUpdatePayment(
        payment: PaymentRecord,
        newStatus: String,
        adminNote: String
    ): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            val receiptNumber = if (newStatus == "verified" && payment.receiptNumber.isBlank()) {
                val suffix = payment.id.takeLast(5).uppercase()
                "MAQ-${SimpleDateFormat("yyyyMM", Locale.US).format(Date())}-$suffix"
            } else {
                payment.receiptNumber
            }
            db.collection("payments").document(payment.id).update(
                mapOf(
                    "status" to newStatus,
                    "receiptNumber" to receiptNumber,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (newStatus == "verified" && payment.enrollmentId.isNotBlank()) {
                db.collection("enrollments").document(payment.enrollmentId).update(
                    mapOf(
                        "status" to "assessment_scheduled",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            sendNotificationToUser(
                userId = payment.userId,
                title = when (newStatus) {
                    "verified" -> "Payment Verified • Receipt $receiptNumber"
                    "refunded" -> "Payment Refunded"
                    else -> "Payment Update: ${payment.courseTitle}"
                },
                body = when (newStatus) {
                    "verified" -> "Your payment for ${payment.courseTitle} is verified. Teacher placement assessment is next."
                    "failed" -> "Your payment reference could not be verified. Please contact WhatsApp support 9497577616."
                    "refunded" -> "Your payment of ₹${payment.amountInr} has been marked refunded."
                    else -> adminNote.ifBlank { "Status updated to $newStatus." }
                },
                category = "payment"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateEnrollmentStatus(
        enrollment: Enrollment,
        newStatus: String,
        assessmentFeedback: String,
        allocatedGroupId: String
    ): Result<Unit> {
        val path = "enrollments/${enrollment.id}"
        return try {
            db.collection("enrollments").document(enrollment.id).update(
                mapOf(
                    "status" to newStatus,
                    "assessmentFeedback" to assessmentFeedback.trim().take(500),
                    "allocatedGroupId" to allocatedGroupId.trim().take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (allocatedGroupId.isNotBlank()) {
                val grpDoc = db.collection("groups").document(allocatedGroupId).get().await()
                val grp = grpDoc.toObject(HalaqahGroup::class.java)
                if (grp != null && enrollment.userId !in grp.memberUids) {
                    db.collection("groups").document(allocatedGroupId).update(
                        mapOf(
                            "memberUids" to (grp.memberUids + enrollment.userId),
                            "memberCount" to (grp.memberCount + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            sendNotificationToUser(
                userId = enrollment.userId,
                title = "Course Status: ${enrollment.courseTitle}",
                body = "Enrollment updated to ${newStatus.replace('_', ' ')}. ${assessmentFeedback.take(180)}".trim(),
                category = "enrollment"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createLiveClass(
        title: String,
        teacherName: String,
        courseTitle: String,
        scheduledLabel: String,
        durationMinutes: Long,
        status: String,
        meetLink: String,
        authorizedStudentUids: List<String>,
        updateNotice: String
    ): Result<Unit> {
        val docRef = db.collection("liveClasses").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "teacherName" to teacherName.trim().take(100),
                    "courseId" to "",
                    "courseTitle" to courseTitle.trim().take(100),
                    "groupId" to "",
                    "scheduledAtMillis" to (System.currentTimeMillis() + 3_600_000L),
                    "scheduledLabel" to scheduledLabel.trim().take(80),
                    "durationMinutes" to durationMinutes.coerceIn(15L, 240L),
                    "status" to status,
                    "authorizedStudentUids" to authorizedStudentUids.take(200),
                    "attendeeUids" to emptyList<String>(),
                    "meetLink" to meetLink.trim().take(300),
                    "updateNotice" to updateNotice.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            authorizedStudentUids.take(20).forEach { studentUid ->
                sendNotificationToUser(
                    userId = studentUid,
                    title = "Live Class Scheduled: $title",
                    body = "$courseTitle with $teacherName • $scheduledLabel",
                    category = "class"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateLiveClassStatus(liveClassId: String, status: String, updateNotice: String): Result<Unit> {
        val path = "liveClasses/$liveClassId"
        return try {
            db.collection("liveClasses").document(liveClassId).update(
                mapOf(
                    "status" to status,
                    "updateNotice" to updateNotice.trim().take(300),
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

    suspend fun createGroup(
        name: String,
        arabicName: String,
        teacherName: String,
        courseFocus: String,
        language: String,
        level: String,
        schedule: String,
        publicGroup: Boolean,
        initialMemberUids: List<String>
    ): Result<Unit> {
        val docRef = db.collection("groups").document()
        return try {
            docRef.set(
                mapOf(
                    "name" to name.trim().take(120),
                    "arabicName" to arabicName.trim().take(120),
                    "teacherName" to teacherName.trim().take(100),
                    "teacherBio" to "Certified AL MAQRA Qur'an teacher.",
                    "courseFocus" to courseFocus.trim().take(100),
                    "language" to language.trim().take(80),
                    "level" to level.trim().take(60),
                    "schedule" to schedule.trim().take(120),
                    "publicGroup" to publicGroup,
                    "memberUids" to initialMemberUids.take(200),
                    "memberCount" to initialMemberUids.size.toLong(),
                    "maxMembers" to 30L,
                    "progressPercent" to 0L,
                    "announcements" to listOf("Welcome to $name!"),
                    "latestUpdate" to "Group created and ready for sessions.",
                    "liveClassId" to "",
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

    suspend fun createTeacher(name: String, specialization: String, languages: String, country: String): Result<Unit> {
        val docRef = db.collection("teachers").document()
        return try {
            docRef.set(
                mapOf(
                    "name" to name.trim().take(100),
                    "arabicName" to "",
                    "specialization" to specialization.trim().take(120),
                    "languages" to languages.trim().take(100),
                    "country" to country.trim().take(60),
                    "bio" to "Qualified AL MAQRA instructor.",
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

    suspend fun createCourse(
        title: String,
        arabicTitle: String,
        category: String,
        level: String,
        teacherName: String,
        groupFee: Long,
        individualFee: Long
    ): Result<Unit> {
        val docRef = db.collection("courses").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "arabicTitle" to arabicTitle.trim().take(100),
                    "category" to category.trim().take(80),
                    "mode" to "online",
                    "level" to level.trim().take(60),
                    "languages" to "English, Arabic, Malayalam, Urdu",
                    "schedule" to "Flexible Weekly Slots",
                    "teacherName" to teacherName.trim().take(100),
                    "overview" to "Structured AL MAQRA program with dedicated teacher guidance.",
                    "outcomes" to listOf("Guided Tajweed precision", "Consistent weekly feedback"),
                    "assessmentNote" to "Every student attends a teacher assessment before final course allocation.",
                    "groupFeeInr" to groupFee.coerceIn(0L, 100000L),
                    "individualFeeInr" to individualFee.coerceIn(0L, 100000L),
                    "freeTrialAvailable" to true,
                    "active" to true,
                    "sortOrder" to 10L,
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

    suspend fun createAssessment(
        userId: String,
        studentName: String,
        teacherName: String,
        courseTitle: String,
        recommendedCourse: String,
        levelAssigned: String,
        scorePercent: Long,
        feedback: String
    ): Result<Unit> {
        val docRef = db.collection("assessments").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "studentName" to studentName.trim().take(80),
                    "teacherName" to teacherName.trim().take(100),
                    "courseId" to "",
                    "courseTitle" to courseTitle.trim().take(100),
                    "recommendedCourse" to recommendedCourse.trim().take(100),
                    "levelAssigned" to levelAssigned.trim().take(60),
                    "scorePercent" to scorePercent.coerceIn(0L, 100L),
                    "feedback" to feedback.trim().take(500),
                    "status" to "completed",
                    "scheduledLabel" to SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(userId).update(
                mapOf(
                    "completedTestsCount" to FieldValue.increment(1L),
                    "teacherNotesSummary" to feedback.trim().take(1000),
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

    suspend fun issueCertificate(
        userId: String,
        studentName: String,
        courseTitle: String,
        teacherName: String,
        remarks: String
    ): Result<Unit> {
        val docRef = db.collection("certificates").document()
        return try {
            val certNum = "MAQ-CERT-${docRef.id.takeLast(5).uppercase()}"
            val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "studentName" to studentName.trim().take(80),
                    "courseTitle" to courseTitle.trim().take(100),
                    "certificateNumber" to certNum,
                    "issuedDateLabel" to dateLabel,
                    "teacherName" to teacherName.trim().take(100),
                    "remarks" to remarks.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendNotificationToUser(
                userId = userId,
                title = "Certificate Issued: $courseTitle",
                body = "MashaAllah! Certificate $certNum is now available in your Profile.",
                category = "announcement"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendNotificationToUser(
        userId: String,
        title: String,
        body: String,
        category: String = "announcement"
    ): Result<Unit> {
        val docRef = db.collection("notifications").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(500),
                    "category" to category,
                    "read" to false,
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

    suspend fun rewardInvitation(invitation: Invitation): Result<Unit> {
        return try {
            db.collection("invitations").document(invitation.id).update(
                mapOf("status" to "rewarded", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("users").document(invitation.referrerUid).update(
                mapOf(
                    "referralCreditsInr" to FieldValue.increment(invitation.discountInr),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "invitations/${invitation.id}")
            Result.failure(e)
        }
    }

    suspend fun saveAcademyConfig(
        whatsappNumber: String,
        upiId: String,
        upiPayeeName: String,
        assessmentNotice: String
    ): Result<Unit> {
        val path = "academyConfig/general"
        return try {
            db.collection("academyConfig").document("general").set(
                mapOf(
                    "academyName" to "AL MAQRA",
                    "whatsappNumber" to whatsappNumber.trim().take(20),
                    "upiId" to upiId.trim().take(80),
                    "upiPayeeName" to upiPayeeName.trim().take(80),
                    "assessmentNotice" to assessmentNotice.trim().take(500),
                    "referralRewardInr" to 250L,
                    "publicConfig" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
