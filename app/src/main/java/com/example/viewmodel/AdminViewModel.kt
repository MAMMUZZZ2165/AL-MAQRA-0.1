package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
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

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    private fun <T> Flow<T>.adminState(initial: T): StateFlow<T> =
        catch { error ->
            unwrapFirestoreErrorOrThrowCancellation(error)
            emit(initial)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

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

    fun seedDefaults() {
        viewModelScope.launch {
            adminRepository.seedAcademyCatalogIfEmpty()
                .onSuccess { _events.tryEmit("Academy catalog synchronized.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Seed failed") }
        }
    }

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

    fun scheduleLiveClass(
        title: String,
        teacherName: String,
        courseTitle: String,
        scheduledLabel: String,
        durationMinutes: Long,
        status: String,
        meetLink: String,
        authorizedUids: List<String>,
        notice: String
    ) {
        viewModelScope.launch {
            adminRepository.createLiveClass(
                title, teacherName, courseTitle, scheduledLabel, durationMinutes, status, meetLink, authorizedUids, notice
            ).onSuccess { _events.tryEmit("Live class created & students notified.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to create live class") }
        }
    }

    fun updateLiveClassStatus(id: String, status: String, notice: String) {
        viewModelScope.launch {
            adminRepository.updateLiveClassStatus(id, status, notice)
                .onSuccess { _events.tryEmit("Live class updated to $status.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun createGroup(
        name: String,
        arabicName: String,
        teacherName: String,
        courseFocus: String,
        language: String,
        level: String,
        schedule: String,
        publicGroup: Boolean,
        memberUids: List<String>
    ) {
        viewModelScope.launch {
            adminRepository.createGroup(
                name, arabicName, teacherName, courseFocus, language, level, schedule, publicGroup, memberUids
            ).onSuccess { _events.tryEmit("Halaqah group created.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to create group") }
        }
    }

    fun createTeacher(name: String, specialization: String, languages: String, country: String) {
        viewModelScope.launch {
            adminRepository.createTeacher(name, specialization, languages, country)
                .onSuccess { _events.tryEmit("Teacher added.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to add teacher") }
        }
    }

    fun createCourse(
        title: String,
        arabicTitle: String,
        category: String,
        level: String,
        teacherName: String,
        groupFee: Long,
        individualFee: Long
    ) {
        viewModelScope.launch {
            adminRepository.createCourse(title, arabicTitle, category, level, teacherName, groupFee, individualFee)
                .onSuccess { _events.tryEmit("Course published.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to create course") }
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

    fun saveSettings(whatsapp: String, upiId: String, upiPayeeName: String, notice: String) {
        viewModelScope.launch {
            adminRepository.saveAcademyConfig(whatsapp, upiId, upiPayeeName, notice)
                .onSuccess { _events.tryEmit("Academy settings saved.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save settings") }
        }
    }
}
