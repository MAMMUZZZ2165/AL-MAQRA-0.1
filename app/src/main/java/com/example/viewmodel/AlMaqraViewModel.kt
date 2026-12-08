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
    val currentUserId: String,
    val currentUserEmail: String = ""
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

    val myStaffRole: StateFlow<StaffRoleRecord?> = repository.observeMyStaffRole(currentUserEmail, currentUserId)
        .safeState(null)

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

    val myFeedbacks: StateFlow<List<FeedbackEntry>> = repository.observeMyFeedbacks(currentUserId)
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

    val pushNotificationsEnabled: StateFlow<Boolean> = preferencesStore.pushNotificationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val dailyReminderEnabled: StateFlow<Boolean> = preferencesStore.dailyReminderEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val dailyReminderTime: StateFlow<Pair<Int, Int>> = preferencesStore.dailyReminderTimeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 6 to 30)

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfileExists()
            result.onSuccess { profile ->
                repository.recordLoginEvent(
                    displayName = profile.displayName,
                    email = currentUserEmail.ifBlank { profile.email },
                    role = profile.role
                )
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

    fun setPushNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setPushNotificationsEnabled(enabled)
            _toastEvents.tryEmit(if (enabled) "Push notifications enabled." else "Push notifications paused.")
        }
    }

    fun setDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesStore.setDailyReminder(enabled, hour, minute)
            val label = String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
            _toastEvents.tryEmit(
                if (enabled) "Daily Qur'an reminder scheduled for $label."
                else "Daily Qur'an reminder turned off."
            )
        }
    }

    fun completeMandatoryOnboarding(
        gender: String,
        whatsappNumber: String,
        onCompleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.completeMandatoryOnboarding(gender, whatsappNumber)
                .onSuccess {
                    _toastEvents.tryEmit("Profile verified! Welcome to AL MAQRA.")
                    onCompleted()
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.localizedMessage ?: "Please enter valid details.")
                }
        }
    }

    fun updateProfile(
        displayName: String,
        phone: String,
        language: AppLanguage,
        dailyGoalMinutes: Long,
        showProgressToGroup: Boolean,
        remindersEnabled: Boolean,
        country: String = userProfile.value.country,
        dateOfBirth: String = userProfile.value.dateOfBirth,
        gender: String = userProfile.value.gender
    ) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updatePersonalProfile(
                displayName = displayName,
                phone = phone,
                preferredLanguage = language.code,
                dailyGoalMinutes = dailyGoalMinutes,
                showProgressToGroup = showProgressToGroup,
                remindersEnabled = remindersEnabled,
                country = country,
                dateOfBirth = dateOfBirth,
                gender = gender,
                whatsappNumber = phone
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

    fun updateDailyGoal(unit: String, target: Long) {
        viewModelScope.launch {
            val label = if (unit.equals("pages", ignoreCase = true)) "pages" else "verses"
            repository.updateDailyGoal(unit, target)
                .onSuccess { _toastEvents.tryEmit("Daily goal set to $target $label/day.") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not save daily goal.") }
        }
    }

    fun updateKhatmTarget(targetDays: Long, applyAsDailyGoal: Boolean, preferredUnit: String = "pages") {
        viewModelScope.launch {
            repository.updateKhatmTarget(targetDays, applyAsDailyGoal, preferredUnit)
                .onSuccess {
                    val suffix = if (applyAsDailyGoal) " & daily goal synced." else "."
                    _toastEvents.tryEmit("Full Qur'an target set to $targetDays days$suffix")
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not save Khatm target.") }
        }
    }

    fun logRecitationProgress(
        addVerses: Long = 0L,
        addPages: Long = 0L,
        surahNumber: Int? = null,
        ayahNumber: Int? = null,
        surahName: String? = null,
        silent: Boolean = false
    ) {
        viewModelScope.launch {
            repository.recordQuranRecitationProgress(
                addVerses = addVerses,
                addPages = addPages,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahName = surahName
            ).onSuccess { khatmCompleted ->
                if (khatmCompleted) {
                    _toastEvents.tryEmit("MashaAllah! Full Qur'an Khatm completed!")
                } else if (!silent) {
                    val msg = when {
                        addPages > 0L -> "Logged +$addPages ${if (addPages == 1L) "page" else "pages"} toward your daily goal."
                        addVerses > 0L -> "Logged +$addVerses ${if (addVerses == 1L) "verse" else "verses"} toward your daily goal."
                        else -> "Progress updated."
                    }
                    _toastEvents.tryEmit(msg)
                }
            }.onFailure { err ->
                if (!silent) {
                    _toastEvents.tryEmit(err.localizedMessage ?: "Could not update recitation progress.")
                }
            }
        }
    }

    fun resetKhatmProgress(newTargetDays: Long? = null) {
        viewModelScope.launch {
            repository.resetKhatmProgress(newTargetDays)
                .onSuccess { _toastEvents.tryEmit("New Full Qur'an Khatm started. Bismillah!") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not reset Khatm.") }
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
        razorpayPaymentId: String,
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
                razorpayPaymentId = razorpayPaymentId,
                notes = notes
            ).onSuccess { (enrId, payId) ->
                _toastEvents.tryEmit(
                    if (razorpayPaymentId.isNotBlank()) "Razorpay payment recorded & enrollment submitted!"
                    else "Enrollment submitted! Confirm on WhatsApp to finalize."
                )
                onSubmitted(enrId, payId)
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Could not submit enrollment.")
            }
        }
    }

    fun updateMyEnrollment(
        enrollmentId: String,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        amountInr: Long,
        preferredTiming: String,
        currentLevel: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateMyEnrollment(
                enrollmentId = enrollmentId,
                studentName = studentName,
                studentPhone = studentPhone,
                feePlan = feePlan,
                amountInr = amountInr,
                preferredTiming = preferredTiming,
                currentLevel = currentLevel,
                notes = notes
            ).onSuccess {
                _toastEvents.tryEmit("Registration updated successfully.")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to update registration.")
            }
        }
    }

    fun deleteMyEnrollment(enrollmentId: String) {
        viewModelScope.launch {
            repository.deleteMyEnrollment(enrollmentId)
                .onSuccess { _toastEvents.tryEmit("Course registration deleted.") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Failed to delete registration.") }
        }
    }

    fun updateGroupProfile(
        groupId: String,
        name: String,
        arabicName: String,
        description: String,
        courseFocus: String,
        schedule: String,
        publicGroup: Boolean,
        avatarBase64: String,
        gender: String = "All"
    ) {
        viewModelScope.launch {
            repository.updateGroupProfile(
                groupId = groupId,
                name = name,
                arabicName = arabicName,
                description = description,
                courseFocus = courseFocus,
                schedule = schedule,
                publicGroup = publicGroup,
                avatarBase64 = avatarBase64,
                gender = gender
            ).onSuccess {
                _toastEvents.tryEmit("Group profile updated.")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to update group profile.")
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
                .onSuccess { _toastEvents.tryEmit("Exited ${group.name}") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Unable to exit group") }
        }
    }

    fun observeGroupMessages(groupId: String): kotlinx.coroutines.flow.Flow<List<GroupMessage>> =
        repository.observeGroupMessages(groupId, currentUserId)
            .catch { emit(emptyList()) }

    fun sendGroupTextMessage(groupId: String, text: String) {
        viewModelScope.launch {
            val profile = userProfile.value
            val senderName = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Member" } }
            repository.sendGroupTextMessage(
                groupId = groupId,
                senderName = senderName,
                senderRole = profile.role.ifBlank { "student" },
                text = text
            ).onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not send message") }
        }
    }

    fun sendGroupVoiceMessage(groupId: String, audioBase64: String, durationSeconds: Long) {
        viewModelScope.launch {
            val profile = userProfile.value
            val senderName = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Member" } }
            repository.sendGroupVoiceMessage(
                groupId = groupId,
                senderName = senderName,
                senderRole = profile.role.ifBlank { "student" },
                audioBase64 = audioBase64,
                durationSeconds = durationSeconds
            ).onSuccess {
                _toastEvents.tryEmit("Voice message sent (${durationSeconds}s)")
            }.onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not send voice note") }
        }
    }

    fun deleteGroupMessage(groupId: String, messageId: String) {
        viewModelScope.launch {
            repository.deleteGroupMessage(groupId, messageId)
                .onSuccess { _toastEvents.tryEmit("Message deleted") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun markLiveAttendance(liveClass: LiveClass) {
        viewModelScope.launch {
            repository.markLiveClassAttendance(liveClass)
                .onSuccess { _toastEvents.tryEmit("Attendance recorded for ${liveClass.title}") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not mark attendance") }
        }
    }

    fun observeClassAttendanceLogs(liveClassId: String): kotlinx.coroutines.flow.Flow<List<ClassAttendanceLog>> =
        repository.observeClassAttendanceLogs(liveClassId, currentUserId)
            .catch { emit(emptyList()) }

    fun observeClassMessages(liveClassId: String): kotlinx.coroutines.flow.Flow<List<LiveClassMessage>> =
        repository.observeClassMessages(liveClassId, currentUserId)
            .catch { emit(emptyList()) }

    fun joinAudioMeetingRoom(
        liveClass: LiveClass,
        onJoined: (logId: String, joinedAtMillis: Long) -> Unit
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val name = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Participant" } }
            repository.joinAudioMeetingRoom(
                liveClass = liveClass,
                userName = name,
                userEmail = currentUserEmail.ifBlank { profile.email },
                role = profile.role.ifBlank { "student" }
            ).onSuccess { (logId, joinedAtMillis) ->
                _toastEvents.tryEmit("Joined ${liveClass.title} • Auto-attendance recorded")
                onJoined(logId, joinedAtMillis)
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Joined room (local session)")
                onJoined("", System.currentTimeMillis())
            }
        }
    }

    fun leaveAudioMeetingRoom(liveClassId: String, logId: String, joinedAtMillis: Long) {
        viewModelScope.launch {
            repository.leaveAudioMeetingRoom(liveClassId, logId, joinedAtMillis)
                .onSuccess { _toastEvents.tryEmit("Left class • Leave time & duration saved") }
        }
    }

    fun sendClassTextMessage(liveClassId: String, text: String) {
        viewModelScope.launch {
            val profile = userProfile.value
            val name = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Participant" } }
            repository.sendClassTextMessage(
                liveClassId = liveClassId,
                senderName = name,
                senderRole = profile.role.ifBlank { "student" },
                text = text
            ).onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not send message") }
        }
    }

    fun sendClassVoiceMessage(liveClassId: String, audioBase64: String, durationSeconds: Long) {
        viewModelScope.launch {
            val profile = userProfile.value
            val name = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Participant" } }
            repository.sendClassVoiceMessage(
                liveClassId = liveClassId,
                senderName = name,
                senderRole = profile.role.ifBlank { "student" },
                audioBase64 = audioBase64,
                durationSeconds = durationSeconds
            ).onSuccess {
                _toastEvents.tryEmit("Mic audio shared (${durationSeconds}s)")
            }.onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Could not share mic audio") }
        }
    }

    fun deleteClassMessage(liveClassId: String, messageId: String) {
        viewModelScope.launch {
            repository.deleteClassMessage(liveClassId, messageId)
                .onSuccess { _toastEvents.tryEmit("Message deleted") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            repository.deleteNotification(id)
                .onSuccess { _toastEvents.tryEmit("Notification cleared.") }
        }
    }

    fun clearAllNotifications() {
        val ids = notifications.value.map { it.id }.filter { it.isNotBlank() }
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.clearNotifications(ids)
                .onSuccess { count ->
                    if (count > 0) _toastEvents.tryEmit("Cleared $count notification(s).")
                }
        }
    }

    fun purgeExpiredNotifications(ttlMillis: Long = 60_000L) {
        val now = System.currentTimeMillis()
        val expiredIds = notifications.value.filter { item ->
            val createdMs = item.createdAt?.toDate()?.time ?: return@filter false
            (now - createdMs) >= ttlMillis
        }.map { it.id }.filter { it.isNotBlank() }
        if (expiredIds.isEmpty()) return
        viewModelScope.launch {
            repository.clearNotifications(expiredIds)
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

    fun submitFeedback(
        rating: Int,
        category: String,
        message: String,
        onSubmitted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val safeName = profile.displayName.ifBlank { currentUserEmail.substringBefore("@").ifBlank { "Student" } }
            val safeEmail = currentUserEmail.ifBlank { profile.email }
            repository.submitFeedback(
                studentName = safeName,
                studentEmail = safeEmail,
                rating = rating,
                category = category,
                message = message
            ).onSuccess {
                _toastEvents.tryEmit("JazakAllah Khair! Your feedback has been sent to the AL MAQRA Admin.")
                onSubmitted()
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to send feedback.")
            }
        }
    }
}
