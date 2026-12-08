package com.example.data.repository

import com.example.core.ExternalIntents
import com.example.core.OperationType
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
import com.example.data.model.HalaqahGroup
import com.example.data.model.Invitation
import com.example.data.model.LiveClass
import com.example.data.model.LoginLog
import com.example.data.model.PaymentRecord
import com.example.data.model.StaffRoleRecord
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

    fun observeAllStaffRoles(): Flow<List<StaffRoleRecord>> =
        db.collection("staffRoles").snapshots()
            .map { snap ->
                snap.toObjects(StaffRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<StaffRoleRecord> {
                        when (it.role) {
                            "co_admin" -> 0
                            "hod" -> 1
                            else -> 2
                        }
                    }.thenBy { it.email })
            }
            .logAdminErrors("staffRoles")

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

    fun observeClassAttendanceLogs(liveClassId: String): Flow<List<ClassAttendanceLog>> =
        db.collection("liveClasses").document(liveClassId).collection("attendanceLogs").snapshots()
            .map { snap ->
                snap.toObjects(ClassAttendanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.joinedAtMillis }
            }
            .logAdminErrors("liveClasses/$liveClassId/attendanceLogs")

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

    fun observeAllLoginLogs(): Flow<List<LoginLog>> =
        db.collection("loginLogs").snapshots()
            .map { snap ->
                snap.toObjects(LoginLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.loggedInAtMillis }
            }
            .logAdminErrors("loginLogs")

    fun observeAllFeedbacks(): Flow<List<FeedbackEntry>> =
        db.collection("feedbacks").snapshots()
            .map { snap ->
                snap.toObjects(FeedbackEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAdminErrors("feedbacks")

    suspend fun markFeedbackReviewed(feedbackId: String, reviewed: Boolean, adminNote: String = ""): Result<Unit> {
        val docRef = db.collection("feedbacks").document(feedbackId)
        return try {
            docRef.update(
                mapOf(
                    "status" to if (reviewed) "reviewed" else "new",
                    "adminNote" to adminNote.trim().take(500),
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

    suspend fun deleteFeedback(feedbackId: String): Result<Unit> {
        val docRef = db.collection("feedbacks").document(feedbackId)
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

    suspend fun replyToFeedback(feedback: FeedbackEntry, replyText: String): Result<Unit> {
        val docRef = db.collection("feedbacks").document(feedback.id)
        return try {
            val cleanReply = replyText.trim().take(500)
            require(cleanReply.isNotEmpty()) { "Please enter a reply message." }
            docRef.update(
                mapOf(
                    "status" to "reviewed",
                    "adminNote" to cleanReply,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (feedback.userId.isNotBlank()) {
                sendNotificationToUser(
                    userId = feedback.userId,
                    title = "AL MAQRA Reply to Your Feedback",
                    body = cleanReply,
                    category = "announcement"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearAllFeedbacks(): Result<Int> {
        return try {
            val snap = db.collection("feedbacks").get().await()
            if (snap.isEmpty) return Result.success(0)
            val docs = snap.documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(docs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "feedbacks")
            Result.failure(e)
        }
    }

    suspend fun deleteNotificationAdmin(notificationId: String): Result<Unit> {
        val docRef = db.collection("notifications").document(notificationId)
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

    suspend fun clearAllNotificationsAdmin(): Result<Int> {
        return try {
            val snap = db.collection("notifications").get().await()
            if (snap.isEmpty) return Result.success(0)
            val docs = snap.documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(docs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "notifications")
            Result.failure(e)
        }
    }

    suspend fun deleteLoginLog(logId: String): Result<Unit> {
        val docRef = db.collection("loginLogs").document(logId)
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

    suspend fun deleteEnrollment(enrollmentId: String): Result<Unit> {
        val docRef = db.collection("enrollments").document(enrollmentId)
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
                            "showGroupFee" to course.showGroupFee,
                            "showIndividualFee" to course.showIndividualFee,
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
                            "groupCode" to group.groupCode.ifBlank { group.id },
                            "name" to group.name,
                            "arabicName" to group.arabicName,
                            "teacherName" to group.teacherName,
                            "teacherBio" to group.teacherBio,
                            "courseFocus" to group.courseFocus,
                            "language" to group.language,
                            "level" to group.level,
                            "schedule" to group.schedule,
                            "gender" to group.gender.ifBlank { "All" },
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
                        "whatsappChannelUrl" to cfg.whatsappChannelUrl,
                        "razorpayMerchantName" to cfg.razorpayMerchantName,
                        "razorpayKeyId" to cfg.razorpayKeyId,
                        "razorpayPaymentLink" to cfg.razorpayPaymentLink,
                        "specialDayNote" to cfg.specialDayNote,
                        "specialDayBadge" to cfg.specialDayBadge,
                        "specialDayTitle" to cfg.specialDayTitle,
                        "specialDayArabic" to cfg.specialDayArabic,
                        "customDailyQuotes" to cfg.customDailyQuotes,
                        "assessmentNotice" to cfg.assessmentNotice,
                        "referralRewardInr" to cfg.referralRewardInr,
                        "publicConfig" to true,
                        "quranEnabled" to cfg.quranEnabled,
                        "selfLearningEnabled" to cfg.selfLearningEnabled,
                        "kidsQaidaEnabled" to cfg.kidsQaidaEnabled,
                        "specialDayEnabled" to cfg.specialDayEnabled,
                        "dailyQuotesEnabled" to cfg.dailyQuotesEnabled,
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
        updateNotice: String,
        isPublic: Boolean = false,
        courseId: String = "",
        groupId: String = "",
        groupCode: String = "",
        gender: String = "All"
    ): Result<Unit> {
        val docRef = db.collection("liveClasses").document()
        val safeGender = if (gender in listOf("Male", "Female", "All")) gender else "All"
        return try {
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "teacherName" to teacherName.trim().take(100),
                    "courseId" to courseId.trim().take(128),
                    "courseTitle" to courseTitle.trim().take(100),
                    "groupId" to groupId.trim().take(128),
                    "groupCode" to groupCode.trim().take(60),
                    "gender" to safeGender,
                    "scheduledAtMillis" to (System.currentTimeMillis() + 3_600_000L),
                    "scheduledLabel" to scheduledLabel.trim().take(80),
                    "durationMinutes" to durationMinutes.coerceIn(15L, 240L),
                    "status" to status,
                    "isPublic" to isPublic,
                    "authorizedStudentUids" to authorizedStudentUids.distinct().take(200),
                    "attendeeUids" to emptyList<String>(),
                    "meetLink" to meetLink.trim().take(300),
                    "updateNotice" to updateNotice.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            authorizedStudentUids.distinct().take(20).forEach { studentUid ->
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
                    "languages" to "English, Arabic, Urdu",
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
        razorpayMerchantName: String,
        razorpayPaymentLink: String,
        assessmentNotice: String,
        specialDayNote: String = "",
        quranEnabled: Boolean = true,
        razorpayKeyId: String = "",
        selfLearningEnabled: Boolean = false,
        kidsQaidaEnabled: Boolean = false,
        specialDayEnabled: Boolean = true,
        dailyQuotesEnabled: Boolean = true,
        whatsappChannelUrl: String = ExternalIntents.OFFICIAL_WHATSAPP_CHANNEL_URL,
        specialDayBadge: String = "",
        specialDayTitle: String = "",
        specialDayArabic: String = "",
        customDailyQuotes: List<String> = emptyList()
    ): Result<Unit> {
        val path = "academyConfig/general"
        return try {
            val cleanKey = razorpayKeyId.trim().take(80)
            if (cleanKey.isNotBlank() && !(cleanKey.startsWith("rzp_test_") || cleanKey.startsWith("rzp_live_"))) {
                return Result.failure(IllegalArgumentException("Enter a valid publishable Razorpay Key ID starting with rzp_live_ or rzp_test_ (never a secret key)."))
            }
            val cleanQuotes = customDailyQuotes
                .map { it.trim().take(500) }
                .filter { it.isNotBlank() }
                .take(20)
            db.collection("academyConfig").document("general").set(
                mapOf(
                    "academyName" to "AL MAQRA",
                    "whatsappNumber" to whatsappNumber.trim().take(20),
                    "whatsappChannelUrl" to ExternalIntents.resolveOfficialWhatsAppGroupUrl(whatsappChannelUrl).take(240),
                    "razorpayMerchantName" to razorpayMerchantName.trim().ifBlank { "AL MAQRA Qur'an Academy" }.take(100),
                    "razorpayKeyId" to cleanKey,
                    "razorpayPaymentLink" to razorpayPaymentLink.trim().take(240),
                    "specialDayNote" to specialDayNote.trim().take(300),
                    "specialDayBadge" to specialDayBadge.trim().take(60),
                    "specialDayTitle" to specialDayTitle.trim().take(120),
                    "specialDayArabic" to specialDayArabic.trim().take(160),
                    "customDailyQuotes" to cleanQuotes,
                    "assessmentNotice" to assessmentNotice.trim().take(500),
                    "referralRewardInr" to 250L,
                    "publicConfig" to true,
                    "quranEnabled" to quranEnabled,
                    "selfLearningEnabled" to selfLearningEnabled,
                    "kidsQaidaEnabled" to kidsQaidaEnabled,
                    "specialDayEnabled" to specialDayEnabled,
                    "dailyQuotesEnabled" to dailyQuotesEnabled,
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

    private suspend fun saveFromConfig(
        currentConfig: AcademyConfig,
        quranEnabled: Boolean = currentConfig.quranEnabled,
        selfLearningEnabled: Boolean = currentConfig.selfLearningEnabled,
        kidsQaidaEnabled: Boolean = currentConfig.kidsQaidaEnabled,
        specialDayEnabled: Boolean = currentConfig.specialDayEnabled,
        dailyQuotesEnabled: Boolean = currentConfig.dailyQuotesEnabled,
        specialDayBadge: String = currentConfig.specialDayBadge,
        specialDayTitle: String = currentConfig.specialDayTitle,
        specialDayArabic: String = currentConfig.specialDayArabic,
        specialDayNote: String = currentConfig.specialDayNote,
        customDailyQuotes: List<String> = currentConfig.customDailyQuotes
    ): Result<Unit> {
        return saveAcademyConfig(
            whatsappNumber = currentConfig.whatsappNumber.ifBlank { "9497577616" },
            razorpayMerchantName = currentConfig.razorpayMerchantName.ifBlank { "AL MAQRA Qur'an Academy" },
            razorpayPaymentLink = currentConfig.razorpayPaymentLink,
            assessmentNotice = currentConfig.assessmentNotice,
            specialDayNote = specialDayNote,
            quranEnabled = quranEnabled,
            razorpayKeyId = currentConfig.razorpayKeyId,
            selfLearningEnabled = selfLearningEnabled,
            kidsQaidaEnabled = kidsQaidaEnabled,
            specialDayEnabled = specialDayEnabled,
            dailyQuotesEnabled = dailyQuotesEnabled,
            whatsappChannelUrl = currentConfig.whatsappChannelUrl,
            specialDayBadge = specialDayBadge,
            specialDayTitle = specialDayTitle,
            specialDayArabic = specialDayArabic,
            customDailyQuotes = customDailyQuotes
        )
    }

    suspend fun toggleQuranEnabled(currentConfig: AcademyConfig, enabled: Boolean): Result<Unit> =
        saveFromConfig(currentConfig, quranEnabled = enabled)

    suspend fun toggleSelfLearningEnabled(currentConfig: AcademyConfig, enabled: Boolean): Result<Unit> =
        saveFromConfig(currentConfig, selfLearningEnabled = enabled)

    suspend fun toggleKidsQaidaEnabled(currentConfig: AcademyConfig, enabled: Boolean): Result<Unit> =
        saveFromConfig(currentConfig, kidsQaidaEnabled = enabled)

    suspend fun toggleSpecialDayEnabled(currentConfig: AcademyConfig, enabled: Boolean): Result<Unit> =
        saveFromConfig(currentConfig, specialDayEnabled = enabled)

    suspend fun toggleDailyQuotesEnabled(currentConfig: AcademyConfig, enabled: Boolean): Result<Unit> =
        saveFromConfig(currentConfig, dailyQuotesEnabled = enabled)

    suspend fun saveSpecialDayBanner(
        currentConfig: AcademyConfig,
        badge: String,
        title: String,
        arabic: String,
        note: String
    ): Result<Unit> = saveFromConfig(
        currentConfig = currentConfig,
        specialDayBadge = badge,
        specialDayTitle = title,
        specialDayArabic = arabic,
        specialDayNote = note
    )

    suspend fun saveCustomDailyQuotes(
        currentConfig: AcademyConfig,
        customQuotes: List<String>
    ): Result<Unit> = saveFromConfig(
        currentConfig = currentConfig,
        customDailyQuotes = customQuotes
    )

    suspend fun updateStudentAssignedGroups(userId: String, groupIds: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val clean = groupIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(100)
            db.collection("users").document(userId).update(
                mapOf(
                    "assignedGroupIds" to clean,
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

    suspend fun updateLiveClassMeetLink(liveClassId: String, meetLink: String): Result<Unit> {
        val path = "liveClasses/$liveClassId"
        return try {
            db.collection("liveClasses").document(liveClassId).update(
                mapOf(
                    "meetLink" to meetLink.trim().take(300),
                    "status" to "ongoing",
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

    // --- Staff Role Management (Co-Admin, HOD, Teacher) with 2-Role Option & ON/OFF Toggle ---

    suspend fun upsertStaffRole(
        email: String,
        name: String,
        role: String,
        specialization: String,
        active: Boolean = true,
        secondaryRole: String = ""
    ): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        val cleanSecondary = secondaryRole.trim().lowercase()
            .takeIf { it in listOf("co_admin", "hod", "teacher") && it != role }
            .orEmpty()
        val docRef = db.collection("staffRoles").document(cleanEmail)
        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to name.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                        "role" to role,
                        "secondaryRole" to cleanSecondary,
                        "specialization" to specialization.trim().take(120),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "email" to cleanEmail,
                        "name" to name.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                        "role" to role,
                        "secondaryRole" to cleanSecondary,
                        "specialization" to specialization.trim().take(120),
                        "active" to active,
                        "addedByEmail" to (auth.currentUser?.email ?: AcademyCatalogDefaults.OWNER_ADMIN_EMAIL).take(120),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            // If adding a Teacher role (primary or secondary), sync to teachers directory automatically
            if (role == "teacher" || cleanSecondary == "teacher") {
                val safeTeacherId = "t_" + cleanEmail.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(60)
                val tRef = db.collection("teachers").document(safeTeacherId)
                val tSnap = tRef.get().await()
                if (tSnap.exists()) {
                    tRef.update(
                        mapOf(
                            "name" to name.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                            "email" to cleanEmail,
                            "specialization" to specialization.trim().ifBlank { "Qur'an & Tajweed" }.take(120),
                            "active" to active,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    tRef.set(
                        mapOf(
                            "name" to name.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                            "arabicName" to "",
                            "email" to cleanEmail,
                            "specialization" to specialization.trim().ifBlank { "Qur'an & Tajweed" }.take(120),
                            "languages" to "English, Arabic",
                            "country" to "India",
                            "bio" to "Qualified AL MAQRA instructor.",
                            "active" to active,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleStaffRoleActive(record: StaffRoleRecord, active: Boolean): Result<Unit> {
        val docRef = db.collection("staffRoles").document(record.email.trim().lowercase())
        return try {
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (record.role == "teacher" || record.secondaryRole == "teacher") {
                val safeTeacherId = "t_" + record.email.trim().lowercase().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(60)
                val tRef = db.collection("teachers").document(safeTeacherId)
                if (tRef.get().await().exists()) {
                    tRef.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStaffRole(record: StaffRoleRecord): Result<Unit> {
        val docRef = db.collection("staffRoles").document(record.email.trim().lowercase())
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

    suspend fun updateTeacher(
        teacherId: String,
        name: String,
        email: String,
        specialization: String,
        languages: String,
        country: String,
        active: Boolean
    ): Result<Unit> {
        val docRef = db.collection("teachers").document(teacherId)
        return try {
            docRef.update(
                mapOf(
                    "name" to name.trim().take(100),
                    "email" to email.trim().lowercase().take(120),
                    "specialization" to specialization.trim().take(120),
                    "languages" to languages.trim().take(100),
                    "country" to country.trim().take(60),
                    "active" to active,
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

    suspend fun deleteTeacher(teacherId: String): Result<Unit> {
        val docRef = db.collection("teachers").document(teacherId)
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

    // --- Courses CRUD with Custom ID & Teacher Email (for Admin & HOD) ---

    suspend fun saveCourseWithIdAndEmail(
        existingDocId: String?,
        courseCode: String,
        title: String,
        arabicTitle: String,
        category: String,
        level: String,
        teacherName: String,
        teacherEmail: String,
        schedule: String,
        groupFee: Long,
        individualFee: Long,
        active: Boolean,
        showGroupFee: Boolean = true,
        showIndividualFee: Boolean = true
    ): Result<Unit> {
        val sanitizedCustomId = courseCode.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(60)
        val docRef = when {
            !existingDocId.isNullOrBlank() -> db.collection("courses").document(existingDocId)
            sanitizedCustomId.isNotBlank() -> db.collection("courses").document(sanitizedCustomId)
            else -> db.collection("courses").document()
        }
        return try {
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "courseCode" to courseCode.trim().ifBlank { docRef.id }.take(60),
                        "title" to title.trim().take(100),
                        "arabicTitle" to arabicTitle.trim().take(100),
                        "category" to category.trim().ifBlank { "Qur'an Program" }.take(80),
                        "level" to level.trim().ifBlank { "All Levels" }.take(60),
                        "teacherName" to teacherName.trim().take(100),
                        "teacherEmail" to teacherEmail.trim().lowercase().take(120),
                        "schedule" to schedule.trim().ifBlank { "Flexible Weekly Slots" }.take(120),
                        "groupFeeInr" to groupFee.coerceIn(0L, 100000L),
                        "individualFeeInr" to individualFee.coerceIn(0L, 100000L),
                        "showGroupFee" to showGroupFee,
                        "showIndividualFee" to showIndividualFee,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "courseCode" to courseCode.trim().ifBlank { docRef.id }.take(60),
                        "title" to title.trim().take(100),
                        "arabicTitle" to arabicTitle.trim().take(100),
                        "category" to category.trim().ifBlank { "Qur'an Program" }.take(80),
                        "mode" to "online",
                        "level" to level.trim().ifBlank { "All Levels" }.take(60),
                        "languages" to "English, Arabic",
                        "schedule" to schedule.trim().ifBlank { "Flexible Weekly Slots" }.take(120),
                        "teacherName" to teacherName.trim().take(100),
                        "teacherEmail" to teacherEmail.trim().lowercase().take(120),
                        "overview" to "Structured AL MAQRA program with dedicated teacher guidance.",
                        "outcomes" to listOf("Guided Tajweed precision", "Consistent weekly feedback"),
                        "assessmentNote" to "Every student attends a teacher assessment before final course allocation.",
                        "groupFeeInr" to groupFee.coerceIn(0L, 100000L),
                        "individualFeeInr" to individualFee.coerceIn(0L, 100000L),
                        "showGroupFee" to showGroupFee,
                        "showIndividualFee" to showIndividualFee,
                        "freeTrialAvailable" to true,
                        "active" to active,
                        "sortOrder" to 10L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> {
        val docRef = db.collection("courses").document(courseId)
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

    // --- Groups CRUD with Custom ID, Teacher Email, and Add/Remove Members ---

    suspend fun saveGroupWithIdAndEmail(
        existingDocId: String?,
        groupCode: String,
        name: String,
        arabicName: String,
        teacherName: String,
        teacherEmail: String,
        courseFocus: String,
        language: String,
        level: String,
        schedule: String,
        publicGroup: Boolean,
        initialMemberUids: List<String>,
        initialMemberEmails: List<String>,
        gender: String = "All"
    ): Result<Unit> {
        val sanitizedCustomId = groupCode.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .trim('_')
            .take(60)
        val isAutoGeneratedId = existingDocId.isNullOrBlank() && sanitizedCustomId.isBlank()
        val docRef = when {
            !existingDocId.isNullOrBlank() -> db.collection("groups").document(existingDocId)
            sanitizedCustomId.isNotBlank() -> db.collection("groups").document(sanitizedCustomId)
            else -> db.collection("groups").document()
        }
        val safeName = name.trim().take(120)
        if (safeName.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a group name."))
        }
        val safeTeacher = teacherName.trim().ifBlank { "AL MAQRA Faculty" }.take(100)
        val safeFocus = courseFocus.trim().ifBlank { "General Qur'an Halaqah" }.take(100)
        val safeLanguage = language.trim().ifBlank { "English & Arabic" }.take(80)
        val safeLevel = level.trim().ifBlank { "All Levels" }.take(60)
        val safeSchedule = schedule.trim().ifBlank { "Weekly Sessions" }.take(120)
        val safeCode = groupCode.trim().ifBlank { docRef.id.take(16).uppercase() }.take(60)
        val safeGender = if (gender in listOf("Male", "Female", "All")) gender else "All"
        val cleanUids = initialMemberUids.filter { it.isNotBlank() }.distinct().take(200)
        val cleanEmails = initialMemberEmails.map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct().take(200)
        val initialCount = maxOf(cleanUids.size, cleanEmails.size).toLong()
        return try {
            val exists = if (isAutoGeneratedId) false else docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "groupCode" to safeCode,
                        "name" to safeName,
                        "arabicName" to arabicName.trim().take(120),
                        "teacherName" to safeTeacher,
                        "teacherEmail" to teacherEmail.trim().lowercase().take(120),
                        "courseFocus" to safeFocus,
                        "language" to safeLanguage,
                        "level" to safeLevel,
                        "schedule" to safeSchedule,
                        "gender" to safeGender,
                        "publicGroup" to publicGroup,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "groupCode" to safeCode,
                        "name" to safeName,
                        "arabicName" to arabicName.trim().take(120),
                        "description" to "",
                        "avatarBase64" to "",
                        "teacherName" to safeTeacher,
                        "teacherEmail" to teacherEmail.trim().lowercase().take(120),
                        "teacherBio" to "Certified AL MAQRA Qur'an teacher.",
                        "courseFocus" to safeFocus,
                        "language" to safeLanguage,
                        "level" to safeLevel,
                        "schedule" to safeSchedule,
                        "gender" to safeGender,
                        "publicGroup" to publicGroup,
                        "memberUids" to cleanUids,
                        "memberEmails" to cleanEmails,
                        "memberCount" to initialCount,
                        "maxMembers" to 30L,
                        "progressPercent" to 0L,
                        "announcements" to listOf("Welcome to $safeName!"),
                        "latestUpdate" to "Group created and ready for sessions.",
                        "liveClassId" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteGroup(groupId: String): Result<Unit> {
        val docRef = db.collection("groups").document(groupId)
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

    suspend fun addMemberToGroup(group: HalaqahGroup, studentUid: String, studentEmail: String): Result<Unit> {
        val docRef = db.collection("groups").document(group.id)
        return try {
            val cleanEmail = studentEmail.trim().lowercase()
            val updatedUids = if (studentUid.isNotBlank() && studentUid !in group.memberUids) {
                group.memberUids + studentUid
            } else group.memberUids
            val updatedEmails = if (cleanEmail.isNotBlank() && cleanEmail !in group.memberEmails) {
                group.memberEmails + cleanEmail
            } else group.memberEmails
            val newCount = maxOf(updatedUids.size, updatedEmails.size).toLong()
            docRef.update(
                mapOf(
                    "memberUids" to updatedUids.take(200),
                    "memberEmails" to updatedEmails.take(200),
                    "memberCount" to newCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (studentUid.isNotBlank()) {
                val codeOrId = group.groupCode.ifBlank { group.id }
                try {
                    val userSnap = db.collection("users").document(studentUid).get().await()
                    val existingAssigned = (userSnap.get("assignedGroupIds") as? List<*>)
                        ?.mapNotNull { it?.toString() }
                        ?.toMutableList() ?: mutableListOf()
                    if (codeOrId.isNotBlank() && codeOrId !in existingAssigned) {
                        existingAssigned.add(codeOrId)
                        db.collection("users").document(studentUid).update(
                            mapOf(
                                "assignedGroupIds" to existingAssigned.distinct().take(100),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                } catch (_: Exception) {
                    // Best-effort sync of user's assignedGroupIds
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeMemberFromGroup(group: HalaqahGroup, studentUid: String, studentEmail: String): Result<Unit> {
        val docRef = db.collection("groups").document(group.id)
        return try {
            val cleanEmail = studentEmail.trim().lowercase()
            val updatedUids = group.memberUids.filterNot { it == studentUid }
            val updatedEmails = group.memberEmails.filterNot { it.equals(cleanEmail, ignoreCase = true) }
            val newCount = maxOf(updatedUids.size, updatedEmails.size).toLong()
            docRef.update(
                mapOf(
                    "memberUids" to updatedUids,
                    "memberEmails" to updatedEmails,
                    "memberCount" to newCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (studentUid.isNotBlank()) {
                val codeOrId = group.groupCode.ifBlank { group.id }
                try {
                    val userSnap = db.collection("users").document(studentUid).get().await()
                    val existingAssigned = (userSnap.get("assignedGroupIds") as? List<*>)
                        ?.mapNotNull { it?.toString() }
                        ?.filterNot { it.equals(codeOrId, ignoreCase = true) || it == group.id }
                    if (existingAssigned != null) {
                        db.collection("users").document(studentUid).update(
                            mapOf(
                                "assignedGroupIds" to existingAssigned.take(100),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                } catch (_: Exception) {
                    // Best-effort sync
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addAllStudentsToGroup(group: HalaqahGroup, users: List<UserProfile>): Result<Int> {
        val docRef = db.collection("groups").document(group.id)
        return try {
            val existingUids = group.memberUids.toMutableSet()
            val existingEmails = group.memberEmails.map { it.trim().lowercase() }.toMutableSet()
            var addedCount = 0
            users.forEach { user ->
                val uid = user.userId.ifBlank { user.id }
                val email = user.email.trim().lowercase()
                val addedUid = uid.isNotBlank() && existingUids.add(uid)
                val addedEmail = email.isNotBlank() && existingEmails.add(email)
                if (addedUid || addedEmail) addedCount++
            }
            val finalUids = existingUids.toList().take(200)
            val finalEmails = existingEmails.toList().take(200)
            val newCount = maxOf(finalUids.size, finalEmails.size).toLong()
            docRef.update(
                mapOf(
                    "memberUids" to finalUids,
                    "memberEmails" to finalEmails,
                    "memberCount" to newCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(addedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun postGroupAnnouncement(group: HalaqahGroup, announcement: String): Result<Unit> {
        val docRef = db.collection("groups").document(group.id)
        return try {
            val clean = announcement.trim().take(280)
            require(clean.isNotEmpty()) { "Announcement cannot be empty." }
            val updated = (listOf(clean) + group.announcements).take(20)
            docRef.update(
                mapOf(
                    "announcements" to updated,
                    "latestUpdate" to clean,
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

    suspend fun updateLiveClass(
        liveClassId: String,
        title: String,
        teacherName: String,
        teacherEmail: String,
        courseTitle: String,
        scheduledLabel: String,
        durationMinutes: Long,
        status: String,
        meetLink: String,
        updateNotice: String,
        isPublic: Boolean = false,
        groupId: String = "",
        groupCode: String = "",
        gender: String = "All"
    ): Result<Unit> {
        val docRef = db.collection("liveClasses").document(liveClassId)
        val safeGender = if (gender in listOf("Male", "Female", "All")) gender else "All"
        return try {
            docRef.update(
                mapOf(
                    "title" to title.trim().take(120),
                    "teacherName" to teacherName.trim().take(100),
                    "teacherEmail" to teacherEmail.trim().lowercase().take(120),
                    "courseTitle" to courseTitle.trim().take(100),
                    "groupId" to groupId.trim().take(128),
                    "groupCode" to groupCode.trim().take(60),
                    "gender" to safeGender,
                    "scheduledLabel" to scheduledLabel.trim().take(80),
                    "durationMinutes" to durationMinutes.coerceIn(15L, 240L),
                    "status" to status,
                    "isPublic" to isPublic,
                    "meetLink" to meetLink.trim().take(300),
                    "updateNotice" to updateNotice.trim().take(300),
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

    suspend fun deleteLiveClass(liveClassId: String): Result<Unit> {
        val docRef = db.collection("liveClasses").document(liveClassId)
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
}
