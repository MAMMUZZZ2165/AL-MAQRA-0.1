package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DailyQuotesCodec
import com.example.core.IslamicSpecialDays
import com.example.core.QuranProgressTracker
import com.example.data.model.AcademyConfig
import com.example.data.model.FeedbackEntry
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.UserProfile
import com.example.ui.components.DailyGoalConfigSheet
import com.example.ui.components.DailyProgressGoalCard
import com.example.ui.components.FullQuranKhatmCard
import com.example.ui.components.GlassBentoCard
import com.example.ui.components.GlassSearchPill
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipAnchor
import com.example.ui.components.GlassTooltipPlacement
import com.example.ui.components.KhatmTargetConfigSheet
import com.example.ui.components.LocalPrimaryTooltipTour
import com.example.ui.components.PrimaryTooltipIds
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.glassDropShadow
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class WorldwideCountry(
    val flag: String,
    val name: String
)

private val worldwideCountries = listOf(
    WorldwideCountry("🇮🇳", "India"),
    WorldwideCountry("🇦🇪", "UAE"),
    WorldwideCountry("🇸🇦", "Saudi Arabia"),
    WorldwideCountry("🇶🇦", "Qatar"),
    WorldwideCountry("🇰🇼", "Kuwait"),
    WorldwideCountry("🇴🇲", "Oman"),
    WorldwideCountry("🇬🇧", "United Kingdom"),
    WorldwideCountry("🇺🇸", "United States"),
    WorldwideCountry("🇨🇦", "Canada"),
    WorldwideCountry("🇸🇬", "Singapore"),
    WorldwideCountry("🇲🇾", "Malaysia"),
    WorldwideCountry("🇦🇺", "Australia")
)

