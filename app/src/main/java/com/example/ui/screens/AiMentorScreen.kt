package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ExternalIntents
import com.example.data.model.AiMessage
import com.example.ui.components.ParchmentCard
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import com.example.viewmodel.AiMentorViewModel

@Composable
fun AiMentorScreen(
    aiViewModel: AiMentorViewModel
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val context = LocalContext.current

    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val quickPrompts = remember {
        listOf(
            "Explain Idgham with Ghunnah with examples",
            "What are the Makharij of throat letters?",
            "Difference between Qalqalah Sughra and Kubra",
            "How to recite Surah Al-Fatihah without common mistakes?",
            "Give me a 30-day Juz 'Amma memorization plan"
        )
    }

    LaunchedEffect(messages.size, uiState.streamingText.length) {
        val total = messages.size + if (uiState.generating) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.clearHistory, color = DeepForestGreen) },
            text = { Text("Start a fresh AI Tajweed Mentor conversation and clear past messages?", color = TextForestMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    aiViewModel.startNewConversation()
                }) {
                    Text(strings.confirm, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancel, color = TextForestMuted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmParchment)
            .imePadding()
    ) {
        // Compact Mentor Action Header
        Surface(color = PureWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = DeepForestGreen, modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(strings.aiTajweedMentor, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        Text("Makharij • Sifaat • Hifz Tips", style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(onClick = { showClearConfirm = true }, modifier = Modifier.testTag("ai_clear_btn")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.clearHistory, tint = TextForestMuted)
                    }
                }
            }
        }

        // Messages Area
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && !uiState.generating) {
                item {
                    ParchmentCard(containerColor = SecondaryParchment) {
                        Text("Assalamu Alaikum!", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ask any question about Tajweed rules, Makharij al-Huroof, Sifaat, Waqf, or Qur'an memorization strategies. Your mentor responds gently with Arabic examples.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextForestMuted
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, ParchmentBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        aiViewModel.sendQuestion(prompt, language.nativeLabel)
                                    }
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepForestGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.sender}_${it.text.hashCode()}" } }) { msg ->
                ChatBubble(
                    message = msg,
                    onCopy = { ExternalIntents.copyToClipboard(context, "Tajweed Reply", msg.text) }
                )
            }

            if (uiState.generating) {
                item {
                    ChatBubble(
                        message = AiMessage(
                            sender = "assistant",
                            text = uiState.streamingText.ifBlank { "Reflecting on Tajweed rules..." }
                        ),
                        isStreaming = true,
                        onCopy = {}
                    )
                }
            }
        }

        // Transparent Error Banner
        if (uiState.errorMessage != null) {
            Surface(
                color = StatusErrorBg,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusErrorText,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { aiViewModel.retryLastQuestion(language.nativeLabel) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.retryAction, color = StatusErrorText)
                    }
                }
            }
        }

        // Floating WhatsApp-Style Composer Bar
        Surface(color = PureWhite, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(strings.askTajweedHint, style = MaterialTheme.typography.bodyMedium, color = TextForestMuted) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmParchment.copy(alpha = 0.55f),
                        unfocusedContainerColor = WarmParchment.copy(alpha = 0.55f),
                        focusedBorderColor = DeepForestGreen,
                        unfocusedBorderColor = ParchmentBorder
                    )
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (input.isNotBlank() && !uiState.generating) DeepForestGreen else SecondaryParchment,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = input.isNotBlank() && !uiState.generating) {
                            val q = input.trim()
                            input = ""
                            aiViewModel.sendQuestion(q, language.nativeLabel)
                        }
                        .testTag("ai_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (uiState.generating) {
                            CircularProgressIndicator(color = DeepForestGreen, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send question",
                                tint = if (input.isNotBlank()) PureWhite else TextForestMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: AiMessage,
    isStreaming: Boolean = false,
    onCopy: () -> Unit
) {
    val isUser = message.sender == "user"
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (isUser) DeepForestGreen else PureWhite
    val textColor = if (isUser) PureWhite else DeepForestGreen

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = bubbleColor,
            border = if (isUser) null else BorderStroke(1.dp, ParchmentBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
                if (!isUser && !isStreaming && message.text.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldSoftTint)
                                .clickable(onClick = onCopy)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = SoftEmerald, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", style = MaterialTheme.typography.labelSmall, color = DeepForestGreen)
                        }
                    }
                }
            }
        }
    }
}
