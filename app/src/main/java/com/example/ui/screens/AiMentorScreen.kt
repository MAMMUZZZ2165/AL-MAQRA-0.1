package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.rounded.Description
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
import com.example.data.repository.AiTajweedRepository
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipAnchor
import com.example.ui.components.GlassTooltipHintTrigger
import com.example.ui.components.GlassTooltipPlacement
import com.example.ui.components.ParchmentCard
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AiMentorFont
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import com.example.viewmodel.AiMentorViewModel

@OptIn(ExperimentalFoundationApi::class)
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
            containerColor = SmokedSheetSurface,
            title = { Text(strings.clearHistory, color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Start a fresh AI Tajweed Mentor conversation and clear past messages?", color = OnGlassInkMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    aiViewModel.startNewConversation()
                }) {
                    Text(strings.confirm, color = CreamBeige, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancel, color = OnGlassInkMuted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
    ) {
        // Compact Mentor Header (Dark Emerald Glass with Cream Beige Border)
        Surface(
            color = com.example.ui.theme.SmokedGlassTop,
            border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CreamBeige.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(strings.aiTajweedMentor, style = MaterialTheme.typography.titleSmall.copy(fontFamily = AiMentorFont), color = PureWhite, fontWeight = FontWeight.Bold)
                        Text("Makharij • Sifaat • Hifz Tips", style = MaterialTheme.typography.labelSmall.copy(fontFamily = AiMentorFont), color = OnGlassInkMuted)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GlassTooltipHintTrigger(
                        tooltipId = "tooltip_ai_mentor_tip",
                        title = "AI Tajweed Mentor",
                        description = "Ask about Makharij, Sifaat, Idgham, Qalqalah, or daily Hifz plans—or tap a quick prompt below.",
                        icon = Icons.Rounded.AutoAwesome,
                        placement = GlassTooltipPlacement.BELOW,
                        alignment = GlassTooltipAlign.END
                    )
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = { showClearConfirm = true }, modifier = Modifier.testTag("ai_clear_btn")) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.clearHistory, tint = CreamBeige)
                        }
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
                    ParchmentCard {
                        Text("Assalamu Alaikum!", style = MaterialTheme.typography.titleMedium.copy(fontFamily = AiMentorFont), color = PureWhite, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ask any question about Tajweed rules, Makharij al-Huroof, Sifaat, Waqf, or Qur'an memorization strategies. Your mentor responds gently with Arabic examples.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AiMentorFont),
                            color = OnGlassInkMuted
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SmokedGlassPillFill,
                                border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        aiViewModel.sendQuestion(prompt, language.nativeLabel)
                                    }
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AiMentorFont),
                                    color = CreamBeige,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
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
                border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp)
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

        // Dark Emerald Glass Composer Bar (with Cream Beige Send Circle)
        Surface(
            color = SmokedSheetSurface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = AiMentorFont, color = PureWhite),
                    placeholder = { Text(strings.askTajweedHint, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AiMentorFont), color = OnGlassInkMuted) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SmokedSheetSurfaceElevated,
                        unfocusedContainerColor = SmokedGlassPillFill,
                        focusedBorderColor = CreamBeige,
                        unfocusedBorderColor = com.example.ui.theme.GlassBorderCream,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = CreamBeige
                    )
                )
                Spacer(Modifier.width(8.dp))
                var showAiSendTip by remember { mutableStateOf(false) }
                GlassTooltipAnchor(
                    tooltipId = "tooltip_ai_send_btn",
                    title = "Ask Tajweed Mentor",
                    description = "Send your Tajweed or memorization question to receive structured guidance with Arabic examples.",
                    icon = Icons.AutoMirrored.Rounded.Send,
                    placement = GlassTooltipPlacement.ABOVE,
                    alignment = GlassTooltipAlign.END,
                    forceVisible = showAiSendTip,
                    autoDismissMillis = 4200L,
                    onDismissForced = { showAiSendTip = false }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (input.isNotBlank() && !uiState.generating) CreamBeige else SmokedGlassPillFill,
                        border = BorderStroke(1.dp, if (input.isNotBlank() && !uiState.generating) CreamBeige else com.example.ui.theme.GlassBorderCream),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .combinedClickable(
                                enabled = !uiState.generating,
                                onClick = {
                                    if (input.isNotBlank()) {
                                        val q = input.trim()
                                        input = ""
                                        aiViewModel.sendQuestion(q, language.nativeLabel)
                                    } else {
                                        showAiSendTip = true
                                    }
                                },
                                onLongClick = { showAiSendTip = true }
                            )
                            .testTag("ai_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (uiState.generating) {
                                CircularProgressIndicator(color = CreamBeige, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send question",
                                    tint = if (input.isNotBlank()) DarkEmerald else OnGlassInkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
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
    val bubbleColor = if (isUser) CreamBeige else com.example.ui.theme.SmokedGlassTop
    val textColor = if (isUser) DarkEmerald else PureWhite
    val displayText = remember(message.text, isUser) {
        if (isUser) message.text else AiTajweedRepository.sanitizeNoteText(message.text)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = bubbleColor,
            border = if (isUser) null else BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(max = 336.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CreamBeige.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = CreamBeige,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isStreaming) "Writing Study Note..." else "Tajweed Study Note",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AiMentorFont),
                                    color = CreamBeige,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AiMentorFont),
                    color = textColor
                )
                if (!isUser && !isStreaming && displayText.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SmokedGlassPillFill)
                                .clickable(onClick = onCopy)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy note", tint = CreamBeige, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Note", style = MaterialTheme.typography.labelSmall.copy(fontFamily = AiMentorFont), color = CreamBeige)
                        }
                    }
                }
            }
        }
    }
}
