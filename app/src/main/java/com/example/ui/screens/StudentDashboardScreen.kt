package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.CertificatePdfExporter
import com.example.core.ExternalIntents
import com.example.data.model.AcademyConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.Enrollment
import com.example.data.model.HalaqahGroup
import com.example.data.model.Invitation
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.StudyPlan
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText

private enum class StudentSubView {
    NONE,
    SCHEDULE,
    PAYMENTS,
    DONATIONS,
    STUDY_PLANS,
    NOTIFICATIONS,
    INVITE_FRIENDS
}

/**
 * Dedicated Student Dashboard separated cleanly from the Personal Info Profile page.
 * Houses 30-Juz Progress, Schedule & Live Classes, Tests & Teacher Notes,
 * Achievements & Certificates, Razorpay Receipts, Donations, and Study Plans.
 */
@Composable
fun StudentDashboardScreen(
    profile: UserProfile,
    enrollments: List<Enrollment>,
    myGroups: List<HalaqahGroup>,
    payments: List<PaymentRecord>,
    liveClasses: List<LiveClass>,
    juzList: List<JuzProgress>,
    assessments: List<Assessment>,
    certificates: List<Certificate>,
    notifications: List<AppNotification>,
    studyPlans: List<StudyPlan>,
    invitations: List<Invitation>,
    academyConfig: AcademyConfig,
    onOpenCourses: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenProgressEditor: () -> Unit,
    onJoinLiveClass: (LiveClass) -> Unit,
    onCreateStudyPlan: (String, String, Long, Long) -> Unit,
    onCheckInStudyPlan: (StudyPlan) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onRecordReferralShare: () -> Unit,
    pushNotificationsEnabled: Boolean,
    dailyReminderEnabled: Boolean,
    dailyReminderTime: Pair<Int, Int>,
    onTogglePushNotifications: (Boolean) -> Unit,
    onUpdateDailyReminder: (Boolean, Int, Int) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    var activeSubView by remember { mutableStateOf(StudentSubView.NONE) }
    val tabs = listOf("Progress", "Schedule", "Tests", "Achievements", "Notes", "Payments")
    var selectedTab by remember { mutableIntStateOf(0) }

    val completedJuz = remember(juzList) { juzList.count { it.status == "completed" } }
    val inProgressJuz = remember(juzList) { juzList.count { it.status == "in_progress" } }
    val juzByNum = remember(juzList) { juzList.associateBy { it.juzNumber.toInt() } }
    val unreadCount = remember(notifications) { notifications.count { !it.read } }

    if (activeSubView != StudentSubView.NONE) {
        BackHandler { activeSubView = StudentSubView.NONE }
        when (activeSubView) {
            StudentSubView.SCHEDULE -> ScheduleSubScreen(
                liveClasses = liveClasses,
                enrollments = enrollments,
                onBack = { activeSubView = StudentSubView.NONE }
            )
            StudentSubView.PAYMENTS -> PaymentsReceiptsSubScreen(
                payments = payments,
                academyConfig = academyConfig,
                onBack = { activeSubView = StudentSubView.NONE }
            )
            StudentSubView.DONATIONS -> DonationsSubScreen(
                academyConfig = academyConfig,
                profile = profile,
                onShowMessage = onShowMessage,
                onBack = { activeSubView = StudentSubView.NONE }
            )
            StudentSubView.STUDY_PLANS -> StudyPlansSubScreen(
                plans = studyPlans,
                onBack = { activeSubView = StudentSubView.NONE },
                onCreatePlan = onCreateStudyPlan,
                onCheckIn = onCheckInStudyPlan
            )
            StudentSubView.NOTIFICATIONS -> NotificationsSubScreen(
                notifications = notifications,
                pushEnabled = pushNotificationsEnabled,
                dailyReminderEnabled = dailyReminderEnabled,
                dailyReminderTime = dailyReminderTime,
                onTogglePush = onTogglePushNotifications,
                onUpdateDailyReminder = onUpdateDailyReminder,
                onShowToast = onShowMessage,
                onBack = { activeSubView = StudentSubView.NONE },
                onMarkRead = onMarkNotificationRead
            )
            StudentSubView.INVITE_FRIENDS -> InviteFriendsSubScreen(
                profile = profile,
                invitations = invitations,
                academyConfig = academyConfig,
                onBack = { activeSubView = StudentSubView.NONE },
                onRecordShare = onRecordReferralShare
            )
            StudentSubView.NONE -> Unit
        }
        return
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("student_dashboard_screen")
    ) {
        // Dark Emerald Header Canopy
        Surface(
            color = DarkEmerald,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("student_dashboard_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                    }
                    UserAvatar(
                        name = profile.displayName.ifBlank { "Student" },
                        photoUrl = profile.photoUrl,
                        size = 44.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.studentDashboard,
                            style = MaterialTheme.typography.titleLarge,
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile.displayName.ifBlank { "AL MAQRA Learner" }} • $completedJuz/30 Juz • ₹${profile.referralCreditsInr} credit",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkCreamMuted
                        )
                    }
                }
            }
        }

        // Dark Glass Dashboard Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = SmokedSheetSurface.copy(alpha = 0.88f),
            contentColor = CreamBeige,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (selectedTab in tabPositions.indices) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CreamBeige,
                        height = 3.dp
                    )
                }
            },
            divider = { HorizontalDivider(color = GlassBorderCream) }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("student_tab_${label.lowercase()}"),
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == idx) CreamBeige else OnGlassInkMuted
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                // TAB 0: PROGRESS
                0 -> {
                    item {
                        ParchmentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("30-Juz Qur'an Tracker", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                                OutlinedButton(
                                    onClick = onOpenProgressEditor,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GlassBorderCream),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Update Juz", color = CreamBeige, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill("Completed ($completedJuz)", EmeraldSoftTint, SoftEmerald)
                                StatusPill("In progress ($inProgressJuz)", StatusWarningBg, StatusWarningText)
                                StatusPill("Remaining (${30 - completedJuz - inProgressJuz})", SmokedGlassPillFill, OnGlassInkMuted)
                            }
                            Spacer(Modifier.height(12.dp))
                            for (row in 0 until 5) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (col in 1..6) {
                                        val juzNum = row * 6 + col
                                        val jp = juzByNum[juzNum]
                                        val bg = when (jp?.status) {
                                            "completed" -> CreamBeige
                                            "in_progress" -> HeritageGoldSoft
                                            else -> SmokedGlassPillFill
                                        }
                                        val fg = when (jp?.status) {
                                            "completed" -> DarkEmerald
                                            "in_progress" -> HeritageGold
                                            else -> PureWhite
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (jp?.status == "completed") CreamBeige else GlassBorderCream),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .clickable { onOpenProgressEditor() }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("$juzNum", style = MaterialTheme.typography.labelLarge, color = fg, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        val memorizedPages = completedJuz * 20
                        val memorizedSurahs = juzList.sumOf { it.memorizedSurahsCount }
                        val memorizedAyahs = completedJuz * 208
                        val estimatedLetters = memorizedAyahs * 42
                        val gainedDeeds = estimatedLetters * 10
                        ParchmentCard {
                            Text("Learning & Recitation Statistics", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudentStatBox("Reading Time", "${profile.totalReadingMinutes}m", Modifier.weight(1f))
                                StudentStatBox("Attended", "${profile.attendedSessionsCount}", Modifier.weight(1f))
                                StudentStatBox("Tests", "${assessments.size}", Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudentStatBox("Mem. Pages", "$memorizedPages", Modifier.weight(1f))
                                StudentStatBox("Mem. Surahs", "$memorizedSurahs", Modifier.weight(1f))
                                StudentStatBox("Mem. Juz", "$completedJuz/30", Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudentStatBox("Est. Ayahs", "$memorizedAyahs", Modifier.weight(1f))
                                StudentStatBox("Est. Letters", "$estimatedLetters", Modifier.weight(1f))
                                StudentStatBox("Hasanat", "$gainedDeeds", Modifier.weight(1f))
                            }
                        }
                    }
                }

                // TAB 1: SCHEDULE & CLASSES
                1 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudentTileCard(
                                icon = Icons.Rounded.School,
                                title = "My Courses",
                                countLabel = "${enrollments.size} enrolled",
                                onClick = onOpenCourses,
                                modifier = Modifier.weight(1f)
                            )
                            StudentTileCard(
                                icon = Icons.Rounded.Groups,
                                title = "My Class Groups",
                                countLabel = "${myGroups.size} joined",
                                onClick = onOpenClasses,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudentTileCard(
                                icon = Icons.Rounded.MenuBook,
                                title = "Study Plans",
                                countLabel = "${studyPlans.size} active plan(s)",
                                onClick = { activeSubView = StudentSubView.STUDY_PLANS },
                                modifier = Modifier.weight(1f)
                            )
                            StudentTileCard(
                                icon = Icons.Rounded.Notifications,
                                title = "Alerts",
                                countLabel = if (unreadCount > 0) "$unreadCount unread" else "All caught up",
                                onClick = { activeSubView = StudentSubView.NOTIFICATIONS },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        StudentTileCard(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Full Timetable & Enrollments",
                            countLabel = "${liveClasses.size} live class(es) scheduled",
                            onClick = { activeSubView = StudentSubView.SCHEDULE },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (liveClasses.isNotEmpty()) {
                        items(liveClasses.take(6), key = { it.id }) { lc ->
                            ParchmentCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lc.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                        Text("${lc.teacherName} • ${lc.scheduledLabel}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                                    }
                                    StatusPill(lc.status.uppercase())
                                }
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onJoinLiveClass(lc) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open Live Class & Auto-Attendance", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // TAB 2: TESTS & ASSESSMENTS
                2 -> {
                    if (assessments.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Quiz,
                                title = "No tests yet",
                                subtitle = "Completed teacher assessments and level evaluations will appear here."
                            )
                        }
                    } else {
                        items(assessments, key = { it.id }) { a ->
                            ParchmentCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(a.courseTitle, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                    StatusPill("${a.scorePercent}%", EmeraldSoftTint, SoftEmerald)
                                }
                                Text("${a.levelAssigned} • Teacher: ${a.teacherName}", style = MaterialTheme.typography.bodySmall, color = CreamBeige)
                                if (a.feedback.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                                }
                            }
                        }
                    }
                }

                // TAB 3: ACHIEVEMENTS & CERTIFICATES
                3 -> {
                    item {
                        StudentDashboardAchievementsSection(
                            profile = profile,
                            completedJuz = completedJuz,
                            certificates = certificates
                        )
                    }
                }

                // TAB 4: TEACHER NOTES
                4 -> {
                    item {
                        ParchmentCard {
                            Text("Teacher Summary Note", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = profile.teacherNotesSummary.ifBlank { "No teacher remarks recorded yet. Attend your live class or assessment to receive tailored Tajweed guidance." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnGlassInkMuted
                            )
                        }
                    }
                    val notedAssessments = assessments.filter { it.feedback.isNotBlank() }
                    items(notedAssessments, key = { it.id }) { a ->
                        ParchmentCard {
                            Text("${a.courseTitle} • ${a.teacherName}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        }
                    }
                }

                // TAB 5: PAYMENTS, DONATIONS & INVITES (Razorpay)
                else -> {
                    item {
                        ParchmentCard {
                            StudentActionRow(Icons.Rounded.ReceiptLong, "Razorpay Payments & Receipts", "${payments.size} payment record(s)") {
                                activeSubView = StudentSubView.PAYMENTS
                            }
                            HorizontalDivider(color = SmokedGlassBorderBottom)
                            StudentActionRow(Icons.Rounded.VolunteerActivism, strings.donations, "Support students via Razorpay") {
                                activeSubView = StudentSubView.DONATIONS
                            }
                            HorizontalDivider(color = SmokedGlassBorderBottom)
                            StudentActionRow(Icons.Rounded.CardGiftcard, strings.drawerInviteFriends, "Earn ₹250 course discount") {
                                activeSubView = StudentSubView.INVITE_FRIENDS
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SmokedGlassPillFill,
        border = BorderStroke(1.dp, GlassBorderCream),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted, maxLines = 1)
        }
    }
}

@Composable
private fun StudentTileCard(
    icon: ImageVector,
    title: String,
    countLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ParchmentCard(onClick = onClick, modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SmokedGlassPillFill,
            border = BorderStroke(1.dp, GlassBorderCream),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = CreamBeige)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
        Text(countLabel, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
    }
}

@Composable
private fun StudentActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = CreamBeige)
    }
}

@Composable
private fun StudentDashboardAchievementsSection(
    profile: UserProfile,
    completedJuz: Int,
    certificates: List<Certificate>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SmokedGlassTop,
            border = BorderStroke(1.dp, GlassBorderCream),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Certificates", "My badges").forEachIndexed { idx, label ->
                    val selected = mode == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CreamBeige else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { mode = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) DarkEmerald else CreamBeige,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (mode == 0) {
            InstantSearchBar(
                query = search,
                onQueryChange = { search = it },
                placeholder = "Search for certificates..."
            )
            val filtered = remember(certificates, search) {
                if (search.isBlank()) certificates
                else certificates.filter {
                    it.courseTitle.contains(search, true) || it.certificateNumber.contains(search, true)
                }
            }
            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "No certificates yet",
                    subtitle = "Complete your AL MAQRA course assessments to receive official academy certificates."
                )
            } else {
                filtered.forEach { cert ->
                    ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.45f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                cert.courseTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(cert.certificateNumber, HeritageGoldSoft, HeritageGold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Awarded to ${cert.studentName}", style = MaterialTheme.typography.bodySmall, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        Text("Issued ${cert.issuedDateLabel} • ${cert.teacherName}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        if (cert.remarks.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(cert.remarks, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = withContext(Dispatchers.IO) {
                                            CertificatePdfExporter.downloadCertificatePdf(context, cert)
                                        }
                                        res.onSuccess { savedAt ->
                                            Toast.makeText(context, "Saved PDF: $savedAt", Toast.LENGTH_LONG).show()
                                        }.onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: "Download failed", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("student_download_cert_${cert.id}")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Download PDF", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    ExternalIntents.shareText(
                                        context,
                                        "AL MAQRA Certificate",
                                        "AL MAQRA QUR'AN ACADEMY CERTIFICATE\nAwarded to: ${cert.studentName}\nProgram: ${cert.courseTitle}\nCertificate No: ${cert.certificateNumber}\nTeacher: ${cert.teacherName}\nIssued: ${cert.issuedDateLabel}"
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlassBorderCream),
                                modifier = Modifier.height(48.dp).testTag("student_share_cert_${cert.id}")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share certificate", tint = CreamBeige, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        } else {
            val badges = listOf(
                Triple("First Step", "Started Qur'an journey", true),
                Triple("Steady Reader", "${profile.streakDays}-day reading streak", profile.streakDays >= 3),
                Triple("Juz Achiever", "$completedJuz Juz completed", completedJuz >= 1),
                Triple("Dedicated Learner", "${profile.attendedSessionsCount} sessions attended", profile.attendedSessionsCount >= 1)
            )
            badges.forEach { (title, desc, unlocked) ->
                ParchmentCard(
                    borderColor = if (unlocked) CreamBeige.copy(alpha = 0.55f) else GlassBorderCream
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = if (unlocked) HeritageGold else OnGlassInkMuted)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                            }
                        }
                        StatusPill(
                            text = if (unlocked) "Unlocked" else "Locked",
                            containerColor = if (unlocked) EmeraldSoftTint else SmokedGlassPillFill,
                            contentColor = if (unlocked) SoftEmerald else OnGlassInkMuted
                        )
                    }
                }
            }
        }
    }
}
