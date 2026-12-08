package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.VoiceNoteManager
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassElevatedTop
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.StatusErrorText
import com.example.viewmodel.SelfLearningViewModel
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ArabicLetterVoiceItem(
    val index: Int,
    val letter: String,
    val arabicSpokenName: String,
    val englishName: String,
    val phoneticSpeech: String
)

private val ALL_28_ARABIC_LETTERS: List<ArabicLetterVoiceItem> = listOf(
    ArabicLetterVoiceItem(1, "ا", "أَلِف", "Alif", "Alif"),
    ArabicLetterVoiceItem(2, "ب", "بَاء", "Ba", "Baa"),
    ArabicLetterVoiceItem(3, "ت", "تَاء", "Ta", "Taa"),
    ArabicLetterVoiceItem(4, "ث", "ثَاء", "Tha", "Thaa"),
    ArabicLetterVoiceItem(5, "ج", "جِيم", "Jeem", "Jeem"),
    ArabicLetterVoiceItem(6, "ح", "حَاء", "Ha", "Haa"),
    ArabicLetterVoiceItem(7, "خ", "خَاء", "Kha", "Khaa"),
    ArabicLetterVoiceItem(8, "د", "دَال", "Dal", "Daal"),
    ArabicLetterVoiceItem(9, "ذ", "ذَال", "Dhal", "Dhaal"),
    ArabicLetterVoiceItem(10, "ر", "رَاء", "Ra", "Raa"),
    ArabicLetterVoiceItem(11, "ز", "زَاي", "Zay", "Zaay"),
    ArabicLetterVoiceItem(12, "س", "سِين", "Seen", "Seen"),
    ArabicLetterVoiceItem(13, "ش", "شِين", "Sheen", "Sheen"),
    ArabicLetterVoiceItem(14, "ص", "صَاد", "Saad", "Saad"),
    ArabicLetterVoiceItem(15, "ض", "ضَاد", "Daad", "Daad"),
    ArabicLetterVoiceItem(16, "ط", "طَاء", "Taa", "Taw"),
    ArabicLetterVoiceItem(17, "ظ", "ظَاء", "Zaa", "Zaw"),
    ArabicLetterVoiceItem(18, "ع", "عَيْن", "Ayn", "Ayn"),
    ArabicLetterVoiceItem(19, "غ", "غَيْن", "Ghayn", "Ghayn"),
    ArabicLetterVoiceItem(20, "ف", "فَاء", "Fa", "Faa"),
    ArabicLetterVoiceItem(21, "ق", "قَاف", "Qaf", "Qaaf"),
    ArabicLetterVoiceItem(22, "ك", "كَاف", "Kaf", "Kaaf"),
    ArabicLetterVoiceItem(23, "ل", "لَام", "Lam", "Laam"),
    ArabicLetterVoiceItem(24, "م", "مِيم", "Meem", "Meem"),
    ArabicLetterVoiceItem(25, "ن", "نُون", "Noon", "Noon"),
    ArabicLetterVoiceItem(26, "ه", "هَاء", "Ha", "Haa"),
    ArabicLetterVoiceItem(27, "و", "وَاو", "Waw", "Waaw"),
    ArabicLetterVoiceItem(28, "ي", "يَاء", "Ya", "Yaa")
)

private data class HarakatVoiceCard(
    val id: String,
    val arabicSample: String,
    val arabicSpoken: String,
    val title: String,
    val phoneticSpeech: String,
    val subtitle: String
)

