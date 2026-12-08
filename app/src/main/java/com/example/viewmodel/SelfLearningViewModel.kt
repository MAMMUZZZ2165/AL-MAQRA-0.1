package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.RecitationEvaluation
import com.example.data.repository.SelfLearningAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QaidaItem(
    val arabic: String,
    val transliteration: String,
    val hint: String
)

data class QaidaLesson(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val colorIndex: Int,
    val items: List<QaidaItem>
)

data class SurahPracticeProgress(
    val surahNumber: Int,
    val practicedAyahs: Set<Int> = emptySet(),
    val bestAccuracyByAyah: Map<Int, Int> = emptyMap()
) {
    val averageAccuracy: Int
        get() = if (bestAccuracyByAyah.isEmpty()) 0 else bestAccuracyByAyah.values.average().toInt().coerceIn(0, 100)
}

class SelfLearningViewModel(
    private val aiRepository: SelfLearningAiRepository = SelfLearningAiRepository()
) : ViewModel() {

    val qaidaLessons: List<QaidaLesson> = listOf(
        QaidaLesson(
            id = "qaida_letters",
            number = 1,
            title = "Arabic Alphabet (Alif–Ya)",
            subtitle = "All 28 Letters & Makharij",
            badgeText = "28 Letters",
            colorIndex = 0,
            items = listOf(
                QaidaItem("أ", "Alif", "Pronounce cleanly from the open space in the mouth"),
                QaidaItem("ب", "Ba", "Close both lips gently and release cleanly"),
                QaidaItem("ت", "Ta", "Tip of the tongue touches upper front teeth roots"),
                QaidaItem("ث", "Tha", "Soft tip of tongue gently at upper teeth edge"),
                QaidaItem("ج", "Jeem", "Middle of tongue meets roof of the mouth"),
                QaidaItem("ح", "Ha", "Clear breathy sound from the middle of the throat"),
                QaidaItem("خ", "Kha", "Upper throat with full heavy tone"),
                QaidaItem("د", "Dal", "Tongue tip firmly against upper tooth ridge"),
                QaidaItem("ذ", "Dhal", "Soft tongue tip at upper teeth edge with voice"),
                QaidaItem("ر", "Ra", "Light roll at the front gum ridge"),
                QaidaItem("ز", "Zay", "Sharp buzzing sound between front teeth"),
                QaidaItem("س", "Seen", "Soft whistle between front teeth"),
                QaidaItem("ش", "Sheen", "Middle tongue lifts for a soft 'sh' breath"),
                QaidaItem("ص", "Saad", "Heavy full-mouth whistle sound"),
                QaidaItem("ض", "Daad", "Side of tongue presses upper back molars heavily"),
                QaidaItem("ط", "Taa", "Heavy 'T' from upper front teeth roots"),
                QaidaItem("ظ", "Dhaa", "Heavy soft tongue tip at upper teeth edge"),
                QaidaItem("ع", "Ayn", "Deep clear sound from middle of the throat"),
                QaidaItem("غ", "Ghayn", "Smooth gargling tone from top of throat"),
                QaidaItem("ف", "Fa", "Upper front teeth touch inner lower lip"),
                QaidaItem("ق", "Qaf", "Deep heavy sound from back of tongue & soft palate"),
                QaidaItem("ك", "Kaf", "Crisp 'K' slightly forward from Qaf"),
                QaidaItem("ل", "Lam", "Front edge of tongue touches upper front gums"),
                QaidaItem("م", "Meem", "Close both lips gently with slight nasal resonance"),
                QaidaItem("ن", "Noon", "Tongue tip at upper gums with natural nasal tone"),
                QaidaItem("ه", "Ha (Deep)", "Gentle breath from the lowest part of the throat"),
                QaidaItem("و", "Waw", "Round both lips forward smoothly"),
                QaidaItem("ي", "Ya", "Middle of tongue raises cleanly towards palate")
            )
        ),
        QaidaLesson(
            id = "qaida_fatha",
            number = 2,
            title = "Harakat (Short Vowels)",
            subtitle = "Fatha, Kasra & Damma",
            badgeText = "3 Vowels",
            colorIndex = 1,
            items = listOf(
                QaidaItem("بَ بِ بُ", "Ba - Bi - Bu", "Open mouth for Fatha, smile for Kasra, round lips for Damma"),
                QaidaItem("تَ تِ تُ", "Ta - Ti - Tu", "Keep each vowel crisp for 1 short count"),
                QaidaItem("كَ كِ كُ", "Ka - Ki - Ku", "Avoid stretching short vowels into long sounds"),
                QaidaItem("مَ مِ مُ", "Ma - Mi - Mu", "Clear lips with smooth short vowel change"),
                QaidaItem("رَ رِ رُ", "Ra - Ri - Ru", "Heavy Ra on Fatha/Damma, light Ra on Kasra")
            )
        ),
        QaidaLesson(
            id = "qaida_joining",
            number = 3,
            title = "Joining Letters",
            subtitle = "Building Simple Words",
            badgeText = "Words",
            colorIndex = 2,
            items = listOf(
                QaidaItem("كَتَبَ", "Ka-ta-ba", "Connect three Fatha letters evenly"),
                QaidaItem("قَرَأَ", "Qa-ra-a", "Heavy Qaf and Ra followed by crisp Alif"),
                QaidaItem("ذَهَبَ", "Dha-ha-ba", "Soft tip of tongue on Dhal"),
                QaidaItem("سَجَدَ", "Sa-ja-da", "Clear Seen, Jeem, and Dal"),
                QaidaItem("عَلِمَ", "A-li-ma", "Deep throat Ayn then light Lam with Kasra")
            )
        ),
        QaidaLesson(
            id = "qaida_tanween",
            number = 4,
            title = "Tanween (Double Vowels)",
            subtitle = "Fathatain, Kasratain, Dammatain",
            badgeText = "N-Sound",
            colorIndex = 3,
            items = listOf(
                QaidaItem("أَحَدٌ", "A-ha-dun", "End with a crisp 'un' sound on Dal"),
                QaidaItem("كِتَابًا", "Ki-taa-ban", "Stretch Alif then finish cleanly with 'ban'"),
                QaidaItem("عَلِيمٌ", "A-lee-mun", "Two counts on Ya Madd then 'mun'"),
                QaidaItem("حَكِيمٍ", "Ha-kee-min", "Clear Ha from throat and 'min' at the end")
            )
        ),
        QaidaLesson(
            id = "qaida_madd",
            number = 5,
            title = "Long Vowels (Madd)",
            subtitle = "Natural 2-Count Stretching",
            badgeText = "2 Counts",
            colorIndex = 4,
            items = listOf(
                QaidaItem("قَالَ", "Qaa-la", "Hold Alif Madd for 2 balanced counts"),
                QaidaItem("قِيلَ", "Qee-la", "Hold Ya Madd clearly for 2 counts"),
                QaidaItem("يَقُولُ", "Ya-qoo-lu", "Round lips for Waw Madd for 2 counts"),
                QaidaItem("نُوحِيهَا", "Noo-hee-haa", "All three natural Madd letters in one word!")
            )
        ),
        QaidaLesson(
            id = "qaida_ghunnah_shaddah",
            number = 6,
            title = "Ghunnah & Shaddah",
            subtitle = "Nasalization & Doubled Letters",
            badgeText = "Ghunnah",
            colorIndex = 5,
            items = listOf(
                QaidaItem("إِنَّ", "In-na (2-count nasal Ghunnah)", "Hold the doubled Noon (نّ) with a clear 2-count nasal hum"),
                QaidaItem("ثُمَّ", "Thum-ma (2-count nasal Ghunnah)", "Close lips on Meem Shaddah (مّ) and hum through the nose for 2 counts"),
                QaidaItem("عَمَّ", "Am-ma (Ghunnah highlight)", "Start with deep Ayn then hold nasal Meem Shaddah cleanly"),
                QaidaItem("مِنْ قَبْلُ", "Min-qab-lu (Ikhfa Ghunnah)", "Hide the Noon Sakinah with soft 2-count nasalization before heavy Qaf"),
                QaidaItem("رَبِّ", "Rab-bi (Shaddah emphasis)", "Hold the doubled Ba firmly without nasalizing, then release Kasra")
            )
        )
    )

    private val _surahProgress = MutableStateFlow<Map<Int, SurahPracticeProgress>>(emptyMap())
    val surahProgress: StateFlow<Map<Int, SurahPracticeProgress>> = _surahProgress.asStateFlow()

    private val _isEvaluating = MutableStateFlow(false)
    val isEvaluating: StateFlow<Boolean> = _isEvaluating.asStateFlow()

    private val _latestQuranEvaluation = MutableStateFlow<RecitationEvaluation?>(null)
    val latestQuranEvaluation: StateFlow<RecitationEvaluation?> = _latestQuranEvaluation.asStateFlow()

    private val _latestQaidaEvaluation = MutableStateFlow<RecitationEvaluation?>(null)
    val latestQaidaEvaluation: StateFlow<RecitationEvaluation?> = _latestQaidaEvaluation.asStateFlow()

    private val _evaluationError = MutableStateFlow<String?>(null)
    val evaluationError: StateFlow<String?> = _evaluationError.asStateFlow()

    private val _completedQaidaItems = MutableStateFlow<Set<String>>(emptySet())
    val completedQaidaItems: StateFlow<Set<String>> = _completedQaidaItems.asStateFlow()

    fun clearQuranEvaluation() {
        _latestQuranEvaluation.value = null
        _evaluationError.value = null
    }

    fun clearQaidaEvaluation() {
        _latestQaidaEvaluation.value = null
        _evaluationError.value = null
    }

    fun evaluateQuranAyah(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        expectedArabic: String,
        audioBase64: String
    ) {
        if (_isEvaluating.value) return
        viewModelScope.launch {
            _isEvaluating.value = true
            _evaluationError.value = null
            aiRepository.evaluateRecitation(
                audioBase64 = audioBase64,
                expectedArabic = expectedArabic,
                contextTitle = "Surah $surahName (Ayah $ayahNumber)",
                isKidsQaida = false
            ).onSuccess { eval ->
                _latestQuranEvaluation.value = eval
                _surahProgress.update { current ->
                    val prev = current[surahNumber] ?: SurahPracticeProgress(surahNumber)
                    val prevBest = prev.bestAccuracyByAyah[ayahNumber] ?: 0
                    val updatedBest = maxOf(prevBest, eval.accuracyPercent)
                    current + (surahNumber to prev.copy(
                        practicedAyahs = prev.practicedAyahs + ayahNumber,
                        bestAccuracyByAyah = prev.bestAccuracyByAyah + (ayahNumber to updatedBest)
                    ))
                }
            }.onFailure { err ->
                _evaluationError.value = err.localizedMessage ?: "Evaluation failed. Please try again."
            }
            _isEvaluating.value = false
        }
    }

    fun evaluateQaidaItem(
        lesson: QaidaLesson,
        itemIndex: Int,
        item: QaidaItem,
        audioBase64: String
    ) {
        if (_isEvaluating.value) return
        viewModelScope.launch {
            _isEvaluating.value = true
            _evaluationError.value = null
            aiRepository.evaluateRecitation(
                audioBase64 = audioBase64,
                expectedArabic = item.arabic,
                contextTitle = "${lesson.title}: ${item.transliteration}",
                isKidsQaida = true
            ).onSuccess { eval ->
                _latestQaidaEvaluation.value = eval
                if (eval.accuracyPercent >= 65) {
                    _completedQaidaItems.update { it + "${lesson.id}_$itemIndex" }
                }
            }.onFailure { err ->
                _evaluationError.value = err.localizedMessage ?: "Evaluation failed. Please try again."
            }
            _isEvaluating.value = false
        }
    }

    fun markQaidaItemCompleted(lessonId: String, itemIndex: Int) {
        _completedQaidaItems.update { it + "${lessonId}_$itemIndex" }
    }
}
