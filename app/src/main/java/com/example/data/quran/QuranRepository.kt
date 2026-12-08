package com.example.data.quran

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.data.model.JuzProgress
import com.example.data.model.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val QURAN_TAG = "QuranRepository"

enum class QuranReciter(
    val id: String,
    val displayName: String,
    val shortName: String,
    val arabicName: String,
    val everyAyahFolder: String
) {
    MISHARY(
        id = "mishary",
        displayName = "Mishary Rashid Alafasy",
        shortName = "Mishary",
        arabicName = "مشاري العفاسي",
        everyAyahFolder = "Alafasy_128kbps"
    ),
    SUDAIS(
        id = "sudais",
        displayName = "Abdurrahman As-Sudais",
        shortName = "Sudais",
        arabicName = "عبدالرحمن السديس",
        everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps"
    ),
    SHURAIM(
        id = "shuraim",
        displayName = "Saud Al-Shuraim",
        shortName = "Shuraim",
        arabicName = "سعود الشريم",
        everyAyahFolder = "Saood_ash-Shuraym_128kbps"
    ),
    MAHER(
        id = "maher",
        displayName = "Maher Al-Muaiqly",
        shortName = "Maher",
        arabicName = "ماهر المعيقلي",
        everyAyahFolder = "MaherAlMuaiqly128kbps"
    );

    fun audioUrlFor(surahNumber: Int, ayahNumber: Int): String {
        val code = String.format(Locale.US, "%03d%03d", surahNumber.coerceIn(1, 114), ayahNumber.coerceIn(1, 286))
        return "https://everyayah.com/data/$everyAyahFolder/$code.mp3"
    }
}

class QuranRepository(context: Context) {
    private val appContext: Context = context.applicationContext
    private val dao: QuranDao = QuranDatabase.getInstance(appContext).quranDao()
    private val audioRootDir: File = File(appContext.filesDir, "quran_audio").apply { mkdirs() }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val api: AlQuranApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    val surahsFlow: Flow<List<CachedSurahEntity>> = dao.observeSurahs()
    val cachedSurahNumbersFlow: Flow<Set<Int>> = dao.observeCachedSurahNumbers().map { it.toSet() }
    val cachedAyahCountFlow: Flow<Int> = dao.observeCachedAyahCount()
    val recentReadsFlow: Flow<List<OfflineRecentReadEntity>> = dao.observeRecentReads()
    val offlineJuzProgressFlow: Flow<List<OfflineJuzProgressEntity>> = dao.observeOfflineJuzProgress()

    fun observeOfflineProgress(userId: String): Flow<OfflineReadingProgressEntity?> =
        dao.observeOfflineProgress(userId)

    suspend fun getOfflineProgressOnce(userId: String): OfflineReadingProgressEntity? = withContext(Dispatchers.IO) {
        dao.getOfflineProgressOnce(userId)
    }

    // --- Offline Qur'an MP3 Audio Cache (Playable Without Internet) ---

