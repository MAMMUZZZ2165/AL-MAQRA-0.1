package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PreferencesStore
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
import com.example.data.repository.AdminRepository
import com.example.data.repository.AlMaqraRepository
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlMaqraViewModel(
    private val repository: AlMaqraRepository,
    private val adminRepository: AdminRepository,
    private val preferencesStore: PreferencesStore,
    val currentUserId: String
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private fun <T> kotlinx.coroutines.flow.Flow<T>.safeState(initial: T): StateFlow<T> =
        catch { error ->
            val root = unwrapFirestoreErrorOrThrowCancellation(error)
            _lastError.value = root.localizedMessage
            emit(initial)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val userProfile: StateFlow<UserProfile> = repository.observeUserProfile(currentUserId)
        .map { it ?: UserProfile(id = currentUserId, userId = currentUserId) }
        .safeState(UserProfile(id = currentUserId, userId = currentUserId))

    val courses: StateFlow<List<Course>> = repository.observeActiveCourses(currentUserId)
        .map { list -> if (list.isEmpty()) AcademyCatalogDefaults.defaultCourses else list }
        .safeState(AcademyCatalogDefaults.defaultCourses)

    val myGroups: StateFlow<List<HalaqahGroup>> = repository.observeMyGroups(currentUserId)
        .safeState(emptyList())

    val publicGroups: StateFlow<List<HalaqahGroup>> = repository.observePublicGroups(currentUserId)
        .safeState(emptyList())

    val enrollments: StateFlow<List<Enrollment>> = repository.observeMyEnrollments(currentUserId)
        .safeState(emptyList())

    val payments: StateFlow<List<PaymentRecord>> = repository.observeMyPayments(currentUserId)
        .safeState(emptyList())

    val liveClasses: StateFlow<List<LiveClass>> = repository.observeAuthorizedLiveClasses(currentUserId)
        .safeState(emptyList())

    val juzProgressList: StateFlow<List<JuzProgress>> = repository.observeJuzProgress(currentUserId)
        .safeState(emptyList())

    val bookmarks: StateFlow<List<QuranBookmark>> = repository.observeBookmarks(currentUserId)
        .safeState(emptyList())

    val studyPlans: StateFlow<List<StudyPlan>> = repository.observeStudyPlans(currentUserId)
        .safeState(emptyList())

    val assessments: StateFlow<List<Assessment>> = repository.observeMyAssessments(currentUserId)
        .safeState(emptyList())

    val certificates: StateFlow<List<Certificate>> = repository.observeMyCertificates(currentUserId)
        .safeState(emptyList())

    val notifications: StateFlow<List<AppNotification>> = repository.observeMyNotifications(currentUserId)
        .safeState(emptyList())

    val invitations: StateFlow<List<Invitation>> = repository.observeMyInvitations(currentUserId)
        .safeState(emptyList())

    val teachers: StateFlow<List<Teacher>> = repository.observeActiveTeachers(currentUserId)
        .map { list -> if (list.isEmpty()) AcademyCatalogDefaults.defaultTeachers else list }
        .safeState(AcademyCatalogDefaults.defaultTeachers)

    val academyConfig: StateFlow<AcademyConfig> = repository.observeAcademyConfig(currentUserId)
        .safeState(AcademyConfig())

    val selectedLanguage: StateFlow<AppLanguage> = preferencesStore.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.EN)

    val arabicFontScale: StateFlow<Float> = preferencesStore.arabicFontScaleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 1.0f)

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfileExists()
            result.onSuccess { profile ->
                if (profile.role == "admin") {
                    adminRepository.seedAcademyCatalogIfEmpty()
                }
                if (profile.preferredLanguage.isNotBlank()) {
                    preferencesStore.setLanguage(AppLanguage.fromCode(profile.preferredLanguage))
                }
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Profile sync issue")
            }
            _isBootstrapping.value = false
        }
    }

    fun selectLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updatePreferredLanguage(language.code)
            _toastEvents.tryEmit("Language updated: ${language.nativeLabel}")
        }
    }

    fun updateArabicFontScale(scale: Float) {
        viewModelScope.launch {
            preferencesStore.setArabicFontScale(scale)
        }
    }

    fun updateProfile(
        displayName: String,
        phone: String,
        language: AppLanguage,
        dailyGoalMinutes: Long,
        showProgressToGroup: Boolean,
        remindersEnabled: Boolean
    ) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updatePersonalProfile(
                displayName = displayName,
                phone = phone,
                preferredLanguage = language.code,
                dailyGoalMinutes = dailyGoalMinutes,
                showProgressToGroup = showProgressToGroup,
                remindersEnabled = remindersEnabled
            ).onSuccess {
                _toastEvents.tryEmit("Profile saved successfully.")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to update profile.")
            }
        }
    }

    fun logDailyReadingMinutes(minutes: Long = 10L) {
        viewModelScope.launch {
            val profile = userProfile.value
            repository.updateLastReadAndLogReading(
                surahNumber = profile.lastReadSurah.toInt().coerceIn(1, 114),
                ayahNumber = profile.lastReadAyah.toInt().coerceIn(1, 286),
                surahName = profile.lastReadSurahName.ifBlank { "Al-Fatihah" },
                addMinutes = minutes
            ).onSuccess {
                _toastEvents.tryEmit("Logged +$minutes min of Qur'an reading.")
            }
        }
    }

    fun saveJuzProgress(juzNumber: Int, status: String, percent: Long, surahsCount: Long) {
        viewModelScope.launch {
            repository.saveJuzProgress(juzNumber, status, percent, surahsCount)
                .onSuccess { _toastEvents.tryEmit("Juz $juzNumber updated.") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Update failed.") }
        }
    }

    fun submitEnrollment(
        course: Course,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        preferredTiming: String,
        currentLevel: String,
        upiReference: String,
        notes: String,
        onSubmitted: (enrollmentId: String, paymentId: String) -> Unit
    ) {
        viewModelScope.launch {
            repository.submitEnrollmentRequest(
                course = course,
                studentName = studentName,
                studentPhone = studentPhone,
                feePlan = feePlan,
                preferredTiming = preferredTiming,
                currentLevel = currentLevel,
                upiReference = upiReference,
                notes = notes
            ).onSuccess { (enrId, payId) ->
                _toastEvents.tryEmit("Enrollment submitted! Confirm via WhatsApp to finalize.")
                onSubmitted(enrId, payId)
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Could not submit enrollment.")
            }
        }
    }

    fun joinPublicGroup(group: HalaqahGroup) {
        viewModelScope.launch {
            repository.joinPublicGroup(group)
                .onSuccess { _toastEvents.tryEmit("Joined ${group.name}") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Unable to join group") }
        }
    }

    fun leavePublicGroup(group: HalaqahGroup) {
        viewModelScope.launch {
            repository.leavePublicGroup(group)
                .onSuccess { _toastEvents.tryEmit("Left ${group.name}") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Unable to leave group") }
        }
    }

    fun markLiveAttendance(liveClass: LiveClass) {
        viewModelScope.launch {
            repository.markLiveClassAttendance(liveClass)
                .onSuccess { _toastEvents.tryEmit("Attendance recorded for ${liveClass.title}") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not mark attendance") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun createStudyPlan(title: String, target: String, dailyMinutes: Long, totalDays: Long) {
        viewModelScope.launch {
            repository.createStudyPlan(title, target, dailyMinutes, totalDays)
                .onSuccess { _toastEvents.tryEmit("Study plan created.") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to create study plan.") }
        }
    }

    fun checkInStudyPlan(plan: StudyPlan) {
        viewModelScope.launch {
            repository.incrementStudyPlanDay(plan)
                .onSuccess { _toastEvents.tryEmit("Day logged for ${plan.title}!") }
        }
    }

    fun recordReferralShare(inviteeLabel: String = "WhatsApp Share") {
        viewModelScope.launch {
            val profile = userProfile.value
            repository.logReferralInvitation(
                referrerName = profile.displayName.ifBlank { "Student" },
                referralCode = profile.referralCode.ifBlank { "MAQRA-${currentUserId.take(6).uppercase()}" },
                inviteeLabel = inviteeLabel
            )
        }
    }
}
