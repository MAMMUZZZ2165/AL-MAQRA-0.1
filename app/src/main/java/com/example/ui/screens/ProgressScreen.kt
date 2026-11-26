package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.Assessment
import com.example.data.model.JuzMeta
import com.example.data.model.JuzProgress
import com.example.data.model.UserProfile
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.TextForestMuted
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    juzProgressList: List<JuzProgress>,
    assessments: List<Assessment>,
    onSaveJuzProgress: (juzNumber: Int, status: String, percent: Long, surahsCount: Long) -> Unit
) {
    val strings = LocalAppStrings.current
    val juzMap = remember(juzProgressList) {
        juzProgressList.associateBy { it.juzNumber.toInt() }
    }

    val completedJuz = remember(juzProgressList) { juzProgressList.count { it.status == "completed" } }
    val inProgressJuz = remember(juzProgressList) { juzProgressList.count { it.status == "in_progress" } }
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

    var selectedJuzMeta by remember { mutableStateOf<JuzMeta?>(null) }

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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Memorization Overview
        item {
            ParchmentCard(containerColor = DeepForestGreen, borderColor = DeepForestGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        StatusPill(
                            text = strings.memorizationProgress,
                            containerColor = PureWhite.copy(alpha = 0.14f),
                            contentColor = HeritageGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "$completedJuz / 30 Juz",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$inProgressJuz ${strings.statusInProgress} • $totalMemorizedSurahs ${strings.memorizedSurahs}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryParchment.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        text = "$overallPercent%",
                        style = MaterialTheme.typography.displaySmall,
                        color = HeritageGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (overallPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = HeritageGold,
                    trackColor = PureWhite.copy(alpha = 0.2f)
                )
            }
        }

        // Analytics 2x3 KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(Icons.Rounded.MenuBook, strings.memorizedJuz, "$completedJuz / 30", Modifier.weight(1f))
                    MetricTile(Icons.Rounded.AutoStories, strings.memorizedSurahs, "$totalMemorizedSurahs", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(Icons.Rounded.Schedule, strings.readingTime, "${profile.totalReadingMinutes} min", Modifier.weight(1f))
                    MetricTile(Icons.Rounded.VideoCall, strings.attendance, "${profile.attendedSessionsCount}", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(Icons.Rounded.Quiz, strings.completedTests, "${assessments.size}", Modifier.weight(1f))
                    MetricTile(Icons.Rounded.LocalFireDepartment, strings.streakLabel, "${profile.streakDays}d", Modifier.weight(1f))
                }
            }
        }

        // Interactive 30-Juz Grid Tracker
        item {
            ParchmentCard {
                Text(
                    text = strings.juzTrackerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap any Juz to update status, percentage, or view teacher notes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextForestMuted
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(strings.statusCompleted, DeepForestGreen, PureWhite)
                    StatusPill(strings.statusInProgress, HeritageGoldSoft, HeritageGoldDark)
                    StatusPill(strings.statusNotStarted, SecondaryParchment, TextForestMuted)
                }
                Spacer(Modifier.height(14.dp))

                // 5 columns x 6 rows = 30 Juz cells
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
                                    "completed" -> DeepForestGreen
                                    "in_progress" -> HeritageGoldSoft
                                    else -> SecondaryParchment
                                }
                                val fg = when (status) {
                                    "completed" -> PureWhite
                                    "in_progress" -> HeritageGoldDark
                                    else -> DeepForestGreen
                                }
                                val border = when (status) {
                                    "completed" -> DeepForestGreen
                                    "in_progress" -> HeritageGold
                                    else -> ParchmentBorder
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedJuzMeta = meta }
                                        .testTag("juz_cell_${meta.number}"),
                                    shape = RoundedCornerShape(12.dp),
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
                                            color = fg.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Teacher Feedback & Milestones
        item {
            ParchmentCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = HeritageGoldDark)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.teacherNotes, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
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
                        color = TextForestMuted
                    )
                } else {
                    notesList.forEach { note ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(note, style = MaterialTheme.typography.bodySmall, color = DeepForestGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ParchmentCard(modifier = modifier) {
        Icon(icon, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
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
        containerColor = PureWhite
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
                    Text("Juz ${meta.number} • ${meta.title}", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text(meta.surahRange, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
                Text(meta.arabicName, fontFamily = AmiriArabic, fontSize = 24.sp, color = SoftEmerald, fontWeight = FontWeight.Bold)
            }

            if (!existing?.teacherNotes.isNullOrBlank()) {
                Text(
                    text = "Teacher Note: ${existing?.teacherNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldSoftTint)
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
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepForestGreen,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Column {
                Text("Completion: ${percent.roundToLong()}%", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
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
                    colors = SliderDefaults.colors(thumbColor = DeepForestGreen, activeTrackColor = DeepForestGreen)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Memorized Surahs in Juz ${meta.number}:", style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SecondaryParchment,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { if (surahsCount > 0) surahsCount -= 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("-", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen) }
                    }
                    Text("$surahsCount", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SecondaryParchment,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { if (surahsCount < 37) surahsCount += 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("+", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen) }
                    }
                }
            }

            Button(
                onClick = { onSave(status, percent.roundToLong(), surahsCount.toLong()) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_juz_progress_btn")
            ) {
                Text(strings.saveChanges, fontWeight = FontWeight.Bold)
            }
        }
    }
}
