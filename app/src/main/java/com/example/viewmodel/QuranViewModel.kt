package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.NetworkMonitor
import com.example.core.PreferencesStore
import com.example.core.QuranProgressTracker
import com.example.data.model.JuzProgress
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.quran.AudioPlaybackState
import com.example.data.quran.CachedAyahEntity
import com.example.data.quran.CachedSurahEntity
import com.example.data.quran.OfflineJuzProgressEntity
import com.example.data.quran.OfflineReadingProgressEntity
import com.example.data.quran.OfflineRecentReadEntity
import com.example.data.quran.QuranAudioController
import com.example.data.quran.QuranMetadataCatalog
import com.example.data.quran.QuranReciter
import com.example.data.quran.QuranRepository
import com.example.data.repository.AlMaqraRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AudioDownloadProgress(
    val label: String,
    val completed: Int,
    val total: Int,
    val surahNumber: Int = 0
)

class QuranViewModel(
    private val quranRepository: QuranRepository,
    private val alMaqraRepository: AlMaqraRepository,
    private val networkMonitor: NetworkMonitor,
    private val preferencesStore: PreferencesStore,
    private val currentUserId: String
) : ViewModel() {

    private val trackedAyahKeysToday = mutableSetOf<String>()

    private val audioController = QuranAudioController(
        localAudioResolver = { reciter, surahNum, ayahNum ->
            quranRepository.getLocalAudioFile(reciter, surahNum, ayahNum)
        },
        onAyahCompleted = { surahNum, ayahNum ->
            recordUniqueAyahInteraction(surahNum, ayahNum)
        }
    )
    val audioState: StateFlow<AudioPlaybackState> = audioController.state

    private val _selectedReciter = MutableStateFlow(QuranReciter.MISHARY)
    val selectedReciter: StateFlow<QuranReciter> = _selectedReciter.asStateFlow()

    val surahs: StateFlow<List<CachedSurahEntity>> = quranRepository.surahsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cachedSurahNumbers: StateFlow<Set<Int>> = quranRepository.cachedSurahNumbersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val cachedAyahCount: StateFlow<Int> = quranRepository.cachedAyahCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val recentReads: StateFlow<List<OfflineRecentReadEntity>> = quranRepository.recentReadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offlineProgress: StateFlow<OfflineReadingProgressEntity?> =
        quranRepository.observeOfflineProgress(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val offlineJuzProgress: StateFlow<List<OfflineJuzProgressEntity>> =
        quranRepository.offlineJuzProgressFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val isDeviceOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), networkMonitor.isCurrentlyOnline())

    val manualOfflineMode: StateFlow<Boolean> = preferencesStore.offlineModeEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val isEffectiveOffline: StateFlow<Boolean> = combine(isDeviceOnline, manualOfflineMode) { online, manual ->
        !online || manual
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    private val _downloadingSurahs = MutableStateFlow<Set<Int>>(emptySet())
    val downloadingSurahs: StateFlow<Set<Int>> = _downloadingSurahs.asStateFlow()

    private val _batchDownloadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val batchDownloadProgress: StateFlow<Pair<Int, Int>?> = _batchDownloadProgress.asStateFlow()

    // Full Offline Qur'an Audio state (Mishary Rashid Alafasy MP3 Only)
    private val _downloadedAudioSurahs = MutableStateFlow<Set<Int>>(emptySet())
    val downloadedAudioSurahs: StateFlow<Set<Int>> = _downloadedAudioSurahs.asStateFlow()

    private val _downloadedAyahNumbersForSurah = MutableStateFlow<Set<Int>>(emptySet())
    val downloadedAyahNumbersForSurah: StateFlow<Set<Int>> = _downloadedAyahNumbersForSurah.asStateFlow()

    private val _audioDownloadProgress = MutableStateFlow<AudioDownloadProgress?>(null)
    val audioDownloadProgress: StateFlow<AudioDownloadProgress?> = _audioDownloadProgress.asStateFlow()

    private val _offlineAudioSizeMb = MutableStateFlow(0f)
    val offlineAudioSizeMb: StateFlow<Float> = _offlineAudioSizeMb.asStateFlow()

    private var activeAudioDownloadJob: Job? = null

    private val _offlineEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val offlineEvents = _offlineEvents.asSharedFlow()

    private val _surahListLoading = MutableStateFlow(false)
    val surahListLoading: StateFlow<Boolean> = _surahListLoading.asStateFlow()

    private val _surahListError = MutableStateFlow<String?>(null)
    val surahListError: StateFlow<String?> = _surahListError.asStateFlow()

    private val _selectedSurah = MutableStateFlow<CachedSurahEntity?>(null)
    val selectedSurah: StateFlow<CachedSurahEntity?> = _selectedSurah.asStateFlow()

    private val _ayahsState = MutableStateFlow<UiState<List<CachedAyahEntity>>>(UiState.Loading)
    val ayahsState: StateFlow<UiState<List<CachedAyahEntity>>> = _ayahsState.asStateFlow()

    init {
        refreshSurahs(force = false)
        refreshOfflineAudioIndex()
        viewModelScope.launch {
            combine(isDeviceOnline, manualOfflineMode) { online, manual -> online && !manual }
                .collect { canSync ->
                    if (canSync) {
                        syncPendingOfflineProgress()
                    }
                }
        }
    }

    fun refreshOfflineAudioIndex() {
        viewModelScope.launch {
            _downloadedAudioSurahs.value = quranRepository.getDownloadedAudioSurahs(QuranReciter.MISHARY)
            val currentSurahNum = _selectedSurah.value?.number
            if (currentSurahNum != null) {
                _downloadedAyahNumbersForSurah.value =
                    quranRepository.getDownloadedAyahNumbersForSurah(QuranReciter.MISHARY, currentSurahNum)
            }
            val bytes = quranRepository.getTotalOfflineAudioBytes()
            _offlineAudioSizeMb.value = bytes / (1024f * 1024f)
        }
    }

    fun refreshDownloadedAyahsForSurah(surahNumber: Int) {
        viewModelScope.launch {
            _downloadedAyahNumbersForSurah.value =
                quranRepository.getDownloadedAyahNumbersForSurah(QuranReciter.MISHARY, surahNumber)
        }
    }

    fun mirrorCloudProgressToRoom(profile: UserProfile, juzList: List<JuzProgress>) {
        viewModelScope.launch {
            quranRepository.mirrorCloudProfileToLocal(profile)
            quranRepository.mirrorCloudJuzProgressToLocal(juzList)
        }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setOfflineModeEnabled(enabled)
            _offlineEvents.tryEmit(
                if (enabled) "Offline Mode enabled — reading & listening from local device storage."
                else "Online Mode restored — syncing reading progress."
            )
            if (!enabled && networkMonitor.isCurrentlyOnline()) {
                syncPendingOfflineProgress()
            }
        }
    }

    fun syncPendingOfflineProgress() {
        viewModelScope.launch {
            val local = quranRepository.getOfflineProgressOnce(currentUserId) ?: return@launch
            if (!local.hasUnsyncedChanges) return@launch
            alMaqraRepository.updateLastReadAndLogReading(
                surahNumber = local.lastReadSurah,
                ayahNumber = local.lastReadAyah,
                surahName = local.lastReadSurahName,
                addMinutes = local.pendingSyncMinutes
            ).onSuccess {
                quranRepository.markOfflineProgressSynced(currentUserId)
                _offlineEvents.tryEmit("Synced offline reading progress to cloud.")
            }
        }
    }

    fun selectReciter(reciter: QuranReciter) {
        _selectedReciter.value = QuranReciter.MISHARY
        audioController.setReciter(QuranReciter.MISHARY)
        refreshOfflineAudioIndex()
    }

    fun setAyahRepeatCount(count: Int) {
        audioController.setRepeatCount(count)
    }

    fun setAyahRangeRepeat(startAyah: Int, endAyah: Int, enabled: Boolean) {
        audioController.setAyahRange(startAyah, endAyah, enabled)
    }

    fun setPlaybackSpeed(speed: Float) {
        audioController.setPlaybackSpeed(speed)
    }

    fun refreshSurahs(force: Boolean = true) {
        viewModelScope.launch {
            _surahListLoading.value = true
            _surahListError.value = null
            quranRepository.ensureSurahsLoaded(
                forceRefresh = force,
                offlineOnly = isEffectiveOffline.value
            ).onFailure { err ->
                _surahListError.value = err.localizedMessage ?: "Unable to fetch Surahs. Check internet connection."
            }
            _surahListLoading.value = false
        }
    }

    fun downloadSurahForOffline(surahNumber: Int, translationEdition: String) {
        if (_downloadingSurahs.value.contains(surahNumber)) return
        if (isEffectiveOffline.value) {
            _offlineEvents.tryEmit("Turn off Offline Mode and connect to internet to download Surah $surahNumber.")
            return
        }
        viewModelScope.launch {
            _downloadingSurahs.value = _downloadingSurahs.value + surahNumber
            quranRepository.loadSurahAyahs(
                surahNumber = surahNumber,
                translationEdition = translationEdition,
                forceRefresh = false,
                offlineOnly = false
            ).onSuccess {
                val title = surahs.value.firstOrNull { it.number == surahNumber }?.englishName ?: "Surah $surahNumber"
                _offlineEvents.tryEmit("Cached $title text for offline reading.")
            }.onFailure { err ->
                _offlineEvents.tryEmit(err.localizedMessage ?: "Failed to cache Surah $surahNumber.")
            }
            _downloadingSurahs.value = _downloadingSurahs.value - surahNumber
        }
    }

    fun downloadSurahAudioForOffline(surah: CachedSurahEntity, translationEdition: String = "en.sahih") {
        downloadMisharySurahMp3(surah.number)
    }

    fun downloadMisharySurahMp3(surahNumber: Int) {
        val safeNum = surahNumber.coerceIn(1, 114)
        val meta = QuranMetadataCatalog.surahByNumber[safeNum] ?: return
        if (_audioDownloadProgress.value != null) {
            _offlineEvents.tryEmit("An MP3 download is already running.")
            return
        }
        if (isEffectiveOffline.value) {
            _offlineEvents.tryEmit("Connect to internet once to download Surah ${meta.englishName} MP3.")
            return
        }
        activeAudioDownloadJob = viewModelScope.launch {
            try {
                _audioDownloadProgress.value = AudioDownloadProgress(
                    label = "${meta.englishName} (Mishary MP3)",
                    completed = 0,
                    total = meta.ayahCount.coerceAtLeast(1),
                    surahNumber = safeNum
                )
                val result = quranRepository.downloadSurahAudio(
                    reciter = QuranReciter.MISHARY,
                    surahNumber = safeNum,
                    ayahCount = meta.ayahCount
                ) { done, total ->
                    _audioDownloadProgress.value = AudioDownloadProgress(
                        label = "${meta.englishName} (Mishary MP3)",
                        completed = done,
                        total = total,
                        surahNumber = safeNum
                    )
                    if (done % 5 == 0 || done == total) {
                        if (_selectedSurah.value?.number == safeNum) {
                            refreshDownloadedAyahsForSurah(safeNum)
                        }
                    }
                }
                refreshOfflineAudioIndex()
                result.onSuccess {
                    _offlineEvents.tryEmit("${meta.englishName} Mishary MP3 ready for 100% offline listening!")
                }.onFailure { err ->
                    _offlineEvents.tryEmit(err.localizedMessage ?: "MP3 download failed.")
                }
            } catch (_: CancellationException) {
                refreshOfflineAudioIndex()
                _offlineEvents.tryEmit("MP3 download paused.")
            } finally {
                _audioDownloadProgress.value = null
            }
        }
    }

    fun downloadFullQuranAudio(translationEdition: String = "en.sahih", juzAmmaOnly: Boolean = false) {
        if (_audioDownloadProgress.value != null) {
            _offlineEvents.tryEmit("MP3 download is already in progress.")
            return
        }
        if (isEffectiveOffline.value) {
            _offlineEvents.tryEmit("Connect to internet once to download Mishary Rashid offline MP3 audio.")
            return
        }
        activeAudioDownloadJob = viewModelScope.launch {
            try {
                val targetSurahs = QuranMetadataCatalog.allSurahs.filter {
                    if (juzAmmaOnly) it.number == 1 || it.number in 78..114 else true
                }.sortedBy { it.number }
                val totalCount = targetSurahs.size
                var completedCount = 0
                val alreadyDone = quranRepository.getDownloadedAudioSurahs(QuranReciter.MISHARY)
                val packTitle = if (juzAmmaOnly) "Juz 'Amma Mishary MP3" else "Full Qur'an Mishary MP3"
                for (surah in targetSurahs) {
                    _audioDownloadProgress.value = AudioDownloadProgress(
                        label = "$packTitle • ${surah.englishName}",
                        completed = completedCount,
                        total = totalCount,
                        surahNumber = surah.number
                    )
                    if (!alreadyDone.contains(surah.number)) {
                        quranRepository.downloadSurahAudio(QuranReciter.MISHARY, surah.number, surah.ayahCount)
                    }
                    completedCount += 1
                    _audioDownloadProgress.value = AudioDownloadProgress(
                        label = "$packTitle • ${surah.englishName}",
                        completed = completedCount,
                        total = totalCount,
                        surahNumber = surah.number
                    )
                    if (completedCount % 2 == 0 || completedCount == totalCount) {
                        refreshOfflineAudioIndex()
                    }
                }
                refreshOfflineAudioIndex()
                _offlineEvents.tryEmit("$packTitle ($totalCount Surahs) saved for 100% offline listening!")
            } catch (_: CancellationException) {
                refreshOfflineAudioIndex()
                _offlineEvents.tryEmit("MP3 download paused — completed Surahs remain saved offline.")
            } finally {
                _audioDownloadProgress.value = null
            }
        }
    }

    fun cancelAudioDownload() {
        activeAudioDownloadJob?.cancel()
        activeAudioDownloadJob = null
        _audioDownloadProgress.value = null
    }

    fun deleteSurahAudio(surahNumber: Int) {
        viewModelScope.launch {
            quranRepository.deleteSurahAudio(_selectedReciter.value, surahNumber)
            refreshOfflineAudioIndex()
            _offlineEvents.tryEmit("Removed offline audio for Surah $surahNumber.")
        }
    }

    fun clearAllOfflineAudio() {
        cancelAudioDownload()
        viewModelScope.launch {
            quranRepository.clearAllOfflineAudio()
            refreshOfflineAudioIndex()
            _offlineEvents.tryEmit("Cleared all offline Qur'an audio files.")
        }
    }

    fun downloadEssentialSurahsPack(translationEdition: String) {
        if (_batchDownloadProgress.value != null) return
        if (isEffectiveOffline.value) {
            _offlineEvents.tryEmit("Connect to internet to download the Essential Surahs offline pack.")
            return
        }
        val essentialNumbers = listOf(1, 18, 36, 55, 56, 67) + (93..114).toList()
        viewModelScope.launch {
            var completed = 0
            val total = essentialNumbers.size
            _batchDownloadProgress.value = 0 to total
            quranRepository.ensureSurahsLoaded(forceRefresh = false, offlineOnly = false)
            for (num in essentialNumbers) {
                if (!cachedSurahNumbers.value.contains(num)) {
                    _downloadingSurahs.value = _downloadingSurahs.value + num
                    quranRepository.loadSurahAyahs(
                        surahNumber = num,
                        translationEdition = translationEdition,
                        forceRefresh = false,
                        offlineOnly = false
                    )
                    _downloadingSurahs.value = _downloadingSurahs.value - num
                }
                completed += 1
                _batchDownloadProgress.value = completed to total
            }
            _batchDownloadProgress.value = null
            _offlineEvents.tryEmit("Essential pack cached ($total Surahs ready for offline reading)!")
        }
    }

    fun removeCachedSurah(surahNumber: Int) {
        viewModelScope.launch {
            quranRepository.removeCachedSurah(surahNumber)
            _offlineEvents.tryEmit("Removed Surah $surahNumber from offline storage.")
        }
    }

    fun clearAllCachedSurahs() {
        viewModelScope.launch {
            quranRepository.clearAllCachedSurahs()
            _offlineEvents.tryEmit("Cleared offline Surah cache.")
        }
    }

    fun openSurah(surah: CachedSurahEntity, translationEdition: String) {
        _selectedSurah.value = surah
        audioController.stop()
        loadSurahContent(surah.number, translationEdition)
        saveReadingProgress(
            surahNumber = surah.number,
            ayahNumber = 1,
            surahName = surah.englishName,
            arabicName = surah.arabicName,
            totalAyahs = surah.numberOfAyahs,
            addMinutes = 2L
        )
    }

    fun openSurahByNumber(surahNumber: Int, translationEdition: String) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val meta = QuranMetadataCatalog.surahByNumber[safeNumber]
        val found = surahs.value.firstOrNull { it.number == safeNumber }
            ?: CachedSurahEntity(
                number = safeNumber,
                arabicName = meta?.arabicName.orEmpty(),
                englishName = meta?.englishName ?: "Surah $safeNumber",
                englishNameTranslation = meta?.englishMeaning.orEmpty(),
                numberOfAyahs = meta?.ayahCount ?: 7,
                revelationType = meta?.revelationType ?: "Meccan"
            )
        openSurah(found, translationEdition)
    }

    fun closeSurahReader() {
        audioController.stop()
        _selectedSurah.value = null
    }

    fun loadSurahContent(surahNumber: Int, translationEdition: String, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _ayahsState.value = UiState.Loading
            quranRepository.loadSurahAyahs(
                surahNumber = surahNumber,
                translationEdition = translationEdition,
                forceRefresh = forceRefresh,
                offlineOnly = isEffectiveOffline.value
            )
                .onSuccess { ayahs -> _ayahsState.value = UiState.Success(ayahs) }
                .onFailure { err ->
                    _ayahsState.value = UiState.Error(
                        err.localizedMessage ?: "Unable to load Surah verses. Tap retry."
                    )
                }
        }
    }

    fun openAudioOnlySurah(surahNumber: Int) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val meta = QuranMetadataCatalog.surahByNumber[safeNumber] ?: return
        val entity = CachedSurahEntity(
            number = safeNumber,
            arabicName = meta.arabicName,
            englishName = meta.englishName,
            englishNameTranslation = meta.englishMeaning,
            numberOfAyahs = meta.ayahCount,
            revelationType = meta.revelationType
        )
        _selectedSurah.value = entity
        refreshDownloadedAyahsForSurah(safeNumber)
    }

    fun playMisharyAyah(surahNumber: Int, ayahNumber: Int) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val meta = QuranMetadataCatalog.surahByNumber[safeSurah] ?: return
        val safeAyah = ayahNumber.coerceIn(1, meta.ayahCount)
        val hasLocalAudio = quranRepository.hasLocalAudioForAyah(QuranReciter.MISHARY, safeSurah, safeAyah)
        if (isEffectiveOffline.value && !hasLocalAudio) {
            _offlineEvents.tryEmit("Ayah $safeAyah MP3 is not downloaded yet. Tap 'Download MP3' while online.")
            return
        }
        audioController.playAudioOnlySurah(
            surahNumber = safeSurah,
            totalAyahs = meta.ayahCount,
            startAyah = safeAyah
        )
        recordUniqueAyahInteraction(safeSurah, safeAyah)
        saveReadingProgress(
            surahNumber = safeSurah,
            ayahNumber = safeAyah,
            surahName = meta.englishName,
            arabicName = meta.arabicName,
            totalAyahs = meta.ayahCount,
            addMinutes = 0L
        )
    }

    private fun recordUniqueAyahInteraction(surahNumber: Int, ayahNumber: Int) {
        val todayKey = QuranProgressTracker.todayDateKey()
        val key = "$todayKey:$surahNumber:$ayahNumber"
        synchronized(trackedAyahKeysToday) {
            if (!trackedAyahKeysToday.add(key)) return
        }
        val meta = QuranMetadataCatalog.surahByNumber[surahNumber]
        val surahName = meta?.englishName ?: "Surah $surahNumber"
        viewModelScope.launch {
            alMaqraRepository.recordQuranRecitationProgress(
                addVerses = 1L,
                addPages = 0L,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahName = surahName
            ).onSuccess { khatmCompleted ->
                if (khatmCompleted) {
                    _offlineEvents.tryEmit("MashaAllah! You completed a Full Qur'an Khatm!")
                }
            }
        }
    }

    fun recordSurahCompletedForProgress(surahNumber: Int) {
        val meta = QuranMetadataCatalog.surahByNumber[surahNumber.coerceIn(1, 114)] ?: return
        viewModelScope.launch {
            alMaqraRepository.recordQuranRecitationProgress(
                addVerses = meta.ayahCount.toLong(),
                addPages = 0L,
                surahNumber = meta.number,
                ayahNumber = meta.ayahCount,
                surahName = meta.englishName
            ).onSuccess { khatmCompleted ->
                _offlineEvents.tryEmit(
                    if (khatmCompleted) "MashaAllah! Full Qur'an Khatm completed with ${meta.englishName}!"
                    else "Logged ${meta.englishName} (${meta.ayahCount} verses) to Daily Progress!"
                )
            }
        }
    }

    fun playAyahAt(index: Int) {
        val list = (_ayahsState.value as? UiState.Success)?.data ?: return
        val target = list.getOrNull(index) ?: return
        val hasLocalAudio = quranRepository.hasLocalAudioForAyah(
            QuranReciter.MISHARY,
            target.surahNumber,
            target.ayahNumber
        )
        if (isEffectiveOffline.value && !hasLocalAudio) {
            _offlineEvents.tryEmit("This Surah's MP3 isn't downloaded yet. Tap 'Download MP3' while online to listen offline.")
            return
        }
        audioController.playAyah(list, index, QuranReciter.MISHARY)
        val surah = _selectedSurah.value
        saveReadingProgress(
            surahNumber = target.surahNumber,
            ayahNumber = target.ayahNumber,
            surahName = surah?.englishName ?: "Surah ${target.surahNumber}",
            arabicName = surah?.arabicName.orEmpty(),
            totalAyahs = surah?.numberOfAyahs ?: list.size,
            addMinutes = 0L
        )
    }

    fun toggleAudioPlayPause() = audioController.togglePlayPause()
    fun seekAudioTo(positionMs: Int) = audioController.seekTo(positionMs)
    fun nextAyah() = audioController.playNext()
    fun previousAyah() = audioController.playPrevious()
    fun stopAudio() = audioController.stop()

    fun selectAndPlaySurahTrack(surahNumber: Int) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        openAudioOnlySurah(safeSurah)
        playMisharyAyah(safeSurah, 1)
    }

    fun toggleBookmark(ayah: CachedAyahEntity, surahName: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            alMaqraRepository.toggleBookmark(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.ayahNumber,
                surahName = surahName,
                arabicSnippet = ayah.uthmaniText
            ).onSuccess { added -> onResult(added) }
        }
    }

    fun markAyahRead(ayah: CachedAyahEntity, surahName: String) {
        val surah = _selectedSurah.value
        val total = surah?.numberOfAyahs ?: ((_ayahsState.value as? UiState.Success)?.data?.size ?: 7)
        recordUniqueAyahInteraction(ayah.surahNumber, ayah.ayahNumber)
        saveReadingProgress(
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber,
            surahName = surahName,
            arabicName = surah?.arabicName.orEmpty(),
            totalAyahs = total,
            addMinutes = 3L
        )
    }

    private fun saveReadingProgress(
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        arabicName: String,
        totalAyahs: Int,
        addMinutes: Long
    ) {
        viewModelScope.launch {
            val online = !isEffectiveOffline.value
            var synced = false
            if (online) {
                synced = alMaqraRepository.updateLastReadAndLogReading(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahName = surahName,
                    addMinutes = addMinutes
                ).isSuccess
            }
            quranRepository.recordLocalReadingProgress(
                userId = currentUserId,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahName = surahName,
                arabicName = arabicName,
                totalAyahs = totalAyahs,
                addMinutes = addMinutes,
                syncedToCloud = synced
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelAudioDownload()
        audioController.stop()
    }
}
