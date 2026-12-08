package com.example.data.repository

import android.util.Log
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
import com.example.data.model.AiMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

private const val AI_TAG = "AiTajweedRepo"

class AiTajweedRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val systemPromptText = """
        You are the AL MAQRA AI Tajweed Mentor, an ultra-fast, calm, authoritative Qur'an recitation and Tajweed teacher.
        Expertise:
        - Tajweed rules (Nun Sakinah & Tanween, Meem Sakinah, Qalqalah, Madd, Ra & Lam rules, Ghunnah, Waqf & Ibtidaa)
        - Makharij al-Huroof (articulation points) and Sifaat al-Huroof (letter attributes)
        - Practical recitation correction tips and Qur'anic Arabic pronunciation guidance
        STRICT FORMATTING RULES:
        - NEVER use asterisks (* or **), NEVER use hashtags (#, ##, ###), NEVER use markdown code fences or backticks.
        - Write every reply as a crisp, plain-text Study Note using clean headings followed by a colon, short numbered steps or dot bullets (•), and clear Arabic examples with Tashkeel.
        - End every reply with a concise one-line "Note: ..." practical takeaway.
        - Keep answers fast, direct, accurate, and warm in the student's language (English, Arabic, or Urdu).
    """.trimIndent()

    // Ultra-fast primary model for instant low-latency interactive Tajweed chat
    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(systemPromptText) }
        )
    }

    // Automatic failover model if primary times out or encounters temporary load
    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content { text(systemPromptText) }
        )
    }

    fun observeMessages(uid: String): Flow<List<AiMessage>> =
        db.collection("users").document(uid).collection("aiMessages")
            .snapshots()
            .map { snap ->
                snap.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val root = unwrapFirestoreErrorOrThrowCancellation(error)
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "users/$uid/aiMessages")
                }
                throw error
            }

    suspend fun saveMessage(uid: String, conversationId: String, sender: String, text: String): Result<Unit> {
        val docRef = db.collection("users").document(uid).collection("aiMessages").document()
        val cleaned = if (sender == "user") text.trim() else sanitizeNoteText(text)
        return try {
            docRef.set(
                mapOf(
                    "conversationId" to conversationId.take(80),
                    "sender" to sender,
                    "text" to cleaned.take(8000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearConversation(uid: String): Result<Unit> {
        val col = db.collection("users").document(uid).collection("aiMessages")
        return try {
            val docs = col.get().await().documents
            docs.forEach { it.reference.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/aiMessages")
            Result.failure(e)
        }
    }

    fun streamTajweedReply(
        history: List<AiMessage>,
        userPrompt: String,
        preferredLanguageName: String
    ): Flow<String> = flow {
        // Keep last 4 turns compact for sub-second time-to-first-token
        val compactHistory = history
            .filter { it.text.isNotBlank() }
            .takeLast(4)
            .map { msg ->
                val role = if (msg.sender == "user") "user" else "model"
                content(role) { text(sanitizeNoteText(msg.text).take(550)) }
            }

        val promptWithContext = if (compactHistory.isEmpty()) {
            "[Language: $preferredLanguageName]\n${userPrompt.trim().take(1200)}"
        } else {
            userPrompt.trim().take(1200)
        }

        val accumulated = StringBuilder()
        var primarySucceeded = false

        try {
            val chat = primaryModel.startChat(history = compactHistory)
            withTimeout(15_000L) {
                chat.sendMessageStream(promptWithContext).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(sanitizeNoteText(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                primarySucceeded = true
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(AI_TAG, "Primary ultra-fast AI stream timed out after 15s; failing over")
        } catch (e: Exception) {
            Log.w(AI_TAG, "Primary ultra-fast AI stream failed (${e.message}); failing over")
        }

        if (primarySucceeded || accumulated.isNotBlank()) return@flow

        try {
            val fallbackChat = fallbackModel.startChat(history = compactHistory)
            withTimeout(25_000L) {
                fallbackChat.sendMessageStream(promptWithContext).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(sanitizeNoteText(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI Tajweed Mentor returned an empty response. Please retry.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Fallback streaming response timed out", e)
            throw IllegalStateException("AI Mentor is taking longer than expected. Please check your connection and tap Retry.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Firebase AI Logic fallback streaming error", e)
            throw IllegalStateException(
                e.localizedMessage?.take(140) ?: "AI Tajweed Mentor could not connect. Please tap Retry."
            )
        }
    }

    companion object {
        private val headingHashesRegex = Regex("^\\s*#+\\s*", RegexOption.MULTILINE)
        private val markdownBulletRegex = Regex("^(\\s*)[*-]\\s+", RegexOption.MULTILINE)
        private val multipleBlankLinesRegex = Regex("\\n{3,}")

        /**
         * Strips markdown stars (*, **), hashtags (#, ##, ###), and backticks,
         * producing a clean, readable Study Note with dot bullets.
         */
        fun sanitizeNoteText(raw: String): String {
            if (raw.isBlank()) return ""
            return raw
                .replace("\r\n", "\n")
                .replace(headingHashesRegex, "")
                .replace(markdownBulletRegex, "$1• ")
                .replace("*", "")
                .replace("#", "")
                .replace("`", "")
                .replace(multipleBlankLinesRegex, "\n\n")
                .trim()
        }
    }
}
