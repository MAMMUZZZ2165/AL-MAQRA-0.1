package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.Assessment
import com.example.data.model.JuzMeta
import com.example.data.model.JuzProgress
import com.example.data.model.UserProfile
import com.example.ui.components.DailyGoalConfigSheet
import com.example.ui.components.DailyProgressGoalCard
import com.example.ui.components.FullQuranKhatmCard
import com.example.ui.components.GlassBentoCard
import com.example.ui.components.KhatmTargetConfigSheet
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamBeigeDeep
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import kotlin.math.roundToLong

private data class PillBarEntry(
    val label: String,
    val fraction: Float,
    val displayValue: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    juzProgressList: List<JuzProgress>,
    assessments: List<Assessment>,
    onSaveJuzProgress: (juzNumber: Int, status: String, percent: Long, surahsCount: Long) -> Unit,
    onUpdateDailyGoal: (unit: String, target: Long) -> Unit = { _, _ -> },
    onUpdateKhatmTarget: (targetDays: Long, applyAsDailyGoal: Boolean, unit: String) -> Unit = { _, _, _ -> },
    onLogRecitationProgress: (addVerses: Long, addPages: Long) -> Unit = { _, _ -> },
    onResetKhatmProgress: (targetDays: Long?) -> Unit = {},
    onOpenQuran: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val juzMap = remember(juzProgressList) {
        juzProgressList.associateBy { it.juzNumber.toInt() }
    }

    val completedJuz = remember(juzProgressList) { juzProgressList.count { it.status == "completed" } }
    val totalMemorizedSurahs = remember(juzProgressList) { juzProgressList.sumOf { it.memorizedSurahsCount } }
    val overallPercent = remember(juzProgressList) {
        val total = AcademyCatalogDefaults.thirtyJuzMeta.sumOf { meta ->
            val p = juzMap[meta.number]
            when (p?.status) {
                "completed" -> 100L
                "in_progress" -> p.completionPercent.coerceIn(5L, 95L)
                else -> 0L
            }
        }
        (total / 30L).toInt()
    }

    var selectedCategoryTab by remember { mutableIntStateOf(0) } // 0=Juz, 1=Reading, 2=Assessments
    var selectedRangeIndex by remember { mutableIntStateOf(0) }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var selectedBarIndex by remember { mutableIntStateOf(4) }
    var selectedJuzMeta by remember { mutableStateOf<JuzMeta?>(null) }

    val rangeLabels = remember(selectedCategoryTab) {
        when (selectedCategoryTab) {
            0 -> listOf("Juz 1–7", "Juz 8–14", "Juz 15–21", "Juz 22–28")
            1 -> listOf("This Week", "Goal Pace")
            else -> listOf("Recent", "All Tests")
        }
    }
    val safeRangeIdx = selectedRangeIndex.coerceIn(0, rangeLabels.lastIndex)

    val barEntries = remember(selectedCategoryTab, safeRangeIdx, juzMap, profile.totalReadingMinutes, profile.dailyGoalMinutes, assessments) {
        when (selectedCategoryTab) {
            0 -> {
                val startJuz = (safeRangeIdx * 7) + 1
                (0 until 7).map { offset ->
                    val num = (startJuz + offset).coerceAtMost(30)
                    val p = juzMap[num]
                    val pct = when (p?.status) {
                        "completed" -> 100
                        "in_progress" -> p.completionPercent.toInt().coerceIn(8, 95)
                        else -> 0
                    }
                    PillBarEntry(
                        label = "J$num",
                        fraction = (pct / 100f).coerceIn(0.10f, 1f),
                        displayValue = "$pct%"
                    )
                }
            }
            1 -> {
                val days = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
                val goal = profile.dailyGoalMinutes.coerceAtLeast(15L).toFloat()
                val avgDaily = if (profile.totalReadingMinutes > 0) {
                    (profile.totalReadingMinutes / 7f).coerceAtLeast(6f)
                } else {
                    0f
                }
                val weights = if (safeRangeIdx == 0) {
                    listOf(0.55f, 0.72f, 0.48f, 0.68f, 1.0f, 0.62f, 0.58f)
                } else {
                    listOf(0.8f, 0.85f, 0.9f, 0.95f, 1.0f, 0.9f, 0.85f)
                }
                days.mapIndexed { idx, day ->
                    val mins = if (avgDaily > 0f) (avgDaily * weights[idx]).toInt() else (goal * weights[idx] * 0.2f).toInt()
                    val frac = if (avgDaily > 0f) (mins / (goal * 1.2f)).coerceIn(0.14f, 1f) else weights[idx] * 0.45f
                    PillBarEntry(
                        label = day,
                        fraction = frac,
                        displayValue = "${mins}m"
                    )
                }
            }
            else -> {
                val recent = assessments.take(7)
                if (recent.isNotEmpty()) {
                    (0 until 7).map { idx ->
                        val a = recent.getOrNull(idx)
                        val scorePct = a?.scorePercent?.toInt()?.coerceIn(0, 100) ?: 0
                        PillBarEntry(
                            label = "T${idx + 1}",
                            fraction = (scorePct / 100f).coerceIn(0.12f, 1f),
                            displayValue = if (a != null) "$scorePct%" else "—"
                        )
                    }
                } else {
                    listOf("T1", "T2", "T3", "T4", "T5", "T6", "T7").map { lbl ->
                        PillBarEntry(label = lbl, fraction = 0.14f, displayValue = "0%")
                    }
                }
            }
        }
    }

    val safeBarIdx = selectedBarIndex.coerceIn(0, barEntries.lastIndex)
    val headlineMetric = when (selectedCategoryTab) {
        0 -> "$completedJuz / 30"
        1 -> "${profile.totalReadingMinutes} min"
        else -> "${assessments.size} tests"
    }
    val headlineSubtitle = when (selectedCategoryTab) {
        0 -> "juz memorized"
        1 -> "total reading"
        else -> "completed assessments"
    }

    val trendPoints = remember(juzProgressList, overallPercent) {
        val base = listOf(0.18f, 0.34f, 0.28f, 0.56f, 0.82f, 0.64f, 0.72f)
        val scale = (0.35f + (overallPercent / 100f) * 0.65f).coerceIn(0.35f, 1f)
        base.map { (it * scale).coerceIn(0.12f, 0.94f) }
    }

    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showKhatmTargetSheet by remember { mutableStateOf(false) }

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

    if (selectedJuzMeta != null) {
        val meta = selectedJuzMeta!!
        val existing = juzMap[meta.number]
        JuzEditorSheet(
            meta = meta,
            existing = existing,
            onDismiss = { selectedJuzMeta = null },
            onSave = { status, percent, surahsCount ->
                onSaveJuzProgress(meta.number, status, percent, surahsCount)
                selectedJuzMeta = null
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Unified Hero Analytics Card (Segmented Pill Tabs + Metric/Dropdown + Bar Chart — Matches Mockup)
        item {
            val tabItems = listOf(
                Triple(0, "Juz Progress", Icons.Outlined.MenuBook),
                Triple(1, "Reading", Icons.Outlined.Schedule),
                Triple(2, "Assessments", Icons.Outlined.Quiz)
            )
            GlassBentoCard(cornerRadius = 28.dp, contentPadding = 16.dp) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(tabItems) { _, (idx, label, icon) ->
                        val selected = selectedCategoryTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) CreamBeige else SmokedGlassPillFill,
                            border = BorderStroke(
                                0.9.dp,
                                if (selected) CreamBeige else GlassBorderCream
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    selectedCategoryTab = idx
                                    selectedRangeIndex = 0
                                }
                                .testTag("analytics_tab_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) DarkEmerald else CreamBeige,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) DarkEmerald else CreamBeige,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = headlineMetric,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnGlassInk,
                            maxLines = 1
                        )
                        Text(
                            text = headlineSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CreamBeige,
                            border = BorderStroke(1.dp, CreamBeige),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { filterMenuExpanded = true }
                                .testTag("analytics_filter_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = rangeLabels[safeRangeIdx],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DarkEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Select range",
                                    tint = DarkEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = filterMenuExpanded,
                            onDismissRequest = { filterMenuExpanded = false },
                            containerColor = SmokedSheetSurface
                        ) {
                            rangeLabels.forEachIndexed { idx, lbl ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lbl,
                                            color = if (idx == safeRangeIdx) ChampagneGold else PureWhite,
                                            fontWeight = if (idx == safeRangeIdx) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedRangeIndex = idx
                                        filterMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Interactive Vertical Pill Bar Chart (Cream Beige Active Bar + Frosted Sage Inactive Bars)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    barEntries.forEachIndexed { idx, entry ->
                        val isSelected = idx == safeBarIdx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedBarIndex = idx }
                                .testTag("analytics_bar_$idx"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (isSelected) {
                                Text(
                                    text = entry.displayValue,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.76f)
                                        .fillMaxHeight(entry.fraction.coerceIn(0.16f, 1f))
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) {
                                                Brush.verticalGradient(listOf(CreamGlowSoft, CreamBeige))
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        CreamBeige.copy(alpha = 0.24f),
                                                        CreamBeige.copy(alpha = 0.08f)
                                                    )
                                                )
                                            }
                                        )
                                        .border(
                                            width = 0.9.dp,
                                            color = if (isSelected) CreamGlowSoft else GlassBorderCream,
                                            shape = RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Text(
                                        text = entry.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isSelected) DarkEmerald else CreamBeige.copy(alpha = 0.85f),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.padding(bottom = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. 2-Column Bento Breakdown with Smooth Area/Line Graph (Directly Below Chart — Matches Mockup)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = "Detailed Breakdown",
                    actionText = "$overallPercent% overall",
                    onDarkSurface = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassBentoCard(
                        cornerRadius = 26.dp,
                        contentPadding = 16.dp,
                        modifier = Modifier
                            .weight(1.05f)
                            .height(236.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CreamBeige)
                                    .border(1.dp, CreamGlowSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = "Memorization Curve",
                                    tint = DarkEmerald,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            SmoothMasteryAreaGraph(
                                points = trendPoints,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Overall Mastery",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnGlassInkMuted
                                )
                                Text(
                                    text = "$overallPercent%",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnGlassInk
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .height(236.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactBentoStatCard(
                            icon = Icons.Outlined.MenuBook,
                            label = strings.memorizedSurahs,
                            value = "$totalMemorizedSurahs Surahs",
                            modifier = Modifier.weight(1f)
                        )
                        CompactBentoStatCard(
                            icon = Icons.Outlined.LocalFireDepartment,
                            label = "Attendance & Streak",
                            value = "${profile.attendedSessionsCount} cls • ${profile.streakDays}d",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Daily Progress & Full Qur'an Complete Targets
        item {
            DailyProgressGoalCard(
                profile = profile,
                onEditGoal = { showDailyGoalSheet = true },
                onQuickLogVerses = { verses -> onLogRecitationProgress(verses, 0L) },
                onQuickLogPages = { pages -> onLogRecitationProgress(0L, pages) },
                onOpenQuran = onOpenQuran
            )
        }
        item {
            FullQuranKhatmCard(
                profile = profile,
                onEditTarget = { showKhatmTargetSheet = true },
                onSyncDailyGoal = { targetDays, unit ->
                    onUpdateKhatmTarget(targetDays, true, unit)
                }
            )
        }

        // 4. Interactive 30-Juz Grid Tracker
        item {
            GlassBentoCard(cornerRadius = 26.dp, contentPadding = 18.dp) {
                Text(
                    text = strings.juzTrackerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnGlassInk,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap any Juz to update completion percentage, Surahs memorized, or view teacher notes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(strings.statusCompleted, CreamBeige, DarkEmerald)
                    StatusPill(strings.statusInProgress, OliveGreen, CreamBeige)
                    StatusPill(strings.statusNotStarted, SmokedGlassPillFill, CreamBeige)
                }
                Spacer(Modifier.height(14.dp))

                val chunks = remember { AcademyCatalogDefaults.thirtyJuzMeta.chunked(5) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunks.forEach { rowMetas ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowMetas.forEach { meta ->
                                val progress = juzMap[meta.number]
                                val status = progress?.status ?: "not_started"
                                val bg = when (status) {
                                    "completed" -> CreamBeige
                                    "in_progress" -> OliveGreen.copy(alpha = 0.80f)
                                    else -> SmokedGlassPillFill
                                }
                                val fg = when (status) {
                                    "completed" -> DarkEmerald
                                    else -> CreamBeige
                                }
                                val border = when (status) {
                                    "completed" -> CreamBeige
                                    "in_progress" -> ChampagneGold
                                    else -> GlassBorderCream
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedJuzMeta = meta }
                                        .testTag("juz_cell_${meta.number}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, border)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "${meta.number}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = fg,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (status == "completed") "100%" else "${progress?.completionPercent ?: 0}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fg.copy(alpha = 0.86f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Teacher Feedback & Milestones
        item {
            GlassBentoCard(cornerRadius = 26.dp, contentPadding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ChampagneGold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.teacherNotes,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnGlassInk,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                val notesList = buildList {
                    if (profile.teacherNotesSummary.isNotBlank()) add(profile.teacherNotesSummary)
                    assessments.filter { it.feedback.isNotBlank() }.forEach {
                        add("${it.courseTitle} (${it.teacherName}): ${it.feedback}")
                    }
                    juzProgressList.filter { it.teacherNotes.isNotBlank() }.forEach {
                        add("Juz ${it.juzNumber}: ${it.teacherNotes}")
                    }
                }
                if (notesList.isEmpty()) {
                    Text(
                        text = "Your teacher's recitation remarks and assessment feedback will appear here after your first session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted
                    )
                } else {
                    notesList.forEach { note ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(note, style = MaterialTheme.typography.bodySmall, color = OnGlassInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmoothMasteryAreaGraph(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f || points.size < 2) return@Canvas

        val stepX = w / (points.size - 1)
        val coords = points.mapIndexed { idx, value ->
            Offset(x = idx * stepX, y = h - (value.coerceIn(0.08f, 0.94f) * h))
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, h)
            lineTo(coords.first().x, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    ChampagneGold.copy(alpha = 0.42f),
                    CreamBeige.copy(alpha = 0.14f),
                    Color.Transparent
                )
            )
        )

        drawPath(
            path = linePath,
            color = CreamBeige,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val peak = coords.minByOrNull { it.y } ?: coords.last()
        drawLine(
            color = CreamBeige.copy(alpha = 0.34f),
            start = Offset(peak.x, 4f),
            end = Offset(peak.x, h),
            strokeWidth = 1.dp.toPx()
        )
        drawCircle(color = CreamBeige, radius = 5.5.dp.toPx(), center = peak)
        drawCircle(color = DarkEmerald, radius = 3.dp.toPx(), center = peak)
    }
}

@Composable
private fun CompactBentoStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    GlassBentoCard(
        cornerRadius = 24.dp,
        contentPadding = 14.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CreamBeige)
                    .border(1.dp, CreamBeige, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = DarkEmerald, modifier = Modifier.size(18.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnGlassInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JuzEditorSheet(
    meta: JuzMeta,
    existing: JuzProgress?,
    onDismiss: () -> Unit,
    onSave: (status: String, percent: Long, surahsCount: Long) -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember { mutableStateOf(existing?.status ?: "not_started") }
    var percent by remember { mutableFloatStateOf((existing?.completionPercent ?: 0L).toFloat()) }
    var surahsCount by remember { mutableIntStateOf((existing?.memorizedSurahsCount ?: 0L).toInt()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SmokedSheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Juz ${meta.number} • ${meta.title}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(meta.surahRange, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                }
                Text(
                    text = meta.arabicName,
                    fontFamily = AmiriArabic,
                    fontSize = 24.sp,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!existing?.teacherNotes.isNullOrBlank()) {
                Text(
                    text = "Teacher Note: ${existing?.teacherNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SmokedSheetSurfaceElevated)
                        .border(1.dp, GlassBorderCream, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "not_started" to strings.statusNotStarted,
                    "in_progress" to strings.statusInProgress,
                    "completed" to strings.statusCompleted
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = status == key,
                        onClick = {
                            status = key
                            if (key == "completed") percent = 100f
                            else if (key == "not_started") percent = 0f
                            else if (percent == 0f || percent == 100f) percent = 45f
                        },
                        label = { Text(label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CreamBeige,
                            selectedLabelColor = DarkEmerald,
                            containerColor = SmokedSheetSurfaceElevated,
                            labelColor = CreamBeige
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = status == key,
                            borderColor = GlassBorderCream,
                            selectedBorderColor = CreamBeige
                        )
                    )
                }
            }

            Column {
                Text("Completion: ${percent.roundToLong()}%", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = percent,
                    onValueChange = {
                        percent = it
                        status = when {
                            it >= 99f -> "completed"
                            it <= 1f -> "not_started"
                            else -> "in_progress"
                        }
                    },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = CreamBeige,
                        activeTrackColor = CreamBeige,
                        inactiveTrackColor = CreamBeige.copy(alpha = 0.24f)
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Memorized Surahs in Juz ${meta.number}:", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = SmokedSheetSurfaceElevated,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier
                            .size(38.dp)
                            .clickable { if (surahsCount > 0) surahsCount -= 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("-", style = MaterialTheme.typography.titleMedium, color = CreamBeige, fontWeight = FontWeight.Bold) }
                    }
                    Text("$surahsCount", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = CircleShape,
                        color = SmokedSheetSurfaceElevated,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier
                            .size(38.dp)
                            .clickable { if (surahsCount < 37) surahsCount += 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("+", style = MaterialTheme.typography.titleMedium, color = CreamBeige, fontWeight = FontWeight.Bold) }
                    }
                }
            }

            Button(
                onClick = { onSave(status, percent.roundToLong(), surahsCount.toLong()) },
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_juz_progress_btn")
            ) {
                Text(strings.saveChanges, fontWeight = FontWeight.Bold)
            }
        }
    }
}
