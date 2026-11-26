package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.QuranBookmark
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.quran.AudioPlaybackState
import com.example.data.quran.CachedAyahEntity
import com.example.data.quran.CachedSurahEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import com.example.viewmodel.QuranViewModel

@Composable
fun QuranScreen(
    quranViewModel: QuranViewModel,
    profile: UserProfile,
    bookmarks: List<QuranBookmark>,
    arabicFontScale: Float,
    onArabicFontScaleChange: (Float) -> Unit,
    initialSurahToOpen: Int? = null,
    onConsumedInitialSurah: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    val surahs by quranViewModel.surahs.collectAsStateWithLifecycle()
    val surahLoading by quranViewModel.surahListLoading.collectAsStateWithLifecycle()
    val surahError by quranViewModel.surahListError.collectAsStateWithLifecycle()
    val selectedSurah by quranViewModel.selectedSurah.collectAsStateWithLifecycle()
    val ayahsState by quranViewModel.ayahsState.collectAsStateWithLifecycle()
    val audioState by quranViewModel.audioState.collectAsStateWithLifecycle()

    LaunchedEffect(initialSurahToOpen, language) {
        if (initialSurahToOpen != null && initialSurahToOpen in 1..114) {
            quranViewModel.openSurahByNumber(initialSurahToOpen, language.quranTranslationEdition)
            onConsumedInitialSurah()
        }
    }

    if (selectedSurah != null) {
        BackHandler { quranViewModel.closeSurahReader() }
        SurahReaderView(
            surah = selectedSurah!!,
            ayahsState = ayahsState,
            audioState = audioState,
            bookmarks = bookmarks,
            arabicFontScale = arabicFontScale,
            onArabicFontScaleChange = onArabicFontScaleChange,
            onBack = { quranViewModel.closeSurahReader() },
            onRetry = {
                quranViewModel.loadSurahContent(selectedSurah!!.number, language.quranTranslationEdition, forceRefresh = true)
            },
            onPlayAyah = { idx -> quranViewModel.playAyahAt(idx) },
            onTogglePlayPause = { quranViewModel.toggleAudioPlayPause() },
            onNextAyah = { quranViewModel.nextAyah() },
            onPrevAyah = { quranViewModel.previousAyah() },
            onStopAudio = { quranViewModel.stopAudio() },
            onToggleBookmark = { ayah ->
                quranViewModel.toggleBookmark(ayah, selectedSurah!!.englishName) { added ->
                    onShowMessage(if (added) "Bookmarked Ayah ${ayah.ayahNumber}" else "Bookmark removed")
                }
            },
            onMarkRead = { ayah ->
                quranViewModel.markAyahRead(ayah, selectedSurah!!.englishName)
                onShowMessage("Saved Last Read: ${selectedSurah!!.englishName} ${ayah.ayahNumber}")
            }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }

    val filteredSurahs = remember(surahs, searchQuery, filter) {
        surahs.filter { s ->
            val revOk = when (filter) {
                "meccan" -> s.revelationType.equals("Meccan", true)
                "medinan" -> s.revelationType.equals("Medinan", true)
                else -> true
            }
            val queryOk = searchQuery.isBlank() ||
                s.englishName.contains(searchQuery, true) ||
                s.arabicName.contains(searchQuery, true) ||
                s.englishNameTranslation.contains(searchQuery, true) ||
                s.number.toString() == searchQuery.trim()
            revOk && queryOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Last Read Resume Banner + Reading Progress
        item {
            ParchmentCard(
                containerColor = DeepForestGreen,
                borderColor = DeepForestGreen,
                onClick = {
                    quranViewModel.openSurahByNumber(
                        profile.lastReadSurah.toInt().coerceIn(1, 114),
                        language.quranTranslationEdition
                    )
                },
                modifier = Modifier.testTag("quran_last_read_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = strings.lastRead, containerColor = PureWhite.copy(alpha = 0.16f), contentColor = HeritageGold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = profile.lastReadSurahName.ifBlank { "Al-Fatihah" },
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Surah ${profile.lastReadSurah} • Ayah ${profile.lastReadAyah}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryParchment.copy(alpha = 0.85f)
                        )
                    }
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.height(10.dp))
                val fraction = (profile.lastReadSurah.toFloat() / 114f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = HeritageGold,
                    trackColor = PureWhite.copy(alpha = 0.2f)
                )
            }
        }

        item {
            InstantSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchSurahHint,
                testTag = "quran_search_bar"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "all" to "${strings.filterAll} (114)",
                    "meccan" to strings.filterMeccan,
                    "medinan" to strings.filterMedinan,
                    "bookmarks" to "${strings.bookmarks} (${bookmarks.size})"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepForestGreen,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        if (filter == "bookmarks") {
            if (bookmarks.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = strings.bookmarks,
                        subtitle = "Bookmark any Ayah while reading to jump back to it anytime."
                    )
                }
            } else {
                items(bookmarks, key = { it.id }) { bm ->
                    ParchmentCard(
                        onClick = { quranViewModel.openSurahByNumber(bm.surahNumber.toInt(), language.quranTranslationEdition) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bm.surahName} (${bm.surahNumber}:${bm.ayahNumber})", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(18.dp))
                        }
                        if (bm.arabicSnippet.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bm.arabicSnippet,
                                fontFamily = AmiriArabic,
                                fontSize = 20.sp,
                                color = DeepForestGreen,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        } else {
            if (surahLoading && surahs.isEmpty()) {
                items(6) { ShimmerSkeletonCard(height = 76.dp) }
            } else if (surahError != null && surahs.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Refresh,
                        title = "Unable to load 114 Surahs",
                        subtitle = surahError.orEmpty(),
                        actionLabel = strings.retryAction,
                        onAction = { quranViewModel.refreshSurahs(force = true) }
                    )
                }
            } else {
                items(filteredSurahs, key = { it.number }) { surah ->
                    SurahRowCard(
                        surah = surah,
                        ayahsLabel = strings.ayahsLabel,
                        onClick = { quranViewModel.openSurah(surah, language.quranTranslationEdition) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: CachedSurahEntity,
    ayahsLabel: String,
    onClick: () -> Unit
) {
    ParchmentCard(onClick = onClick, modifier = Modifier.testTag("surah_row_${surah.number}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = SecondaryParchment,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = surah.number.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(surah.englishName, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${surah.revelationType} • ${surah.numberOfAyahs} $ayahsLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextForestMuted
                    )
                }
            }
            Text(
                text = surah.arabicName,
                fontFamily = AmiriArabic,
                fontSize = 22.sp,
                color = DeepForestGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SurahReaderView(
    surah: CachedSurahEntity,
    ayahsState: UiState<List<CachedAyahEntity>>,
    audioState: AudioPlaybackState,
    bookmarks: List<QuranBookmark>,
    arabicFontScale: Float,
    onArabicFontScaleChange: (Float) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onStopAudio: () -> Unit,
    onToggleBookmark: (CachedAyahEntity) -> Unit,
    onMarkRead: (CachedAyahEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    var showFontSlider by remember { mutableStateOf(false) }
    val bookmarkedKeys = remember(bookmarks) {
        bookmarks.map { "${it.surahNumber}_${it.ayahNumber}" }.toSet()
    }

    Column(modifier = Modifier.fillMaxSize().background(WarmParchment)) {
        Surface(color = PureWhite, shadowElevation = 1.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Surahs", tint = DeepForestGreen)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(surah.englishName, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        Text(surah.arabicName, fontFamily = AmiriArabic, fontSize = 18.sp, color = SoftEmerald)
                    }
                    IconButton(onClick = { showFontSlider = !showFontSlider }) {
                        Icon(Icons.Rounded.TextFields, contentDescription = "Adjust Arabic text size", tint = DeepForestGreen)
                    }
                }
                if (showFontSlider) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("A-", style = MaterialTheme.typography.labelMedium, color = TextForestMuted)
                        Slider(
                            value = arabicFontScale,
                            onValueChange = onArabicFontScaleChange,
                            valueRange = 0.8f..1.6f,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                            colors = SliderDefaults.colors(thumbColor = DeepForestGreen, activeTrackColor = DeepForestGreen)
                        )
                        Text("A+", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (ayahsState) {
                is UiState.Loading -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { ShimmerSkeletonCard(height = 130.dp) }
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Refresh,
                            title = "Could not load Surah",
                            subtitle = ayahsState.message,
                            actionLabel = strings.retryAction,
                            onAction = onRetry
                        )
                    }
                }
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (surah.number != 1 && surah.number != 9) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriArabic,
                                    fontSize = (26f * arabicFontScale).sp,
                                    color = DeepForestGreen,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                )
                            }
                        }

                        itemsIndexed(ayahsState.data, key = { _, a -> "${a.surahNumber}_${a.ayahNumber}" }) { idx, ayah ->
                            val isPlayingThis = audioState.surahNumber == ayah.surahNumber &&
                                audioState.playingAyahNumber == ayah.ayahNumber &&
                                (audioState.playing || audioState.buffering)
                            val isBookmarked = "${ayah.surahNumber}_${ayah.ayahNumber}" in bookmarkedKeys

                            ParchmentCard(
                                containerColor = if (isPlayingThis) EmeraldSoftTint else PureWhite,
                                borderColor = if (isPlayingThis) SoftEmerald else ParchmentBorder
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = "${ayah.surahNumber}:${ayah.ayahNumber} • Juz ${ayah.juz}",
                                        containerColor = SecondaryParchment,
                                        contentColor = DeepForestGreen
                                    )
                                    Row {
                                        IconButton(onClick = { onPlayAyah(idx) }) {
                                            Icon(
                                                imageVector = if (isPlayingThis && audioState.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = "Play Ayah ${ayah.ayahNumber}",
                                                tint = DeepForestGreen
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(ayah) }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Bookmark Ayah ${ayah.ayahNumber}",
                                                tint = if (isBookmarked) HeritageGold else TextForestMuted
                                            )
                                        }
                                        IconButton(onClick = { onMarkRead(ayah) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircleOutline,
                                                contentDescription = "Mark Ayah read",
                                                tint = SoftEmerald
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = ayah.uthmaniText,
                                    fontFamily = AmiriArabic,
                                    fontSize = (26f * arabicFontScale).sp,
                                    lineHeight = (44f * arabicFontScale).sp,
                                    color = DeepForestGreen,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (ayah.translationText.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = ayah.translationText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextForestMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Audio Playback Bar
        if (audioState.playingAyahNumber > 0 || audioState.error != null) {
            Surface(
                color = DeepForestGreen,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (audioState.error != null) {
                        Text(
                            text = audioState.error,
                            style = MaterialTheme.typography.labelSmall,
                            color = HeritageGoldSoft,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${surah.englishName} • Ayah ${audioState.playingAyahNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (audioState.buffering) "Buffering Mishary Alafasy..." else "Mishary Rashid Alafasy",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryParchment.copy(alpha = 0.85f)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onPrevAyah) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous Ayah", tint = PureWhite)
                            }
                            if (audioState.buffering) {
                                CircularProgressIndicator(color = HeritageGold, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = onTogglePlayPause) {
                                    Icon(
                                        imageVector = if (audioState.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play or pause",
                                        tint = HeritageGold
                                    )
                                }
                            }
                            IconButton(onClick = onNextAyah) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next Ayah", tint = PureWhite)
                            }
                            IconButton(onClick = onStopAudio) {
                                Icon(Icons.Rounded.Close, contentDescription = "Stop audio", tint = SecondaryParchment)
                            }
                        }
                    }
                }
            }
        }
    }
}
