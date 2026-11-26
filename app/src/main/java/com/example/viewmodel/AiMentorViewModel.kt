package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.unwrapFirestoreErrorOrThrowCancellation
import com.example.data.model.AiMessage
import com.example.data.repository.AiTajweedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiMentorUiState(
    val streamingText: String = "",
    val generating: Boolean = false,
    val errorMessage: String? = null,
    val lastUserPrompt: String = ""
)

class AiMentorViewModel(
    private val aiRepository: AiTajweedRepository,
    private val currentUserId: String
) : ViewModel() {

    private var activeStreamJob: Job? = null
    private var activeConversationId: String = "conv_${System.currentTimeMillis()}"

    val messages: StateFlow<List<AiMessage>> = aiRepository.observeMessages(currentUserId)
        .catch { error ->
            unwrapFirestoreErrorOrThrowCancellation(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _uiState = MutableStateFlow(AiMentorUiState())
    val uiState: StateFlow<AiMentorUiState> = _uiState.asStateFlow()

    fun sendQuestion(prompt: String, preferredLanguageName: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _uiState.value.generating) return
        val historySnapshot = messages.value

        activeStreamJob?.cancel()
        activeStreamJob = viewModelScope.launch {
            _uiState.value = AiMentorUiState(
                streamingText = "",
                generating = true,
                errorMessage = null,
                lastUserPrompt = clean
            )
            aiRepository.saveMessage(currentUserId, activeConversationId, "user", clean)

            var finalReply = ""
            try {
                aiRepository.streamTajweedReply(historySnapshot, clean, preferredLanguageName)
                    .collect { partial ->
                        finalReply = partial
                        _uiState.value = _uiState.value.copy(streamingText = partial)
                    }
                if (finalReply.isNotBlank()) {
                    aiRepository.saveMessage(currentUserId, activeConversationId, "assistant", finalReply)
                }
                _uiState.value = _uiState.value.copy(streamingText = "", generating = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    streamingText = "",
                    generating = false,
                    errorMessage = e.localizedMessage ?: "AI Tajweed Mentor failed to respond. Please retry."
                )
            }
        }
    }

    fun retryLastQuestion(preferredLanguageName: String) {
        val last = _uiState.value.lastUserPrompt.ifBlank {
            messages.value.lastOrNull { it.sender == "user" }?.text.orEmpty()
        }
        if (last.isNotBlank()) {
            sendQuestion(last, preferredLanguageName)
        }
    }

    fun startNewConversation() {
        activeStreamJob?.cancel()
        activeConversationId = "conv_${System.currentTimeMillis()}"
        viewModelScope.launch {
            aiRepository.clearConversation(currentUserId)
            _uiState.value = AiMentorUiState()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