private data class TodayStatBentoItem(
    val title: String,
    val metricValue: String,
    val statusLabel: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

private data class HomeQuickTile(
    val title: String,
    val subtitle: String,
    val statusTag: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    academyConfig: AcademyConfig,
    juzProgress: List<JuzProgress> = emptyList(),
    liveClasses: List<LiveClass> = emptyList(),
    myFeedbacks: List<FeedbackEntry> = emptyList(),
    isAdmin: Boolean = false,
    onOpenQuran: (Int?) -> Unit,
    onOpenSelfLearning: () -> Unit = {},
    onOpenAiMentor: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenProgress: () -> Unit = {},
    onOpenLiveClasses: () -> Unit = {},
    onOpenStudentDashboard: () -> Unit,
    onOpenDonations: () -> Unit,
    onOpenWhatsAppAssistant: () -> Unit = {},
    onSubmitFeedback: (rating: Int, category: String, message: String) -> Unit = { _, _, _ -> },
    onUpdateDailyGoal: (unit: String, target: Long) -> Unit = { _, _ -> },
    onUpdateKhatmTarget: (targetDays: Long, applyAsDailyGoal: Boolean, unit: String) -> Unit = { _, _, _ -> },
    onLogRecitationProgress: (addVerses: Long, addPages: Long) -> Unit = { _, _ -> },
    onResetKhatmProgress: (targetDays: Long?) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val tour = LocalPrimaryTooltipTour.current
    val homeListState = rememberLazyListState()
    var comingSoonModal by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showKhatmTargetSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCoursesCtaTip by remember { mutableStateOf(false) }

    LaunchedEffect(tour.activeTooltipId) {
        when (tour.activeTooltipId) {
            PrimaryTooltipIds.TOP_MENU,
            PrimaryTooltipIds.TOP_NOTIFICATIONS -> homeListState.animateScrollToItem(0)
            PrimaryTooltipIds.HOME_DAILY_GOAL -> homeListState.animateScrollToItem(4)
            PrimaryTooltipIds.HOME_EXPLORE_COURSES -> homeListState.animateScrollToItem(5)
            else -> Unit
        }
    }

    comingSoonModal?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { comingSoonModal = null },
            containerColor = SmokedSheetSurface,
            title = { Text(title, color = OnGlassInk, fontWeight = FontWeight.Bold) },
            text = { Text(body, color = OnGlassInkMuted) },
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

    if (showDailyGoalSheet) {
        DailyGoalConfigSheet(
            profile = profile,
            onDismiss = { showDailyGoalSheet = false },
            onSave = { unit, target -> onUpdateDailyGoal(unit, target) }
        )
    }

    if (showKhatmTargetSheet) {
        KhatmTargetConfigSheet(
            profile = profile,
            onDismiss = { showKhatmTargetSheet = false },
            onSave = { days, applyDaily, unit -> onUpdateKhatmTarget(days, applyDaily, unit) },
            onResetKhatm = { days -> onResetKhatmProgress(days) }
        )
    }

    val studentFirstName = remember(profile.displayName) {
        val trimmed = profile.displayName.trim()
        if (trimmed.isBlank()) "Maqra" else trimmed.substringBefore(" ")
    }

    val formattedTodayDate = remember {
        SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date())
    }

    val completedJuz = remember(juzProgress) { juzProgress.count { it.status == "completed" } }
    val activeLiveCount = remember(liveClasses) { liveClasses.count { it.status.equals("live", ignoreCase = true) } }

    val specialDay = remember(
        academyConfig.specialDayNote,
        academyConfig.specialDayBadge,
        academyConfig.specialDayTitle,
        academyConfig.specialDayArabic
    ) {
        IslamicSpecialDays.resolveToday(
            adminCustomNote = academyConfig.specialDayNote,
            adminCustomBadge = academyConfig.specialDayBadge,
            adminCustomTitle = academyConfig.specialDayTitle,
            adminCustomArabic = academyConfig.specialDayArabic
        )
    }

    val quotes = remember(academyConfig.customDailyQuotes) {
        DailyQuotesCodec.resolveQuotes(academyConfig.customDailyQuotes)
    }
    val initialQuoteIndex = remember(quotes.size) {
        if (quotes.isEmpty()) 0 else Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size
    }
    val quotesPagerState = rememberPagerState(
        initialPage = initialQuoteIndex.coerceIn(0, (quotes.size - 1).coerceAtLeast(0)),
        pageCount = { quotes.size.coerceAtLeast(1) }
    )

    LaunchedEffect(quotesPagerState, quotes.size) {
        if (quotes.size > 1) {
            while (true) {
                delay(10_000L)
                if (!quotesPagerState.isScrollInProgress) {
                    val nextPage = (quotesPagerState.currentPage + 1) % quotes.size
                    quotesPagerState.animateScrollToPage(nextPage)
                }
            }
        }
    }

    val todayStats = remember(completedJuz, profile.streakDays, profile.totalReadingMinutes, profile.dailyGoalMinutes, profile.attendedSessionsCount, activeLiveCount) {
        listOf(
            TodayStatBentoItem(
                title = "Juz Progress",
                metricValue = "$completedJuz / 30",
                statusLabel = if (completedJuz > 0) "On Track" else "Start Today",
                icon = Icons.Outlined.MenuBook,
                testTag = "stat_juz_card",
                onClick = onOpenProgress
            ),
            TodayStatBentoItem(
                title = "Daily Streak",
                metricValue = "${profile.streakDays} days",
                statusLabel = if (profile.streakDays >= 3) "Strong" else "Active",
                icon = Icons.Outlined.LocalFireDepartment,
                testTag = "stat_streak_card",
                onClick = onOpenProgress
            ),
            TodayStatBentoItem(
                title = "Daily Goal",
                metricValue = run {
                    val snap = QuranProgressTracker.resolveDailySnapshot(profile)
                    "${snap.completedToday}/${snap.target} ${if (snap.unit == QuranProgressTracker.UNIT_PAGES) "pg" else "ayat"}"
                },
                statusLabel = run {
                    val snap = QuranProgressTracker.resolveDailySnapshot(profile)
                    if (snap.isGoalAchieved) "Achieved" else "${snap.progressPercent}% Done"
                },
                icon = Icons.Outlined.Schedule,
                testTag = "stat_reading_card",
                onClick = { showDailyGoalSheet = true }
            ),
            TodayStatBentoItem(
                title = "Live Sessions",
                metricValue = "${profile.attendedSessionsCount} joined",
                statusLabel = if (activeLiveCount > 0) "$activeLiveCount Live" else "Schedule",
                icon = Icons.Outlined.VideoCall,
                testTag = "stat_live_card",
                onClick = onOpenLiveClasses
            )
        )
    }

    // Core 4 quick-access Bento modules (Mishary MP3 remains strictly in Side Panel)
    val quickTiles = remember(strings, academyConfig.whatsappNumber) {
        listOf(
            HomeQuickTile(
                title = strings.aiAssistantShort,
                subtitle = strings.aiSubtitle,
                statusTag = "AI Mentor",
                icon = Icons.Outlined.AutoAwesome,
                testTag = "quick_ai",
                onClick = onOpenAiMentor
            ),
            HomeQuickTile(
                title = strings.whatsappShort,
                subtitle = academyConfig.whatsappNumber.removePrefix("+91").trim().ifBlank { "Live Support" },
                statusTag = "Direct Chat",
                icon = Icons.AutoMirrored.Rounded.Chat,
                testTag = "quick_whatsapp",
                onClick = onOpenWhatsAppAssistant
            ),
            HomeQuickTile(
                title = strings.studentDashboard,
                subtitle = strings.studentDashboardSubtitle,
                statusTag = "Portal",
                icon = Icons.Outlined.GridView,
                testTag = "quick_student_dashboard",
                onClick = onOpenStudentDashboard
            ),
            HomeQuickTile(
                title = strings.donations,
                subtitle = strings.donationsSubtitle,
                statusTag = "Sadaqah",
                icon = Icons.Outlined.VolunteerActivism,
                testTag = "quick_donations",
                onClick = onOpenDonations
            )
        )
    }

    val filteredSearchLinks = remember(searchQuery, quickTiles) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else {
            val extraLinks = listOf(
                Triple("Courses & Fee Structure", "Explore certified programs", onOpenCourses),
                Triple("Progress & Statistics", "30-Juz tracker & charts", onOpenProgress),
                Triple("Live Classes", "Join scheduled sessions", onOpenLiveClasses)
            )
            val fromTiles = quickTiles.map { Triple(it.title, it.subtitle, it.onClick) }
            (fromTiles + extraLinks).filter { (title, sub, _) ->
                title.lowercase().contains(q) || sub.lowercase().contains(q)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = homeListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Luxurious Greeting & Formatted Date over Dark Emerald Mesh
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${strings.greetingBack} $studentFirstName!",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = OnDarkCream,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.greetingSub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnDarkCreamMuted
                    )
                    Text(
                        text = "Today is $formattedTodayDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnDarkCreamMuted.copy(alpha = 0.72f)
                    )
                }
            }

            // 2. Full-Width Pill-Shaped Frosted Search Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSearchPill(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search courses, AI mentor, live classes...",
                        testTag = "home_search_pill"
                    )

                    if (searchQuery.isNotBlank()) {
                        GlassBentoCard(cornerRadius = 22.dp, contentPadding = 12.dp) {
                            if (filteredSearchLinks.isEmpty()) {
                                Text(
                                    text = "No matching AL MAQRA sections for \"$searchQuery\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted,
                                    modifier = Modifier.padding(6.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    filteredSearchLinks.forEach { (label, sub, action) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    searchQuery = ""
                                                    action()
                                                }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = OnGlassInk,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = sub,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnGlassInkMuted
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = CreamBeige,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Today's Stats — Horizontal Carousel of Tall Smoked-Glass Cards (Matches Mockup)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_todays_stats_unified_box"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeaderRow(
                        title = "Today's Stats",
                        actionText = "View more",
                        onActionClick = onOpenProgress,
                        onDarkSurface = true,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(todayStats) { stat ->
                            TodayStatInnerBoxTile(
                                stat = stat,
                                modifier = Modifier.width(134.dp)
                            )
                        }
                    }
                }
            }

            // 4. Featured Academy Highlight Bento Card (Directly under Today's Stats — Matches Mockup)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = "Featured Academy",
                        actionText = "View more",
                        onActionClick = onOpenCourses,
                        onDarkSurface = true
                    )

                    GlassBentoCard(
                        cornerRadius = 26.dp,
                        contentPadding = 18.dp,
                        onClick = onOpenCourses,
                        modifier = Modifier.testTag("explore_courses_cta")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Structured Qur'an Learning",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 19.sp,
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnGlassInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Personalised recitation & Tajweed with certified Mashayikh",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SmokedGlassPillFill,
                                        border = BorderStroke(0.9.dp, GlassBorderCream)
                                    ) {
                                        Text(
                                            text = "1-on-1 & Group",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CreamBeige,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SmokedGlassPillFill,
                                        border = BorderStroke(0.9.dp, GlassBorderCream)
                                    ) {
                                        Text(
                                            text = "Live Classes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CreamBeige,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                GlassTooltipAnchor(
                                    tooltipId = PrimaryTooltipIds.HOME_EXPLORE_COURSES,
                                    title = "Explore Certified Courses",
                                    description = "Browse 1-on-1 & group Tajweed programs, fee plans & free teacher level assessments.",
                                    icon = Icons.Outlined.School,
                                    placement = GlassTooltipPlacement.ABOVE,
                                    alignment = GlassTooltipAlign.END,
                                    forceVisible = showCoursesCtaTip,
                                    autoDismissMillis = 3800L,
                                    onDismissForced = { showCoursesCtaTip = false }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(CreamBeige)
                                            .border(1.dp, GlassBorderSpecular, CircleShape)
                                            .combinedClickable(
                                                onClick = {
                                                    tour.onTargetInteracted(PrimaryTooltipIds.HOME_EXPLORE_COURSES)
                                                    onOpenCourses()
                                                },
                                                onLongClick = { showCoursesCtaTip = true }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = strings.exploreCoursesCta,
                                            tint = DarkEmerald,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Quick Access 2x2 Bento Grid (Directly under Featured Academy — Matches Mockup)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeaderRow(
                        title = "Quick Access",
                        actionText = "Analytics",
                        onActionClick = onOpenProgress,
                        onDarkSurface = true
                    )

                    val rows = remember(quickTiles) {
                        listOf(quickTiles.subList(0, 2), quickTiles.subList(2, 4))
                    }
                    rows.forEach { rowTiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowTiles.forEach { tile ->
                                BentoQuickGlassCard(
                                    tile = tile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 6. Daily Progress Tracker & Full Qur'an Complete Target
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeaderRow(
                        title = "Qur'an Daily & Khatm Targets",
                        actionText = "Progress",
                        onActionClick = onOpenProgress,
                        onDarkSurface = true
                    )
                    DailyProgressGoalCard(
                        profile = profile,
                        onEditGoal = { showDailyGoalSheet = true },
                        onQuickLogVerses = { verses -> onLogRecitationProgress(verses, 0L) },
                        onQuickLogPages = { pages -> onLogRecitationProgress(0L, pages) },
                        onOpenQuran = if (academyConfig.quranEnabled || isAdmin) {
                            { onOpenQuran(profile.lastReadSurah.toInt().coerceIn(1, 114)) }
                        } else null
                    )
                    FullQuranKhatmCard(
                        profile = profile,
                        onEditTarget = { showKhatmTargetSheet = true },
                        onSyncDailyGoal = { targetDays, unit ->
                            onUpdateKhatmTarget(targetDays, true, unit)
                        }
                    )
                }
            }

            // 6. Islamic Special Day Card (Controlled by Admin ON/OFF toggle)
            if (academyConfig.specialDayEnabled) {
                item {
                    GlassBentoCard(
                        cornerRadius = 26.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_special_day_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CreamBeige
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NightsStay,
                                        contentDescription = null,
                                        tint = DarkEmerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = specialDay.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DarkEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = specialDay.hijriDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = specialDay.arabicGreeting,
                            fontFamily = AmiriArabic,
                            fontSize = 22.sp,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = specialDay.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnGlassInk,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = specialDay.message,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = OnGlassInkMuted
                        )
                    }
                }
            }

            // 7. Auto-Sliding Qur'an & Tajweed Quotes (Controlled by Admin Daily Quotes ON/OFF toggle)
            if (academyConfig.dailyQuotesEnabled && quotes.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.quranTajweedQuotesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = OnDarkCream,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SmokedGlassPillFill,
                                border = BorderStroke(1.dp, GlassBorderCream)
                            ) {
                                Text(
                                    text = "${quotesPagerState.currentPage + 1}/${quotes.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalPager(
                            state = quotesPagerState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            pageSpacing = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auto_sliding_quotes_pager")
                        ) { pageIndex ->
                            val q = quotes[pageIndex]
                            GlassBentoCard(cornerRadius = 26.dp, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = q.arabic,
                                    fontFamily = AmiriArabic,
                                    fontSize = 23.sp,
                                    lineHeight = 38.sp,
                                    color = ChampagneGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "\"${q.translation}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnGlassInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = q.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnGlassInkMuted,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (quotes.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(quotes.size) { dotIdx ->
                                    val selected = quotesPagerState.currentPage == dotIdx
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .size(width = if (selected) 20.dp else 7.dp, height = 7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) CreamBeige
                                                else CreamBeige.copy(alpha = 0.28f)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. OUR MISSION & TRUSTED WORLDWIDE Dark Glass Community Card
            item {
                GlassBentoCard(
                    cornerRadius = 26.dp,
                    darkGlass = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_trusted_worldwide_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CreamBeige.copy(alpha = 0.18f))
                                .border(1.dp, GlassBorderCream, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "Trusted Worldwide",
                                tint = CreamBeige,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "TRUSTED BY STUDENTS WORLDWIDE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnDarkCream,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "LEARN. RECITE. REFLECT.",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = OnDarkCreamMuted,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.ourMissionBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnDarkCreamMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            worldwideCountries.forEach { country ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CreamBeige.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, GlassBorderCream)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(text = country.flag, fontSize = 13.sp)
                                        Text(
                                            text = country.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnDarkCream,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayStatInnerBoxTile(
    stat: TodayStatBentoItem,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(146.dp)
            .glassDropShadow(
                cornerRadius = 24.dp,
                blurRadius = 16.dp,
                offsetY = 7.dp,
                color = Color.Black.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(SmokedGlassTop, SmokedGlassBottom)))
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to CreamBeige.copy(alpha = 0.14f),
                        0.34f to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                shape = shape
            )
            .clickable(onClick = stat.onClick)
            .padding(14.dp)
            .testTag(stat.testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stat.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stat.metricValue,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(0.8.dp, GlassBorderCream),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = stat.statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CreamBeige.copy(alpha = 0.14f))
                        .border(0.9.dp, GlassBorderCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = stat.icon,
                        contentDescription = stat.title,
                        tint = CreamBeige,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoQuickGlassCard(
    tile: HomeQuickTile,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(142.dp)
            .glassDropShadow(
                cornerRadius = 24.dp,
                blurRadius = 18.dp,
                offsetY = 8.dp,
                color = Color.Black.copy(alpha = 0.52f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(SmokedGlassTop, SmokedGlassBottom)))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                shape = shape
            )
            .clickable(onClick = tile.onClick)
            .padding(15.dp)
            .testTag(tile.testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CreamBeige.copy(alpha = 0.14f))
                        .border(1.dp, GlassBorderCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                StatusPill(
                    text = tile.statusTag,
                    containerColor = SmokedGlassPillFill,
                    contentColor = CreamBeige
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnGlassInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
