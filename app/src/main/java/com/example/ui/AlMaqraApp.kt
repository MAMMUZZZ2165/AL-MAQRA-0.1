package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AlMaqraNotificationManager
import com.example.core.ExternalIntents
import com.example.core.NetworkMonitor
import com.example.core.PreferencesStore
import com.example.core.authStateFlow
import com.example.core.signOutUser
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.LiveClass
import com.example.data.quran.QuranRepository
import com.example.data.repository.AdminRepository
import com.example.data.repository.AiTajweedRepository
import com.example.data.repository.AlMaqraRepository
import com.example.data.repository.SelfLearningAiRepository
import com.example.ui.components.AlMaqraCrestLogo
import com.example.ui.components.AnimatedNotificationsPopup
import com.example.ui.components.AnimatedOfficialWhatsAppJoinPopup
import com.example.ui.components.AnimatedWhatsAppAssistantPopup
import com.example.ui.components.CinematicAlMaqraBackground
import com.example.ui.components.GlassCircularIconButton
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipAnchor
import com.example.ui.components.GlassTooltipPlacement
import com.example.ui.components.LocalPrimaryTooltipTour
import com.example.ui.components.MandatoryOnboardingModal
import com.example.ui.components.PrimaryTooltipIds
import com.example.ui.components.PrimaryTooltipTourState
import com.example.ui.components.UserAvatar
import com.example.ui.components.glassDropShadow
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiMentorScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.FeedbackScreen
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveClassesScreen
import com.example.ui.screens.LiveMeetingRoomScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSubSection
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SelfLearningScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.theme.AlMaqraTheme
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldDepthMid
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassBottom
import com.example.ui.theme.SmokedGlassElevatedTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.StatusErrorText
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AiMentorViewModel
import com.example.viewmodel.AlMaqraViewModel
import com.example.viewmodel.QuranViewModel
import com.example.viewmodel.SelfLearningViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private enum class SecondaryDestination {
    NONE,
    QURAN,
    SELF_LEARNING,
    AI_MENTOR,
    LIVE_CLASSES,
    PROGRESS,
    FEEDBACK,
    STUDENT_DASHBOARD,
    ADMIN,
    HOD,
    TEACHER
}

