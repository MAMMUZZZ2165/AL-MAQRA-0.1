package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.ExternalIntents
import com.example.core.PreferencesStore
import com.example.core.authStateFlow
import com.example.core.signOutUser
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.quran.QuranRepository
import com.example.data.repository.AdminRepository
import com.example.data.repository.AiTajweedRepository
import com.example.data.repository.AlMaqraRepository
import com.example.ui.components.IslamicGeometricPatternOverlay
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiMentorScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveClassesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSubSection
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.theme.AlMaqraTheme
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AiMentorViewModel
import com.example.viewmodel.AlMaqraViewModel
import com.example.viewmodel.QuranViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class AppDestination {
    HOME,
    GROUPS,
    COURSES,
    PROFILE,
    QURAN,
    AI_MENTOR,
    LIVE_CLASSES,
    PROGRESS,
    ADMIN
}

@Composable
fun AlMaqraApp() {
    val context = LocalContext.current.applicationContext
    val auth = remember { Firebase.auth }
    val currentUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val preferencesStore = remember(context) { PreferencesStore(context) }
    val persistedLanguage by preferencesStore.languageFlow
        .collectAsStateWithLifecycle(initialValue = AppLanguage.EN)

    val layoutDirection = if (persistedLanguage.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = remember(persistedLanguage) { stringsFor(persistedLanguage) }

    CompositionLocalProvider(
        LocalAppLanguage provides persistedLanguage,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        AlMaqraTheme {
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
    val quranRepository = remember(appContext) { QuranRepository(appContext) }

    val mainViewModel: AlMaqraViewModel = viewModel(
        key = "main_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AlMaqraViewModel(repository, adminRepository, preferencesStore, user.uid) as T
        }
    )

    val quranViewModel: QuranViewModel = viewModel(
        key = "quran_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                QuranViewModel(quranRepository, repository) as T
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

    val profile by mainViewModel.userProfile.collectAsStateWithLifecycle()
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
    val academyConfig by mainViewModel.academyConfig.collectAsStateWithLifecycle()
    val arabicFontScale by mainViewModel.arabicFontScale.collectAsStateWithLifecycle()

    val isAdmin = remember(profile.role, user.email, user.isEmailVerified) {
        profile.role == "admin" ||
            (user.email.equals(AcademyCatalogDefaults.OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified)
    }

    LaunchedEffect(Unit) {
        mainViewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var destination by remember { mutableStateOf(AppDestination.HOME) }
    var pendingSurahToOpen by remember { mutableStateOf<Int?>(null) }
    var pendingProfileSubSection by remember { mutableStateOf(ProfileSubSection.NONE) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    val unreadNotificationsCount = remember(notifications) { notifications.count { !it.read } }

    if (destination != AppDestination.HOME) {
        BackHandler {
            destination = AppDestination.HOME
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(strings.logoutConfirmTitle, color = DeepForestGreen, fontWeight = FontWeight.Bold) },
            text = { Text(strings.logoutConfirmBody, color = TextForestMuted) },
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
                    Text(strings.cancel, color = DeepForestGreen)
                }
            }
        )
    }

    fun openProfileSub(sub: ProfileSubSection) {
        pendingProfileSubSection = sub
        destination = AppDestination.PROFILE
    }

    fun navigateFromDrawer(target: () -> Unit) {
        scope.launch { drawerState.close() }
        target()
    }

    if (destination == AppDestination.ADMIN && isAdmin) {
        val adminViewModel: AdminViewModel = viewModel(
            key = "admin_${user.uid}",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AdminViewModel(adminRepository) as T
            }
        )
        LaunchedEffect(adminViewModel) {
            adminViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = WarmParchment
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                AdminDashboardScreen(
                    adminViewModel = adminViewModel,
                    academyConfig = academyConfig,
                    onBack = { destination = AppDestination.HOME }
                )
            }
        }
        return
    }

    val topTitle = when (destination) {
        AppDestination.HOME -> strings.navHome
        AppDestination.GROUPS -> strings.navGroups
        AppDestination.COURSES -> strings.navCourses
        AppDestination.PROFILE -> strings.navProfile
        AppDestination.QURAN -> strings.holyQuran
        AppDestination.AI_MENTOR -> strings.aiTajweedMentor
        AppDestination.LIVE_CLASSES -> strings.liveClasses
        AppDestination.PROGRESS -> strings.progress
        AppDestination.ADMIN -> strings.drawerAdminPanel
    }

    val primaryTabs = listOf(
        Triple(AppDestination.HOME, strings.navHome, Icons.Rounded.Home),
        Triple(AppDestination.GROUPS, strings.navGroups, Icons.Rounded.Groups),
        Triple(AppDestination.COURSES, strings.navCourses, Icons.Rounded.School),
        Triple(AppDestination.PROFILE, strings.navProfile, Icons.Rounded.Person)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = WarmParchment,
                modifier = Modifier.width(300.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    // Drawer Profile Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepForestGreen)
                            .clickable { navigateFromDrawer { destination = AppDestination.PROFILE } }
                    ) {
                        IslamicGeometricPatternOverlay(modifier = Modifier.matchParentSize())
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 22.dp)
                        ) {
                            UserAvatar(
                                name = profile.displayName.ifBlank { user.displayName ?: "Student" },
                                photoUrl = profile.photoUrl.ifBlank { user.photoUrl?.toString().orEmpty() },
                                size = 60.dp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = profile.displayName.ifBlank { user.displayName ?: "AL MAQRA Learner" },
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.viewProfile,
                                style = MaterialTheme.typography.labelMedium,
                                color = HeritageGold
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    DrawerMenuRow(Icons.Rounded.School, strings.drawerMyLearning, destination == AppDestination.COURSES) {
                        navigateFromDrawer { destination = AppDestination.COURSES }
                    }
                    DrawerMenuRow(Icons.Rounded.VideoCall, strings.liveClasses, destination == AppDestination.LIVE_CLASSES) {
                        navigateFromDrawer { destination = AppDestination.LIVE_CLASSES }
                    }
                    DrawerMenuRow(Icons.Rounded.AutoStories, strings.holyQuran, destination == AppDestination.QURAN) {
                        navigateFromDrawer { destination = AppDestination.QURAN }
                    }
                    DrawerMenuRow(Icons.Rounded.AutoAwesome, strings.aiTajweedMentor, destination == AppDestination.AI_MENTOR) {
                        navigateFromDrawer { destination = AppDestination.AI_MENTOR }
                    }
                    DrawerMenuRow(Icons.Rounded.BarChart, strings.progress, destination == AppDestination.PROGRESS) {
                        navigateFromDrawer { destination = AppDestination.PROGRESS }
                    }
                    DrawerMenuRow(Icons.Rounded.MenuBook, strings.drawerStudyPlans, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.STUDY_PLANS) }
                    }
                    DrawerMenuRow(Icons.Rounded.Notifications, strings.drawerMessages, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.NOTIFICATIONS) }
                    }
                    DrawerMenuRow(Icons.Rounded.CalendarMonth, strings.drawerCalendar, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.SCHEDULE) }
                    }
                    DrawerMenuRow(Icons.Rounded.CardGiftcard, strings.drawerInviteFriends, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.INVITE_FRIENDS) }
                    }

                    if (isAdmin) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = ParchmentBorder)
                        DrawerMenuRow(Icons.Rounded.AdminPanelSettings, strings.drawerAdminPanel, false) {
                            navigateFromDrawer { destination = AppDestination.ADMIN }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp), color = ParchmentBorder)
                    DrawerMenuRow(Icons.Rounded.Settings, strings.drawerSettings, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.SETTINGS) }
                    }
                    DrawerMenuRow(Icons.Rounded.Info, strings.drawerAbout, false) {
                        navigateFromDrawer { openProfileSub(ProfileSubSection.ABOUT) }
                    }
                    DrawerMenuRow(Icons.AutoMirrored.Rounded.Chat, "${strings.whatsappSupport} (${academyConfig.whatsappNumber})", false) {
                        navigateFromDrawer {
                            ExternalIntents.openWhatsApp(
                                context = context,
                                message = "Assalamu Alaikum AL MAQRA! I need assistance with my Qur'an classes.",
                                phoneNumber = academyConfig.whatsappNumber
                            )
                        }
                    }
                    DrawerMenuRow(Icons.AutoMirrored.Rounded.Logout, strings.drawerLogout, false, tint = StatusErrorText) {
                        navigateFromDrawer { showLogoutConfirm = true }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        primaryTabs.forEach { (tabDest, label, icon) ->
                            NavigationRailItem(
                                selected = destination == tabDest,
                                onClick = { destination = tabDest },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepForestGreen,
                                    selectedTextColor = DeepForestGreen,
                                    indicatorColor = SecondaryParchment
                                )
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = WarmParchment,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = topTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_btn")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { openProfileSub(ProfileSubSection.NOTIFICATIONS) },
                                    modifier = Modifier.testTag("notifications_bell_btn")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadNotificationsCount > 0) {
                                                Badge(containerColor = HeritageGold, contentColor = DeepForestGreen) {
                                                    Text("$unreadNotificationsCount")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Notifications, contentDescription = strings.notificationsTitle, tint = PureWhite)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = DeepForestGreen,
                                titleContentColor = PureWhite
                            )
                        )
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 2.dp
                            ) {
                                primaryTabs.forEach { (tabDest, label, icon) ->
                                    NavigationBarItem(
                                        selected = destination == tabDest,
                                        onClick = { destination = tabDest },
                                        modifier = Modifier.testTag("bottom_nav_${tabDest.name.lowercase()}"),
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = DeepForestGreen,
                                            selectedTextColor = DeepForestGreen,
                                            unselectedIconColor = TextForestMuted,
                                            unselectedTextColor = TextForestMuted,
                                            indicatorColor = SecondaryParchment
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (destination) {
                            AppDestination.HOME -> HomeScreen(
                                profile = profile,
                                enrollments = enrollments,
                                liveClasses = liveClasses,
                                juzList = juzProgress,
                                academyConfig = academyConfig,
                                onOpenQuran = { surahNum ->
                                    pendingSurahToOpen = surahNum
                                    destination = AppDestination.QURAN
                                },
                                onOpenAiMentor = { destination = AppDestination.AI_MENTOR },
                                onOpenLiveClasses = { destination = AppDestination.LIVE_CLASSES },
                                onOpenCourses = { destination = AppDestination.COURSES },
                                onOpenGroups = { destination = AppDestination.GROUPS },
                                onOpenProgress = { destination = AppDestination.PROGRESS },
                                onOpenDonations = { openProfileSub(ProfileSubSection.DONATIONS) },
                                onLogReadingMinutes = { mainViewModel.logDailyReadingMinutes(10L) },
                                onJoinLiveClass = { lc ->
                                    mainViewModel.markLiveAttendance(lc)
                                    ExternalIntents.openUrl(context, lc.meetLink)
                                }
                            )
                            AppDestination.GROUPS -> GroupsScreen(
                                currentUserId = user.uid,
                                myGroups = myGroups,
                                publicGroups = publicGroups,
                                liveClasses = liveClasses,
                                onJoinGroup = { mainViewModel.joinPublicGroup(it) },
                                onLeaveGroup = { mainViewModel.leavePublicGroup(it) },
                                onJoinGroupLiveClass = { lc ->
                                    mainViewModel.markLiveAttendance(lc)
                                    ExternalIntents.openUrl(context, lc.meetLink)
                                }
                            )
                            AppDestination.COURSES -> CoursesScreen(
                                profile = profile,
                                courses = courses,
                                enrollments = enrollments,
                                academyConfig = academyConfig,
                                onSubmitEnrollment = { course, name, phone, plan, timing, level, upiRef, notes, onDone ->
                                    mainViewModel.submitEnrollment(course, name, phone, plan, timing, level, upiRef, notes, onDone)
                                },
                                onRecordReferralShare = { mainViewModel.recordReferralShare() }
                            )
                            AppDestination.PROFILE -> ProfileScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                enrollments = enrollments,
                                payments = payments,
                                liveClasses = liveClasses,
                                juzList = juzProgress,
                                assessments = assessments,
                                certificates = certificates,
                                notifications = notifications,
                                studyPlans = studyPlans,
                                invitations = invitations,
                                academyConfig = academyConfig,
                                initialSubSection = pendingProfileSubSection,
                                onConsumeInitialSubSection = { pendingProfileSubSection = ProfileSubSection.NONE },
                                onOpenCourses = { destination = AppDestination.COURSES },
                                onOpenProgress = { destination = AppDestination.PROGRESS },
                                onOpenAdminPanel = { if (isAdmin) destination = AppDestination.ADMIN },
                                onUpdateProfile = { name, phone, lang, goal, showGroup, reminders ->
                                    mainViewModel.updateProfile(name, phone, lang, goal, showGroup, reminders)
                                },
                                onSelectLanguage = { mainViewModel.selectLanguage(it) },
                                onCreateStudyPlan = { t, desc, mins, days -> mainViewModel.createStudyPlan(t, desc, mins, days) },
                                onCheckInStudyPlan = { mainViewModel.checkInStudyPlan(it) },
                                onMarkNotificationRead = { mainViewModel.markNotificationRead(it) },
                                onRecordReferralShare = { mainViewModel.recordReferralShare() }
                            )
                            AppDestination.QURAN -> QuranScreen(
                                quranViewModel = quranViewModel,
                                profile = profile,
                                bookmarks = bookmarks,
                                arabicFontScale = arabicFontScale,
                                onArabicFontScaleChange = { mainViewModel.updateArabicFontScale(it) },
                                initialSurahToOpen = pendingSurahToOpen,
                                onConsumedInitialSurah = { pendingSurahToOpen = null },
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                            AppDestination.AI_MENTOR -> AiMentorScreen(aiViewModel = aiViewModel)
                            AppDestination.LIVE_CLASSES -> LiveClassesScreen(
                                currentUserId = user.uid,
                                liveClasses = liveClasses,
                                onJoinMeet = { lc ->
                                    mainViewModel.markLiveAttendance(lc)
                                    ExternalIntents.openUrl(context, lc.meetLink)
                                },
                                onReminderToggled = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                            AppDestination.PROGRESS -> ProgressScreen(
                                profile = profile,
                                juzProgressList = juzProgress,
                                assessments = assessments,
                                onSaveJuzProgress = { juz, st, pct, surahsCount ->
                                    mainViewModel.saveJuzProgress(juz, st, pct, surahsCount)
                                }
                            )
                            AppDestination.ADMIN -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tint: Color = DeepForestGreen,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = tint,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        icon = { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp)) },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = EmeraldSoftTint,
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