private val HARAKAT_VOICE_CARDS = listOf(
    HarakatVoiceCard("fatha", "بَ  تَ  ثَ", "بَ، تَ، ثَ", "Fatha (Zabar)", "Ba, Ta, Tha", "Short 'a' vowel sound above the letter"),
    HarakatVoiceCard("kasra", "بِ  تِ  ثِ", "بِ، تِ، ثِ", "Kasra (Zair)", "Bi, Ti, Thi", "Short 'i' vowel sound below the letter"),
    HarakatVoiceCard("damma", "بُ  تُ  ثُ", "بُ، تُ، ثُ", "Damma (Pesh)", "Bu, Tu, Thu", "Short 'u' vowel sound above the letter"),
    HarakatVoiceCard("tanween", "بً  بٍ  بٌ", "بً، بٍ، بٌ", "Tanween (Double Vowels)", "Ban, Bin, Bun", "Nasal 'n' ending sound with double vowels"),
    HarakatVoiceCard("sukoon", "أَبْ  أَتْ  أَثْ", "أَبْ، أَتْ، أَثْ", "Sukoon (Jazm)", "Ab, At, Ath", "Resting stop on a consonant letter"),
    HarakatVoiceCard("shaddah", "أَبَّ  أَتَّ  أَثَّ", "أَبَّ، أَتَّ، أَثَّ", "Shaddah (Tashdeed)", "Abba, Atta, Aththa", "Doubled emphasis on the consonant")
)

