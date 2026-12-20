package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ExternalIntents
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.JuzProgress
import com.example.data.model.StudyPlan
import com.example.data.model.UserProfile
import com.example.ui.components.AlMaqraCrestLogo
import com.example.ui.components.GlassBentoCard
import com.example.ui.components.GlassCircularIconButton
import com.example.ui.components.GlassSettingPillRow
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmParchment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ProfileSubSection {
    NONE,
    PERSONAL_INFO,
    DONATIONS,
    STUDY_PLANS,
    NOTIFICATIONS,
    SETTINGS,
    ABOUT
}

/**
 * Clean Personal Information Profile Page.
 * All Student Dashboard features (Progress, Schedule, Tests, Achievements, Notes, Payments)
 * now live in the dedicated StudentDashboardScreen.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    roleBadgeLabel: String = "",
    juzProgress: List<JuzProgress> = emptyList(),
    notifications: List<AppNotification>,
    studyPlans: List<StudyPlan>,
    academyConfig: AcademyConfig,
    initialSubSection: ProfileSubSection = ProfileSubSection.NONE,
    onConsumeInitialSubSection: () -> Unit = {},
    onUpdateProfile: (String, String, AppLanguage, Long, Boolean, Boolean, String, String, String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateStudyPlan: (String, String, Long, Long) -> Unit,
    onCheckInStudyPlan: (StudyPlan) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onDeleteNotification: (String) -> Unit = {},
    onClearAllNotifications: () -> Unit = {},
    offlineModeEnabled: Boolean = false,
    cachedSurahsCount: Int = 0,
    cachedAyahsCount: Int = 0,
    onToggleOfflineMode: (Boolean) -> Unit = {},
    onClearOfflineCache: () -> Unit = {},
    onOpenOfflineQuran: () -> Unit = {},
    pushNotificationsEnabled: Boolean = true,
    dailyReminderEnabled: Boolean = false,
    dailyReminderTime: Pair<Int, Int> = 6 to 30,
    onTogglePushNotifications: (Boolean) -> Unit = {},
    onUpdateDailyReminder: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
    onOpenProgress: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var activeSection by remember { mutableStateOf(ProfileSubSection.NONE) }
    val completedJuz = remember(juzProgress) { juzProgress.count { it.status == "completed" } }
    val formattedReminder = remember(dailyReminderTime) {
        String.format(Locale.ENGLISH, "%02d:%02d", dailyReminderTime.first, dailyReminderTime.second)
    }

    LaunchedEffect(initialSubSection) {
        if (initialSubSection != ProfileSubSection.NONE) {
            activeSection = initialSubSection
            onConsumeInitialSubSection()
        }
    }

    if (activeSection != ProfileSubSection.NONE) {
        BackHandler { activeSection = ProfileSubSection.NONE }
        when (activeSection) {
            ProfileSubSection.PERSONAL_INFO -> PersonalInfoSubScreen(
                profile = profile,
                currentLanguage = currentLanguage,
                onBack = { activeSection = ProfileSubSection.NONE },
                onSave = { name, phone, lang, goal, showGroup, reminders, country, dob, gender ->
                    onUpdateProfile(name, phone, lang, goal, showGroup, reminders, country, dob, gender)
                    activeSection = ProfileSubSection.NONE
                }
            )
            ProfileSubSection.SETTINGS -> LanguageSettingsSubScreen(
                currentLanguage = currentLanguage,
                offlineModeEnabled = offlineModeEnabled,
                cachedSurahsCount = cachedSurahsCount,
                cachedAyahsCount = cachedAyahsCount,
                onToggleOfflineMode = onToggleOfflineMode,
                onClearOfflineCache = onClearOfflineCache,
                onOpenOfflineQuran = onOpenOfflineQuran,
                onBack = { activeSection = ProfileSubSection.NONE },
                onSelectLanguage = onSelectLanguage
            )
            ProfileSubSection.ABOUT -> AboutAlMaqraSubScreen(
                academyConfig = academyConfig,
                onBack = { activeSection = ProfileSubSection.NONE }
            )
            ProfileSubSection.DONATIONS -> DonationsSubScreen(
                academyConfig = academyConfig,
                profile = profile,
                onShowMessage = onShowMessage,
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
                pushEnabled = pushNotificationsEnabled,
                dailyReminderEnabled = dailyReminderEnabled,
                dailyReminderTime = dailyReminderTime,
                onTogglePush = onTogglePushNotifications,
                onUpdateDailyReminder = onUpdateDailyReminder,
                onShowToast = onShowMessage,
                onBack = { activeSection = ProfileSubSection.NONE },
                onMarkRead = onMarkNotificationRead,
                onDeleteNotification = onDeleteNotification,
                onClearAllNotifications = onClearAllNotifications
            )
            ProfileSubSection.NONE -> Unit
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("personal_profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top User Summary Frosted Card with Circular Avatar + 3-Column Mini-Stat Row
        item {
            GlassBentoCard(
                cornerRadius = 28.dp,
                contentPadding = 18.dp,
                modifier = Modifier.testTag("personal_info_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    UserAvatar(
                        name = profile.displayName.ifBlank { "Member" },
                        photoUrl = profile.photoUrl,
                        size = 66.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = profile.displayName.ifBlank { "AL MAQRA Learner" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnGlassInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOf(
                                profile.country.ifBlank { "India" },
                                profile.email.ifBlank { "" }
                            ).filter { it.isNotBlank() }.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (roleBadgeLabel.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            StatusPill(
                                text = roleBadgeLabel,
                                containerColor = CreamBeige.copy(alpha = 0.16f),
                                contentColor = CreamBeige
                            )
                        }
                    }
                    GlassCircularIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Edit personal info",
                        onClick = { activeSection = ProfileSubSection.PERSONAL_INFO },
                        darkBackdrop = false,
                        size = 40.dp,
                        testTag = "edit_personal_info_btn"
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 3-Column Mini-Stat Row inside Frosted Container (Matches Mockup)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMiniStatTile(
                        label = "Juz Done",
                        value = "$completedJuz/30",
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMiniStatTile(
                        label = "Streak",
                        value = "${profile.streakDays} d",
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMiniStatTile(
                        label = "Daily Goal",
                        value = "${profile.dailyGoalMinutes} m",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Account Settings Section (Grouped Smoked-Glass Container Matching Mockup)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Account Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnDarkCream,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )

                GlassBentoCard(
                    cornerRadius = 26.dp,
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassSettingPillRow(
                            icon = Icons.Outlined.Person,
                            title = strings.personalInfo,
                            subtitle = "${profile.gender.ifBlank { "Update gender" }} • ${profile.whatsappNumber.ifBlank { profile.phone }.ifBlank { "Add phone" }}",
                            embedded = true,
                            onClick = { activeSection = ProfileSubSection.PERSONAL_INFO }
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.NotificationsActive,
                            title = "Daily Reminder",
                            subtitle = if (dailyReminderEnabled) "Scheduled daily at $formattedReminder" else "Off • Tap to toggle",
                            embedded = true,
                            onClick = {
                                onUpdateDailyReminder(!dailyReminderEnabled, dailyReminderTime.first, dailyReminderTime.second)
                            },
                            trailing = {
                                Switch(
                                    checked = dailyReminderEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateDailyReminder(enabled, dailyReminderTime.first, dailyReminderTime.second)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DarkEmerald,
                                        checkedTrackColor = CreamBeige,
                                        uncheckedThumbColor = CreamBeige,
                                        uncheckedTrackColor = SmokedGlassPillFill,
                                        uncheckedBorderColor = GlassBorderCream
                                    )
                                )
                            }
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.Notifications,
                            title = "Push Notifications",
                            subtitle = if (pushNotificationsEnabled) "Live classes & announcements active" else "Muted",
                            embedded = true,
                            onClick = { onTogglePushNotifications(!pushNotificationsEnabled) },
                            trailing = {
                                Switch(
                                    checked = pushNotificationsEnabled,
                                    onCheckedChange = onTogglePushNotifications,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DarkEmerald,
                                        checkedTrackColor = CreamBeige,
                                        uncheckedThumbColor = CreamBeige,
                                        uncheckedTrackColor = SmokedGlassPillFill,
                                        uncheckedBorderColor = GlassBorderCream
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        // 3. Preferences Section (Grouped Smoked-Glass Container Matching Mockup)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnDarkCream,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )

                GlassBentoCard(
                    cornerRadius = 26.dp,
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassSettingPillRow(
                            icon = Icons.Outlined.BarChart,
                            title = "Progress & Analytics",
                            subtitle = "$completedJuz of 30 Juz • ${profile.totalReadingMinutes} min read",
                            embedded = true,
                            onClick = onOpenProgress
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.Folder,
                            title = strings.drawerStudyPlans,
                            subtitle = "${studyPlans.size} active plans",
                            embedded = true,
                            onClick = { activeSection = ProfileSubSection.STUDY_PLANS }
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.Language,
                            title = "Language & App Settings",
                            subtitle = currentLanguage.nativeLabel,
                            embedded = true,
                            onClick = { activeSection = ProfileSubSection.SETTINGS }
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = strings.donations,
                            subtitle = strings.donationsSubtitle,
                            embedded = true,
                            onClick = { activeSection = ProfileSubSection.DONATIONS }
                        )

                        GlassSettingPillRow(
                            icon = Icons.Outlined.Info,
                            title = strings.drawerAbout,
                            subtitle = "AL MAQRA Academy mission & contact",
                            embedded = true,
                            onClick = { activeSection = ProfileSubSection.ABOUT }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMiniStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF425E51).copy(alpha = 0.36f),
        border = BorderStroke(0.9.dp, GlassBorderCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun SubScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlassCircularIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            darkBackdrop = false,
            size = 40.dp
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = OnDarkCream,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalInfoSubScreen(
    profile: UserProfile,
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    onSave: (String, String, AppLanguage, Long, Boolean, Boolean, String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var displayName by remember { mutableStateOf(profile.displayName) }
    var phone by remember { mutableStateOf(profile.whatsappNumber.ifBlank { profile.phone }) }
    var country by remember { mutableStateOf(profile.country.ifBlank { "India" }) }
    var dateOfBirth by remember { mutableStateOf(profile.dateOfBirth) }
    var gender by remember {
        mutableStateOf(
            when {
                profile.gender.equals("Male", ignoreCase = true) -> "Male"
                profile.gender.equals("Female", ignoreCase = true) -> "Female"
                else -> ""
            }
        )
    }
    var goalText by remember { mutableStateOf(profile.dailyGoalMinutes.toString()) }
    var selectedLang by remember { mutableStateOf(currentLanguage) }
    var showProgressToGroup by remember { mutableStateOf(profile.showProgressToGroup) }
    var remindersEnabled by remember { mutableStateOf(profile.remindersEnabled) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var countryQuery by remember { mutableStateOf("") }

    val countryOptions = remember {
        listOf(
            "India",
            "United Arab Emirates",
            "Saudi Arabia",
            "Qatar",
            "Kuwait",
            "Oman",
            "Bahrain",
            "United Kingdom",
            "United States",
            "Canada",
            "Australia",
            "Malaysia",
            "Singapore",
            "Indonesia",
            "Pakistan",
            "Bangladesh",
            "Sri Lanka",
            "Maldives",
            "Egypt",
            "Turkey",
            "Germany",
            "France",
            "Netherlands",
            "Ireland",
            "New Zealand",
            "South Africa",
            "Nigeria",
            "Kenya",
            "Morocco",
            "Jordan",
            "Other"
        )
    }

    val utcDateFormat = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    if (showDatePicker) {
        val initialDobMillis = remember(dateOfBirth) {
            runCatching {
                if (dateOfBirth.isNotBlank()) utcDateFormat.parse(dateOfBirth)?.time else null
            }.getOrNull()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDobMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateOfBirth = utcDateFormat.format(Date(millis))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("dob_calendar_confirm")
                ) {
                    Text("Confirm", color = CreamBeige, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = OnGlassInkMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showCountryPicker) {
        val filteredCountries = remember(countryQuery) {
            val q = countryQuery.trim()
            if (q.isBlank()) countryOptions else countryOptions.filter { it.contains(q, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = {
                showCountryPicker = false
                countryQuery = ""
            },
            containerColor = SmokedSheetSurface,
            title = {
                Text("Select Country", color = PureWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = countryQuery,
                        onValueChange = { countryQuery = it },
                        placeholder = { Text("Search country...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CreamBeige) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("country_picker_search"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CreamBeige,
                            unfocusedBorderColor = GlassBorderCream,
                            focusedContainerColor = SmokedSheetSurfaceElevated,
                            unfocusedContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            cursorColor = CreamBeige
                        )
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredCountries, key = { it }) { itemCountry ->
                            val isSelected = itemCountry.equals(country, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) CreamBeige else SmokedSheetSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) CreamBeige else GlassBorderCream),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        country = itemCountry
                                        showCountryPicker = false
                                        countryQuery = ""
                                    }
                                    .testTag("country_option_${itemCountry.lowercase().replace(" ", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = itemCountry,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) DarkEmerald else PureWhite,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = DarkEmerald, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showCountryPicker = false
                    countryQuery = ""
                }) {
                    Text("Close", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(strings.personalInfo, onBack) }
        item {
            ParchmentCard {
                val formFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CreamBeige,
                    unfocusedBorderColor = GlassBorderCream,
                    focusedContainerColor = SmokedSheetSurfaceElevated,
                    unfocusedContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = CreamBeige,
                    unfocusedLabelColor = OnGlassInkMuted,
                    cursorColor = CreamBeige
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    colors = formFieldColors
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp / Phone Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = formFieldColors
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Male", "Female").forEach { option ->
                        val isSelected = gender.equals(option, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { gender = option },
                            label = {
                                Text(
                                    text = option,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_gender_${option.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald,
                                selectedLeadingIconColor = DarkEmerald,
                                containerColor = SmokedSheetSurfaceElevated,
                                labelColor = CreamBeige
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
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showCountryPicker = true }
                        .testTag("profile_country_picker")
                ) {
                    OutlinedTextField(
                        value = country,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Country") },
                        leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, tint = ChampagneGold) },
                        trailingIcon = { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Select country", tint = CreamBeige) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = PureWhite,
                            disabledContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                            disabledBorderColor = GlassBorderCream,
                            disabledLabelColor = OnGlassInkMuted,
                            disabledLeadingIconColor = ChampagneGold,
                            disabledTrailingIconColor = CreamBeige
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true }
                            .testTag("profile_dob_picker")
                    ) {
                        OutlinedTextField(
                            value = dateOfBirth.ifBlank { "Tap to choose date" },
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            label = { Text("Date of Birth") },
                            trailingIcon = {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = "Open calendar",
                                    tint = ChampagneGold
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = if (dateOfBirth.isBlank()) OnGlassInkMuted else PureWhite,
                                disabledContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                                disabledBorderColor = GlassBorderCream,
                                disabledLabelColor = OnGlassInkMuted,
                                disabledTrailingIconColor = ChampagneGold
                            )
                        )
                    }
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Daily Goal (min)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.85f),
                        colors = formFieldColors
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show progress in class groups", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                        Text("Share your learning milestones with group members", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    Switch(
                        checked = showProgressToGroup,
                        onCheckedChange = { showProgressToGroup = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Class & Daily Wird Reminders", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                        Text("Receive study and live class reminders", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { remindersEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val goal = goalText.toLongOrNull()?.coerceIn(5L, 240L) ?: 20L
                        onSave(displayName.trim(), phone.trim(), selectedLang, goal, showProgressToGroup, remindersEnabled, country.trim(), dateOfBirth.trim(), gender.trim())
                    },
                    enabled = displayName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(50),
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
    offlineModeEnabled: Boolean = false,
    cachedSurahsCount: Int = 0,
    cachedAyahsCount: Int = 0,
    onToggleOfflineMode: (Boolean) -> Unit = {},
    onClearOfflineCache: () -> Unit = {},
    onOpenOfflineQuran: () -> Unit = {},
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerSettings, onBack) }

        item {
            ParchmentCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = ChampagneGold)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.languageSettingTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Choose English or Arabic. Selecting Arabic automatically switches the entire interface to right-to-left (RTL) and matches your Qur'an translation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(12.dp))
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectLanguage(lang) }
                            .testTag("lang_option_${lang.code}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CreamBeige else SmokedSheetSurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) CreamBeige else GlassBorderCream)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    lang.nativeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) DarkEmerald else PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (lang.rtl) "RTL Layout • ${lang.quranTranslationEdition}" else "LTR Layout • ${lang.quranTranslationEdition}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) DarkEmerald.copy(alpha = 0.78f) else OnGlassInkMuted
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = DarkEmerald)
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
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("visionary_about_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubScreenHeader(strings.drawerAbout, onBack) }

        // Section 1: About AL MAQRA (Tradition meets next-gen EdTech)
        item {
            VisionaryAboutCard(
                containerColor = SmokedGlassTop,
                watermarkColor = CreamBeige.copy(alpha = 0.08f),
                borderColor = GlassBorderCream
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SmokedGlassPillFill,
                        border = BorderStroke(1.dp, GlassBorderCream)
                    ) {
                        Text(
                            text = "TRADITION MEETS NEXT-GEN EDTECH",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AlMaqraCrestLogo(size = 80.dp)
                    Text(
                        text = "المَقرأ",
                        fontFamily = AmiriArabic,
                        fontSize = 36.sp,
                        color = CreamBeige,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "About AL MAQRA",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "AL MAQRA unites time-honored classical Qur'anic scholarship (Talaqqi & Ijazah methodology) with intelligent mobile learning tools—empowering children, adults, and Huffaz to perfect every letter with reverence and clarity.",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = OnGlassInkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Section 2: Our Roots & Global Vision (Borderless Qur'anic mastery)
        item {
            VisionaryAboutCard(
                containerColor = SmokedGlassTop,
                watermarkColor = CreamBeige.copy(alpha = 0.07f),
                borderColor = GlassBorderCream
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SmokedGlassPillFill,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column {
                        Text(
                            text = "OUR ROOTS & GLOBAL VISION",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Borderless Qur'anic Mastery",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Rooted in Kerala's rich heritage of authentic Qur'an teaching and expanding globally across continents, AL MAQRA removes every geographical barrier to structured Tajweed Basics, Tajweed Advanced, Qur'an Nazira, Qur'an Hifz, and Qur'an Daura.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = PureWhite
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Every learner begins with a personalized teacher assessment interview—ensuring dignified gender-segregated classrooms, accurate level placement, and heartfelt mentorship.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = OnGlassInkMuted
                )
            }
        }

        // Section 3: Next-Gen Technology (AI Voice Correction, Interactive Qaida, AI Assistant, Live Classrooms)
        item {
            VisionaryAboutCard(
                containerColor = SmokedGlassTop,
                watermarkColor = CreamBeige.copy(alpha = 0.07f),
                borderColor = GlassBorderCream
            ) {
                Text(
                    text = "NEXT-GEN TECHNOLOGY",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = CreamBeige,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Built for Precision & Engagement",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboutTechFeatureRow(
                        icon = Icons.Rounded.RecordVoiceOver,
                        title = "AI Voice Recitation Correction",
                        subtitle = "Real-time word-by-word Green, Yellow, and Red Tajweed feedback as you recite aloud."
                    )
                    AboutTechFeatureRow(
                        icon = Icons.Rounded.ChildCare,
                        title = "Interactive Colorful Kids' Qaida",
                        subtitle = "Playful Alif–Ya flashcards, Harakat, Tanween, and Ghunnah/Shaddah audio mastery for young learners."
                    )
                    AboutTechFeatureRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Instant AI Tajweed Assistant",
                        subtitle = "Fast streaming guidance on Makharij, Sifaat, Madd rules, and daily memorization schedules."
                    )
                    AboutTechFeatureRow(
                        icon = Icons.Rounded.VideoCall,
                        title = "Live Halaqah Classrooms",
                        subtitle = "Dedicated Google Meet classrooms with automatic join/leave attendance tracking and segregated circles."
                    )
                }
            }
        }

        // Section 4: Connect With Us (Official WhatsApp Channel & WhatsApp Assistant)
        item {
            VisionaryAboutCard(
                containerColor = SmokedGlassTop,
                watermarkColor = CreamBeige.copy(alpha = 0.08f),
                borderColor = GlassBorderCream
            ) {
                Text(
                    text = "CONNECT WITH US",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = CreamBeige,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Stay Close to the AL MAQRA Community",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Join our Official WhatsApp Group and follow our Official WhatsApp Channel for daily reminders, Jumu'ah notes, and live class broadcasts, or chat directly with our WhatsApp Assistant.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        ExternalIntents.openWhatsAppGroup(context, academyConfig.whatsappChannelUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CreamBeige,
                        contentColor = DarkEmerald
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("about_whatsapp_group_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Join Official WhatsApp Group", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        ExternalIntents.openOfficialWhatsAppChannel(context)
                    },
                    border = BorderStroke(1.dp, GlassBorderCream),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SmokedGlassPillFill,
                        contentColor = CreamBeige
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("about_whatsapp_channel_btn")
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Follow Official WhatsApp Channel", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        ExternalIntents.openWhatsApp(
                            context = context,
                            message = "Assalamu Alaikum AL MAQRA! I would like to connect with the academy team.",
                            phoneNumber = academyConfig.whatsappNumber
                        )
                    },
                    border = BorderStroke(1.dp, GlassBorderCream),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SmokedGlassPillFill,
                        contentColor = CreamBeige
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("about_whatsapp_assistant_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("WhatsApp Assistant • ${academyConfig.whatsappNumber}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VisionaryAboutCard(
    containerColor: Color,
    watermarkColor: Color,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    GlassBentoCard(
        cornerRadius = 26.dp,
        contentPadding = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle Islamic 8-point geometric star watermark drawn via Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val radius = (size.minDimension * 0.42f).coerceIn(54f, 120f)
                val center = Offset(size.width - radius * 0.45f, radius * 0.55f)
                val starPath = Path()
                val points = 16
                for (i in 0 until points) {
                    val r = if (i % 2 == 0) radius else radius * 0.58f
                    val angle = (i * 2.0 * PI / points) - PI / 2.0
                    val x = center.x + (r * cos(angle)).toFloat()
                    val y = center.y + (r * sin(angle)).toFloat()
                    if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                }
                starPath.close()
                drawPath(path = starPath, color = watermarkColor, style = Stroke(width = 2.2f))
                drawCircle(color = watermarkColor, radius = radius * 0.44f, center = center, style = Stroke(width = 1.6f))
                drawCircle(color = watermarkColor, radius = radius * 0.78f, center = center, style = Stroke(width = 1.2f))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun AboutTechFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SmokedGlassPillFill,
        border = BorderStroke(1.dp, GlassBorderCream)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CreamBeige.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = OnGlassInkMuted
                )
            }
        }
    }
}
