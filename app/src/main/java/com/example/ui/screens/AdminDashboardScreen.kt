package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ExternalIntents
import com.example.data.model.AcademyConfig
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.viewmodel.AdminViewModel

enum class AdminModule(val icon: ImageVector) {
    OVERVIEW(Icons.Rounded.Dashboard),
    STAFF_ROLES(Icons.Rounded.ManageAccounts),
    STUDENTS(Icons.Rounded.People),
    LOGIN_INFO(Icons.Rounded.Login),
    TEACHERS(Icons.Rounded.PersonAdd),
    COURSES(Icons.Rounded.School),
    GROUPS(Icons.Rounded.Groups),
    LIVE_CLASSES(Icons.Rounded.VideoCall),
    ENROLLMENTS(Icons.Rounded.HowToReg),
    PAYMENTS(Icons.Rounded.ReceiptLong),
    INVITATIONS(Icons.Rounded.CardGiftcard),
    ATTENDANCE(Icons.Rounded.Checklist),
    ASSESSMENTS(Icons.Rounded.Quiz),
    CERTIFICATES(Icons.Rounded.WorkspacePremium),
    NOTIFICATIONS(Icons.Rounded.Campaign),
    FEEDBACK(Icons.Rounded.RateReview),
    REPORTS(Icons.Rounded.Assessment),
    SETTINGS(Icons.Rounded.Settings);

