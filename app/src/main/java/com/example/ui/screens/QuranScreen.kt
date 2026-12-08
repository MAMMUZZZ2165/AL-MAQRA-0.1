package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.QuranBookmark
import com.example.data.model.UserProfile
import com.example.data.quran.AudioPlaybackState
import com.example.data.quran.QuranMetadataCatalog
import com.example.data.quran.SurahMetadataEntry
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipHintTrigger
import com.example.ui.components.GlassTooltipPlacement
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassElevatedTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.components.DailyGoalConfigSheet
import com.example.ui.components.KhatmTargetConfigSheet
import com.example.ui.components.QuranPlayerLiveProgressStrip
import com.example.ui.theme.WarmCream
import com.example.viewmodel.AudioDownloadProgress
import com.example.viewmodel.QuranViewModel
import java.util.Locale

private enum class QuranAudioFilter(val label: String) {
    ALL("All 114 Surahs"),
    OFFLINE("Offline Ready"),
    JUZ_AMMA("Juz 'Amma")
}

@Composable
fun QuranScreen(
    quranViewModel: QuranViewModel,
    profile: UserProfile,
    bookmarks: List<QuranBookmark>,
    arabicFontScale: Float,
    onArabicFontScaleChange: (Float) -> Unit,
    initialSurahToOpen: Int? = null,
    onConsumedInitialSurah: () -> Unit = {},
    quranEnabled: Boolean = true,
    isAdmin: Boolean = false,
    onBack: () -> Unit = {},
    onUpdateDailyGoal: (unit: String, target: Long) -> Unit = { _, _ -> },
    onUpdateKhatmTarget: (targetDays: Long, applyAsDailyGoal: Boolean, unit: String) -> Unit = { _, _, _ -> },
    onLogRecitationProgress: (addVerses: Long, addPages: Long) -> Unit = { _, _ -> },
    onResetKhatmProgress: (targetDays: Long?) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    // Accessible when enabled by Admin (or always for Admin)
    if (!isAdmin && !quranEnabled) {
        BackHandler(onBack = onBack)
        QuranAudioUnavailableScreen(onBack = onBack)
        return
    }

    val audioState by quranViewModel.audioState.collectAsStateWithLifecycle()
    val downloadedAudioSurahs by quranViewModel.downloadedAudioSurahs.collectAsStateWithLifecycle()
    val downloadedAyahsForSurah by quranViewModel.downloadedAyahNumbersForSurah.collectAsStateWithLifecycle()
    val downloadProgress by quranViewModel.audioDownloadProgress.collectAsStateWithLifecycle()
    val offlineAudioSizeMb by quranViewModel.offlineAudioSizeMb.collectAsStateWithLifecycle()
    val isEffectiveOffline by quranViewModel.isEffectiveOffline.collectAsStateWithLifecycle()

    var activeSurahNumber by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(QuranAudioFilter.ALL) }
    var confirmClearStorage by remember { mutableStateOf(false) }
    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showKhatmTargetSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        quranViewModel.refreshOfflineAudioIndex()
        quranViewModel.offlineEvents.collect { msg ->
            onShowMessage(msg)
        }
    }

    LaunchedEffect(initialSurahToOpen) {
        if (initialSurahToOpen != null) {
            val safeNum = initialSurahToOpen.coerceIn(1, 114)
            activeSurahNumber = safeNum
            quranViewModel.openAudioOnlySurah(safeNum)
            onConsumedInitialSurah()
        }
    }

    BackHandler {
        if (activeSurahNumber != null) {
            activeSurahNumber = null
        } else {
            onBack()
        }
    }

    if (confirmClearStorage) {
        AlertDialog(
            onDismissRequest = { confirmClearStorage = false },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Clear Offline MP3 Audio?",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This removes all downloaded Mishary Rashid MP3 files (${String.format(Locale.US, "%.1f", offlineAudioSizeMb)} MB) from this device.",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClearStorage = false
                        quranViewModel.clearAllOfflineAudio()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald)
                ) {
                    Text("Clear All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearStorage = false }) {
                    Text("Cancel", color = CreamBeige)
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

    val openSurahMeta = activeSurahNumber?.let { QuranMetadataCatalog.surahByNumber[it] }
    if (openSurahMeta != null) {
        MisharySurahAudioPlayerScreen(
            surah = openSurahMeta,
            profile = profile,
            audioState = audioState,
            downloadedSurahs = downloadedAudioSurahs,
            downloadedAyahs = downloadedAyahsForSurah,
            downloadProgress = downloadProgress,
            isEffectiveOffline = isEffectiveOffline,
            onBack = { activeSurahNumber = null },
            onSelectSurahTrack = { targetNum ->
                val safe = targetNum.coerceIn(1, 114)
                activeSurahNumber = safe
                quranViewModel.selectAndPlaySurahTrack(safe)
            },
            onPlayAyah = { ayahNum -> quranViewModel.playMisharyAyah(openSurahMeta.number, ayahNum) },
            onTogglePlayPause = {
                if (audioState.surahNumber == openSurahMeta.number && audioState.playingAyahNumber > 0) {
                    quranViewModel.toggleAudioPlayPause()
                } else {
                    val start = if (audioState.rangeLoopEnabled && audioState.rangeStartAyah in 1..openSurahMeta.ayahCount) {
                        audioState.rangeStartAyah
                    } else 1
                    quranViewModel.playMisharyAyah(openSurahMeta.number, start)
                }
            },
            onSeekTo = { posMs -> quranViewModel.seekAudioTo(posMs) },
            onPreviousAyah = { quranViewModel.previousAyah() },
            onNextAyah = { quranViewModel.nextAyah() },
            onStopAudio = { quranViewModel.stopAudio() },
            onSetRepeatCount = { count -> quranViewModel.setAyahRepeatCount(count) },
            onSetRangeRepeat = { start, end, enabled -> quranViewModel.setAyahRangeRepeat(start, end, enabled) },
            onSetPlaybackSpeed = { speed -> quranViewModel.setPlaybackSpeed(speed) },
            onDownloadSurah = { quranViewModel.downloadMisharySurahMp3(openSurahMeta.number) },
            onCancelDownload = { quranViewModel.cancelAudioDownload() },
            onDeleteSurahAudio = { quranViewModel.deleteSurahAudio(openSurahMeta.number) },
            onEditDailyGoal = { showDailyGoalSheet = true },
            onQuickLogPage = { onLogRecitationProgress(0L, 1L) },
            onLogSurahCompleted = { quranViewModel.recordSurahCompletedForProgress(openSurahMeta.number) }
        )
        return
    }

    // 114-Surah Mishary Rashid Full Offline MP3 Index
    val filteredSurahs = remember(searchQuery, selectedFilter, downloadedAudioSurahs) {
        val q = searchQuery.trim()
        QuranMetadataCatalog.allSurahs.filter { s ->
            val matchesFilter = when (selectedFilter) {
                QuranAudioFilter.ALL -> true
                QuranAudioFilter.OFFLINE -> downloadedAudioSurahs.contains(s.number)
                QuranAudioFilter.JUZ_AMMA -> s.number == 1 || s.number in 78..114
            }
            val matchesSearch = q.isBlank() ||
                s.number.toString() == q ||
                s.englishName.contains(q, ignoreCase = true) ||
                s.arabicName.contains(q) ||
                s.englishMeaning.contains(q, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Dedicated Full-Screen Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkEmerald,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("quran_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = WarmCream
                        )
                    }
                    Column {
                        Text(
                            text = "Mishary Rashid MP3",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Offline Qur'an Audio Player • 114 Surahs",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream.copy(alpha = 0.8f)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = WarmCream.copy(alpha = 0.16f),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (downloadedAudioSurahs.isNotEmpty()) Icons.Default.CloudDone else Icons.Default.Headphones,
                            contentDescription = "Offline Audio Count",
                            tint = WarmCream,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${downloadedAudioSurahs.size}/114",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Daily Progress & Full Qur'an Khatm Strip
            item {
                QuranPlayerLiveProgressStrip(
                    profile = profile,
                    onEditGoal = { showDailyGoalSheet = true },
                    onQuickLogPage = { onLogRecitationProgress(0L, 1L) }
                )
            }

            // Mishary Rashid Alafasy Offline MP3 Pack Manager Card
            item {
                MisharyOfflinePackCard(
                    downloadedCount = downloadedAudioSurahs.size,
                    storageMb = offlineAudioSizeMb,
                    downloadProgress = downloadProgress,
                    isEffectiveOffline = isEffectiveOffline,
                    onDownloadFullQuran = { quranViewModel.downloadFullQuranAudio(juzAmmaOnly = false) },
                    onDownloadJuzAmma = { quranViewModel.downloadFullQuranAudio(juzAmmaOnly = true) },
                    onCancelDownload = { quranViewModel.cancelAudioDownload() },
                    onClearStorage = { confirmClearStorage = true }
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_audio_search"),
                    placeholder = { Text("Search Surah (1–114, English, Arabic, Meaning)...", color = OnGlassInkMuted) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CreamBeige)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SmokedSheetSurfaceElevated,
                        unfocusedContainerColor = SmokedGlassTop,
                        focusedBorderColor = CreamBeige,
                        unfocusedBorderColor = GlassBorderCream,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = CreamBeige
                    )
                )
            }

            // Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuranAudioFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        val suffix = when (filter) {
                            QuranAudioFilter.OFFLINE -> " (${downloadedAudioSurahs.size})"
                            else -> ""
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) CreamBeige else SmokedGlassPillFill,
                            border = BorderStroke(1.dp, if (selected) CreamBeige else GlassBorderCream),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedFilter = filter }
                                .testTag("quran_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = "${filter.label}$suffix",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) DarkEmerald else CreamBeige
                            )
                        }
                    }
                }
            }

            if (filteredSurahs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SmokedGlassTop,
                        border = BorderStroke(1.dp, GlassBorderCream)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = CreamBeige,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (selectedFilter == QuranAudioFilter.OFFLINE) {
                                    "No Surahs downloaded for offline MP3 yet."
                                } else {
                                    "No Surahs match \"$searchQuery\"."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isDownloaded = downloadedAudioSurahs.contains(surah.number)
                    val isDownloadingThis = downloadProgress?.surahNumber == surah.number
                    val isPlayingThis = audioState.surahNumber == surah.number && (audioState.playing || audioState.buffering)

                    SurahAudioListCard(
                        surah = surah,
                        isDownloaded = isDownloaded,
                        isDownloading = isDownloadingThis,
                        isPlaying = isPlayingThis,
                        onOpenPlayer = {
                            activeSurahNumber = surah.number
                            quranViewModel.openAudioOnlySurah(surah.number)
                        },
                        onQuickPlay = {
                            activeSurahNumber = surah.number
                            quranViewModel.openAudioOnlySurah(surah.number)
                            quranViewModel.playMisharyAyah(surah.number, 1)
                        },
                        onDownloadOrDelete = {
                            if (isDownloaded) {
                                quranViewModel.deleteSurahAudio(surah.number)
                            } else {
                                quranViewModel.downloadMisharySurahMp3(surah.number)
                            }
                        }
                    )
                }
            }
        }

        // Persistent Mini Audio Player Bar when active
        AnimatedVisibility(visible = audioState.surahNumber > 0 && audioState.playingAyahNumber > 0) {
            val activeMeta = QuranMetadataCatalog.surahByNumber[audioState.surahNumber]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (activeMeta != null) {
                            activeSurahNumber = activeMeta.number
                            quranViewModel.openAudioOnlySurah(activeMeta.number)
                        }
                    },
                color = DarkEmerald,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = WarmCream.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = WarmCream,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activeMeta?.englishName ?: "Surah ${audioState.surahNumber}"} • Ayah ${audioState.playingAyahNumber}/${audioState.totalAyahsInSurah}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val repeatSummary = when {
                            audioState.repeatCount == -1 -> "Repeat ∞"
                            audioState.repeatCount > 1 -> "Repeat ${audioState.currentRepeatIteration}/${audioState.repeatCount}"
                            else -> "Mishary Alafasy"
                        }
                        Text(
                            text = "${if (audioState.isPlayingOffline) "Offline MP3" else "Streaming"} • $repeatSummary",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = { quranViewModel.toggleAudioPlayPause() }) {
                        Icon(
                            imageVector = if (audioState.playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (audioState.playing) "Pause" else "Play",
                            tint = WarmCream
                        )
                    }
                    IconButton(onClick = { quranViewModel.nextAyah() }) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next Ayah",
                            tint = WarmCream
                        )
                    }
                    IconButton(onClick = { quranViewModel.stopAudio() }) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop",
                            tint = WarmCream.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MisharyOfflinePackCard(
    downloadedCount: Int,
    storageMb: Float,
    downloadProgress: AudioDownloadProgress?,
    isEffectiveOffline: Boolean,
    onDownloadFullQuran: () -> Unit,
    onDownloadJuzAmma: () -> Unit,
    onCancelDownload: () -> Unit,
    onClearStorage: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SmokedGlassTop,
        border = BorderStroke(1.dp, GlassBorderCream),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = WarmCream.copy(alpha = 0.16f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = WarmCream,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sheikh Mishary Rashid Alafasy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                    Text(
                        text = "$downloadedCount / 114 Surahs Saved Offline • ${String.format(Locale.US, "%.1f", storageMb)} MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmCream.copy(alpha = 0.85f)
                    )
                }
                GlassTooltipHintTrigger(
                    tooltipId = "tooltip_quran_offline_mp3",
                    title = "Offline MP3 & Recitation",
                    description = "Download Full 114 Surahs or Juz 'Amma for offline listening. Playback automatically tracks your daily recitation goal.",
                    icon = Icons.Default.Headphones,
                    placement = GlassTooltipPlacement.BELOW,
                    alignment = GlassTooltipAlign.END,
                    darkBackdrop = true
                )
            }

            LinearProgressIndicator(
                progress = { (downloadedCount / 114f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = CreamBeige,
                trackColor = WarmCream.copy(alpha = 0.22f)
            )

            if (downloadProgress != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = WarmCream.copy(alpha = 0.14f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = downloadProgress.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmCream,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${downloadProgress.completed}/${downloadProgress.total}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CreamBeige
                            )
                        }
                        LinearProgressIndicator(
                            progress = {
                                if (downloadProgress.total > 0) {
                                    downloadProgress.completed.toFloat() / downloadProgress.total.toFloat()
                                } else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = WarmCream,
                            trackColor = WarmCream.copy(alpha = 0.25f)
                        )
                        OutlinedButton(
                            onClick = onCancelDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("cancel_mp3_download_button"),
                            border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream)
                        ) {
                            Text("Pause / Stop Download", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDownloadFullQuran,
                        enabled = !isEffectiveOffline,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_full_quran_mp3_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CreamBeige,
                            contentColor = DarkEmerald
                        )
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Full 114 MP3", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onDownloadJuzAmma,
                        enabled = !isEffectiveOffline,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_juz_amma_mp3_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, WarmCream.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream)
                    ) {
                        Text("Juz 'Amma (38)", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                if (downloadedCount > 0) {
                    TextButton(
                        onClick = onClearStorage,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = WarmCream.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear Offline Audio",
                            color = WarmCream.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahAudioListCard(
    surah: SurahMetadataEntry,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    isPlaying: Boolean,
    onOpenPlayer: () -> Unit,
    onQuickPlay: () -> Unit,
    onDownloadOrDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenPlayer)
            .testTag("quran_audio_surah_${surah.number}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isPlaying) SmokedGlassElevatedTop else SmokedGlassTop,
        border = BorderStroke(
            width = if (isPlaying) 1.5.dp else 1.dp,
            color = if (isPlaying) CreamBeige else GlassBorderCream
        ),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isPlaying) CreamBeige else SmokedGlassPillFill,
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${surah.number}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlaying) DarkEmerald else CreamBeige
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = surah.englishName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isDownloaded) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldSoftTint
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Saved offline",
                                    tint = SoftEmerald,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftEmerald
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "${surah.englishMeaning} • ${surah.ayahCount} Ayat • Juz ${surah.startJuz}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = surah.arabicName,
                fontFamily = ArabicFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CreamBeige
            )

            IconButton(
                onClick = onQuickPlay,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("quran_quick_play_${surah.number}")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                    contentDescription = "Play ${surah.englishName}",
                    tint = CreamBeige
                )
            }

            IconButton(
                onClick = onDownloadOrDelete,
                enabled = !isDownloading,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("quran_download_surah_${surah.number}")
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = CreamBeige
                    )
                } else {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Default.DeleteOutline else Icons.Default.Download,
                        contentDescription = if (isDownloaded) "Remove offline MP3" else "Download offline MP3",
                        tint = if (isDownloaded) OnGlassInkMuted else CreamBeige
                    )
                }
            }
        }
    }
}

