package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.Enrollment
import com.example.data.model.Invitation
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.StudyPlan
import com.example.data.model.UserProfile
import com.example.ui.components.AlMaqraCrestLogo
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.TextForestMuted

enum class ProfileSubSection {
    NONE,
    PERSONAL_INFO,
    SCHEDULE,
    TESTS,
    ACHIEVEMENTS,
    CERTIFICATES,
    TEACHER_NOTES,
    PAYMENTS,
    DONATIONS,
    STUDY_PLANS,
    NOTIFICATIONS,
    INVITE_FRIENDS,
    SETTINGS,
    ABOUT
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    isAdmin: Boolean,
    enrollments: List<Enrollment>,
    payments: List<PaymentRecord>,
    liveClasses: List<LiveClass>,
    juzList: List<JuzProgress>,
    assessments: List<Assessment>,
    certificates: List<Certificate>,
    notifications: List<AppNotification>,
    studyPlans: List<StudyPlan>,
    invitations: List<Invitation>,
    academyConfig: AcademyConfig,
    initialSubSection: ProfileSubSection = ProfileSubSection.NONE,
    onConsumeInitialSubSection: () -> Unit = {},
    onOpenCourses: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onUpdateProfile: (String, String, AppLanguage, Long, Boolean, Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateStudyPlan: (String, String, Long, Long) -> Unit,
    onCheckInStudyPlan: (StudyPlan) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onRecordReferralShare: () -> Unit
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var activeSection by remember(initialSubSection) {
        if (initialSubSection != ProfileSubSection.NONE) {
            onConsumeInitialSubSection()
        }
        mutableStateOf(initialSubSection)
    }

    if (activeSection != ProfileSubSection.NONE) {
        BackHandler { activeSection = ProfileSubSection.NONE }
        when (activeSection) {
            ProfileSubSection.PERSONAL_INFO -> PersonalInfoSubScreen(
                profile = profile,
                currentLanguage = currentLanguage,
                onBack = { activeSection = ProfileSubSection.NONE },
                onSave = { name, phone, lang, goal, showGroup, reminders ->
                    onUpdateProfile(name, phone, lang, goal, showGroup, reminders)
                    activeSection = ProfileSubSection.NONE
                }
            )
            ProfileSubSection.SETTINGS -> LanguageSettingsSubScreen(
                currentLanguage = currentLanguage,
                onBack = { activeSection = ProfileSubSection.NONE },
                onSelectLanguage = onSelectLanguage
            )
            ProfileSubSection.ABOUT -> AboutAlMaqraSubScreen(
                academyConfig = academyConfig,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.PAYMENTS -> PaymentsReceiptsSubScreen(
                payments = payments,
                academyConfig = academyConfig,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.DONATIONS -> DonationsSubScreen(
                academyConfig = academyConfig,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.STUDY_PLANS -> StudyPlansSubScreen(
                plans = studyPlans,
                onBack = { activeSection = ProfileSubSection.NONE },
                onCreatePlan = onCreateStudyPlan,
                onCheckIn = onCheckInStudyPlan
            )
            ProfileSubSection.NOTIFICATIONS -> NotificationsSubScreen(
                notifications = notifications,
                onBack = { activeSection = ProfileSubSection.NONE },
                onMarkRead = onMarkNotificationRead
            )
            ProfileSubSection.SCHEDULE -> ScheduleSubScreen(
                liveClasses = liveClasses,
                enrollments = enrollments,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.TESTS -> AssessmentsSubScreen(
                assessments = assessments,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.ACHIEVEMENTS -> AchievementsSubScreen(
                profile = profile,
                juzList = juzList,
                certificates = certificates,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.CERTIFICATES -> CertificatesSubScreen(
                certificates = certificates,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.TEACHER_NOTES -> TeacherNotesSubScreen(
                profile = profile,
                assessments = assessments,
                juzList = juzList,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.INVITE_FRIENDS -> InviteFriendsSubScreen(
                profile = profile,
                invitations = invitations,
                academyConfig = academyConfig,
                onBack = { activeSection = ProfileSubSection.NONE },
                onRecordShare = onRecordReferralShare
            )
            ProfileSubSection.NONE -> Unit
        }
        return
    }

    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val completedJuz = remember(juzList) { juzList.count { it.status == "completed" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Student Profile Header Card
        item {
            ParchmentCard(containerColor = DeepForestGreen, borderColor = DeepForestGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(
                        name = profile.displayName.ifBlank { "Student" },
                        photoUrl = profile.photoUrl,
                        size = 62.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "AL MAQRA Learner" },
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryParchment.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                text = profile.role.replaceFirstChar { it.uppercaseChar() },
                                containerColor = PureWhite.copy(alpha = 0.16f),
                                contentColor = PureWhite
                            )
                            StatusPill(
                                text = "$completedJuz/30 Juz • ₹${profile.referralCreditsInr} Credit",
                                containerColor = HeritageGoldSoft,
                                contentColor = HeritageGoldDark
                            )
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                ParchmentCard(
                    containerColor = EmeraldSoftTint,
                    borderColor = SoftEmerald,
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.testTag("profile_admin_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(strings.drawerAdminPanel, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                                Text("Manage students, payments, classes & academy settings", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = DeepForestGreen)
                    }
                }
            }
        }

        // Learning & Account Hub Rows
        item {
            ParchmentCard {
                ProfileRowItem(Icons.Rounded.Person, strings.personalInfo, "Name, phone, daily goal & privacy") {
                    activeSection = ProfileSubSection.PERSONAL_INFO
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.School, strings.myCourses, "${enrollments.size} enrolled course(s)") {
                    onOpenCourses()
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.BarChart, strings.progress, "$completedJuz/30 Juz tracked") {
                    onOpenProgress()
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.CalendarMonth, strings.schedule, "${liveClasses.size} scheduled class(es)") {
                    activeSection = ProfileSubSection.SCHEDULE
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.MenuBook, strings.drawerStudyPlans, "${studyPlans.size} active plan(s)") {
                    activeSection = ProfileSubSection.STUDY_PLANS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.Quiz, strings.tests, "${assessments.size} teacher assessment(s)") {
                    activeSection = ProfileSubSection.TESTS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.EmojiEvents, strings.achievements, "Milestones & streaks") {
                    activeSection = ProfileSubSection.ACHIEVEMENTS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.WorkspacePremium, strings.certificates, "${certificates.size} issued certificate(s)") {
                    activeSection = ProfileSubSection.CERTIFICATES
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.EditNote, strings.teacherNotes, "Recitation & Tajweed remarks") {
                    activeSection = ProfileSubSection.TEACHER_NOTES
                }
            }
        }

        // Finance, Community & Preferences
        item {
            ParchmentCard {
                ProfileRowItem(Icons.Rounded.ReceiptLong, strings.payments, "${payments.size} payment record(s)") {
                    activeSection = ProfileSubSection.PAYMENTS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.VolunteerActivism, strings.donations, strings.donationsSubtitle) {
                    activeSection = ProfileSubSection.DONATIONS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.CardGiftcard, strings.drawerInviteFriends, "Earn ₹250 course discount") {
                    activeSection = ProfileSubSection.INVITE_FRIENDS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(
                    Icons.Rounded.Notifications,
                    strings.notificationsTitle,
                    if (unreadCount > 0) "$unreadCount unread update(s)" else "All caught up"
                ) {
                    activeSection = ProfileSubSection.NOTIFICATIONS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.Settings, strings.drawerSettings, "${strings.languageSettingTitle}: ${currentLanguage.nativeLabel}") {
                    activeSection = ProfileSubSection.SETTINGS
                }
                HorizontalDivider(color = ParchmentBorder)
                ProfileRowItem(Icons.Rounded.Info, strings.drawerAbout, strings.tagline) {
                    activeSection = ProfileSubSection.ABOUT
                }
            }
        }
    }
}

@Composable
private fun ProfileRowItem(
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
            Icon(icon, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextForestMuted)
    }
}

@Composable
internal fun SubScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepForestGreen)
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PersonalInfoSubScreen(
    profile: UserProfile,
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    onSave: (String, String, AppLanguage, Long, Boolean, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var displayName by remember { mutableStateOf(profile.displayName) }
    var phone by remember { mutableStateOf(profile.phone) }
    var goalText by remember { mutableStateOf(profile.dailyGoalMinutes.toString()) }
    var selectedLang by remember { mutableStateOf(currentLanguage) }
    var showProgressToGroup by remember { mutableStateOf(profile.showProgressToGroup) }
    var remindersEnabled by remember { mutableStateOf(profile.remindersEnabled) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(strings.personalInfo, onBack) }
        item {
            ParchmentCard {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp / Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Qur'an Goal (minutes)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show progress in Halaqah groups", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        Text("Share your learning milestones with group members", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    }
                    Switch(
                        checked = showProgressToGroup,
                        onCheckedChange = { showProgressToGroup = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepForestGreen)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Class & Daily Wird Reminders", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        Text("Receive study and live class reminders", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { remindersEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepForestGreen)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val goal = goalText.toLongOrNull()?.coerceIn(5L, 240L) ?: 20L
                        onSave(displayName.trim(), phone.trim(), selectedLang, goal, showProgressToGroup, remindersEnabled)
                    },
                    enabled = displayName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_profile_btn")
                ) {
                    Text(strings.saveChanges, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LanguageSettingsSubScreen(
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerSettings, onBack) }
        item {
            ParchmentCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = DeepForestGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.languageSettingTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Selecting Arabic or Urdu automatically switches the entire interface to right-to-left (RTL) and matches your Qur'an translation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextForestMuted
                )
                Spacer(Modifier.height(12.dp))
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectLanguage(lang) }
                            .testTag("lang_option_${lang.code}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) EmeraldSoftTint else SecondaryParchment.copy(alpha = 0.55f),
                        border = BorderStroke(1.5.dp, if (selected) DeepForestGreen else ParchmentBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang.nativeLabel, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (lang.rtl) "RTL Layout • ${lang.quranTranslationEdition}" else "LTR Layout • ${lang.quranTranslationEdition}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextForestMuted
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = DeepForestGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutAlMaqraSubScreen(
    academyConfig: AcademyConfig,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(strings.drawerAbout, onBack) }
        item {
            ParchmentCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlMaqraCrestLogo(size = 84.dp)
                    Text("المَقرأ", fontFamily = AmiriArabic, fontSize = 34.sp, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text(academyConfig.academyName, style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text("${strings.tagline} • ${strings.vision}", style = MaterialTheme.typography.bodySmall, color = SoftEmerald)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "AL MAQRA is dedicated to making structured, compassionate, and authentic Holy Qur'an education accessible to learners worldwide across Tajweed, Nazira, Hifz, Daura, and Recitation Correction.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextForestMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("WhatsApp Support: ${academyConfig.whatsappNumber}", style = MaterialTheme.typography.labelLarge, color = DeepForestGreen)
                }
            }
        }
    }
}
