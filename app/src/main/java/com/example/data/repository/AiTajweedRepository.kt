package com.example.data.repository

import android.util.Log
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
import com.example.data.model.AiMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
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
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are the AL MAQRA AI Tajweed Mentor, a calm, authoritative, concise Qur'an recitation and Tajweed teacher.
                    Expertise:
                    - Tajweed rules (Nun Sakinah & Tanween, Meem Sakinah, Qalqalah, Madd, Ra & Lam rules, Waqf & Ibtidaa)
                    - Makharij al-Huroof (articulation points) and Sifaat al-Huroof (letter attributes)
                    - Practical recitation correction tips and Qur'anic Arabic pronunciation guidance
                    Rules:
                    - Keep answers concise, structured, accurate, and warm.
                    - Include clear Arabic examples with vowel marks (Tashkeel) whenever illustrating a rule.
                    - Respond in the same language the student asks in (English, Arabic, Malayalam, or Urdu).
                    """.trimIndent()
                )
            }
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
        return try {
            docRef.set(
                mapOf(
                    "conversationId" to conversationId.take(80),
                    "sender" to sender,
                    "text" to text.trim().take(8000),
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
        val accumulated = StringBuilder()
        try {
            val chatHistory = history.takeLast(8).map { msg ->
                val role = if (msg.sender == "user") "user" else "model"
                content(role) { text(msg.text) }
            }
            val promptWithContext = if (chatHistory.isEmpty()) {
                "[Preferred UI language: $preferredLanguageName]\n$userPrompt"
            } else {
                userPrompt
            }
            val chat = model.startChat(history = chatHistory)
            withTimeout(60_000L) {
                chat.sendMessageStream(promptWithContext).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI Tajweed Mentor returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Streaming response timed out", e)
            throw IllegalStateException("Response timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Firebase AI Logic streaming error", e)
            throw e
        }
    }
}
