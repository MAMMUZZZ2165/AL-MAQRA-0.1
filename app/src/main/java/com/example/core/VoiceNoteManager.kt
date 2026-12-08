package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class RecordedVoiceNote(
    val audioBase64: String,
    val durationSeconds: Long
)

class VoiceNoteManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentRecordFile: File? = null
    private var recordStartMs: Long = 0L

    private var player: MediaPlayer? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _playingMessageId = MutableStateFlow<String?>(null)
    val playingMessageId: StateFlow<String?> = _playingMessageId.asStateFlow()

    fun startRecording(): Result<Unit> {
        stopPlayback()
        cancelRecording()
        return runCatching {
            val outFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(24000)
                setAudioChannels(1)
                setMaxDuration(30_000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            currentRecordFile = outFile
            recordStartMs = System.currentTimeMillis()
            _isRecording.value = true
        }.onFailure {
            cancelRecording()
        }
    }

    fun stopRecording(): Result<RecordedVoiceNote> {
        val activeRecorder = recorder
        val file = currentRecordFile
        if (activeRecorder == null || file == null) {
            _isRecording.value = false
            return Result.failure(IllegalStateException("Not currently recording."))
        }
        return runCatching {
            try {
                activeRecorder.stop()
            } finally {
                activeRecorder.release()
                recorder = null
                _isRecording.value = false
            }
            val elapsedSec = ((System.currentTimeMillis() - recordStartMs) / 1000L).coerceIn(1L, 30L)
            val bytes = file.readBytes()
            file.delete()
            currentRecordFile = null
            if (bytes.isEmpty()) {
                error("Voice note is empty. Hold or record for at least 1 second.")
            }
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (base64.length > 440_000) {
                error("Voice note is too long. Please keep voice messages under 25 seconds.")
            }
            RecordedVoiceNote(audioBase64 = base64, durationSeconds = elapsedSec)
        }.onFailure {
            file.delete()
            currentRecordFile = null
            _isRecording.value = false
        }
    }

    fun cancelRecording() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        currentRecordFile?.delete()
        currentRecordFile = null
        _isRecording.value = false
    }

    fun togglePlayback(messageId: String, audioBase64: String, onError: (String) -> Unit) {
        if (_playingMessageId.value == messageId) {
            stopPlayback()
            return
        }
        stopPlayback()
        if (audioBase64.isBlank()) {
            onError("Voice audio unavailable.")
            return
        }
        runCatching {
            val bytes = Base64.decode(audioBase64, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "play_${messageId.take(24)}.m4a")
            tempFile.writeBytes(bytes)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                    tempFile.delete()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    tempFile.delete()
                    onError("Unable to play voice message.")
                    true
                }
                prepare()
                start()
            }
            player = mp
            _playingMessageId.value = messageId
        }.onFailure {
            stopPlayback()
            onError(it.message ?: "Unable to play voice message.")
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        _playingMessageId.value = null
    }

    fun release() {
        cancelRecording()
        stopPlayback()
    }
}