    fun label(strings: AppStrings): String = when (this) {
        OVERVIEW -> strings.adminOverview
        STAFF_ROLES -> strings.adminStaffRoles
        STUDENTS -> strings.adminStudents
        LOGIN_INFO -> "Login Info"
        TEACHERS -> strings.adminTeachers
        COURSES -> strings.adminCourses
        GROUPS -> strings.adminGroups
        LIVE_CLASSES -> strings.adminLiveClasses
        ENROLLMENTS -> strings.adminEnrollments
        PAYMENTS -> strings.adminPayments
        INVITATIONS -> strings.adminInvitations
        ATTENDANCE -> strings.adminAttendance
        ASSESSMENTS -> strings.adminAssessments
        CERTIFICATES -> strings.adminCertificates
        NOTIFICATIONS -> strings.adminNotifications
        FEEDBACK -> "Feedback"
        REPORTS -> strings.adminReports
        SETTINGS -> strings.adminSettings
    }
}

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    academyConfig: AcademyConfig,
    isPrimaryAdmin: Boolean,
    isAdmin: Boolean,
    isHod: Boolean,
    dashboardMode: String = if (isAdmin) "admin" else "hod",
    onJoinAudioRoom: (LiveClass) -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val staffRoles by adminViewModel.allStaffRoles.collectAsStateWithLifecycle()
    val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val courses by adminViewModel.allCourses.collectAsStateWithLifecycle()
    val groups by adminViewModel.allGroups.collectAsStateWithLifecycle()
    val enrollments by adminViewModel.allEnrollments.collectAsStateWithLifecycle()
    val payments by adminViewModel.allPayments.collectAsStateWithLifecycle()
    val liveClasses by adminViewModel.allLiveClasses.collectAsStateWithLifecycle()
    val teachers by adminViewModel.allTeachers.collectAsStateWithLifecycle()
    val assessments by adminViewModel.allAssessments.collectAsStateWithLifecycle()
    val certificates by adminViewModel.allCertificates.collectAsStateWithLifecycle()
    val invitations by adminViewModel.allInvitations.collectAsStateWithLifecycle()
    val notifications by adminViewModel.allNotifications.collectAsStateWithLifecycle()
    val loginLogs by adminViewModel.allLoginLogs.collectAsStateWithLifecycle()
    val feedbacks by adminViewModel.allFeedbacks.collectAsStateWithLifecycle()

    val isFullAdminView = isAdmin && dashboardMode != "hod"

    val visibleModules = remember(isFullAdminView, isHod) {
        if (isFullAdminView) {
            AdminModule.entries
        } else {
            listOf(
                AdminModule.OVERVIEW,
                AdminModule.LIVE_CLASSES,
                AdminModule.ATTENDANCE,
                AdminModule.ASSESSMENTS
            )
        }
    }

    var activeModule by remember(visibleModules) { mutableStateOf(visibleModules.first()) }
    if (activeModule !in visibleModules) {
        activeModule = visibleModules.first()
    }

    val panelTitle = when {
        dashboardMode == "hod" -> "HOD Dashboard"
        isPrimaryAdmin -> strings.drawerAdminPanel
        isAdmin -> "Co-Admin Dashboard"
        else -> "HOD Dashboard"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                NavigationRail(
                    containerColor = DarkEmerald,
                    modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState())
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                    }
                    visibleModules.forEach { module ->
                        NavigationRailItem(
                            selected = activeModule == module,
                            onClick = { activeModule = module },
                            icon = { Icon(module.icon, contentDescription = module.label(strings)) },
                            label = { Text(module.label(strings), maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DarkEmerald,
                                selectedTextColor = CreamBeige,
                                unselectedIconColor = OnDarkCreamMuted,
                                unselectedTextColor = OnDarkCreamMuted,
                                indicatorColor = CreamBeige
                            )
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // Admin / HOD Top Banner (Dark Emerald Canopy)
                Surface(color = DarkEmerald, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isWide) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                                }
                            }
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = CreamBeige)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(panelTitle, style = MaterialTheme.typography.titleMedium, color = CreamBeige, fontWeight = FontWeight.Bold)
                                Text(activeModule.label(strings), style = MaterialTheme.typography.labelSmall, color = OnDarkCreamMuted)
                            }
                        }
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = { adminViewModel.seedDefaults() },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CreamBeige.copy(alpha = 0.45f))
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sync", color = CreamBeige, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Compact Phone Scrollable Module Chips (Dark Smoked Glass Bar)
                if (!isWide) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().background(SmokedSheetSurface.copy(alpha = 0.88f)).padding(vertical = 8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleModules) { module ->
                            val isSelected = activeModule == module
                            FilterChip(
                                selected = isSelected,
                                onClick = { activeModule = module },
                                leadingIcon = { Icon(module.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(module.label(strings)) },
                                modifier = Modifier.testTag("admin_chip_${module.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SmokedGlassPillFill,
                                    labelColor = CreamBeige,
                                    iconColor = CreamBeige,
                                    selectedContainerColor = CreamBeige,
                                    selectedLabelColor = DarkEmerald,
                                    selectedLeadingIconColor = DarkEmerald
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                )
                            )
                        }
                    }
                    HorizontalDivider(color = SmokedGlassBorderBottom)
                }

                // Module Content
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeModule) {
                        AdminModule.OVERVIEW -> AdminOverviewPanel(
                            users = users,
                            courses = courses,
                            groups = groups,
                            enrollments = enrollments,
                            payments = payments,
                            liveClasses = liveClasses,
                            academyConfig = academyConfig,
                            isAdmin = isAdmin,
                            onToggleQuran = { enabled -> adminViewModel.toggleQuranEnabled(academyConfig, enabled) },
                            onToggleSpecialDay = { enabled -> adminViewModel.toggleSpecialDayEnabled(academyConfig, enabled) },
                            onToggleDailyQuotes = { enabled -> adminViewModel.toggleDailyQuotesEnabled(academyConfig, enabled) }
                        )
                        AdminModule.STAFF_ROLES -> AdminStaffRolesPanel(staffRoles, isPrimaryAdmin, isAdmin, adminViewModel)
                        AdminModule.STUDENTS -> AdminStudentsPanel(users, groups, adminViewModel)
                        AdminModule.LOGIN_INFO -> AdminLoginInfoPanel(loginLogs, users, adminViewModel)
                        AdminModule.TEACHERS -> AdminTeachersPanel(teachers, staffRoles, adminViewModel)
                        AdminModule.COURSES -> AdminCoursesPanel(courses, adminViewModel)
                        AdminModule.ENROLLMENTS -> AdminEnrollmentsPanel(enrollments, groups, adminViewModel)
                        AdminModule.GROUPS -> AdminGroupsPanel(groups, users, adminViewModel)
                        AdminModule.LIVE_CLASSES -> AdminLiveClassesPanel(liveClasses, users, groups, adminViewModel, onJoinAudioRoom)
                        AdminModule.PAYMENTS -> AdminPaymentsPanel(payments, adminViewModel)
                        AdminModule.INVITATIONS -> AdminInvitationsPanel(invitations, adminViewModel)
                        AdminModule.ATTENDANCE -> AdminAttendancePanel(liveClasses, users, adminViewModel)
                        AdminModule.ASSESSMENTS -> AdminAssessmentsPanel(assessments, users, adminViewModel)
                        AdminModule.CERTIFICATES -> AdminCertificatesPanel(certificates, users, adminViewModel)
                        AdminModule.NOTIFICATIONS -> AdminNotificationsPanel(notifications, users, adminViewModel)
                        AdminModule.FEEDBACK -> AdminFeedbackPanel(feedbacks, adminViewModel)
                        AdminModule.REPORTS -> AdminReportsPanel(users, enrollments, payments, liveClasses, certificates)
                        AdminModule.SETTINGS -> AdminSettingsPanel(academyConfig, adminViewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewPanel(
    users: List<UserProfile>,
    courses: List<Course>,
    groups: List<HalaqahGroup>,
    enrollments: List<Enrollment>,
    payments: List<PaymentRecord>,
    liveClasses: List<LiveClass>,
    academyConfig: AcademyConfig,
    isAdmin: Boolean,
    onToggleQuran: (Boolean) -> Unit,
    onToggleSpecialDay: (Boolean) -> Unit,
    onToggleDailyQuotes: (Boolean) -> Unit
) {
    val verifiedRevenue = remember(payments) { payments.filter { it.status == "verified" }.sumOf { it.amountInr } }
    val pendingPayments = remember(payments) { payments.count { it.status == "pending" } }
    val pendingEnrollments = remember(enrollments) { enrollments.count { it.status == "pending_verification" } }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isAdmin) {
            item {
                ParchmentCard(
                    borderColor = if (academyConfig.quranEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Mishary Qur'an Offline MP3 Audio",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (academyConfig.quranEnabled) "ON — Visible in Side Panel for offline listening"
                                    else "OFF — Hidden from students, available in Side Panel for Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = academyConfig.quranEnabled,
                            onCheckedChange = onToggleQuran,
                            modifier = Modifier.testTag("admin_quran_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkEmerald,
                                checkedTrackColor = CreamBeige,
                                uncheckedThumbColor = CreamBeige,
                                uncheckedTrackColor = SmokedGlassPillFill,
                                uncheckedBorderColor = GlassBorderCream
                            )
                        )
                    }
                }
            }
            item {
                ParchmentCard(
                    borderColor = if (academyConfig.specialDayEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Special Day Banner (Home)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (academyConfig.specialDayEnabled) "ON — Jumu'ah / Hijri / Special Day card visible on Home"
                                    else "OFF — Hidden from the Home page",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = academyConfig.specialDayEnabled,
                            onCheckedChange = onToggleSpecialDay,
                            modifier = Modifier.testTag("admin_special_day_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkEmerald,
                                checkedTrackColor = CreamBeige,
                                uncheckedThumbColor = CreamBeige,
                                uncheckedTrackColor = SmokedGlassPillFill,
                                uncheckedBorderColor = GlassBorderCream
                            )
                        )
                    }
                }
            }
            item {
                ParchmentCard(
                    borderColor = if (academyConfig.dailyQuotesEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Daily Qur'an Quotes (Home)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (academyConfig.dailyQuotesEnabled) "ON — Auto-sliding Qur'an & Tajweed quotes visible on Home"
                                    else "OFF — Hidden from the Home page",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = academyConfig.dailyQuotesEnabled,
                            onCheckedChange = onToggleDailyQuotes,
                            modifier = Modifier.testTag("admin_daily_quotes_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkEmerald,
                                checkedTrackColor = CreamBeige,
                                uncheckedThumbColor = CreamBeige,
                                uncheckedTrackColor = SmokedGlassPillFill,
                                uncheckedBorderColor = GlassBorderCream
                            )
                        )
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard("Students", "${users.size}", Modifier.weight(1f))
                AdminKpiCard("Enrollments", "${enrollments.size}", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard("Verified Revenue", "₹$verifiedRevenue", Modifier.weight(1f))
                AdminKpiCard("Pending Verify", "$pendingPayments", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard("Active Groups", "${groups.size}", Modifier.weight(1f))
                AdminKpiCard("Live Sessions", "${liveClasses.size}", Modifier.weight(1f))
            }
        }
        item {
            val metrics = listOf(
                "Students" to users.size.toFloat(),
                "Courses" to courses.size.toFloat(),
                "Enrolled" to enrollments.size.toFloat(),
                "Groups" to groups.size.toFloat(),
                "Classes" to liveClasses.size.toFloat()
            )
            val maxVal = (metrics.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            ParchmentCard {
                Text("Academy Activity Snapshot", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Text("Pending Enrollment Reviews: $pendingEnrollments", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                Spacer(Modifier.height(14.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                    val count = metrics.size
                    val slotWidth = size.width / count
                    val barWidth = slotWidth * 0.48f
                    metrics.forEachIndexed { idx, (_, value) ->
                        val ratio = (value / maxVal).coerceIn(0.06f, 1f)
                        val barHeight = size.height * ratio
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - barHeight
                        drawRoundRect(
                            color = if (idx % 2 == 0) CreamBeige else HeritageGold,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    metrics.forEach { (label, value) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${value.toInt()}", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    ParchmentCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = OnGlassInkMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdminStudentsPanel(
    users: List<UserProfile>,
    groups: List<HalaqahGroup>,
    vm: AdminViewModel
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var assigningUser by remember { mutableStateOf<UserProfile?>(null) }

    val usersWithWhatsApp = remember(users) {
        users.filter { it.whatsappNumber.isNotBlank() || it.phone.isNotBlank() }
    }
    val filtered = remember(users, query) {
        if (query.isBlank()) users
        else users.filter {
            it.displayName.contains(query, true) ||
                it.email.contains(query, true) ||
                it.phone.contains(query, true) ||
                it.whatsappNumber.contains(query, true) ||
                it.gender.contains(query, true) ||
                it.assignedGroupIds.any { gid -> gid.contains(query, true) }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CreamBeige,
        unfocusedBorderColor = GlassBorderCream,
        focusedContainerColor = SmokedSheetSurfaceElevated,
        unfocusedContainerColor = SmokedGlassPillFill,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = CreamBeige,
        unfocusedLabelColor = OnGlassInkMuted,
        cursorColor = CreamBeige
    )

    assigningUser?.let { target ->
        var groupIdsText by remember(target.userId) {
            mutableStateOf(target.assignedGroupIds.joinToString(", "))
        }
        AlertDialog(
            onDismissRequest = { assigningUser = null },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Assign Group IDs",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${target.displayName.ifBlank { target.email }} (${target.gender.ifBlank { "Gender unset" }})",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted
                    )
                    OutlinedTextField(
                        value = groupIdsText,
                        onValueChange = { groupIdsText = it },
                        label = { Text("Group IDs (comma separated)") },
                        placeholder = { Text("e.g. GRP-01, HIFZ-A") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("assign_group_ids_input")
                    )
                    if (groups.isNotEmpty()) {
                        Text(
                            text = "Tap a group to add/remove:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            fontWeight = FontWeight.SemiBold
                        )
                        val currentList = groupIdsText.split(",").map { it.trim().uppercase() }.filter { it.isNotBlank() }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(groups, key = { it.id }) { g ->
                                val code = g.groupCode.ifBlank { g.id }.uppercase()
                                val selected = currentList.any { it.equals(code, ignoreCase = true) || it.equals(g.id, ignoreCase = true) }
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val updated = if (selected) {
                                            currentList.filterNot { it.equals(code, ignoreCase = true) || it.equals(g.id, ignoreCase = true) }
                                        } else {
                                            (currentList + code).distinct()
                                        }
                                        groupIdsText = updated.joinToString(", ")
                                    },
                                    label = {
                                        Text("${code}${if (g.gender.isNotBlank() && g.gender != "All") " • ${g.gender}" else ""}")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SmokedGlassPillFill,
                                        labelColor = CreamBeige,
                                        selectedContainerColor = CreamBeige,
                                        selectedLabelColor = DarkEmerald
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = GlassBorderCream,
                                        selectedBorderColor = CreamBeige
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = groupIdsText.split(",")
                            .map { it.trim().uppercase() }
                            .filter { it.isNotBlank() }
                            .distinct()
                        vm.updateStudentAssignedGroups(target.userId.ifBlank { target.id }, cleaned)
                        assigningUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("save_assigned_groups_btn")
                ) { Text("Save Group IDs", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { assigningUser = null }) {
                    Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ParchmentCard(borderColor = GlassBorderCream) {
                Text(
                    text = "Collected WhatsApp Directory (${usersWithWhatsApp.size} / ${users.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Export all onboarding WhatsApp numbers, genders, emails, and assigned Group IDs for academy broadcasts.",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val csv = buildString {
                                appendLine("Name,Gender,WhatsApp,Email,Role,AssignedGroupIds")
                                users.forEach { u ->
                                    val wa = u.whatsappNumber.ifBlank { u.phone }.replace(",", " ")
                                    val nm = u.displayName.replace(",", " ")
                                    val gIds = u.assignedGroupIds.joinToString("|")
                                    appendLine("$nm,${u.gender},$wa,${u.email},${u.role},$gIds")
                                }
                            }
                            ExternalIntents.shareText(context, "AL MAQRA WhatsApp Student Directory", csv)
                        },
                        enabled = users.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("admin_export_whatsapp_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val numbers = usersWithWhatsApp
                                .map { u -> "${u.displayName.ifBlank { "Student" }}: ${u.whatsappNumber.ifBlank { u.phone }}" }
                                .joinToString("\n")
                            ExternalIntents.copyToClipboard(context, "AL MAQRA WhatsApp Numbers", numbers)
                        },
                        enabled = usersWithWhatsApp.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.weight(1f).testTag("admin_copy_whatsapp_btn")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Numbers", color = CreamBeige, maxLines = 1)
                    }
                }
            }
        }
        item { InstantSearchBar(query, { query = it }, "Search students by name, email, WhatsApp, gender, or Group ID...") }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.People, "No students found", "Signed-in learners appear here automatically.") }
        } else {
            items(filtered, key = { it.id }) { u ->
                val waNumber = u.whatsappNumber.ifBlank { u.phone }
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = u.displayName.ifBlank { "Unnamed Learner" },
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (u.gender.isNotBlank()) {
                                StatusPill(u.gender, SmokedGlassPillFill, CreamBeige)
                            }
                            StatusPill(u.role.replaceFirstChar { it.uppercaseChar() })
                        }
                    }
                    Text(u.email, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WhatsApp: ${waNumber.ifBlank { "Not set" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CreamBeige,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Group IDs: ${u.assignedGroupIds.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Unassigned"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                            Text(
                                text = "Reading: ${u.totalReadingMinutes}m • Credit: ₹${u.referralCreditsInr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                        }
                        if (waNumber.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    ExternalIntents.openWhatsApp(
                                        context = context,
                                        phoneNumber = waNumber,
                                        message = "Assalamu Alaikum ${u.displayName}, reaching out from AL MAQRA Academy."
                                    )
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp student", tint = CreamBeige)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { assigningUser = u },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.fillMaxWidth().testTag("assign_groups_btn_${u.id}")
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Assign Group IDs", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEnrollmentsPanel(enrollments: List<Enrollment>, groups: List<HalaqahGroup>, vm: AdminViewModel) {
    var pendingDelete by remember { mutableStateOf<Enrollment?>(null) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CreamBeige,
        unfocusedBorderColor = GlassBorderCream,
        focusedContainerColor = SmokedSheetSurfaceElevated,
        unfocusedContainerColor = SmokedGlassPillFill,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = CreamBeige,
        unfocusedLabelColor = OnGlassInkMuted,
        cursorColor = CreamBeige
    )

    pendingDelete?.let { enr ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SmokedSheetSurface,
            title = { Text("Delete Enrollment?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Permanently remove ${enr.studentName}'s registration for ${enr.courseTitle}?", color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteEnrollment(enr.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald)
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold) }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (enrollments.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.HowToReg, "No enrollments yet", "Student enrollment requests appear here for assessment and allocation.") }
        } else {
            items(enrollments, key = { it.id }) { enr ->
                var feedback by remember(enr.id) { mutableStateOf(enr.assessmentFeedback) }
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${enr.studentName} • ${enr.courseTitle}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(
                                text = enr.status.replace('_', ' '),
                                containerColor = if (enr.status == "allocated") EmeraldSoftTint else StatusWarningBg,
                                contentColor = if (enr.status == "allocated") SoftEmerald else StatusWarningText
                            )
                            IconButton(onClick = { pendingDelete = enr }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Enrollment", tint = StatusErrorText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text("${enr.feePlan.uppercase()} (₹${enr.amountInr}) • ${enr.studentPhone} • ${enr.preferredTiming}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = feedback,
                        onValueChange = { feedback = it },
                        label = { Text("Assessment Feedback / Allocation Note") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { vm.updateEnrollment(enr, "assessment_scheduled", feedback.ifBlank { "Assessment interview scheduled." }, enr.allocatedGroupId) },
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.weight(1f)
                        ) { Text("Assess", color = CreamBeige, fontWeight = FontWeight.SemiBold) }
                        Button(
                            onClick = { vm.updateEnrollment(enr, "allocated", feedback.ifBlank { "Allocated to class batch." }, groups.firstOrNull()?.id.orEmpty()) },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            modifier = Modifier.weight(1f)
                        ) { Text("Allocate", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