@Composable
private fun MisharySurahAudioPlayerScreen(
    surah: SurahMetadataEntry,
    profile: UserProfile,
    audioState: AudioPlaybackState,
    downloadedSurahs: Set<Int>,
    downloadedAyahs: Set<Int>,
    downloadProgress: AudioDownloadProgress?,
    isEffectiveOffline: Boolean,
    onBack: () -> Unit,
    onSelectSurahTrack: (Int) -> Unit,
    onPlayAyah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onStopAudio: () -> Unit,
    onSetRepeatCount: (Int) -> Unit,
    onSetRangeRepeat: (Int, Int, Boolean) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onDownloadSurah: () -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteSurahAudio: () -> Unit,
    onEditDailyGoal: () -> Unit,
    onQuickLogPage: () -> Unit,
    onLogSurahCompleted: () -> Unit
) {
    val isThisSurahActive = audioState.surahNumber == surah.number && audioState.playingAyahNumber > 0
    val activeAyah = if (isThisSurahActive) audioState.playingAyahNumber else 1
    val isSurahDownloaded = downloadedSurahs.contains(surah.number)
    val isDownloadingThis = downloadProgress?.surahNumber == surah.number
    var showTrackSelector by remember { mutableStateOf(false) }
    var trackSearch by remember { mutableStateOf("") }

    var rangeFrom by remember(surah.number) {
        mutableIntStateOf(
            if (isThisSurahActive && audioState.rangeStartAyah in 1..surah.ayahCount) {
                audioState.rangeStartAyah
            } else 1
        )
    }
    var rangeTo by remember(surah.number) {
        mutableIntStateOf(
            if (isThisSurahActive && audioState.rangeEndAyah in 1..surah.ayahCount) {
                audioState.rangeEndAyah
            } else surah.ayahCount.coerceAtMost(7)
        )
    }
    var rangeEnabled by remember(surah.number) {
        mutableStateOf(isThisSurahActive && audioState.rangeLoopEnabled)
    }

    val repeatOptions = remember {
        listOf(
            1 to "1x Off",
            2 to "2x",
            3 to "3x",
            5 to "5x",
            7 to "7x",
            10 to "10x",
            -1 to "∞ Loop"
        )
    }
    val speedOptions = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f) }
    val ayahChunks = remember(surah.ayahCount) { (1..surah.ayahCount).chunked(5) }

    if (showTrackSelector) {
        val filteredTracks = remember(trackSearch) {
            val q = trackSearch.trim()
            QuranMetadataCatalog.allSurahs.filter { s ->
                q.isBlank() ||
                    s.number.toString() == q ||
                    s.englishName.contains(q, ignoreCase = true) ||
                    s.englishMeaning.contains(q, ignoreCase = true) ||
                    s.arabicName.contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { showTrackSelector = false },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Select Surah Track (1–114)",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = trackSearch,
                        onValueChange = { trackSearch = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("track_selector_search"),
                        placeholder = { Text("Search Surah...", color = OnGlassInkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SmokedSheetSurfaceElevated,
                            unfocusedContainerColor = SmokedGlassPillFill,
                            focusedBorderColor = CreamBeige,
                            unfocusedBorderColor = GlassBorderCream,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            cursorColor = CreamBeige
                        )
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredTracks, key = { it.number }) { track ->
                            val isSelectedTrack = track.number == surah.number
                            val isSavedTrack = downloadedSurahs.contains(track.number)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showTrackSelector = false
                                        trackSearch = ""
                                        onSelectSurahTrack(track.number)
                                    }
                                    .testTag("track_option_${track.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelectedTrack) CreamBeige else SmokedGlassPillFill,
                                border = BorderStroke(1.dp, if (isSelectedTrack) CreamBeige else GlassBorderCream)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${track.number}. ${track.englishName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelectedTrack) DarkEmerald else PureWhite
                                        )
                                        Text(
                                            text = "${track.englishMeaning} • ${track.ayahCount} Ayat" + if (isSavedTrack) " • Offline" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelectedTrack) DarkEmerald.copy(alpha = 0.78f) else OnGlassInkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = track.arabicName,
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelectedTrack) DarkEmerald else CreamBeige
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrackSelector = false }) {
                    Text("Close", color = CreamBeige, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Player Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkEmerald,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("surah_player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Surahs",
                            tint = WarmCream
                        )
                    }
                    Column {
                        Text(
                            text = "${surah.number}. ${surah.englishName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = "${surah.englishMeaning} • ${surah.ayahCount} Ayat • Audio Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream.copy(alpha = 0.82f)
                        )
                    }
                }
                IconButton(
                    onClick = { showTrackSelector = true },
                    modifier = Modifier.testTag("player_open_track_list")
                ) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = "Select Surah Track",
                        tint = WarmCream
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Daily Progress & Full Qur'an Khatm Strip (updates automatically as Ayat play)
            item {
                QuranPlayerLiveProgressStrip(
                    profile = profile,
                    onEditGoal = onEditDailyGoal,
                    onQuickLogPage = onQuickLogPage,
                    onMarkSurahCompleted = onLogSurahCompleted,
                    surahLabel = surah.englishName
                )
            }

            // Hero Mishary Rashid MP3 Audio Player Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SmokedGlassTop,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = surah.arabicName,
                            fontFamily = ArabicFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreamBeige
                        )
                        Text(
                            text = "Sheikh Mishary Rashid Alafasy",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnDarkCreamMuted
                        )

                        // Status badges row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CreamBeige.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CreamBeige.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = "Ayah $activeAyah of ${surah.ayahCount}",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CreamBeige
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isThisSurahActive && audioState.isPlayingOffline) CreamBeige else CreamBeige.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CreamBeige.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = when {
                                        isThisSurahActive && audioState.isPlayingOffline -> "Offline MP3"
                                        isSurahDownloaded -> "Offline Ready"
                                        else -> "Online Stream"
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isThisSurahActive && audioState.isPlayingOffline) DarkEmerald else CreamBeige
                                )
                            }
                            if (audioState.repeatCount != 1) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CreamBeige
                                ) {
                                    Text(
                                        text = if (audioState.repeatCount == -1) {
                                            "Loop ∞ (#${audioState.currentRepeatIteration})"
                                        } else {
                                            "Repeat ${audioState.currentRepeatIteration}/${audioState.repeatCount}"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkEmerald
                                    )
                                }
                            }
                        }

                        if (!audioState.error.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = WarmCream.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = audioState.error,
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmCream,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Real-Time Seek Progress Bar & Timestamps
                        val durationMs = if (isThisSurahActive) audioState.durationMs.coerceAtLeast(0) else 0
                        val positionMs = if (isThisSurahActive) audioState.currentPositionMs.coerceIn(0, durationMs.coerceAtLeast(1)) else 0
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Slider(
                                value = if (durationMs > 0) positionMs.toFloat() else 0f,
                                onValueChange = { newPos ->
                                    if (durationMs > 0) onSeekTo(newPos.toInt())
                                },
                                valueRange = 0f..(durationMs.coerceAtLeast(1).toFloat()),
                                enabled = isThisSurahActive && durationMs > 0,
                                colors = SliderDefaults.colors(
                                    thumbColor = CreamBeige,
                                    activeTrackColor = CreamBeige,
                                    inactiveTrackColor = WarmCream.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("player_seek_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatAudioTimeMs(positionMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmCream.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = formatAudioTimeMs(durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmCream.copy(alpha = 0.82f)
                                )
                            }
                        }

                        // Transport Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = onPreviousAyah,
                                enabled = isThisSurahActive && activeAyah > 1,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_prev_ayah")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = "Previous Ayah",
                                    tint = WarmCream,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = WarmCream,
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onTogglePlayPause)
                                    .testTag("player_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isThisSurahActive && audioState.buffering) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(26.dp),
                                            color = DarkEmerald,
                                            strokeWidth = 3.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isThisSurahActive && audioState.playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isThisSurahActive && audioState.playing) "Pause" else "Play",
                                            tint = DarkEmerald,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = onNextAyah,
                                enabled = isThisSurahActive && activeAyah < surah.ayahCount,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_next_ayah")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Next Ayah",
                                    tint = WarmCream,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            IconButton(
                                onClick = onStopAudio,
                                enabled = isThisSurahActive,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop Playback",
                                    tint = WarmCream.copy(alpha = 0.85f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        // Surah Track Switcher Row (Prev Surah / Track Selector / Next Surah)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (surah.number > 1) onSelectSurahTrack(surah.number - 1) },
                                enabled = surah.number > 1,
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("player_prev_surah_track"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text("Prev Surah", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = WarmCream.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showTrackSelector = true }
                                    .testTag("player_select_track_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QueueMusic,
                                        contentDescription = null,
                                        tint = WarmCream,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Track ${surah.number}/114",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmCream
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { if (surah.number < 114) onSelectSurahTrack(surah.number + 1) },
                                enabled = surah.number < 114,
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("player_next_surah_track"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text("Next Surah", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Playback Speed Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Speed:",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCream.copy(alpha = 0.8f)
                            )
                            speedOptions.forEach { speed ->
                                val selected = audioState.playbackSpeed == speed
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) WarmCream else WarmCream.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSetPlaybackSpeed(speed) }
                                        .testTag("player_speed_${speed}")
                                ) {
                                    Text(
                                        text = "${speed}x",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) DarkEmerald else CreamBeige
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ayat Repeat & Range Loop Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SmokedGlassTop,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (audioState.repeatCount == -1) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                contentDescription = null,
                                tint = CreamBeige
                            )
                            Column {
                                Text(
                                    text = "Ayat Repeat Controls",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Repeat each Ayah or loop an Ayah range for Hifz memorization",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }

                        // Repeat Each Ayah Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeatOptions.forEach { (count, label) ->
                                val selected = audioState.repeatCount == count
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) CreamBeige else SmokedGlassPillFill,
                                    border = BorderStroke(1.dp, if (selected) CreamBeige else GlassBorderCream),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSetRepeatCount(count) }
                                        .testTag("ayat_repeat_${count}")
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) DarkEmerald else CreamBeige
                                    )
                                }
                            }
                        }

                        // Ayah Range Loop Section
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = SmokedGlassPillFill,
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Loop Ayah Range ($rangeFrom – $rangeTo)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "Automatically returns to Ayah $rangeFrom after Ayah $rangeTo",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnGlassInkMuted
                                        )
                                    }
                                    Switch(
                                        checked = rangeEnabled,
                                        onCheckedChange = { checked ->
                                            rangeEnabled = checked
                                            onSetRangeRepeat(rangeFrom, rangeTo, checked)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DarkEmerald,
                                            checkedTrackColor = CreamBeige,
                                            uncheckedThumbColor = CreamBeige,
                                            uncheckedTrackColor = SmokedGlassPillFill
                                        ),
                                        modifier = Modifier.testTag("ayah_range_loop_switch")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AyahStepperBox(
                                        label = "From Ayah",
                                        value = rangeFrom,
                                        onDecrement = {
                                            val next = (rangeFrom - 1).coerceAtLeast(1)
                                            rangeFrom = next
                                            if (rangeEnabled) onSetRangeRepeat(rangeFrom, rangeTo, true)
                                        },
                                        onIncrement = {
                                            val next = (rangeFrom + 1).coerceAtMost(rangeTo)
                                            rangeFrom = next
                                            if (rangeEnabled) onSetRangeRepeat(rangeFrom, rangeTo, true)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    AyahStepperBox(
                                        label = "To Ayah",
                                        value = rangeTo,
                                        onDecrement = {
                                            val next = (rangeTo - 1).coerceAtLeast(rangeFrom)
                                            rangeTo = next
                                            if (rangeEnabled) onSetRangeRepeat(rangeFrom, rangeTo, true)
                                        },
                                        onIncrement = {
                                            val next = (rangeTo + 1).coerceAtMost(surah.ayahCount)
                                            rangeTo = next
                                            if (rangeEnabled) onSetRangeRepeat(rangeFrom, rangeTo, true)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Button(
                                    onClick = {
                                        rangeEnabled = true
                                        onSetRangeRepeat(rangeFrom, rangeTo, true)
                                        onPlayAyah(rangeFrom)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("play_ayah_range_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CreamBeige,
                                        contentColor = DarkEmerald
                                    )
                                ) {
                                    Icon(Icons.Default.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play & Loop Ayah $rangeFrom – $rangeTo", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Offline MP3 Download Status Card for this Surah
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SmokedGlassTop,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSurahDownloaded) "Offline MP3 Complete" else "Surah Offline MP3 Storage",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "${downloadedAyahs.size} / ${surah.ayahCount} Ayat MP3 files saved on device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted
                                )
                            }
                            if (isDownloadingThis) {
                                OutlinedButton(
                                    onClick = onCancelDownload,
                                    border = BorderStroke(1.dp, GlassBorderCream),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamBeige)
                                ) {
                                    Text("Stop")
                                }
                            } else if (isSurahDownloaded) {
                                OutlinedButton(
                                    onClick = onDeleteSurahAudio,
                                    border = BorderStroke(1.dp, GlassBorderCream),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamBeige)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remove")
                                }
                            } else {
                                Button(
                                    onClick = onDownloadSurah,
                                    enabled = !isEffectiveOffline,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CreamBeige,
                                        contentColor = DarkEmerald
                                    ),
                                    modifier = Modifier.testTag("download_this_surah_mp3")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download MP3", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (isDownloadingThis && downloadProgress != null) {
                            LinearProgressIndicator(
                                progress = {
                                    if (downloadProgress.total > 0) {
                                        downloadProgress.completed.toFloat() / downloadProgress.total.toFloat()
                                    } else 0f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = CreamBeige,
                                trackColor = SmokedGlassPillFill
                            )
                        }
                    }
                }
            }

            // Ayat Selector Grid Header
            item {
                Text(
                    text = "Tap Any Ayah to Play Mishary Rashid MP3 (${surah.ayahCount} Ayat)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }

            // 5-Column Ayat Number Grid
            items(ayahChunks) { rowAyahs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAyahs.forEach { ayahNum ->
                        val isCurrent = isThisSurahActive && audioState.playingAyahNumber == ayahNum
                        val isSavedOffline = downloadedAyahs.contains(ayahNum) || isSurahDownloaded
                        val inRange = rangeEnabled && ayahNum in rangeFrom..rangeTo

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onPlayAyah(ayahNum) }
                                .testTag("play_ayah_tile_$ayahNum"),
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isCurrent -> CreamBeige
                                inRange -> SmokedGlassElevatedTop
                                else -> SmokedGlassTop
                            },
                            border = BorderStroke(
                                width = if (isCurrent || inRange) 1.5.dp else 1.dp,
                                color = if (isCurrent || inRange) CreamBeige else GlassBorderCream
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$ayahNum",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) DarkEmerald else PureWhite
                                    )
                                    if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = "Playing",
                                            tint = DarkEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else if (isSavedOffline) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(SoftEmerald)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(5 - rowAyahs.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahStepperBox(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SmokedGlassTop,
        border = BorderStroke(1.dp, GlassBorderCream)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = CreamBeige)
                }
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                IconButton(onClick = onIncrement, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = CreamBeige)
                }
            }
        }
    }
}

private fun formatAudioTimeMs(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0)) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Composable
private fun QuranAudioUnavailableScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SmokedGlassTop,
            border = BorderStroke(1.dp, GlassBorderCream),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SmokedGlassPillFill,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Audio Player Disabled",
                            tint = CreamBeige,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "Mishary Audio Currently Paused",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Text(
                    text = "The Mishary Rashid Offline Qur'an MP3 player is currently turned off by the AL MAQRA Administrator.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnGlassInkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("quran_admin_only_back"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald)
                ) {
                    Text("Go Back", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
