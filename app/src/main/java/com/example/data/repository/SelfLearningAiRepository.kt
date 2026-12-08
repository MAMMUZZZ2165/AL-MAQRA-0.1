package com.example.data.repository

import android.util.Base64
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val SL_AI_TAG = "SelfLearningAiRepo"

data class WordHighlightResult(
    val word: String,
    val status: String, // "correct" (Green), "intermediate" (Yellow), "wrong" (Red)
    val note: String = ""
)

data class RecitationEvaluation(
    val accuracyPercent: Int,
    val summaryFeedback: String,
    val wordResults: List<WordHighlightResult>
)

class SelfLearningAiRepository {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "accuracyPercent" to Schema.integer("Overall recitation accuracy percentage from 0 to 100."),
            "summaryFeedback" to Schema.string("Encouraging, concise Tajweed and pronunciation feedback in 1-2 sentences."),
            "words" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string("Exact Arabic word from the target verse or Qaida item."),
                        "status" to Schema.enumeration(
                            listOf("correct", "intermediate", "wrong"),
                            "correct = clear accurate Tajweed (Green), intermediate = slightly unclear vowel/elongation (Yellow), wrong = mispronounced or skipped (Red)"
                        ),
                        "note" to Schema.string("Short pronunciation tip for this word, or empty string if correct.")
                    )
                )
            )
        )
    )

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(
                    """
                    You are an expert Qur'an Tajweed & Arabic Qaida recitation evaluator for AL MAQRA.
                    Listen carefully to the user's audio recording and compare it word-by-word against the target Arabic text.
                    - Preserve the exact Arabic words in order.
                    - Mark each word strictly as:
                      * "correct": accurate Makharij, Tashkeel, and Tajweed.
                      * "intermediate": recognizable word but minor Madd, Ghunnah, or vowel hesitation.
                      * "wrong": mispronounced letter, wrong vowel, or omitted word.
                    - If the audio is silent, noise-only, or completely unrelated, score low (0-15%) and mark omitted words as "wrong" with a gentle prompt to recite clearly near the microphone.
                    - Return strictly valid JSON matching the schema.
                    """.trimIndent()
                )
            }
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    """
                    You are an expert Qur'an Tajweed & Arabic Qaida recitation evaluator for AL MAQRA.
                    Evaluate the user's audio recording word-by-word against the target Arabic text.
                    Mark each word "correct", "intermediate", or "wrong" and give a concise encouraging Tajweed tip.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun evaluateRecitation(
        audioBase64: String,
        expectedArabic: String,
        contextTitle: String,
        isKidsQaida: Boolean
    ): Result<RecitationEvaluation> {
        val cleanTarget = expectedArabic.trim()
        if (cleanTarget.isBlank()) {
            return Result.failure(IllegalArgumentException("No Arabic text selected to evaluate."))
        }
        val audioBytes = try {
            Base64.decode(audioBase64, Base64.DEFAULT)
        } catch (e: Exception) {
            return Result.failure(IllegalArgumentException("Recorded audio could not be decoded."))
        }
        if (audioBytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Audio recording was empty. Please recite clearly."))
        }

        val targetWords = cleanTarget.split(Regex("\\s+")).filter { it.isNotBlank() }
        val prompt = content {
            inlineData(audioBytes, "audio/mp4")
            text(
                buildString {
                    append(if (isKidsQaida) "Evaluate this Kids' Qaida recitation.\n" else "Evaluate this Holy Qur'an Ayah recitation.\n")
                    append("Lesson/Surah: $contextTitle\n")
                    append("Target Arabic Text: $cleanTarget\n")
                    append("Target Words (${targetWords.size}): ${targetWords.joinToString(" | ")}\n")
                    append("Evaluate EVERY word in the target text in order and return JSON.")
                }
            )
        }

        return try {
            val rawJson = runModelWithFailover(prompt)
            val parsed = parseEvaluationJson(rawJson, targetWords)
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(SL_AI_TAG, "Recitation evaluation failed", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage?.take(160)
                        ?: "Could not evaluate recitation right now. Please check your internet connection and try again."
                )
            )
        }
    }

    private suspend fun runModelWithFailover(prompt: com.google.firebase.ai.type.Content): String {
        return try {
            withTimeout(25_000L) {
                val sb = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().also {
                    if (it.isBlank()) error("Empty response from primary AI model")
                }
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(SL_AI_TAG, "Primary model timed out, trying fallback model")
            runFallbackModel(prompt)
        } catch (e: Exception) {
            Log.w(SL_AI_TAG, "Primary model error (${e.message}), trying fallback model")
            runFallbackModel(prompt)
        }
    }

    private suspend fun runFallbackModel(prompt: com.google.firebase.ai.type.Content): String {
        return withTimeout(35_000L) {
            val sb = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { sb.append(it) }
            }
            sb.toString().also {
                if (it.isBlank()) error("Empty response from fallback AI model")
            }
        }
    }

    private fun parseEvaluationJson(rawJson: String, fallbackWords: List<String>): RecitationEvaluation {
        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleaned)
        val accuracy = obj.optInt("accuracyPercent", 0).coerceIn(0, 100)
        val feedback = obj.optString("summaryFeedback", "MashaAllah! Keep practicing with steady Tajweed.")
            .ifBlank { "Keep practicing with clear Makharij and steady pace." }
        val wordsArr = obj.optJSONArray("words")
        val results = mutableListOf<WordHighlightResult>()
        if (wordsArr != null && wordsArr.length() > 0) {
            for (i in 0 until wordsArr.length()) {
                val item = wordsArr.optJSONObject(i) ?: continue
                val w = item.optString("word", "").trim()
                if (w.isBlank()) continue
                val status = item.optString("status", "intermediate").lowercase().let {
                    when (it) {
                        "correct", "intermediate", "wrong" -> it
                        else -> "intermediate"
                    }
                }
                val note = item.optString("note", "").trim()
                results.add(WordHighlightResult(word = w, status = status, note = note))
            }
        }
        val finalWords = if (results.isNotEmpty()) {
            results
        } else {
            val defaultStatus = when {
                accuracy >= 80 -> "correct"
                accuracy >= 50 -> "intermediate"
                else -> "wrong"
            }
            fallbackWords.map { WordHighlightResult(word = it, status = defaultStatus) }
        }
        return RecitationEvaluation(
            accuracyPercent = accuracy,
            summaryFeedback = feedback,
            wordResults = finalWords
        )
    }
}
