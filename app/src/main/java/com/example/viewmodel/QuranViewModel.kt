package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UiState
import com.example.data.quran.AudioPlaybackState
import com.example.data.quran.CachedAyahEntity
import com.example.data.quran.CachedSurahEntity
import com.example.data.quran.QuranAudioController
import com.example.data.quran.QuranRepository
import com.example.data.repository.AlMaqraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuranViewModel(
    private val quranRepository: QuranRepository,
    private val alMaqraRepository: AlMaqraRepository
) : ViewModel() {

    private val audioController = QuranAudioController()
    val audioState: StateFlow<AudioPlaybackState> = audioController.state

    val surahs: StateFlow<List<CachedSurahEntity>> = quranRepository.surahsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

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
    }

    fun refreshSurahs(force: Boolean = true) {
        viewModelScope.launch {
            _surahListLoading.value = true
            _surahListError.value = null
            quranRepository.ensureSurahsLoaded(forceRefresh = force)
                .onFailure { err ->
                    _surahListError.value = err.localizedMessage ?: "Unable to fetch Surahs. Check internet connection."
                }
            _surahListLoading.value = false
        }
    }

    fun openSurah(surah: CachedSurahEntity, translationEdition: String) {
        _selectedSurah.value = surah
        audioController.stop()
        loadSurahContent(surah.number, translationEdition)
        viewModelScope.launch {
            alMaqraRepository.updateLastReadAndLogReading(
                surahNumber = surah.number,
                ayahNumber = 1,
                surahName = surah.englishName,
                addMinutes = 2L
            )
        }
    }

    fun openSurahByNumber(surahNumber: Int, translationEdition: String) {
        val found = surahs.value.firstOrNull { it.number == surahNumber }
            ?: CachedSurahEntity(
                number = surahNumber.coerceIn(1, 114),
                arabicName = "",
                englishName = "Surah $surahNumber",
                englishNameTranslation = "",
                numberOfAyahs = 7,
                revelationType = "Meccan"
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
            quranRepository.loadSurahAyahs(surahNumber, translationEdition, forceRefresh)
                .onSuccess { ayahs -> _ayahsState.value = UiState.Success(ayahs) }
                .onFailure { err ->
                    _ayahsState.value = UiState.Error(
                        err.localizedMessage ?: "Unable to load Surah verses. Tap retry."
                    )
                }
        }
    }

    fun playAyahAt(index: Int) {
        val list = (_ayahsState.value as? UiState.Success)?.data ?: return
        audioController.playAyah(list, index)
        val ayah = list.getOrNull(index) ?: return
        val surahName = _selectedSurah.value?.englishName ?: "Surah ${ayah.surahNumber}"
        viewModelScope.launch {
            alMaqraRepository.updateLastReadAndLogReading(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.ayahNumber,
                surahName = surahName,
                addMinutes = 0L
            )
        }
    }

    fun toggleAudioPlayPause() = audioController.togglePlayPause()
    fun nextAyah() = audioController.playNext()
    fun previousAyah() = audioController.playPrevious()
    fun stopAudio() = audioController.stop()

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
        viewModelScope.launch {
            alMaqraRepository.updateLastReadAndLogReading(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.ayahNumber,
                surahName = surahName,
                addMinutes = 3L
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioController.stop()
    }
}