@Composable
fun AlMaqraApp() {
    val context = LocalContext.current.applicationContext
    val auth = remember(context) {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { Firebase.auth }.getOrNull()
        } else {
            null
        }
    }
    val currentUser by remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
        .collectAsStateWithLifecycle(initialValue = auth?.currentUser)

    val preferencesStore = remember(context) { PreferencesStore(context) }
    val persistedLanguage by preferencesStore.languageFlow
        .collectAsStateWithLifecycle(initialValue = AppLanguage.EN)

    var showSplash by remember { mutableStateOf(true) }

    val layoutDirection = if (persistedLanguage.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = remember(persistedLanguage) { stringsFor(persistedLanguage) }

    CompositionLocalProvider(
        LocalAppLanguage provides persistedLanguage,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        AlMaqraTheme {
            Crossfade(
                targetState = showSplash,
                animationSpec = tween(durationMillis = 360),
                label = "splash_to_app_crossfade"
            ) { splashVisible ->
                if (splashVisible) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    val user = currentUser
                    if (user == null) {
                        AuthWelcomeScreen(onAuthSuccess = {})
                    } else {
                        key(user.uid) {
                            AuthenticatedAlMaqraShell(
                                user = user,
                                preferencesStore = preferencesStore
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAlMaqraShell(
    user: FirebaseUser,
    preferencesStore: PreferencesStore
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val repository = remember(user.uid) { AlMaqraRepository(appContext) }
    val adminRepository = remember(user.uid) { AdminRepository(repository.db) }
    val aiRepository = remember(user.uid) { AiTajweedRepository(repository.db) }
    val selfLearningAiRepository = remember(user.uid) { SelfLearningAiRepository() }
    val quranRepository = remember(appContext) { QuranRepository(appContext) }
    val networkMonitor = remember(appContext) { NetworkMonitor(appContext) }

    val mainViewModel: AlMaqraViewModel = viewModel(
        key = "main_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AlMaqraViewModel(
                    repository = repository,
                    adminRepository = adminRepository,
                    preferencesStore = preferencesStore,
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty()
                ) as T
        }
    )

    val quranViewModel: QuranViewModel = viewModel(
        key = "quran_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                QuranViewModel(
                    quranRepository = quranRepository,
                    alMaqraRepository = repository,
                    networkMonitor = networkMonitor,
                    preferencesStore = preferencesStore,
                    currentUserId = user.uid
                ) as T
        }
    )

    val aiViewModel: AiMentorViewModel = viewModel(
        key = "ai_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AiMentorViewModel(aiRepository, user.uid) as T
        }
    )

    val selfLearningViewModel: SelfLearningViewModel = viewModel(
        key = "self_learning_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SelfLearningViewModel(selfLearningAiRepository) as T
        }
    )

    val isBootstrapping by mainViewModel.isBootstrapping.collectAsStateWithLifecycle()
    val profile by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val myStaffRole by mainViewModel.myStaffRole.collectAsStateWithLifecycle()
    val courses by mainViewModel.courses.collectAsStateWithLifecycle()
    val myGroups by mainViewModel.myGroups.collectAsStateWithLifecycle()
    val publicGroups by mainViewModel.publicGroups.collectAsStateWithLifecycle()
    val enrollments by mainViewModel.enrollments.collectAsStateWithLifecycle()
    val payments by mainViewModel.payments.collectAsStateWithLifecycle()
    val liveClasses by mainViewModel.liveClasses.collectAsStateWithLifecycle()
    val juzProgress by mainViewModel.juzProgressList.collectAsStateWithLifecycle()
    val bookmarks by mainViewModel.bookmarks.collectAsStateWithLifecycle()
    val studyPlans by mainViewModel.studyPlans.collectAsStateWithLifecycle()
    val assessments by mainViewModel.assessments.collectAsStateWithLifecycle()
    val certificates by mainViewModel.certificates.collectAsStateWithLifecycle()
    val notifications by mainViewModel.notifications.collectAsStateWithLifecycle()
    val invitations by mainViewModel.invitations.collectAsStateWithLifecycle()
    val myFeedbacks by mainViewModel.myFeedbacks.collectAsStateWithLifecycle()
    val academyConfig by mainViewModel.academyConfig.collectAsStateWithLifecycle()
    val resolvedOfficialWaGroupUrl = remember(academyConfig.whatsappChannelUrl) {
        ExternalIntents.resolveOfficialWhatsAppGroupUrl(academyConfig.whatsappChannelUrl)
    }
    val hasSeenOfficialWaPopup: Boolean? by remember(user.uid) {
        preferencesStore.hasSeenOfficialWhatsAppPopupFlow(user.uid)
    }.collectAsStateWithLifecycle(initialValue = null)
    val hasCompletedTooltips: Boolean? by remember(user.uid) {
        preferencesStore.hasCompletedActionTooltipsFlow(user.uid)
    }.collectAsStateWithLifecycle(initialValue = null)
    val arabicFontScale by mainViewModel.arabicFontScale.collectAsStateWithLifecycle()
    val pushNotificationsEnabled by mainViewModel.pushNotificationsEnabled.collectAsStateWithLifecycle()
    val dailyReminderEnabled by mainViewModel.dailyReminderEnabled.collectAsStateWithLifecycle()
    val dailyReminderTime by mainViewModel.dailyReminderTime.collectAsStateWithLifecycle()

    val isDeviceOnline by quranViewModel.isDeviceOnline.collectAsStateWithLifecycle()
    val manualOfflineMode by quranViewModel.manualOfflineMode.collectAsStateWithLifecycle()
    val isEffectiveOffline by quranViewModel.isEffectiveOffline.collectAsStateWithLifecycle()
    val cachedSurahNumbers by quranViewModel.cachedSurahNumbers.collectAsStateWithLifecycle()
    val cachedAyahCount by quranViewModel.cachedAyahCount.collectAsStateWithLifecycle()

    // Mirror cloud reading & Juz progress into Room DB for offline availability
    LaunchedEffect(profile, juzProgress, isDeviceOnline) {
        if (isDeviceOnline && profile.userId.isNotBlank()) {
            quranViewModel.mirrorCloudProgressToRoom(profile, juzProgress)
        }
    }

    // Dispatch real Android system notifications when new unread academy notifications arrive
    var initializedNotificationIds by remember(user.uid) { mutableStateOf(false) }
    val dispatchedNotificationIds = remember(user.uid) { mutableSetOf<String>() }
    LaunchedEffect(notifications, pushNotificationsEnabled) {
        if (!initializedNotificationIds) {
            notifications.forEach { dispatchedNotificationIds.add(it.id) }
            if (notifications.isNotEmpty()) initializedNotificationIds = true
        } else if (pushNotificationsEnabled) {
            notifications.filter { !it.read && !dispatchedNotificationIds.contains(it.id) }.forEach { notif ->
                dispatchedNotificationIds.add(notif.id)
                AlMaqraNotificationManager.showNotification(
                    context = appContext,
                    notificationId = notif.id.hashCode(),
                    title = notif.title,
                    body = notif.body,
                    channelId = if (notif.category == "group") AlMaqraNotificationManager.CHANNEL_GROUPS else AlMaqraNotificationManager.CHANNEL_CLASSES
                )
            }
        }
    }

    // Auto-delete user notifications after 1 minute (60 seconds)
    LaunchedEffect(user.uid, notifications.size) {
        if (notifications.isNotEmpty()) {
            while (true) {
                mainViewModel.purgeExpiredNotifications(ttlMillis = 60_000L)
                delay(10_000L)
            }
        }
    }

    // Dual-Role Permission Resolution (supports 2 simultaneous roles per email!)
    val isPrimaryAdmin = remember(user.email, user.isEmailVerified) {
        user.email.equals(AcademyCatalogDefaults.OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }
    val isCoAdmin = remember(myStaffRole) {
        myStaffRole?.active == true && myStaffRole?.hasRole("co_admin") == true
    }
    val isAdmin = remember(isPrimaryAdmin, isCoAdmin, profile.role) {
        isPrimaryAdmin || isCoAdmin || profile.role == "admin"
    }
    val isHod = remember(myStaffRole) {
        myStaffRole?.active == true && myStaffRole?.hasRole("hod") == true
    }
    val isTeacher = remember(myStaffRole) {
        myStaffRole?.active == true && myStaffRole?.hasRole("teacher") == true
    }
    val canManageAcademic = isAdmin || isHod
    val isStaffMember = canManageAcademic || isTeacher

    val roleBadgeLabel = remember(isPrimaryAdmin, myStaffRole, isAdmin) {
        when {
            isPrimaryAdmin -> "Primary Admin"
            myStaffRole?.active == true -> myStaffRole!!.displayRoleLabel()
            isAdmin -> "Admin"
            else -> "Student Dashboard"
        }
    }

    val adminViewModel: AdminViewModel? = if (isStaffMember) {
        viewModel(
            key = "admin_${user.uid}",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AdminViewModel(adminRepository) as T
            }
        )
    } else null

    val adminAllUsers = adminViewModel?.allUsers?.collectAsStateWithLifecycle()?.value ?: emptyList()

    LaunchedEffect(Unit) {
        mainViewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(adminViewModel) {
        adminViewModel?.events?.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // WhatsApp-style horizontal swipe pager across Home (0), Classes (1), Courses (2), Profile (3)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    var secondaryDestination by remember { mutableStateOf(SecondaryDestination.NONE) }
    var activeMeetingClass by remember { mutableStateOf<LiveClass?>(null) }
    var pendingSurahToOpen by remember { mutableStateOf<Int?>(null) }
    var pendingProfileSubSection by remember { mutableStateOf(ProfileSubSection.NONE) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showNotificationsPopup by remember { mutableStateOf(false) }
    var showWhatsAppPopup by remember { mutableStateOf(false) }
    var showOfficialWhatsAppJoinPopup by remember { mutableStateOf(false) }
    var comingSoonModal by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isSavingOnboarding by remember { mutableStateOf(false) }
    var activeTourStepIndex by remember(user.uid) { mutableStateOf(-1) }
    var forcedTopTooltipId by remember { mutableStateOf<String?>(null) }

    // Mandatory post-login onboarding modal: requires Gender + WhatsApp Number + Official WhatsApp Group join button
    val needsMandatoryOnboarding = !isBootstrapping &&
        profile.userId.isNotBlank() &&
        (!profile.onboardingCompleted || profile.gender.isBlank() || (profile.whatsappNumber.isBlank() && profile.phone.isBlank()))

    // Strictly ONE-TIME post-login Official AL MAQRA WhatsApp Group Join Popup per account
    LaunchedEffect(user.uid, isBootstrapping, needsMandatoryOnboarding, hasSeenOfficialWaPopup, profile.userId) {
        if (hasSeenOfficialWaPopup == false && !isBootstrapping && !needsMandatoryOnboarding && profile.userId.isNotBlank()) {
            delay(650L)
            preferencesStore.markOfficialWhatsAppPopupSeen(user.uid)
            showOfficialWhatsAppJoinPopup = true
        }
    }

    // Subtle, non-blocking guided tooltips for new users after onboarding & initial popup finish
    LaunchedEffect(
        user.uid,
        isBootstrapping,
        needsMandatoryOnboarding,
        showOfficialWhatsAppJoinPopup,
        hasSeenOfficialWaPopup,
        hasCompletedTooltips,
        pagerState.currentPage,
        secondaryDestination
    ) {
        if (
            hasCompletedTooltips == false &&
            hasSeenOfficialWaPopup == true &&
            !isBootstrapping &&
            !needsMandatoryOnboarding &&
            !showOfficialWhatsAppJoinPopup &&
            pagerState.currentPage == 0 &&
            secondaryDestination == SecondaryDestination.NONE &&
            activeTourStepIndex == -1
        ) {
            delay(900L)
            activeTourStepIndex = 0
        }
    }

    fun finishTooltipTour() {
        activeTourStepIndex = -1
        scope.launch { preferencesStore.setActionTooltipsCompleted(user.uid, true) }
    }

    fun advanceTooltipTour() {
        val next = activeTourStepIndex + 1
        if (next >= PrimaryTooltipIds.orderedTourSteps.size) {
            finishTooltipTour()
        } else {
            activeTourStepIndex = next
        }
    }

    fun startTooltipTourReplay() {
        secondaryDestination = SecondaryDestination.NONE
        scope.launch {
            if (pagerState.currentPage != 0) {
                pagerState.animateScrollToPage(0)
            }
            delay(280L)
            activeTourStepIndex = 0
        }
    }

    val tooltipTourState = PrimaryTooltipTourState(
        activeTooltipId = if (
            secondaryDestination == SecondaryDestination.NONE &&
            pagerState.currentPage == 0 &&
            !drawerState.isOpen &&
            !showNotificationsPopup &&
            !showWhatsAppPopup &&
            !showOfficialWhatsAppJoinPopup &&
            activeTourStepIndex in PrimaryTooltipIds.orderedTourSteps.indices
        ) {
            PrimaryTooltipIds.orderedTourSteps[activeTourStepIndex]
        } else null,
        stepIndex = activeTourStepIndex.coerceAtLeast(0),
        totalSteps = PrimaryTooltipIds.orderedTourSteps.size,
        onNext = { advanceTooltipTour() },
        onSkipAll = { finishTooltipTour() },
        onTargetInteracted = { id ->
            if (activeTourStepIndex in PrimaryTooltipIds.orderedTourSteps.indices &&
                PrimaryTooltipIds.orderedTourSteps[activeTourStepIndex] == id
            ) {
                advanceTooltipTour()
            }
        }
    )

    if (needsMandatoryOnboarding) {
        MandatoryOnboardingModal(
            displayName = profile.displayName.ifBlank { profile.email.substringBefore("@").ifBlank { "Student" } },
            initialGender = profile.gender,
            initialWhatsapp = profile.whatsappNumber.ifBlank { profile.phone },
            whatsappChannelUrl = resolvedOfficialWaGroupUrl,
            onSubmit = { selectedGender, waNum ->
                if (!isSavingOnboarding) {
                    isSavingOnboarding = true
                    mainViewModel.completeMandatoryOnboarding(selectedGender, waNum) {
                        isSavingOnboarding = false
                    }
                }
            }
        )
    }

    comingSoonModal?.let { (modalTitle, modalBody) ->
        AlertDialog(
            onDismissRequest = { comingSoonModal = null },
            containerColor = SmokedSheetSurface,
            title = { Text(modalTitle, color = OnGlassInk, fontWeight = FontWeight.Bold) },
            text = { Text(modalBody, color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = { comingSoonModal = null },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val unreadNotificationsCount = remember(notifications) { notifications.count { !it.read } }

    fun navigateToPrimaryTab(index: Int) {
        secondaryDestination = SecondaryDestination.NONE
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    if (activeMeetingClass == null) {
        if (secondaryDestination != SecondaryDestination.NONE) {
            BackHandler { secondaryDestination = SecondaryDestination.NONE }
        } else if (pagerState.currentPage != 0) {
            BackHandler { scope.launch { pagerState.animateScrollToPage(0) } }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = SmokedSheetSurface,
            title = { Text(strings.logoutConfirmTitle, color = OnGlassInk, fontWeight = FontWeight.Bold) },
            text = { Text(strings.logoutConfirmBody, color = OnGlassInkMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        signOutUser(credentialManager, scope)
                    }
                ) {
                    Text(strings.drawerLogout, color = StatusErrorText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(strings.cancel, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showNotificationsPopup) {
        AnimatedNotificationsPopup(
            notifications = notifications,
            onMarkRead = { mainViewModel.markNotificationRead(it) },
            onDeleteNotification = { mainViewModel.deleteNotification(it) },
            onClearAllNotifications = { mainViewModel.clearAllNotifications() },
            onDismiss = { showNotificationsPopup = false }
        )
    }

    if (showWhatsAppPopup) {
        AnimatedWhatsAppAssistantPopup(
            studentName = profile.displayName.ifBlank { user.displayName ?: "Student" },
            whatsappNumber = academyConfig.whatsappNumber,
            whatsappChannelUrl = resolvedOfficialWaGroupUrl,
            onDismiss = { showWhatsAppPopup = false }
        )
    }

    if (showOfficialWhatsAppJoinPopup && !needsMandatoryOnboarding) {
        AnimatedOfficialWhatsAppJoinPopup(
            studentName = profile.displayName.ifBlank { user.displayName ?: "Learner" },
            whatsappGroupUrl = resolvedOfficialWaGroupUrl,
            onDismiss = {
                showOfficialWhatsAppJoinPopup = false
                scope.launch { preferencesStore.markOfficialWhatsAppPopupSeen(user.uid) }
            }
        )
    }

    fun openProfileSub(sub: ProfileSubSection) {
        pendingProfileSubSection = sub
        navigateToPrimaryTab(3)
    }

    fun navigateFromDrawer(target: () -> Unit) {
        scope.launch { drawerState.close() }
        target()
    }

    // Live Google Meet Session Hub (Permanent Host maqra.official26@gmail.com + Auto-Attendance + Join/Left Time)
    if (activeMeetingClass != null) {
        val currentMeeting = liveClasses.firstOrNull { it.id == activeMeetingClass!!.id } ?: activeMeetingClass!!
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    LiveMeetingRoomScreen(
                        liveClass = currentMeeting,
                        currentUserId = user.uid,
                        canModerate = isStaffMember,
                        observeAttendanceLogs = { classId -> mainViewModel.observeClassAttendanceLogs(classId) },
                        observeMessages = { classId -> mainViewModel.observeClassMessages(classId) },
                        onJoinRoom = { lc, onJoined -> mainViewModel.joinAudioMeetingRoom(lc, onJoined) },
                        onLeaveRoom = { classId, logId, joinedAt -> mainViewModel.leaveAudioMeetingRoom(classId, logId, joinedAt) },
                        onSendTextMessage = { classId, txt -> mainViewModel.sendClassTextMessage(classId, txt) },
                        onSendVoiceMessage = { classId, b64, dur -> mainViewModel.sendClassVoiceMessage(classId, b64, dur) },
                        onDeleteMessage = { classId, msgId -> mainViewModel.deleteClassMessage(classId, msgId) },
                        onSaveMeetLink = adminViewModel?.let { avm ->
                            { classId, cleanLink -> avm.updateLiveClassMeetLink(classId, cleanLink) }
                        },
                        onExitScreen = { activeMeetingClass = null }
                    )
                }
            }
        }
        return
    }

    // Dedicated Full-Screen Holy Qur'an Page (Completely hides main bottom nav bar & main top bar)
    if (secondaryDestination == SecondaryDestination.QURAN) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    QuranScreen(
                        quranViewModel = quranViewModel,
                        profile = profile,
                        bookmarks = bookmarks,
                        arabicFontScale = arabicFontScale,
                        onArabicFontScaleChange = { mainViewModel.updateArabicFontScale(it) },
                        initialSurahToOpen = pendingSurahToOpen,
                        onConsumedInitialSurah = { pendingSurahToOpen = null },
                        quranEnabled = academyConfig.quranEnabled,
                        isAdmin = isAdmin,
                        onBack = { secondaryDestination = SecondaryDestination.NONE },
                        onUpdateDailyGoal = { unit, target -> mainViewModel.updateDailyGoal(unit, target) },
                        onUpdateKhatmTarget = { days, applyDaily, unit -> mainViewModel.updateKhatmTarget(days, applyDaily, unit) },
                        onLogRecitationProgress = { verses, pages -> mainViewModel.logRecitationProgress(addVerses = verses, addPages = pages) },
                        onResetKhatmProgress = { days -> mainViewModel.resetKhatmProgress(days) },
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                    )
                }
            }
        }
        return
    }

    // Dedicated Student Dashboard (separated from Personal Info Profile page)
    if (secondaryDestination == SecondaryDestination.STUDENT_DASHBOARD) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    StudentDashboardScreen(
                        profile = profile,
                        enrollments = enrollments,
                        myGroups = myGroups,
                        payments = payments,
                        liveClasses = liveClasses,
                        juzList = juzProgress,
                        assessments = assessments,
                        certificates = certificates,
                        notifications = notifications,
                        studyPlans = studyPlans,
                        invitations = invitations,
                        academyConfig = academyConfig,
                        onOpenCourses = { navigateToPrimaryTab(2) },
                        onOpenClasses = { navigateToPrimaryTab(1) },
                        onOpenProgressEditor = { secondaryDestination = SecondaryDestination.PROGRESS },
                        onJoinLiveClass = { lc -> activeMeetingClass = lc },
                        onCreateStudyPlan = { t, desc, mins, days -> mainViewModel.createStudyPlan(t, desc, mins, days) },
                        onCheckInStudyPlan = { mainViewModel.checkInStudyPlan(it) },
                        onMarkNotificationRead = { mainViewModel.markNotificationRead(it) },
                        onRecordReferralShare = { mainViewModel.recordReferralShare() },
                        pushNotificationsEnabled = pushNotificationsEnabled,
                        dailyReminderEnabled = dailyReminderEnabled,
                        dailyReminderTime = dailyReminderTime,
                        onTogglePushNotifications = { mainViewModel.setPushNotificationsEnabled(it) },
                        onUpdateDailyReminder = { enabled, hour, min ->
                            mainViewModel.setDailyReminder(enabled, hour, min)
                        },
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onBack = { secondaryDestination = SecondaryDestination.NONE }
                    )
                }
            }
        }
        return
    }

    // Admin Dashboard
    if (secondaryDestination == SecondaryDestination.ADMIN && isAdmin && adminViewModel != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    AdminDashboardScreen(
                        adminViewModel = adminViewModel,
                        academyConfig = academyConfig,
                        isPrimaryAdmin = isPrimaryAdmin,
                        isAdmin = true,
                        isHod = isHod,
                        dashboardMode = "admin",
                        onJoinAudioRoom = { lc -> activeMeetingClass = lc },
                        onBack = { secondaryDestination = SecondaryDestination.NONE }
                    )
                }
            }
        }
        return
    }

    // HOD Dashboard (distinct view for HOD or dual-role Admin+HOD / HOD+Teacher)
    if (secondaryDestination == SecondaryDestination.HOD && canManageAcademic && adminViewModel != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    AdminDashboardScreen(
                        adminViewModel = adminViewModel,
                        academyConfig = academyConfig,
                        isPrimaryAdmin = isPrimaryAdmin,
                        isAdmin = isAdmin,
                        isHod = true,
                        dashboardMode = "hod",
                        onJoinAudioRoom = { lc -> activeMeetingClass = lc },
                        onBack = { secondaryDestination = SecondaryDestination.NONE }
                    )
                }
            }
        }
        return
    }

    // Teacher Dashboard
    if (secondaryDestination == SecondaryDestination.TEACHER && isStaffMember && adminViewModel != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    TeacherDashboardScreen(
                        teacherProfile = profile,
                        adminViewModel = adminViewModel,
                        onJoinAudioRoom = { lc -> activeMeetingClass = lc },
                        onBack = { secondaryDestination = SecondaryDestination.NONE }
                    )
                }
            }
        }
        return
    }

    val primaryTabs = listOf(
        Triple(0, strings.navHome, Icons.Outlined.Home),
        Triple(1, strings.navGroups, Icons.Outlined.Groups),
        Triple(2, strings.navCourses, Icons.Outlined.School),
        Triple(3, strings.navProfile, Icons.Outlined.Person)
    )

    val topTitle = when (secondaryDestination) {
        SecondaryDestination.QURAN -> strings.holyQuran
        SecondaryDestination.SELF_LEARNING -> "Self-Learning"
        SecondaryDestination.AI_MENTOR -> strings.aiTajweedMentor
        SecondaryDestination.LIVE_CLASSES -> strings.liveClasses
        SecondaryDestination.PROGRESS -> "Statistics"
        SecondaryDestination.FEEDBACK -> "Feedback"
        SecondaryDestination.STUDENT_DASHBOARD -> strings.studentDashboard
        SecondaryDestination.ADMIN -> strings.drawerAdminPanel
        SecondaryDestination.HOD -> "HOD Dashboard"
        SecondaryDestination.TEACHER -> "Teacher Dashboard"
        SecondaryDestination.NONE -> when (pagerState.currentPage) {
            0 -> strings.navHome
            1 -> strings.navGroups
            2 -> strings.navCourses
            else -> strings.navProfile
        }
    }

    val isDrawerActive = drawerState.isOpen || drawerState.targetValue == DrawerValue.Open
    var isGroupChatOpen by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage, secondaryDestination) {
        if (pagerState.currentPage != 1 || secondaryDestination != SecondaryDestination.NONE) {
            isGroupChatOpen = false
        }
    }

    CompositionLocalProvider(LocalPrimaryTooltipTour provides tooltipTourState) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        scrimColor = DarkEmerald.copy(alpha = 0.62f),
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DarkEmerald,
                modifier = Modifier.width(316.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkEmerald)
                ) {
                CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize(), darkHero = true)
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    // Rich Dark Emerald -> Olive Green Islamic Glass Profile Header Canopy
                    val drawerDisplayName = profile.displayName.ifBlank { user.displayName ?: "AL MAQRA Learner" }
                    val drawerEmail = profile.email.ifBlank { user.email.orEmpty() }
                    val drawerPhotoUrl = profile.photoUrl.ifBlank { user.photoUrl?.toString().orEmpty() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DarkEmerald, EmeraldDepthMid, OliveGreen)
                                )
                            )
                            .clickable { navigateFromDrawer { navigateToPrimaryTab(3) } }
                            .testTag("drawer_profile_header")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CreamBeige.copy(alpha = 0.22f),
                                border = BorderStroke(1.5.dp, GlassBorderSpecular),
                                modifier = Modifier.size(86.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    UserAvatar(
                                        name = drawerDisplayName,
                                        photoUrl = drawerPhotoUrl,
                                        size = 78.dp
                                    )
                                }
                            }
                            Text(
                                text = drawerDisplayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = OnDarkCream,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (drawerEmail.isNotBlank()) {
                                Text(
                                    text = drawerEmail,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnDarkCreamMuted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CreamBeige.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, GlassBorderCream)
                            ) {
                                Text(
                                    text = strings.viewProfile,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnDarkCream,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Learning",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnGlassInkMuted,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
                        )

                        DrawerActionCard(
                            icon = Icons.Rounded.VideoCall,
                            label = strings.liveClasses,
                            testTag = "drawer_live_classes",
                            onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.LIVE_CLASSES } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.AutoAwesome,
                            label = strings.aiAssistantShort,
                            testTag = "drawer_ai_assistant",
                            onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.AI_MENTOR } }
                        )
                        DrawerActionCard(
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            label = "WhatsApp Assistant • ${academyConfig.whatsappNumber}",
                            showChevron = false,
                            testTag = "drawer_whatsapp_support",
                            onClick = {
                                navigateFromDrawer { showWhatsAppPopup = true }
                            }
                        )

                        HorizontalDivider(
                            color = ParchmentBorder,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // Holy Qur'an — Coming Soon (Side Panel Only, No Data Shown)
                        DrawerActionCard(
                            icon = Icons.Rounded.AutoStories,
                            label = "Holy Qur'an",
                            topRightBadge = "Coming Soon",
                            testTag = "drawer_quran_coming_soon",
                            onClick = {
                                navigateFromDrawer {
                                    comingSoonModal = "Holy Qur'an — Coming Soon" to
                                        "The Holy Qur'an reading experience is coming soon to AL MAQRA. Stay tuned for the upcoming release!"
                                }
                            }
                        )

                        // Dedicated Mishary Rashid Offline Qur'an MP3 Audio Player (Side Panel Only)
                        val canAccessQuranAudio = isAdmin || academyConfig.quranEnabled
                        DrawerActionCard(
                            icon = Icons.Rounded.RecordVoiceOver,
                            label = "Mishary Qur'an MP3 Audio",
                            topRightBadge = when {
                                academyConfig.quranEnabled -> "Offline MP3"
                                isAdmin -> "Admin Only"
                                else -> "Disabled"
                            },
                            dimmed = !canAccessQuranAudio,
                            testTag = "drawer_holy_quran",
                            onClick = {
                                navigateFromDrawer {
                                    if (canAccessQuranAudio) secondaryDestination = SecondaryDestination.QURAN
                                    else comingSoonModal = "Audio Player Unavailable" to
                                        "Mishary Rashid Offline Qur'an Audio is currently turned off by the AL MAQRA Admin."
                                }
                            }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.Groups,
                            label = strings.navGroups,
                            testTag = "drawer_classes",
                            onClick = { navigateFromDrawer { navigateToPrimaryTab(1) } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.School,
                            label = strings.navCourses,
                            testTag = "drawer_courses",
                            onClick = { navigateFromDrawer { navigateToPrimaryTab(2) } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.Folder,
                            label = strings.drawerStudyPlans,
                            testTag = "drawer_study_plans",
                            onClick = { navigateFromDrawer { openProfileSub(ProfileSubSection.STUDY_PLANS) } }
                        )
                        DrawerActionCard(
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            label = strings.drawerMessages,
                            testTag = "drawer_messages",
                            onClick = { navigateFromDrawer { showNotificationsPopup = true } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.Star,
                            label = strings.progress,
                            testTag = "drawer_progress",
                            onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.PROGRESS } }
                        )

                        // Dashboards Section (Admin / HOD / Teacher / Student)
                        HorizontalDivider(
                            color = ParchmentBorder,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Text(
                            text = "Dashboards",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnGlassInkMuted,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
                        )
                        if (isAdmin) {
                            DrawerActionCard(
                                icon = Icons.Rounded.AdminPanelSettings,
                                label = strings.drawerAdminPanel,
                                topRightBadge = "Admin",
                                testTag = "drawer_admin_dashboard",
                                onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.ADMIN } }
                            )
                        }
                        if (isHod || isAdmin) {
                            DrawerActionCard(
                                icon = Icons.Rounded.Groups,
                                label = "HOD Dashboard",
                                topRightBadge = if (isHod) "HOD" else null,
                                testTag = "drawer_hod_dashboard",
                                onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.HOD } }
                            )
                        }
                        if (isTeacher || isHod || isAdmin) {
                            DrawerActionCard(
                                icon = Icons.Rounded.School,
                                label = "Teacher Dashboard",
                                topRightBadge = if (isTeacher) "Teacher" else null,
                                testTag = "drawer_teacher_dashboard",
                                onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.TEACHER } }
                            )
                        }
                        DrawerActionCard(
                            icon = Icons.Rounded.GridView,
                            label = strings.studentDashboard,
                            testTag = "drawer_student_dashboard",
                            onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.STUDENT_DASHBOARD } }
                        )

                        HorizontalDivider(
                            color = ParchmentBorder,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.RateReview,
                            label = "Feedback",
                            testTag = "drawer_feedback",
                            onClick = { navigateFromDrawer { secondaryDestination = SecondaryDestination.FEEDBACK } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "Quick Action Tips",
                            topRightBadge = "Guide",
                            testTag = "drawer_replay_tooltips",
                            onClick = { navigateFromDrawer { startTooltipTourReplay() } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.Settings,
                            label = strings.drawerSettings,
                            testTag = "drawer_settings",
                            onClick = { navigateFromDrawer { openProfileSub(ProfileSubSection.SETTINGS) } }
                        )
                        DrawerActionCard(
                            icon = Icons.Rounded.Info,
                            label = strings.drawerAbout,
                            testTag = "drawer_about",
                            onClick = { navigateFromDrawer { openProfileSub(ProfileSubSection.ABOUT) } }
                        )
                        DrawerActionCard(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            label = strings.drawerLogout,
                            tint = StatusErrorText,
                            showChevron = false,
                            testTag = "drawer_logout",
                            onClick = { navigateFromDrawer { showLogoutConfirm = true } }
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }
                }
            }
        }
    ) {
        val useFullCreamCanvas = secondaryDestination == SecondaryDestination.AI_MENTOR || isGroupChatOpen
        Box(modifier = Modifier.fillMaxSize()) {
        CinematicAlMaqraBackground(
            modifier = Modifier.fillMaxSize(),
            fullCream = useFullCreamCanvas
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (isDrawerActive) 8.dp else 0.dp)
        ) {
            val isExpanded = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = DarkEmerald.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(16.dp))
                        primaryTabs.forEach { (idx, label, icon) ->
                            val isSelected = secondaryDestination == SecondaryDestination.NONE && pagerState.currentPage == idx
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { navigateToPrimaryTab(idx) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DarkEmerald,
                                    selectedTextColor = CreamBeige,
                                    unselectedIconColor = CreamBeige.copy(alpha = 0.72f),
                                    unselectedTextColor = CreamBeige.copy(alpha = 0.72f),
                                    indicatorColor = CreamBeige
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    },
                    topBar = {
                        val isHomeTab = secondaryDestination == SecondaryDestination.NONE && pagerState.currentPage == 0
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left: Back or Menu circular glass button
                                if (secondaryDestination != SecondaryDestination.NONE) {
                                    GlassCircularIconButton(
                                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        darkBackdrop = true,
                                        onClick = { secondaryDestination = SecondaryDestination.NONE },
                                        size = 42.dp,
                                        testTag = "topbar_back_btn"
                                    )
                                } else {
                                    GlassTooltipAnchor(
                                        tooltipId = PrimaryTooltipIds.TOP_MENU,
                                        title = "Academy Menu",
                                        description = "Open Mishary offline Qur'an MP3, AI Tajweed Mentor, Live Classes & Dashboards.",
                                        icon = Icons.Rounded.Menu,
                                        placement = GlassTooltipPlacement.BELOW,
                                        alignment = GlassTooltipAlign.START,
                                        forceVisible = forcedTopTooltipId == PrimaryTooltipIds.TOP_MENU,
                                        autoDismissMillis = 3800L,
                                        onDismissForced = { if (forcedTopTooltipId == PrimaryTooltipIds.TOP_MENU) forcedTopTooltipId = null }
                                    ) {
                                        GlassCircularIconButton(
                                            icon = Icons.Rounded.Menu,
                                            contentDescription = "Open menu",
                                            darkBackdrop = true,
                                            onClick = {
                                                tooltipTourState.onTargetInteracted(PrimaryTooltipIds.TOP_MENU)
                                                scope.launch { drawerState.open() }
                                            },
                                            onLongClick = { forcedTopTooltipId = PrimaryTooltipIds.TOP_MENU },
                                            size = 42.dp,
                                            testTag = "open_drawer_btn"
                                        )
                                    }
                                }

                                // Right: Action cluster matching mockup (Analytics + Bell + Avatar on Home; Bell on others)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isHomeTab) {
                                        GlassCircularIconButton(
                                            icon = Icons.Outlined.BarChart,
                                            contentDescription = "Progress & Analytics",
                                            darkBackdrop = true,
                                            onClick = { secondaryDestination = SecondaryDestination.PROGRESS },
                                            size = 40.dp,
                                            testTag = "topbar_analytics_btn"
                                        )
                                    }

                                    GlassTooltipAnchor(
                                        tooltipId = PrimaryTooltipIds.TOP_NOTIFICATIONS,
                                        title = "Academy Alerts",
                                        description = "View class reminders, teacher announcements & replies to your feedback.",
                                        icon = Icons.Outlined.Notifications,
                                        placement = GlassTooltipPlacement.BELOW,
                                        alignment = GlassTooltipAlign.END,
                                        forceVisible = forcedTopTooltipId == PrimaryTooltipIds.TOP_NOTIFICATIONS,
                                        autoDismissMillis = 3800L,
                                        onDismissForced = { if (forcedTopTooltipId == PrimaryTooltipIds.TOP_NOTIFICATIONS) forcedTopTooltipId = null }
                                    ) {
                                        GlassCircularIconButton(
                                            icon = Icons.Outlined.Notifications,
                                            contentDescription = strings.notificationsTitle,
                                            badgeCount = unreadNotificationsCount,
                                            darkBackdrop = true,
                                            onClick = {
                                                tooltipTourState.onTargetInteracted(PrimaryTooltipIds.TOP_NOTIFICATIONS)
                                                showNotificationsPopup = true
                                            },
                                            onLongClick = { forcedTopTooltipId = PrimaryTooltipIds.TOP_NOTIFICATIONS },
                                            size = 40.dp,
                                            testTag = "notifications_bell_btn"
                                        )
                                    }

                                    if (isHomeTab) {
                                        UserAvatar(
                                            name = profile.displayName.ifBlank { user.displayName ?: "M" },
                                            photoUrl = profile.photoUrl,
                                            size = 40.dp,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { navigateToPrimaryTab(3) }
                                                .testTag("topbar_profile_avatar")
                                        )
                                    }
                                }
                            }

                            // Center Title on non-Home screens (matches Statistic / Profile headers in mockup)
                            if (!isHomeTab) {
                                Text(
                                    text = topTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnDarkCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 60.dp)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        // Solid Full-Width Fixed Dark Emerald Bottom Navigation Bar (hidden in chat rooms & AI Mentor)
                        if (!isExpanded && secondaryDestination != SecondaryDestination.AI_MENTOR && !isGroupChatOpen) {
                            GlassTooltipAnchor(
                                tooltipId = PrimaryTooltipIds.BOTTOM_NAV,
                                title = "Quick Navigation",
                                description = "Tap or swipe between Home, Class Groups, Certified Courses & Profile. Long-press any icon for a quick tip.",
                                icon = Icons.Outlined.Home,
                                placement = GlassTooltipPlacement.ABOVE,
                                alignment = GlassTooltipAlign.CENTER,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DockedEmeraldNavBar(
                                    tabs = primaryTabs,
                                    selectedIndex = if (secondaryDestination == SecondaryDestination.NONE) pagerState.currentPage else -1,
                                    onSelectTab = { idx ->
                                        tooltipTourState.onTargetInteracted(PrimaryTooltipIds.BOTTOM_NAV)
                                        navigateToPrimaryTab(idx)
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .clipToBounds()
                    ) {
                        if (!isDeviceOnline) {
                            Surface(
                                color = SmokedGlassElevatedTop,
                                border = BorderStroke(1.dp, GlassBorderCream),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .testTag("offline_status_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = CreamBeige,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "No Internet Connection",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (secondaryDestination) {
                                SecondaryDestination.NONE -> {
                                    HorizontalPager(
                                        state = pagerState,
                                        userScrollEnabled = !isDrawerActive && !isGroupChatOpen,
                                        modifier = Modifier.fillMaxSize().testTag("main_horizontal_pager")
                                    ) { page ->
                                        when (page) {
                                            0 -> HomeScreen(
                                                profile = profile,
                                                academyConfig = academyConfig,
                                                juzProgress = juzProgress,
                                                liveClasses = liveClasses,
                                                myFeedbacks = myFeedbacks,
                                                isAdmin = isAdmin,
                                                onOpenQuran = { surahNum ->
                                                    pendingSurahToOpen = surahNum
                                                    secondaryDestination = SecondaryDestination.QURAN
                                                },
                                                onOpenSelfLearning = {
                                                    secondaryDestination = SecondaryDestination.SELF_LEARNING
                                                },
                                                onOpenAiMentor = { secondaryDestination = SecondaryDestination.AI_MENTOR },
                                                onOpenCourses = { navigateToPrimaryTab(2) },
                                                onOpenProgress = { secondaryDestination = SecondaryDestination.PROGRESS },
                                                onOpenLiveClasses = { secondaryDestination = SecondaryDestination.LIVE_CLASSES },
                                                onOpenStudentDashboard = { secondaryDestination = SecondaryDestination.STUDENT_DASHBOARD },
                                                onOpenDonations = { openProfileSub(ProfileSubSection.DONATIONS) },
                                                onOpenWhatsAppAssistant = { showWhatsAppPopup = true },
                                                onSubmitFeedback = { rating, category, message ->
                                                    mainViewModel.submitFeedback(rating, category, message)
                                                },
                                                onUpdateDailyGoal = { unit, target -> mainViewModel.updateDailyGoal(unit, target) },
                                                onUpdateKhatmTarget = { days, applyDaily, unit -> mainViewModel.updateKhatmTarget(days, applyDaily, unit) },
                                                onLogRecitationProgress = { verses, pages -> mainViewModel.logRecitationProgress(addVerses = verses, addPages = pages) },
                                                onResetKhatmProgress = { days -> mainViewModel.resetKhatmProgress(days) },
                                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                            )
                                            1 -> GroupsScreen(
                                                currentUserId = user.uid,
                                                userGender = profile.gender,
                                                assignedGroupIds = profile.assignedGroupIds,
                                                myGroups = myGroups,
                                                publicGroups = publicGroups,
                                                liveClasses = liveClasses,
                                                enrollments = enrollments,
                                                canManageMembers = isStaffMember,
                                                allUsers = adminAllUsers,
                                                observeGroupMessages = { grpId -> mainViewModel.observeGroupMessages(grpId) },
                                                onSendTextMessage = { grpId, text -> mainViewModel.sendGroupTextMessage(grpId, text) },
                                                onSendVoiceMessage = { grpId, b64, dur -> mainViewModel.sendGroupVoiceMessage(grpId, b64, dur) },
                                                onDeleteGroupMessage = { grpId, msgId -> mainViewModel.deleteGroupMessage(grpId, msgId) },
                                                onJoinGroup = { mainViewModel.joinPublicGroup(it) },
                                                onLeaveGroup = { mainViewModel.leavePublicGroup(it) },
                                                onJoinGroupLiveClass = { lc -> activeMeetingClass = lc },
                                                onOpenCourses = { navigateToPrimaryTab(2) },
                                                onAddMemberToGroup = adminViewModel?.let { avm ->
                                                    { group, uid, mail -> avm.addMemberToGroup(group, uid, mail) }
                                                },
                                                onAddAllMembersToGroup = adminViewModel?.let { avm ->
                                                    { group -> avm.addAllStudentsToGroup(group, adminAllUsers) }
                                                },
                                                onRemoveMemberFromGroup = adminViewModel?.let { avm ->
                                                    { group, uid, mail -> avm.removeMemberFromGroup(group, uid, mail) }
                                                },
                                                onUpdateGroupProfile = { grpId, name, arName, desc, focus, sched, pub, avatar, gender ->
                                                    mainViewModel.updateGroupProfile(grpId, name, arName, desc, focus, sched, pub, avatar, gender)
                                                },
                                                onGroupChatOpenChanged = { open -> isGroupChatOpen = open }
                                            )
                                            2 -> CoursesScreen(
                                                profile = profile,
                                                courses = courses,
                                                enrollments = enrollments,
                                                academyConfig = academyConfig,
                                                onSubmitEnrollment = { course, name, phone, plan, timing, level, payRef, notes, onDone ->
                                                    mainViewModel.submitEnrollment(course, name, phone, plan, timing, level, payRef, notes, onDone)
                                                },
                                                onRecordReferralShare = { mainViewModel.recordReferralShare() },
                                                onUpdateEnrollment = { id, name, phone, plan, amt, timing, lvl, notes ->
                                                    mainViewModel.updateMyEnrollment(id, name, phone, plan, amt, timing, lvl, notes)
                                                },
                                                onDeleteEnrollment = { mainViewModel.deleteMyEnrollment(it) },
                                                canManageCourses = isAdmin && adminViewModel != null,
                                                onSaveCourse = { docId, code, title, ar, cat, lvl, teacher, tEmail, sched, gFee, iFee, showGroupFee, showIndividualFee ->
                                                    adminViewModel?.saveCourse(
                                                        existingDocId = docId,
                                                        courseCode = code,
                                                        title = title,
                                                        arabicTitle = ar,
                                                        category = cat,
                                                        level = lvl,
                                                        teacherName = teacher,
                                                        teacherEmail = tEmail,
                                                        schedule = sched,
                                                        groupFee = gFee,
                                                        individualFee = iFee,
                                                        showGroupFee = showGroupFee,
                                                        showIndividualFee = showIndividualFee,
                                                        active = true
                                                    )
                                                },
                                                onDeleteCourse = { adminViewModel?.deleteCourse(it) }
                                            )
                                            else -> ProfileScreen(
                                                profile = profile,
                                                roleBadgeLabel = roleBadgeLabel,
                                                juzProgress = juzProgress,
                                                notifications = notifications,
                                                studyPlans = studyPlans,
                                                academyConfig = academyConfig,
                                                initialSubSection = pendingProfileSubSection,
                                                onConsumeInitialSubSection = { pendingProfileSubSection = ProfileSubSection.NONE },
                                                onUpdateProfile = { name, phone, lang, goal, showGroup, reminders, country, dob, gender ->
                                                    mainViewModel.updateProfile(name, phone, lang, goal, showGroup, reminders, country, dob, gender)
                                                },
                                                onSelectLanguage = { mainViewModel.selectLanguage(it) },
                                                onCreateStudyPlan = { t, desc, mins, days -> mainViewModel.createStudyPlan(t, desc, mins, days) },
                                                onCheckInStudyPlan = { mainViewModel.checkInStudyPlan(it) },
                                                onMarkNotificationRead = { mainViewModel.markNotificationRead(it) },
                                                onDeleteNotification = { mainViewModel.deleteNotification(it) },
                                                onClearAllNotifications = { mainViewModel.clearAllNotifications() },
                                                offlineModeEnabled = manualOfflineMode,
                                                cachedSurahsCount = cachedSurahNumbers.size,
                                                cachedAyahsCount = cachedAyahCount,
                                                onToggleOfflineMode = { quranViewModel.setOfflineMode(it) },
                                                onClearOfflineCache = { quranViewModel.clearAllCachedSurahs() },
                                                onOpenOfflineQuran = { secondaryDestination = SecondaryDestination.QURAN },
                                                pushNotificationsEnabled = pushNotificationsEnabled,
                                                dailyReminderEnabled = dailyReminderEnabled,
                                                dailyReminderTime = dailyReminderTime,
                                                onTogglePushNotifications = { mainViewModel.setPushNotificationsEnabled(it) },
                                                onUpdateDailyReminder = { enabled, hour, min ->
                                                    mainViewModel.setDailyReminder(enabled, hour, min)
                                                },
                                                onOpenProgress = { secondaryDestination = SecondaryDestination.PROGRESS },
                                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                            )
                                        }
                                    }
                                }
                                SecondaryDestination.QURAN -> Unit
                                SecondaryDestination.SELF_LEARNING -> SelfLearningScreen(
                                    selfLearningViewModel = selfLearningViewModel,
                                    quranViewModel = quranViewModel,
                                    academyConfig = academyConfig,
                                    isAdmin = isAdmin,
                                    onBack = { secondaryDestination = SecondaryDestination.NONE }
                                )
                                SecondaryDestination.AI_MENTOR -> AiMentorScreen(aiViewModel = aiViewModel)
                                SecondaryDestination.LIVE_CLASSES -> LiveClassesScreen(
                                    currentUserId = user.uid,
                                    userGender = profile.gender,
                                    assignedGroupIds = profile.assignedGroupIds,
                                    myGroups = myGroups,
                                    liveClasses = liveClasses,
                                    enrollments = enrollments,
                                    isStaff = isStaffMember,
                                    onJoinAudioRoom = { lc -> activeMeetingClass = lc },
                                    onOpenCourses = { navigateToPrimaryTab(2) },
                                    onReminderToggled = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                        if (pushNotificationsEnabled) {
                                            AlMaqraNotificationManager.showNotification(
                                                context = appContext,
                                                notificationId = 8102,
                                                title = "AL MAQRA • Live Class Reminder",
                                                body = msg,
                                                channelId = AlMaqraNotificationManager.CHANNEL_CLASSES
                                            )
                                        }
                                    }
                                )
                                SecondaryDestination.PROGRESS -> ProgressScreen(
                                    profile = profile,
                                    juzProgressList = juzProgress,
                                    assessments = assessments,
                                    onSaveJuzProgress = { juz, st, pct, surahsCount ->
                                        mainViewModel.saveJuzProgress(juz, st, pct, surahsCount)
                                    },
                                    onUpdateDailyGoal = { unit, target -> mainViewModel.updateDailyGoal(unit, target) },
                                    onUpdateKhatmTarget = { days, applyDaily, unit -> mainViewModel.updateKhatmTarget(days, applyDaily, unit) },
                                    onLogRecitationProgress = { verses, pages -> mainViewModel.logRecitationProgress(addVerses = verses, addPages = pages) },
                                    onResetKhatmProgress = { days -> mainViewModel.resetKhatmProgress(days) },
                                    onOpenQuran = if (academyConfig.quranEnabled || isAdmin) {
                                        {
                                            pendingSurahToOpen = profile.lastReadSurah.toInt().coerceIn(1, 114)
                                            secondaryDestination = SecondaryDestination.QURAN
                                        }
                                    } else null
                                )
                                SecondaryDestination.FEEDBACK -> FeedbackScreen(
                                    studentName = profile.displayName.ifBlank { user.displayName ?: "Learner" },
                                    myFeedbacks = myFeedbacks,
                                    onSubmitFeedback = { rating, category, message ->
                                        mainViewModel.submitFeedback(rating, category, message)
                                    }
                                )
                                SecondaryDestination.STUDENT_DASHBOARD,
                                SecondaryDestination.ADMIN,
                                SecondaryDestination.HOD,
                                SecondaryDestination.TEACHER -> Unit
                            }
                        }
                    }
                }
                }
            }
        }
        if (isDrawerActive) {
            // Disables all background touch/click interactions while side drawer is open (pointer-events: none)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    }
                    .testTag("drawer_background_touch_lock")
            )
        }
        }
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockedEmeraldNavBar(
    tabs: List<Triple<Int, String, ImageVector>>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var longPressedTab by remember { mutableStateOf<Int?>(null) }

    val tabDescriptions = remember {
        mapOf(
            0 to ("Home Dashboard" to "Daily Qur'an goals, stats, special day & quick access."),
            1 to ("Class Groups" to "Chat with teachers, share recitation voice notes & join live sessions."),
            2 to ("Academy Courses" to "Explore Tajweed, Hifz & Qaida programs and enroll."),
            3 to ("Student Profile" to "Manage personal info, study plans, reminders & language.")
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val dockShape = RoundedCornerShape(50)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassDropShadow(
                    cornerRadius = 34.dp,
                    blurRadius = 20.dp,
                    offsetY = 8.dp,
                    color = Color.Black.copy(alpha = 0.48f)
                )
                .clip(dockShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SmokedGlassElevatedTop,
                            SmokedGlassBottom
                        )
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to CreamBeige.copy(alpha = 0.14f),
                            0.45f to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                    shape = dockShape
                )
                .padding(horizontal = 8.dp, vertical = 7.dp)
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (idx, label, outlinedIcon) ->
                val isSelected = selectedIndex == idx
                val selectedIcon = when (idx) {
                    0 -> Icons.Rounded.Home
                    1 -> Icons.Rounded.Groups
                    2 -> Icons.Rounded.School
                    else -> Icons.Rounded.Person
                }
                val (tipTitle, tipDesc) = tabDescriptions[idx] ?: (label to "Open $label")
                val align = when (idx) {
                    0 -> GlassTooltipAlign.START
                    tabs.lastIndex -> GlassTooltipAlign.END
                    else -> GlassTooltipAlign.CENTER
                }

                GlassTooltipAnchor(
                    tooltipId = "nav_tab_tooltip_$idx",
                    title = tipTitle,
                    description = tipDesc,
                    icon = outlinedIcon,
                    placement = GlassTooltipPlacement.ABOVE,
                    alignment = align,
                    forceVisible = longPressedTab == idx,
                    autoDismissMillis = 3500L,
                    onDismissForced = { if (longPressedTab == idx) longPressedTab = null },
                    modifier = if (isSelected) Modifier.weight(1f) else Modifier
                ) {
                    if (isSelected) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(CreamBeige)
                                .border(1.dp, CreamGlowSoft, RoundedCornerShape(50))
                                .combinedClickable(
                                    onClick = { onSelectTab(idx) },
                                    onLongClick = { longPressedTab = idx }
                                )
                                .padding(horizontal = 14.dp)
                                .testTag("bottom_nav_$idx"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = selectedIcon,
                                contentDescription = label,
                                tint = DarkEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = DarkEmerald,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CreamBeige.copy(alpha = 0.92f))
                                .border(1.dp, CreamGlowSoft.copy(alpha = 0.85f), CircleShape)
                                .combinedClickable(
                                    onClick = { onSelectTab(idx) },
                                    onLongClick = { longPressedTab = idx }
                                )
                                .testTag("bottom_nav_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = outlinedIcon,
                                contentDescription = label,
                                tint = DarkEmerald,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerActionCard(
    icon: ImageVector,
    label: String,
    tint: Color = CreamBeige,
    showChevron: Boolean = true,
    topRightBadge: String? = null,
    dimmed: Boolean = false,
    testTag: String = "",
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val resolvedTint = if (tint == OliveGreen || tint == DarkEmerald) CreamBeige else tint
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.52f else 1f)
            .padding(top = if (topRightBadge != null) 8.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassDropShadow(
                    cornerRadius = 22.dp,
                    blurRadius = 14.dp,
                    offsetY = 6.dp,
                    color = Color.Black.copy(alpha = 0.46f)
                )
                .clip(shape)
                .background(Brush.linearGradient(listOf(SmokedGlassTop, SmokedGlassBottom)))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                    shape = shape
                )
                .clickable(onClick = onClick)
                .let { if (testTag.isNotBlank()) it.testTag(testTag) else it }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(resolvedTint.copy(alpha = 0.14f))
                        .border(1.dp, resolvedTint.copy(alpha = 0.34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = resolvedTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                    color = if (tint == StatusErrorText) StatusErrorText else OnGlassInk,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = CreamBeige.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (topRightBadge != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CreamBeige,
                border = BorderStroke(1.dp, DarkEmerald.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (-9).dp)
            ) {
                Text(
                    text = topRightBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = DarkEmerald,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}