@Composable
fun KidsQaidaSection(
    viewModel: SelfLearningViewModel,
    voiceNoteManager: VoiceNoteManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var ttsInitialized by remember { mutableStateOf(false) }
    var arabicTtsSupported by remember { mutableStateOf(false) }
    var activeLetterIndex by remember { mutableIntStateOf(-1) }
    var activeHarakatId by remember { mutableStateOf<String?>(null) }
    var isPlayingAll by remember { mutableStateOf(false) }
    var playAllJob by remember { mutableStateOf<Job?>(null) }

    // Dual-fallback TTS Engine: tries Arabic voice first, gracefully falls back to English phonetic voice so EVERY letter speaks audibly
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val arResult = instance?.setLanguage(Locale("ar"))
                val arOk = arResult != TextToSpeech.LANG_MISSING_DATA && arResult != TextToSpeech.LANG_NOT_SUPPORTED
                arabicTtsSupported = arOk
                if (!arOk) {
                    val enResult = instance?.setLanguage(Locale.US)
                    if (enResult == TextToSpeech.LANG_MISSING_DATA || enResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        instance?.setLanguage(Locale.getDefault())
                    }
                }
                instance?.setSpeechRate(0.82f)
                instance?.setPitch(1.0f)
                ttsInitialized = true
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                if (!isPlayingAll) {
                    activeLetterIndex = -1
                    activeHarakatId = null
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (!isPlayingAll) {
                    activeLetterIndex = -1
                    activeHarakatId = null
                }
            }
        })
        onDispose {
            playAllJob?.cancel()
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    fun speakLetter(item: ArabicLetterVoiceItem) {
        if (!ttsInitialized) {
            Toast.makeText(context, "Voice engine initializing: ${item.englishName}", Toast.LENGTH_SHORT).show()
            return
        }
        activeHarakatId = null
        activeLetterIndex = item.index
        val spokenText = if (arabicTtsSupported) item.arabicSpokenName else item.phoneticSpeech
        tts.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "alif_ba_${item.index}")
    }

    fun speakHarakat(card: HarakatVoiceCard) {
        playAllJob?.cancel()
        isPlayingAll = false
        if (!ttsInitialized) {
            Toast.makeText(context, "${card.title}: ${card.phoneticSpeech}", Toast.LENGTH_SHORT).show()
            return
        }
        activeLetterIndex = -1
        activeHarakatId = card.id
        val spokenText = if (arabicTtsSupported) card.arabicSpoken else card.phoneticSpeech
        tts.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "harakat_${card.id}")
    }

    fun stopAllVoice() {
        playAllJob?.cancel()
        playAllJob = null
        isPlayingAll = false
        activeLetterIndex = -1
        activeHarakatId = null
        runCatching { tts.stop() }
    }

    fun startPlayAllAlifToYa() {
        if (!ttsInitialized) {
            Toast.makeText(context, "Voice engine is getting ready, please tap again.", Toast.LENGTH_SHORT).show()
            return
        }
        stopAllVoice()
        isPlayingAll = true
        playAllJob = scope.launch {
            try {
                for (letter in ALL_28_ARABIC_LETTERS) {
                    activeLetterIndex = letter.index
                    val textToSpeak = if (arabicTtsSupported) letter.arabicSpokenName else letter.phoneticSpeech
                    tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "seq_${letter.index}")
                    delay(1250L)
                }
            } finally {
                isPlayingAll = false
                activeLetterIndex = -1
            }
        }
    }

    val letterRows = remember { ALL_28_ARABIC_LETTERS.chunked(4) }
    val activeLetter = ALL_28_ARABIC_LETTERS.firstOrNull { it.index == activeLetterIndex }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner: Alif Ba Full Voice (All 28 Letters)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SmokedGlassTop,
                border = BorderStroke(1.dp, GlassBorderCream)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CreamBeige.copy(alpha = 0.16f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = CreamBeige,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Alif Ba • All 28 Letters Voice",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CreamBeige
                            )
                            Text(
                                text = if (activeLetter != null) {
                                    "Speaking: ${activeLetter.letter}  (${activeLetter.englishName})"
                                } else {
                                    "Tap any Arabic letter below or press Play All to hear Alif → Ya with clear voice."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OnDarkCreamMuted
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isPlayingAll) stopAllVoice() else startPlayAllAlifToYa()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("alif_ba_play_all_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlayingAll) StatusErrorText else CreamBeige,
                            contentColor = if (isPlayingAll) CreamBeige else DarkEmerald
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlayingAll) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPlayingAll) "Stop Alif → Ya Voice" else "Play All Voice (Alif → Ya)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Section Label
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Arabic Alphabet Voice Board (ا – ي)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Text(
                    text = "28 Letters",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CreamBeige
                )
            }
        }

        // 4-Column Interactive Alif Ba Voice Grid
        items(letterRows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val isSpeaking = activeLetterIndex == item.index
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                playAllJob?.cancel()
                                isPlayingAll = false
                                speakLetter(item)
                            }
                            .testTag("alif_ba_letter_${item.index}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSpeaking) CreamBeige else SmokedGlassTop,
                        border = BorderStroke(
                            width = if (isSpeaking) 1.6.dp else 1.dp,
                            color = if (isSpeaking) CreamBeige else GlassBorderCream
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.index}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSpeaking) DarkEmerald.copy(alpha = 0.72f) else OnGlassInkMuted
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Hear ${item.englishName}",
                                    tint = if (isSpeaking) DarkEmerald else CreamBeige,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = item.letter,
                                fontFamily = ArabicFontFamily,
                                fontSize = 36.sp,
                                lineHeight = 46.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSpeaking) DarkEmerald else PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = item.englishName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSpeaking) DarkEmerald else CreamBeige,
                                maxLines = 1
                            )
                            Text(
                                text = item.arabicSpokenName,
                                fontFamily = ArabicFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpeaking) DarkEmerald.copy(alpha = 0.78f) else OnGlassInkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Harakat & Vowel Signs Voice Practice
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Harakat & Pronunciation Voice Cards",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
        }

        items(HARAKAT_VOICE_CARDS, key = { it.id }) { card ->
            val isSpeaking = activeHarakatId == card.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { speakHarakat(card) }
                    .testTag("harakat_voice_${card.id}"),
                shape = RoundedCornerShape(20.dp),
                color = if (isSpeaking) SmokedGlassElevatedTop else SmokedGlassTop,
                border = BorderStroke(
                    width = if (isSpeaking) 1.6.dp else 1.dp,
                    color = if (isSpeaking) CreamBeige else GlassBorderCream
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamSandFill,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.width(104.dp)
                    ) {
                        Text(
                            text = card.arabicSample,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            fontFamily = ArabicFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreamBeige,
                            textAlign = TextAlign.Center
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = card.phoneticSpeech,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = CreamBeige
                        )
                        Text(
                            text = card.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = CreamBeige,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen ${card.title}",
                                tint = DarkEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
