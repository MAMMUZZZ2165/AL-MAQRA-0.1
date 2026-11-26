package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademyConfig
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.Teacher
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import com.example.viewmodel.AdminViewModel

enum class AdminModule(val icon: ImageVector) {
    OVERVIEW(Icons.Rounded.Dashboard),
    STUDENTS(Icons.Rounded.People),
    TEACHERS(Icons.Rounded.PersonAdd),
    COURSES(Icons.Rounded.School),
    ENROLLMENTS(Icons.Rounded.HowToReg),
    GROUPS(Icons.Rounded.Groups),
    LIVE_CLASSES(Icons.Rounded.VideoCall),
    PAYMENTS(Icons.Rounded.ReceiptLong),
    INVITATIONS(Icons.Rounded.CardGiftcard),
    ATTENDANCE(Icons.Rounded.Checklist),
    ASSESSMENTS(Icons.Rounded.Quiz),
    CERTIFICATES(Icons.Rounded.WorkspacePremium),
    NOTIFICATIONS(Icons.Rounded.Campaign),
    REPORTS(Icons.Rounded.Assessment),
    SETTINGS(Icons.Rounded.Settings);

    fun label(strings: AppStrings): String = when (this) {
        OVERVIEW -> strings.adminOverview
        STUDENTS -> strings.adminStudents
        TEACHERS -> strings.adminTeachers
        COURSES -> strings.adminCourses
        ENROLLMENTS -> strings.adminEnrollments
        GROUPS -> strings.adminGroups
        LIVE_CLASSES -> strings.adminLiveClasses
        PAYMENTS -> strings.adminPayments
        INVITATIONS -> strings.adminInvitations
        ATTENDANCE -> strings.adminAttendance
        ASSESSMENTS -> strings.adminAssessments
        CERTIFICATES -> strings.adminCertificates
        NOTIFICATIONS -> strings.adminNotifications
        REPORTS -> strings.adminReports
        SETTINGS -> strings.adminSettings
    }
}

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    academyConfig: AcademyConfig,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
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

    var activeModule by remember { mutableStateOf(AdminModule.OVERVIEW) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(WarmParchment)) {
        val isWide = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                NavigationRail(
                    containerColor = PureWhite,
                    modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState())
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepForestGreen)
                    }
                    AdminModule.entries.forEach { module ->
                        NavigationRailItem(
                            selected = activeModule == module,
                            onClick = { activeModule = module },
                            icon = { Icon(module.icon, contentDescription = module.label(strings)) },
                            label = { Text(module.label(strings), maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DeepForestGreen,
                                selectedTextColor = DeepForestGreen,
                                indicatorColor = EmeraldSoftTint
                            )
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // Admin Top Banner
                Surface(color = DeepForestGreen, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isWide) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                                }
                            }
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = HeritageGold)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(strings.drawerAdminPanel, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                                Text(activeModule.label(strings), style = MaterialTheme.typography.labelSmall, color = SecondaryParchment)
                            }
                        }
                        OutlinedButton(
                            onClick = { adminViewModel.seedDefaults() },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HeritageGold)
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Compact Phone Scrollable Module Chips
                if (!isWide) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().background(PureWhite).padding(vertical = 8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AdminModule.entries) { module ->
                            FilterChip(
                                selected = activeModule == module,
                                onClick = { activeModule = module },
                                leadingIcon = { Icon(module.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(module.label(strings)) },
                                modifier = Modifier.testTag("admin_chip_${module.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepForestGreen,
                                    selectedLabelColor = PureWhite,
                                    selectedLeadingIconColor = HeritageGold
                                )
                            )
                        }
                    }
                    HorizontalDivider(color = ParchmentBorder)
                }

                // Module Content
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeModule) {
                        AdminModule.OVERVIEW -> AdminOverviewPanel(users, courses, groups, enrollments, payments, liveClasses)
                        AdminModule.STUDENTS -> AdminStudentsPanel(users)
                        AdminModule.TEACHERS -> AdminTeachersPanel(teachers, adminViewModel)
                        AdminModule.COURSES -> AdminCoursesPanel(courses, adminViewModel)
                        AdminModule.ENROLLMENTS -> AdminEnrollmentsPanel(enrollments, groups, adminViewModel)
                        AdminModule.GROUPS -> AdminGroupsPanel(groups, users, adminViewModel)
                        AdminModule.LIVE_CLASSES -> AdminLiveClassesPanel(liveClasses, users, adminViewModel)
                        AdminModule.PAYMENTS -> AdminPaymentsPanel(payments, adminViewModel)
                        AdminModule.INVITATIONS -> AdminInvitationsPanel(invitations, adminViewModel)
                        AdminModule.ATTENDANCE -> AdminAttendancePanel(liveClasses, users)
                        AdminModule.ASSESSMENTS -> AdminAssessmentsPanel(assessments, users, adminViewModel)
                        AdminModule.CERTIFICATES -> AdminCertificatesPanel(certificates, users, adminViewModel)
                        AdminModule.NOTIFICATIONS -> AdminNotificationsPanel(notifications, users, adminViewModel)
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
    liveClasses: List<LiveClass>
) {
    val verifiedRevenue = remember(payments) { payments.filter { it.status == "verified" }.sumOf { it.amountInr } }
    val pendingPayments = remember(payments) { payments.count { it.status == "pending" } }
    val pendingEnrollments = remember(enrollments) { enrollments.count { it.status == "pending_verification" } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
        // Native Compose Canvas Bar Chart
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
                Text("Academy Activity Snapshot", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Text("Pending Enrollment Reviews: $pendingEnrollments", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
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
                            color = if (idx % 2 == 0) DeepForestGreen else SoftEmerald,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    metrics.forEach { (label, value) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${value.toInt()}", style = MaterialTheme.typography.labelMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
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
        Text(title, style = MaterialTheme.typography.labelMedium, color = TextForestMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdminStudentsPanel(users: List<UserProfile>) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(users, query) {
        if (query.isBlank()) users
        else users.filter {
            it.displayName.contains(query, true) || it.email.contains(query, true) || it.phone.contains(query, true)
        }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { InstantSearchBar(query, { query = it }, "Search students by name, email or phone...") }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.People, "No students found", "Signed-in learners appear here automatically.") }
        } else {
            items(filtered, key = { it.id }) { u ->
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(u.displayName.ifBlank { "Unnamed Learner" }, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill(u.role.replaceFirstChar { it.uppercaseChar() })
                    }
                    Text(u.email, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    Text("Phone: ${u.phone.ifBlank { "Not set" }} • Reading: ${u.totalReadingMinutes}m • Credit: ₹${u.referralCreditsInr}", style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                }
            }
        }
    }
}

@Composable
private fun AdminTeachersPanel(teachers: List<Teacher>, vm: AdminViewModel) {
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }
    var langs by remember { mutableStateOf("English, Malayalam, Arabic") }
    var country by remember { mutableStateOf("India") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Add Teacher", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(name, { name = it }, label = { Text("Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(spec, { spec = it }, label = { Text("Specialization (Tajweed / Hifz)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(langs, { langs = it }, label = { Text("Languages") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.weight(0.7f))
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        vm.createTeacher(name.trim(), spec.trim(), langs.trim(), country.trim())
                        name = ""; spec = ""
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Teacher") }
            }
        }
        items(teachers, key = { it.id }) { t ->
            ParchmentCard {
                Text(t.name, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Text("${t.specialization} • ${t.languages} • ${t.country}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}

@Composable
private fun AdminCoursesPanel(courses: List<Course>, vm: AdminViewModel) {
    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("Beginner") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var groupFee by remember { mutableStateOf("1000") }
    var indFee by remember { mutableStateOf("1500") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Publish New Course", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(arabic, { arabic = it }, label = { Text("Arabic Title (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(level, { level = it }, label = { Text("Level") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(groupFee, { groupFee = it.filter(Char::isDigit) }, label = { Text("Group ₹/mo") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(indFee, { indFee = it.filter(Char::isDigit) }, label = { Text("1-on-1 ₹/mo") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        vm.createCourse(title.trim(), arabic.trim(), "Qur'an Program", level.trim(), teacher.trim(), groupFee.toLongOrNull() ?: 1000L, indFee.toLongOrNull() ?: 1500L)
                        title = ""; arabic = ""
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Create Course") }
            }
        }
        items(courses, key = { it.id }) { c ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(c.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    StatusPill("₹${c.groupFeeInr} / ₹${c.individualFeeInr}")
                }
                Text("${c.level} • ${c.teacherName}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}

@Composable
private fun AdminEnrollmentsPanel(enrollments: List<Enrollment>, groups: List<HalaqahGroup>, vm: AdminViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (enrollments.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.HowToReg, "No enrollments yet", "Student enrollment requests appear here for assessment and allocation.") }
        } else {
            items(enrollments, key = { it.id }) { enr ->
                var feedback by remember(enr.id) { mutableStateOf(enr.assessmentFeedback) }
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${enr.studentName} • ${enr.courseTitle}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill(
                            text = enr.status.replace('_', ' '),
                            containerColor = if (enr.status == "allocated") EmeraldSoftTint else StatusWarningBg,
                            contentColor = if (enr.status == "allocated") DeepForestGreen else StatusWarningText
                        )
                    }
                    Text("${enr.feePlan.uppercase()} (₹${enr.amountInr}) • ${enr.studentPhone} • ${enr.preferredTiming}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = feedback,
                        onValueChange = { feedback = it },
                        label = { Text("Assessment Feedback / Allocation Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { vm.updateEnrollment(enr, "assessment_scheduled", feedback.ifBlank { "Assessment interview scheduled." }, enr.allocatedGroupId) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Assess", color = DeepForestGreen) }
                        Button(
                            onClick = { vm.updateEnrollment(enr, "allocated", feedback.ifBlank { "Allocated to class batch." }, groups.firstOrNull()?.id.orEmpty()) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                            modifier = Modifier.weight(1f)
                        ) { Text("Allocate") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGroupsPanel(groups: List<HalaqahGroup>, users: List<UserProfile>, vm: AdminViewModel) {
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var focus by remember { mutableStateOf("Tajweed Basics") }
    var language by remember { mutableStateOf("English & Malayalam") }
    var schedule by remember { mutableStateOf("Mon, Wed, Fri • 8:00 PM") }
    var isPublic by remember { mutableStateOf(true) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Create Halaqah Group", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(name, { name = it }, label = { Text("Group Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(focus, { focus = it }, label = { Text("Course Focus") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(language, { language = it }, label = { Text("Language") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(schedule, { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isPublic) "Public (Discoverable)" else "Private (Assigned Students Only)", style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                    Switch(checked = isPublic, onCheckedChange = { isPublic = it }, colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepForestGreen))
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        val memberUids = if (isPublic) emptyList() else users.map { it.userId }.filter { it.isNotBlank() }
                        vm.createGroup(name.trim(), "", teacher.trim(), focus.trim(), language.trim(), "All Levels", schedule.trim(), isPublic, memberUids)
                        name = ""
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Create Group") }
            }
        }
        items(groups, key = { it.id }) { g ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(g.name, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    StatusPill(if (g.publicGroup) "Public" else "Private", if (g.publicGroup) EmeraldSoftTint else HeritageGoldSoft, if (g.publicGroup) DeepForestGreen else HeritageGoldDark)
                }
                Text("${g.teacherName} • ${g.schedule} • ${g.memberCount} members", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}

@Composable
private fun AdminLiveClassesPanel(liveClasses: List<LiveClass>, users: List<UserProfile>, vm: AdminViewModel) {
    var title by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var course by remember { mutableStateOf("Tajweed Basics") }
    var timeLabel by remember { mutableStateOf("Tomorrow • 8:30 PM IST") }
    var meetLink by remember { mutableStateOf("https://meet.google.com/") }
    var status by remember { mutableStateOf("upcoming") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Schedule Live Google Meet Class", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Session Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(course, { course = it }, label = { Text("Course") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(timeLabel, { timeLabel = it }, label = { Text("Date & Time Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(meetLink, { meetLink = it }, label = { Text("Google Meet URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("upcoming", "ongoing").forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.replaceFirstChar { it.uppercaseChar() }) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        val uids = users.map { it.userId }.filter { it.isNotBlank() }
                        vm.scheduleLiveClass(title.trim(), teacher.trim(), course.trim(), timeLabel.trim(), 45L, status, meetLink.trim(), uids, "")
                        title = ""
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Publish Live Class (${users.size} Students Authorized)") }
            }
        }
        items(liveClasses, key = { it.id }) { lc ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(lc.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    StatusPill(lc.status.uppercase())
                }
                Text("${lc.teacherName} • ${lc.scheduledLabel} • Attended: ${lc.attendeeUids.size}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { vm.updateLiveClassStatus(lc.id, "ongoing", "Class is live now — join via Google Meet.") }, modifier = Modifier.weight(1f)) {
                        Text("Go Live", color = DeepForestGreen)
                    }
                    OutlinedButton(onClick = { vm.updateLiveClassStatus(lc.id, "completed", "") }, modifier = Modifier.weight(1f)) {
                        Text("Complete", color = DeepForestGreen)
                    }
                    OutlinedButton(onClick = { vm.updateLiveClassStatus(lc.id, "rescheduled", "Rescheduled by academy admin.") }, modifier = Modifier.weight(1f)) {
                        Text("Reschedule", color = StatusWarningText)
                    }
                }
            }
        }
    }
}