    fun getLocalAudioFile(reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): File {
        val surahDir = File(File(audioRootDir, reciter.id), String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114)))
        return File(surahDir, String.format(Locale.US, "%03d.mp3", ayahNumber.coerceIn(1, 286)))
    }

    fun getSurahAudioMarkerFile(reciter: QuranReciter, surahNumber: Int): File {
        val surahDir = File(File(audioRootDir, reciter.id), String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114)))
        return File(surahDir, ".complete")
    }

    fun hasLocalAudioForAyah(reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): Boolean {
        val f = getLocalAudioFile(reciter, surahNumber, ayahNumber)
        return f.exists() && f.length() > 1024L
    }

    suspend fun getDownloadedAudioSurahs(reciter: QuranReciter): Set<Int> = withContext(Dispatchers.IO) {
        val reciterDir = File(audioRootDir, reciter.id)
        if (!reciterDir.exists()) return@withContext emptySet()
        reciterDir.listFiles()
            ?.filter { it.isDirectory && File(it, ".complete").exists() }
            ?.mapNotNull { it.name.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun getDownloadedAyahNumbersForSurah(reciter: QuranReciter, surahNumber: Int): Set<Int> = withContext(Dispatchers.IO) {
        val surahDir = File(File(audioRootDir, reciter.id), String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114)))
        if (!surahDir.exists()) return@withContext emptySet()
        surahDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mp3") && it.length() > 1024L }
            ?.mapNotNull { it.name.removeSuffix(".mp3").toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun getTotalOfflineAudioBytes(): Long = withContext(Dispatchers.IO) {
        if (!audioRootDir.exists()) return@withContext 0L
        audioRootDir.walkTopDown().filter { it.isFile && it.name.endsWith(".mp3") }.sumOf { it.length() }
    }

    suspend fun downloadSurahAudio(
        reciter: QuranReciter,
        surahNumber: Int,
        ayahCount: Int,
        onAyahProgress: (downloaded: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val total = ayahCount.coerceAtLeast(1)
            val surahDir = File(File(audioRootDir, reciter.id), String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114)))
            if (!surahDir.exists()) surahDir.mkdirs()

            for (ayahNum in 1..total) {
                val targetFile = getLocalAudioFile(reciter, surahNumber, ayahNum)
                if (!targetFile.exists() || targetFile.length() <= 1024L) {
                    val url = reciter.audioUrlFor(surahNumber, ayahNum)
                    val request = Request.Builder().url(url).build()
                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            throw IllegalStateException("Audio HTTP ${response.code} for Surah $surahNumber:$ayahNum")
                        }
                        val body = response.body ?: throw IllegalStateException("Empty audio body")
                        val tmpFile = File(surahDir, "${targetFile.name}.tmp")
                        tmpFile.outputStream().use { out ->
                            body.byteStream().copyTo(out)
                        }
                        if (tmpFile.length() <= 512L) {
                            tmpFile.delete()
                            throw IllegalStateException("Incomplete audio file for Surah $surahNumber:$ayahNum")
                        }
                        if (targetFile.exists()) targetFile.delete()
                        tmpFile.renameTo(targetFile)
                    }
                }
                onAyahProgress(ayahNum, total)
            }
            getSurahAudioMarkerFile(reciter, surahNumber).writeText("ok")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Failed to download offline audio for Surah $surahNumber", e)
            Result.failure(e)
        }
    }

    suspend fun deleteSurahAudio(reciter: QuranReciter, surahNumber: Int) = withContext(Dispatchers.IO) {
        val surahDir = File(File(audioRootDir, reciter.id), String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114)))
        if (surahDir.exists()) surahDir.deleteRecursively()
    }

    suspend fun clearAllOfflineAudio() = withContext(Dispatchers.IO) {
        if (audioRootDir.exists()) {
            audioRootDir.listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    // --- Text & Progress Room Cache ---

    suspend fun ensureSurahsLoaded(
        forceRefresh: Boolean = false,
        offlineOnly: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val count = dao.getSurahCount()
            if (offlineOnly) {
                return@withContext if (count > 0) {
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalStateException("Offline Mode active — connect once to cache the 114 Surahs list."))
                }
            }
            if (!forceRefresh && count >= 114) {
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
        forceRefresh: Boolean = false,
        offlineOnly: Boolean = false
    ): Result<List<CachedAyahEntity>> = withContext(Dispatchers.IO) {
        try {
            if (!forceRefresh) {
                val cached = dao.getAyahs(surahNumber, translationEdition)
                if (cached.isNotEmpty()) {
                    return@withContext Result.success(cached)
                }
            }
            if (offlineOnly) {
                val anyCached = dao.getAnyCachedAyahsForSurah(surahNumber)
                return@withContext if (anyCached.isNotEmpty()) {
                    Result.success(anyCached)
                } else {
                    Result.failure(
                        IllegalStateException("Surah $surahNumber is not cached for offline reading yet. Go online and tap Download to save it.")
                    )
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
                .ifEmpty { dao.getAnyCachedAyahsForSurah(surahNumber) }
            if (fallback.isNotEmpty()) {
                Result.success(fallback)
            } else {
                Result.failure(
                    IllegalStateException("Offline: Surah $surahNumber isn't cached yet. Download it while online to read without internet.")
                )
            }
        }
    }

    suspend fun removeCachedSurah(surahNumber: Int) = withContext(Dispatchers.IO) {
        dao.deleteCachedSurahAyahs(surahNumber)
    }

    suspend fun clearAllCachedSurahs() = withContext(Dispatchers.IO) {
        dao.clearAllCachedAyahs()
    }

    suspend fun recordLocalReadingProgress(
        userId: String,
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        arabicName: String,
        totalAyahs: Int,
        addMinutes: Long,
        syncedToCloud: Boolean
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = dao.getOfflineProgressOnce(userId)
        val newToday = (existing?.todayReadingMinutes ?: 0L) + addMinutes
        val newTotal = (existing?.totalReadingMinutes ?: 0L) + addMinutes
        val newPending = if (syncedToCloud) 0L else (existing?.pendingSyncMinutes ?: 0L) + addMinutes

        dao.upsertOfflineProgress(
            OfflineReadingProgressEntity(
                userId = userId,
                lastReadSurah = surahNumber.coerceIn(1, 114),
                lastReadAyah = ayahNumber.coerceIn(1, 286),
                lastReadSurahName = surahName.ifBlank { "Surah $surahNumber" },
                todayReadingMinutes = newToday,
                totalReadingMinutes = newTotal,
                streakDays = (existing?.streakDays ?: 1L).coerceAtLeast(1L),
                pendingSyncMinutes = newPending,
                hasUnsyncedChanges = !syncedToCloud,
                updatedAtMillis = now
            )
        )
        dao.upsertRecentRead(
            OfflineRecentReadEntity(
                surahNumber = surahNumber.coerceIn(1, 114),
                surahName = surahName.ifBlank { "Surah $surahNumber" },
                arabicName = arabicName,
                lastAyahNumber = ayahNumber.coerceAtLeast(1),
                totalAyahs = totalAyahs.coerceAtLeast(1),
                lastReadAtMillis = now
            )
        )
    }

    suspend fun markOfflineProgressSynced(userId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getOfflineProgressOnce(userId) ?: return@withContext
        dao.upsertOfflineProgress(
            existing.copy(
                pendingSyncMinutes = 0L,
                hasUnsyncedChanges = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun mirrorCloudProfileToLocal(profile: UserProfile) = withContext(Dispatchers.IO) {
        if (profile.userId.isBlank()) return@withContext
        val existing = dao.getOfflineProgressOnce(profile.userId)
        if (existing != null && existing.hasUnsyncedChanges) return@withContext
        dao.upsertOfflineProgress(
            OfflineReadingProgressEntity(
                userId = profile.userId,
                lastReadSurah = profile.lastReadSurah.toInt().coerceIn(1, 114),
                lastReadAyah = profile.lastReadAyah.toInt().coerceIn(1, 286),
                lastReadSurahName = profile.lastReadSurahName.ifBlank { "Al-Fatihah" },
                todayReadingMinutes = profile.todayReadingMinutes,
                totalReadingMinutes = profile.totalReadingMinutes,
                streakDays = profile.streakDays,
                pendingSyncMinutes = 0L,
                hasUnsyncedChanges = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun mirrorCloudJuzProgressToLocal(juzList: List<JuzProgress>) = withContext(Dispatchers.IO) {
        if (juzList.isEmpty()) return@withContext
        val entities = juzList.map { jp ->
            OfflineJuzProgressEntity(
                juzNumber = jp.juzNumber.toInt().coerceIn(1, 30),
                status = jp.status,
                completionPercent = jp.completionPercent,
                memorizedSurahsCount = jp.memorizedSurahsCount,
                teacherNotes = jp.teacherNotes,
                updatedAtMillis = System.currentTimeMillis()
            )
        }
        dao.upsertOfflineJuzProgress(entities)
    }
}

data class AudioPlaybackState(
    val surahNumber: Int = 0,
    val playingAyahNumber: Int = 0,
    val totalAyahsInSurah: Int = 0,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val reciter: QuranReciter = QuranReciter.MISHARY,
    val isPlayingOffline: Boolean = false,
    val repeatCount: Int = 1, // 1 = Off, 2/3/5/7/10 = N times, -1 = Infinite loop
    val currentRepeatIteration: Int = 1,
    val rangeLoopEnabled: Boolean = false,
    val rangeStartAyah: Int = 1,
    val rangeEndAyah: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val error: String? = null
)

class QuranAudioController(
    private val localAudioResolver: (QuranReciter, Int, Int) -> File? = { _, _, _ -> null },
    private val onAyahCompleted: ((surahNumber: Int, ayahNumber: Int) -> Unit)? = null
) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentQueue: List<CachedAyahEntity> = emptyList()
    private var currentIndex: Int = -1
    private var activeReciter: QuranReciter = QuranReciter.MISHARY
    private var repeatCount: Int = 1
    private var currentRepeatIteration: Int = 1
    private var rangeLoopEnabled: Boolean = false
    private var rangeStartAyah: Int = 1
    private var rangeEndAyah: Int = 0
    private var playbackSpeed: Float = 1.0f

    private val progressHandler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            val mp = mediaPlayer ?: return
            try {
                if (mp.isPlaying) {
                    val pos = mp.currentPosition.coerceAtLeast(0)
                    val dur = mp.duration.coerceAtLeast(0)
                    _state.value = _state.value.copy(
                        currentPositionMs = pos,
                        durationMs = dur
                    )
                    progressHandler.postDelayed(this, 250L)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startProgressPolling() {
        progressHandler.removeCallbacks(progressRunnable)
        progressHandler.post(progressRunnable)
    }

    private fun stopProgressPolling() {
        progressHandler.removeCallbacks(progressRunnable)
    }

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setReciter(reciter: QuranReciter) {
        activeReciter = QuranReciter.MISHARY
        val wasActive = _state.value.playing || _state.value.buffering
        _state.value = _state.value.copy(reciter = activeReciter)
        if (wasActive && currentIndex in currentQueue.indices) {
            playCurrent(resetRepeat = false)
        }
    }

    fun setRepeatCount(count: Int) {
        repeatCount = if (count == -1) -1 else count.coerceIn(1, 50)
        currentRepeatIteration = 1
        _state.value = _state.value.copy(
            repeatCount = repeatCount,
            currentRepeatIteration = 1
        )
    }

    fun setAyahRange(startAyah: Int, endAyah: Int, enabled: Boolean) {
        val total = if (currentQueue.isNotEmpty()) currentQueue.size else 286
        val safeStart = startAyah.coerceIn(1, total)
        val safeEnd = if (endAyah <= 0) total else endAyah.coerceIn(safeStart, total)
        rangeStartAyah = safeStart
        rangeEndAyah = safeEnd
        rangeLoopEnabled = enabled
        _state.value = _state.value.copy(
            rangeLoopEnabled = enabled,
            rangeStartAyah = safeStart,
            rangeEndAyah = safeEnd
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        playbackSpeed = safeSpeed
        _state.value = _state.value.copy(playbackSpeed = safeSpeed)
        try {
            val mp = mediaPlayer
            if (mp != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                val wasPlaying = mp.isPlaying
                mp.playbackParams = mp.playbackParams.setSpeed(safeSpeed)
                if (!wasPlaying && mp.isPlaying) {
                    mp.pause()
                }
            }
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Speed update failed", e)
        }
    }

    fun playAudioOnlySurah(surahNumber: Int, totalAyahs: Int, startAyah: Int = 1) {
        val safeTotal = totalAyahs.coerceAtLeast(1)
        val safeStart = startAyah.coerceIn(1, safeTotal)
        val syntheticQueue = (1..safeTotal).map { ayahNum ->
            CachedAyahEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNum,
                translationEdition = "audio_only",
                globalNumber = 0,
                uthmaniText = "",
                translationText = "",
                audioUrl = QuranReciter.MISHARY.audioUrlFor(surahNumber, ayahNum),
                juz = 1,
                page = 1
            )
        }
        if (_state.value.surahNumber != surahNumber) {
            rangeStartAyah = 1
            rangeEndAyah = safeTotal
            rangeLoopEnabled = false
        }
        playAyah(syntheticQueue, safeStart - 1, QuranReciter.MISHARY)
    }

    fun playAyah(ayahs: List<CachedAyahEntity>, startIndex: Int, reciter: QuranReciter = QuranReciter.MISHARY) {
        if (startIndex !in ayahs.indices) return
        activeReciter = QuranReciter.MISHARY
        currentQueue = ayahs
        currentIndex = startIndex
        currentRepeatIteration = 1
        playCurrent(resetRepeat = true)
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                stopProgressPolling()
                _state.value = _state.value.copy(
                    playing = false,
                    currentPositionMs = mp.currentPosition.coerceAtLeast(0)
                )
            } else {
                mp.start()
                _state.value = _state.value.copy(playing = true)
                startProgressPolling()
            }
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Toggle play/pause error", e)
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        try {
            val dur = mp.duration.coerceAtLeast(0)
            val target = if (dur > 0) positionMs.coerceIn(0, dur) else positionMs.coerceAtLeast(0)
            mp.seekTo(target)
            _state.value = _state.value.copy(
                currentPositionMs = target,
                durationMs = dur
            )
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "Seek error", e)
        }
    }

    fun playNext() {
        if (currentQueue.isEmpty()) {
            stop()
            return
        }
        if (rangeLoopEnabled && rangeEndAyah >= rangeStartAyah) {
            val currentAyahNum = currentQueue.getOrNull(currentIndex)?.ayahNumber ?: 1
            if (currentAyahNum >= rangeEndAyah) {
                currentIndex = (rangeStartAyah - 1).coerceIn(currentQueue.indices)
                playCurrent(resetRepeat = true)
                return
            }
        }
        if (currentIndex + 1 in currentQueue.indices) {
            currentIndex += 1
            playCurrent(resetRepeat = true)
        } else {
            stop()
        }
    }

    fun playPrevious() {
        if (currentIndex - 1 in currentQueue.indices) {
            currentIndex -= 1
            playCurrent(resetRepeat = true)
        }
    }

    fun stop() {
        releasePlayer()
        currentRepeatIteration = 1
        _state.value = AudioPlaybackState(
            reciter = activeReciter,
            repeatCount = repeatCount,
            currentRepeatIteration = 1,
            rangeLoopEnabled = rangeLoopEnabled,
            rangeStartAyah = rangeStartAyah,
            rangeEndAyah = rangeEndAyah,
            playbackSpeed = playbackSpeed
        )
    }

    private fun handleAyahCompleted() {
        val completedItem = currentQueue.getOrNull(currentIndex)
        if (completedItem != null && currentRepeatIteration == 1) {
            onAyahCompleted?.invoke(completedItem.surahNumber, completedItem.ayahNumber)
        }
        val shouldRepeatCurrent = repeatCount == -1 || currentRepeatIteration < repeatCount
        if (shouldRepeatCurrent) {
            currentRepeatIteration = if (repeatCount == -1) currentRepeatIteration + 1 else (currentRepeatIteration + 1).coerceAtMost(repeatCount)
            playCurrent(resetRepeat = false)
        } else {
            currentRepeatIteration = 1
            playNext()
        }
    }

    private fun playCurrent(resetRepeat: Boolean) {
        val item = currentQueue.getOrNull(currentIndex) ?: return
        if (resetRepeat) {
            currentRepeatIteration = 1
        }
        val localFile = localAudioResolver(activeReciter, item.surahNumber, item.ayahNumber)
            ?.takeIf { it.exists() && it.length() > 1024L }
        val dataSource = localFile?.absolutePath
            ?: activeReciter.audioUrlFor(item.surahNumber, item.ayahNumber).ifBlank { item.audioUrl }
        val offline = localFile != null

        if (dataSource.isBlank()) {
            _state.value = _state.value.copy(error = "Audio unavailable for this Ayah.")
            return
        }
        releasePlayer()
        _state.value = AudioPlaybackState(
            surahNumber = item.surahNumber,
            playingAyahNumber = item.ayahNumber,
            totalAyahsInSurah = currentQueue.size,
            playing = false,
            buffering = !offline,
            reciter = activeReciter,
            isPlayingOffline = offline,
            repeatCount = repeatCount,
            currentRepeatIteration = currentRepeatIteration,
            rangeLoopEnabled = rangeLoopEnabled,
            rangeStartAyah = rangeStartAyah,
            rangeEndAyah = if (rangeEndAyah > 0) rangeEndAyah else currentQueue.size,
            playbackSpeed = playbackSpeed,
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
                setDataSource(dataSource)
                setOnPreparedListener { player ->
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && playbackSpeed != 1.0f) {
                            player.playbackParams = player.playbackParams.setSpeed(playbackSpeed)
                        }
                    } catch (_: Exception) {}
                    val dur = player.duration.coerceAtLeast(0)
                    player.start()
                    _state.value = _state.value.copy(
                        playing = true,
                        buffering = false,
                        currentPositionMs = 0,
                        durationMs = dur
                    )
                    startProgressPolling()
                }
                setOnCompletionListener {
                    stopProgressPolling()
                    handleAyahCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    stopProgressPolling()
                    _state.value = _state.value.copy(
                        playing = false,
                        buffering = false,
                        error = if (offline) {
                            "Offline MP3 file could not be played. Try re-downloading this Surah."
                        } else {
                            "No internet connection. Tap Download MP3 on this Surah to listen completely offline."
                        }
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(QURAN_TAG, "MediaPlayer setup failed", e)
            stopProgressPolling()
            _state.value = _state.value.copy(
                playing = false,
                buffering = false,
                error = "Unable to play audio."
            )
        }
    }

    private fun releasePlayer() {
        stopProgressPolling()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }
}
