package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ExternalIntents
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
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
import com.example.data.repository.AdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val events = _events.asSharedFlow()

    private fun <T> Flow<T>.adminState(initial: T): StateFlow<T> =
        catch { error ->
            unwrapFirestoreErrorOrThrowCancellation(error)
            emit(initial)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val allStaffRoles: StateFlow<List<StaffRoleRecord>> = adminRepository.observeAllStaffRoles().adminState(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = adminRepository.observeAllUsers().adminState(emptyList())
    val allCourses: StateFlow<List<Course>> = adminRepository.observeAllCourses().adminState(emptyList())
    val allGroups: StateFlow<List<HalaqahGroup>> = adminRepository.observeAllGroups().adminState(emptyList())
    val allEnrollments: StateFlow<List<Enrollment>> = adminRepository.observeAllEnrollments().adminState(emptyList())
    val allPayments: StateFlow<List<PaymentRecord>> = adminRepository.observeAllPayments().adminState(emptyList())
    val allLiveClasses: StateFlow<List<LiveClass>> = adminRepository.observeAllLiveClasses().adminState(emptyList())
    val allTeachers: StateFlow<List<Teacher>> = adminRepository.observeAllTeachers().adminState(emptyList())
    val allAssessments: StateFlow<List<Assessment>> = adminRepository.observeAllAssessments().adminState(emptyList())
    val allCertificates: StateFlow<List<Certificate>> = adminRepository.observeAllCertificates().adminState(emptyList())
    val allInvitations: StateFlow<List<Invitation>> = adminRepository.observeAllInvitations().adminState(emptyList())
    val allNotifications: StateFlow<List<AppNotification>> = adminRepository.observeAllNotifications().adminState(emptyList())
    val allLoginLogs: StateFlow<List<LoginLog>> = adminRepository.observeAllLoginLogs().adminState(emptyList())
    val allFeedbacks: StateFlow<List<FeedbackEntry>> = adminRepository.observeAllFeedbacks().adminState(emptyList())

    fun seedDefaults() {
        viewModelScope.launch {
            adminRepository.seedAcademyCatalogIfEmpty()
                .onSuccess { _events.tryEmit("Academy catalog synchronized.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Seed failed") }
        }
    }

    // --- Staff Roles (Co-Admin, HOD, Teacher) with ON/OFF toggle ---

    fun saveStaffRole(
        email: String,
        name: String,
        role: String,
        specialization: String,
        active: Boolean = true,
        secondaryRole: String = ""
    ) {
        viewModelScope.launch {
            adminRepository.upsertStaffRole(email, name, role, specialization, active, secondaryRole)
                .onSuccess {
                    val label = if (secondaryRole.isNotBlank() && secondaryRole != role) {
                        "${role.replace('_', ' ').uppercase()} + ${secondaryRole.replace('_', ' ').uppercase()}"
                    } else {
                        role.replace('_', ' ').uppercase()
                    }
                    _events.tryEmit("$label saved for $email.")
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save role") }
        }
    }

    fun toggleStaffRole(record: StaffRoleRecord, active: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleStaffRoleActive(record, active)
                .onSuccess {
                    val label = if (active) "enabled" else "disabled"
                    _events.tryEmit("${record.name.ifBlank { record.email }} access $label.")
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to toggle access") }
        }
    }

    fun deleteStaffRole(record: StaffRoleRecord) {
        viewModelScope.launch {
            adminRepository.deleteStaffRole(record)
                .onSuccess { _events.tryEmit("Removed ${record.email}.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    // --- Teachers CRUD ---

    fun createTeacher(name: String, email: String, specialization: String, languages: String, country: String) {
        viewModelScope.launch {
            if (email.isNotBlank()) {
                adminRepository.upsertStaffRole(email, name, "teacher", specialization, active = true)
                    .onSuccess { _events.tryEmit("Teacher added & linked to $email.") }
                    .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to add teacher") }
            } else {
                adminRepository.createTeacher(name, specialization, languages, country)
                    .onSuccess { _events.tryEmit("Teacher added.") }
                    .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to add teacher") }
            }
        }
    }

    fun updateTeacher(id: String, name: String, email: String, specialization: String, languages: String, country: String, active: Boolean) {
        viewModelScope.launch {
            adminRepository.updateTeacher(id, name, email, specialization, languages, country, active)
                .onSuccess { _events.tryEmit("Teacher updated.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteTeacher(id: String) {
        viewModelScope.launch {
            adminRepository.deleteTeacher(id)
                .onSuccess { _events.tryEmit("Teacher removed.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    // --- Courses CRUD with ID & Teacher Email ---

    fun saveCourse(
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
        active: Boolean = true,
        showGroupFee: Boolean = true,
        showIndividualFee: Boolean = true
    ) {
        viewModelScope.launch {
            adminRepository.saveCourseWithIdAndEmail(
                existingDocId = existingDocId,
                courseCode = courseCode,
                title = title,
                arabicTitle = arabicTitle,
                category = category,
                level = level,
                teacherName = teacherName,
                teacherEmail = teacherEmail,
                schedule = schedule,
                groupFee = groupFee,
                individualFee = individualFee,
                active = active,
                showGroupFee = showGroupFee,
                showIndividualFee = showIndividualFee
            ).onSuccess {
                _events.tryEmit(if (existingDocId != null) "Course updated." else "Course published.")
            }.onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save course") }
        }
    }

    fun deleteCourse(courseId: String) {
        viewModelScope.launch {
            adminRepository.deleteCourse(courseId)
                .onSuccess { _events.tryEmit("Course deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete course") }
        }
    }

    // --- Groups CRUD with ID, Gender, Teacher Email & Member Add/Remove ---

    fun saveGroup(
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
        memberUids: List<String>,
        memberEmails: List<String>,
        gender: String = "All"
    ) {
        viewModelScope.launch {
            adminRepository.saveGroupWithIdAndEmail(
                existingDocId = existingDocId,
                groupCode = groupCode,
                name = name,
                arabicName = arabicName,
                teacherName = teacherName,
                teacherEmail = teacherEmail,
                courseFocus = courseFocus,
                language = language,
                level = level,
                schedule = schedule,
                publicGroup = publicGroup,
                initialMemberUids = memberUids,
                initialMemberEmails = memberEmails,
                gender = gender
            ).onSuccess {
                _events.tryEmit(if (existingDocId != null) "Group updated." else "Halaqah group created.")
            }.onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save group") }
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            adminRepository.deleteGroup(groupId)
                .onSuccess { _events.tryEmit("Group deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete group") }
        }
    }

    fun addMemberToGroup(group: HalaqahGroup, studentUid: String, studentEmail: String) {
        viewModelScope.launch {
            adminRepository.addMemberToGroup(group, studentUid, studentEmail)
                .onSuccess { _events.tryEmit("Member added to ${group.name}.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to add member") }
        }
    }

    fun removeMemberFromGroup(group: HalaqahGroup, studentUid: String, studentEmail: String) {
        viewModelScope.launch {
            adminRepository.removeMemberFromGroup(group, studentUid, studentEmail)
                .onSuccess { _events.tryEmit("Member removed from ${group.name}.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to remove member") }
        }
    }

    fun addAllStudentsToGroup(group: HalaqahGroup, users: List<UserProfile>) {
        viewModelScope.launch {
            adminRepository.addAllStudentsToGroup(group, users)
                .onSuccess { added ->
                    _events.tryEmit(
                        if (added > 0) "Added $added member(s) to ${group.name}."
                        else "All registered members are already in ${group.name}."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to add all members") }
        }
    }

    fun postGroupAnnouncement(group: HalaqahGroup, text: String) {
        viewModelScope.launch {
            adminRepository.postGroupAnnouncement(group, text)
                .onSuccess { _events.tryEmit("Announcement posted to ${group.name}.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to post announcement") }
        }
    }

    // --- Live Classes CRUD (Google Meet & Calendar) ---

    fun scheduleLiveClass(
        title: String,
        teacherName: String,
        courseTitle: String,
        scheduledLabel: String,
        durationMinutes: Long,
        status: String,
        meetLink: String,
        authorizedUids: List<String>,
        notice: String,
        isPublic: Boolean = false,
        groupId: String = "",
        groupCode: String = "",
        gender: String = "All"
    ) {
        viewModelScope.launch {
            val cleanGroupCode = groupCode.trim()
            val cleanGroupId = groupId.trim()
            val resolvedAuthorized = if (!isPublic) {
                val baseUids = mutableSetOf<String>()
                baseUids.addAll(authorizedUids)
                // Match members of the target group by groupId or groupCode
                if (cleanGroupId.isNotBlank() || cleanGroupCode.isNotBlank()) {
                    allGroups.value.filter { g ->
                        (cleanGroupId.isNotBlank() && g.id.equals(cleanGroupId, ignoreCase = true)) ||
                            (cleanGroupCode.isNotBlank() && (g.groupCode.equals(cleanGroupCode, ignoreCase = true) || g.id.equals(cleanGroupCode, ignoreCase = true)))
                    }.forEach { g ->
                        baseUids.addAll(g.memberUids)
                    }
                    allUsers.value.filter { u ->
                        u.assignedGroupIds.any { assigned ->
                            (cleanGroupId.isNotBlank() && assigned.equals(cleanGroupId, ignoreCase = true)) ||
                                (cleanGroupCode.isNotBlank() && assigned.equals(cleanGroupCode, ignoreCase = true))
                        }
                    }.forEach { u ->
                        baseUids.add(u.userId.ifBlank { u.id })
                    }
                } else if (baseUids.isEmpty()) {
                    val courseMatches = allEnrollments.value
                        .filter { it.status != "cancelled" && it.courseTitle.equals(courseTitle.trim(), ignoreCase = true) }
                        .map { it.userId }
                        .distinct()
                    if (courseMatches.isNotEmpty()) baseUids.addAll(courseMatches)
                    else baseUids.addAll(allEnrollments.value.filter { it.status != "cancelled" }.map { it.userId })
                }
                // Apply strict gender filter if Male or Female selected
                if (gender.equals("Male", ignoreCase = true) || gender.equals("Female", ignoreCase = true)) {
                    val userGenderMap = allUsers.value.associate { (it.userId.ifBlank { it.id }) to it.gender }
                    baseUids.filter { uid ->
                        val g = userGenderMap[uid].orEmpty()
                        g.equals(gender, ignoreCase = true)
                    }.distinct()
                } else {
                    baseUids.toList()
                }
            } else {
                emptyList()
            }
            adminRepository.createLiveClass(
                title = title,
                teacherName = teacherName,
                courseTitle = courseTitle,
                scheduledLabel = scheduledLabel,
                durationMinutes = durationMinutes,
                status = status,
                meetLink = meetLink,
                authorizedStudentUids = resolvedAuthorized,
                updateNotice = notice,
                isPublic = isPublic,
                groupId = cleanGroupId,
                groupCode = cleanGroupCode,
                gender = gender
            ).onSuccess {
                val modeLabel = if (isPublic) "Public ($gender)" else "Private ($gender • ${cleanGroupCode.ifBlank { "Group" }})"
                _events.tryEmit("$modeLabel meeting created & students notified.")
            }.onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to create live class") }
        }
    }

    fun editLiveClass(
        id: String,
        title: String,
        teacherName: String,
        teacherEmail: String,
        courseTitle: String,
        scheduledLabel: String,
        durationMinutes: Long,
        status: String,
        meetLink: String,
        notice: String,
        isPublic: Boolean = false,
        groupId: String = "",
        groupCode: String = "",
        gender: String = "All"
    ) {
        viewModelScope.launch {
            adminRepository.updateLiveClass(
                liveClassId = id,
                title = title,
                teacherName = teacherName,
                teacherEmail = teacherEmail,
                courseTitle = courseTitle,
                scheduledLabel = scheduledLabel,
                durationMinutes = durationMinutes,
                status = status,
                meetLink = meetLink,
                updateNotice = notice,
                isPublic = isPublic,
                groupId = groupId,
                groupCode = groupCode,
                gender = gender
            )
                .onSuccess { _events.tryEmit("Live class updated.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteLiveClass(id: String) {
        viewModelScope.launch {
            adminRepository.deleteLiveClass(id)
                .onSuccess { _events.tryEmit("Live class deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun deleteEnrollment(enrollmentId: String) {
        viewModelScope.launch {
            adminRepository.deleteEnrollment(enrollmentId)
                .onSuccess { _events.tryEmit("Enrollment deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete enrollment") }
        }
    }

    fun deleteLoginLog(logId: String) {
        viewModelScope.launch {
            adminRepository.deleteLoginLog(logId)
                .onSuccess { _events.tryEmit("Login record removed.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete log") }
        }
    }

    fun updateLiveClassStatus(id: String, status: String, notice: String) {
        viewModelScope.launch {
            adminRepository.updateLiveClassStatus(id, status, notice)
                .onSuccess { _events.tryEmit("Live class updated to $status.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    // --- Payments, Enrollments, Assessments, Certificates, Notifications, Referrals, Settings ---

    fun updatePaymentStatus(payment: PaymentRecord, newStatus: String, note: String) {
        viewModelScope.launch {
            adminRepository.verifyOrUpdatePayment(payment, newStatus, note)
                .onSuccess { _events.tryEmit("Payment marked as $newStatus.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Payment update failed") }
        }
    }

    fun updateEnrollment(enrollment: Enrollment, status: String, feedback: String, groupId: String) {
        viewModelScope.launch {
            adminRepository.updateEnrollmentStatus(enrollment, status, feedback, groupId)
                .onSuccess { _events.tryEmit("Enrollment updated to $status.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Enrollment update failed") }
        }
    }

    fun recordAssessment(
        userId: String,
        studentName: String,
        teacherName: String,
        courseTitle: String,
        recommendedCourse: String,
        levelAssigned: String,
        scorePercent: Long,
        feedback: String
    ) {
        viewModelScope.launch {
            adminRepository.createAssessment(
                userId, studentName, teacherName, courseTitle, recommendedCourse, levelAssigned, scorePercent, feedback
            ).onSuccess { _events.tryEmit("Teacher assessment saved.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save assessment") }
        }
    }

    fun issueCertificate(
        userId: String,
        studentName: String,
        courseTitle: String,
        teacherName: String,
        remarks: String
    ) {
        viewModelScope.launch {
            adminRepository.issueCertificate(userId, studentName, courseTitle, teacherName, remarks)
                .onSuccess { _events.tryEmit("Certificate issued.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to issue certificate") }
        }
    }

    fun broadcastNotification(targetUserIds: List<String>, title: String, body: String, category: String) {
        viewModelScope.launch {
            targetUserIds.forEach { uid ->
                adminRepository.sendNotificationToUser(uid, title, body, category)
            }
            _events.tryEmit("Notification sent to ${targetUserIds.size} student(s).")
        }
    }

    fun rewardInvitation(invitation: Invitation) {
        viewModelScope.launch {
            adminRepository.rewardInvitation(invitation)
                .onSuccess { _events.tryEmit("₹${invitation.discountInr} referral credit awarded.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to reward referral") }
        }
    }

    fun observeClassAttendanceLogs(liveClassId: String): Flow<List<ClassAttendanceLog>> =
        adminRepository.observeClassAttendanceLogs(liveClassId)
            .catch { emit(emptyList()) }

    fun toggleQuranEnabled(currentConfig: AcademyConfig, enabled: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleQuranEnabled(currentConfig, enabled)
                .onSuccess {
                    _events.tryEmit(
                        if (enabled) "Holy Qur'an enabled for all dashboards."
                        else "Holy Qur'an set to Coming Soon for other dashboards."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Qur'an availability") }
        }
    }

    fun toggleSelfLearningEnabled(currentConfig: AcademyConfig, enabled: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleSelfLearningEnabled(currentConfig, enabled)
                .onSuccess {
                    _events.tryEmit(
                        if (enabled) "Self-Learning enabled for students."
                        else "Self-Learning set to Coming Soon."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Self-Learning toggle") }
        }
    }

    fun toggleKidsQaidaEnabled(currentConfig: AcademyConfig, enabled: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleKidsQaidaEnabled(currentConfig, enabled)
                .onSuccess {
                    _events.tryEmit(
                        if (enabled) "Kids' Qaida enabled for students."
                        else "Kids' Qaida set to Coming Soon."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Kids' Qaida toggle") }
        }
    }

    fun toggleSpecialDayEnabled(currentConfig: AcademyConfig, enabled: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleSpecialDayEnabled(currentConfig, enabled)
                .onSuccess {
                    _events.tryEmit(
                        if (enabled) "Special Day banner turned ON on Home."
                        else "Special Day banner turned OFF on Home."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Special Day toggle") }
        }
    }

    fun toggleDailyQuotesEnabled(currentConfig: AcademyConfig, enabled: Boolean) {
        viewModelScope.launch {
            adminRepository.toggleDailyQuotesEnabled(currentConfig, enabled)
                .onSuccess {
                    _events.tryEmit(
                        if (enabled) "Daily Qur'an Quotes turned ON on Home."
                        else "Daily Qur'an Quotes turned OFF on Home."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Daily Quotes toggle") }
        }
    }

    fun updateStudentAssignedGroups(userId: String, groupIds: List<String>) {
        viewModelScope.launch {
            adminRepository.updateStudentAssignedGroups(userId, groupIds)
                .onSuccess { _events.tryEmit("Student Group IDs updated.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update student Group IDs") }
        }
    }

    fun updateLiveClassMeetLink(liveClassId: String, meetLink: String) {
        viewModelScope.launch {
            adminRepository.updateLiveClassMeetLink(liveClassId, meetLink)
                .onSuccess { _events.tryEmit("Live Google Meet link saved for all students!") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save Google Meet link") }
        }
    }

    fun saveSettings(
        whatsapp: String,
        razorpayMerchantName: String,
        razorpayPaymentLink: String,
        notice: String,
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
    ) {
        viewModelScope.launch {
            adminRepository.saveAcademyConfig(
                whatsappNumber = whatsapp,
                razorpayMerchantName = razorpayMerchantName,
                razorpayPaymentLink = razorpayPaymentLink,
                assessmentNotice = notice,
                specialDayNote = specialDayNote,
                quranEnabled = quranEnabled,
                razorpayKeyId = razorpayKeyId,
                selfLearningEnabled = selfLearningEnabled,
                kidsQaidaEnabled = kidsQaidaEnabled,
                specialDayEnabled = specialDayEnabled,
                dailyQuotesEnabled = dailyQuotesEnabled,
                whatsappChannelUrl = whatsappChannelUrl,
                specialDayBadge = specialDayBadge,
                specialDayTitle = specialDayTitle,
                specialDayArabic = specialDayArabic,
                customDailyQuotes = customDailyQuotes
            )
                .onSuccess { _events.tryEmit("Academy settings saved.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun saveSpecialDayBanner(
        currentConfig: AcademyConfig,
        badge: String,
        title: String,
        arabic: String,
        note: String
    ) {
        viewModelScope.launch {
            adminRepository.saveSpecialDayBanner(currentConfig, badge, title, arabic, note)
                .onSuccess {
                    val isReset = badge.isBlank() && title.isBlank() && arabic.isBlank() && note.isBlank()
                    _events.tryEmit(
                        if (isReset) "Special Day banner reset to automatic Hijri detection."
                        else "Special Day banner updated for all users."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update Special Day banner") }
        }
    }

    fun saveCustomDailyQuotes(currentConfig: AcademyConfig, customQuotes: List<String>) {
        viewModelScope.launch {
            adminRepository.saveCustomDailyQuotes(currentConfig, customQuotes)
                .onSuccess {
                    _events.tryEmit(
                        if (customQuotes.isEmpty()) "Daily Quotes reset to default Qur'an collection."
                        else "Daily Quotes updated (${customQuotes.size} active)."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save Daily Quotes") }
        }
    }

    fun markFeedbackReviewed(feedbackId: String, reviewed: Boolean, adminNote: String = "") {
        viewModelScope.launch {
            adminRepository.markFeedbackReviewed(feedbackId, reviewed, adminNote)
                .onSuccess {
                    _events.tryEmit(if (reviewed) "Feedback marked as reviewed." else "Feedback reopened.")
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update feedback") }
        }
    }

    fun deleteFeedback(feedbackId: String) {
        viewModelScope.launch {
            adminRepository.deleteFeedback(feedbackId)
                .onSuccess { _events.tryEmit("Feedback deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete feedback") }
        }
    }

    fun replyToFeedback(feedback: FeedbackEntry, replyText: String) {
        viewModelScope.launch {
            adminRepository.replyToFeedback(feedback, replyText)
                .onSuccess { _events.tryEmit("Reply sent to ${feedback.studentName.ifBlank { "student" }}.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to send reply") }
        }
    }

    fun clearAllFeedbacks() {
        viewModelScope.launch {
            adminRepository.clearAllFeedbacks()
                .onSuccess { count ->
                    _events.tryEmit(
                        if (count == 0) "No feedbacks to clear."
                        else "Cleared all $count feedback entries."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to clear feedbacks") }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            adminRepository.deleteNotificationAdmin(notificationId)
                .onSuccess { _events.tryEmit("Notification deleted.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to delete notification") }
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            adminRepository.clearAllNotificationsAdmin()
                .onSuccess { count ->
                    _events.tryEmit(
                        if (count == 0) "No notifications to clear."
                        else "Cleared all $count notifications."
                    )
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to clear notifications") }
        }
    }
}
