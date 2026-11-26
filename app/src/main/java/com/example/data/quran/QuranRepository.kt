package com.example.data.quran

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

private const val QURAN_TAG = "QuranRepository"

class QuranRepository(context: Context) {
    private val dao: QuranDao = QuranDatabase.getInstance(context).quranDao()

    private val api: AlQuranApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    val surahsFlow: Flow<List<CachedSurahEntity>> = dao.observeSurahs()

    suspend fun ensureSurahsLoaded(forceRefresh: Boolean = false): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!forceRefresh && dao.getSurahCount() >= 114) {
                return@withContext Result.success(Unit)
            }
            val response = api.getAllSurahs()
            if (response.data.isNotEmpty()) {
                val entities = response.data.map { dto ->
                    CachedSurahEntity(
                        number = dto.number,
                        arabicName = dto.name,
                        englishName = dto.englishName,
                        englishNameTranslation = dto.englishNameTranslation,
                        numberOfAyahs = dto.numberOfAyahs,
                        revelationType = dto.revelationType
                    )
                }
                dao.insertSurahs(entities)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Failed to load Surah list", e)
            if (dao.getSurahCount() > 0) Result.success(Unit) else Result.failure(e)
        }
    }

    suspend fun loadSurahAyahs(
        surahNumber: Int,
        translationEdition: String,
        forceRefresh: Boolean = false
    ): Result<List<CachedAyahEntity>> = withContext(Dispatchers.IO) {
        try {
            if (!forceRefresh) {
                val cached = dao.getAyahs(surahNumber, translationEdition)
                if (cached.isNotEmpty()) {
                    return@withContext Result.success(cached)
                }
            }
            val editions = "quran-uthmani,$translationEdition,ar.alafasy"
            val response = try {
                api.getSurahEditions(surahNumber, editions)
            } catch (e: Exception) {
                if (translationEdition != "en.sahih") {
                    api.getSurahEditions(surahNumber, "quran-uthmani,en.sahih,ar.alafasy")
                } else {
                    throw e
                }
            }
            val uthmani = response.data.getOrNull(0)?.ayahs.orEmpty()
            val translation = response.data.getOrNull(1)?.ayahs.orEmpty()
            val audio = response.data.getOrNull(2)?.ayahs.orEmpty()
            val merged = uthmani.mapIndexed { idx, ayah ->
                CachedAyahEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    translationEdition = translationEdition,
                    globalNumber = ayah.number,
                    uthmaniText = ayah.text,
                    translationText = translation.getOrNull(idx)?.text.orEmpty(),
                    audioUrl = audio.getOrNull(idx)?.audio.orEmpty(),
                    juz = ayah.juz,
                    page = ayah.page
                )
            }
            if (merged.isNotEmpty()) {
                dao.insertAyahs(merged)
            }
            Result.success(merged)
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Failed to load Surah $surahNumber", e)
            val fallback = dao.getAyahs(surahNumber, translationEdition)
            if (fallback.isNotEmpty()) Result.success(fallback) else Result.failure(e)
        }
    }
}

data class AudioPlaybackState(
    val surahNumber: Int = 0,
    val playingAyahNumber: Int = 0,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val error: String? = null
)

class QuranAudioController {
    private var mediaPlayer: MediaPlayer? = null
    private var currentQueue: List<CachedAyahEntity> = emptyList()
    private var currentIndex: Int = -1

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playAyah(ayahs: List<CachedAyahEntity>, startIndex: Int) {
        if (startIndex !in ayahs.indices) return
        currentQueue = ayahs
        currentIndex = startIndex
        playCurrent()
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(playing = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(playing = true)
            }
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Toggle play/pause error", e)
        }
    }

    fun playNext() {
        if (currentIndex + 1 in currentQueue.indices) {
            currentIndex += 1
            playCurrent()
        } else {
            stop()
        }
    }

    fun playPrevious() {
        if (currentIndex - 1 in currentQueue.indices) {
            currentIndex -= 1
            playCurrent()
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState()
    }

    private fun playCurrent() {
        val item = currentQueue.getOrNull(currentIndex) ?: return
        if (item.audioUrl.isBlank()) {
            _state.value = _state.value.copy(error = "Audio stream unavailable for this Ayah.")
            return
        }
        releasePlayer()
        _state.value = AudioPlaybackState(
            surahNumber = item.surahNumber,
            playingAyahNumber = item.ayahNumber,
            playing = false,
            buffering = true,
            error = null
        )
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(item.audioUrl)
                setOnPreparedListener { player ->
                    player.start()
                    _state.value = _state.value.copy(playing = true, buffering = false)
                }
                setOnCompletionListener {
                    playNext()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        playing = false,
                        buffering = false,
                        error = "Audio playback interrupted. Check connection."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "MediaPlayer setup failed", e)
            _state.value = _state.value.copy(
                playing = false,
                buffering = false,
                error = "Unable to stream audio."
            )
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }
}
