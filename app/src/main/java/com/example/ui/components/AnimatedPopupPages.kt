package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ExternalIntents
import com.example.data.model.AppNotification
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.delay

@Composable
fun AnimatedNotificationsPopup(
    notifications: List<AppNotification>,
    onMarkRead: (String) -> Unit,
    onDeleteNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        visible = true
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val activeNotifications = remember(notifications, nowMillis) {
        notifications.filter { item ->
            val createdMs = item.createdAt?.toDate()?.time
            createdMs == null || (nowMillis - createdMs) < 60_000L
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkEmerald.copy(alpha = 0.64f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.85f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + slideInVertically(
                    initialOffsetY = { it / 8 },
                    animationSpec = tween(240)
                ) + fadeIn(tween(220)),
                exit = scaleOut(targetScale = 0.9f, animationSpec = tween(150)) + fadeOut(tween(150))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SmokedSheetSurface,
                    shadowElevation = 14.dp,
                    border = BorderStroke(1.dp, SmokedGlassBorderTop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 620.dp)
                        .clickable(enabled = false) {}
                        .testTag("notifications_popup_page")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Dark Emerald Popup Header
                        Surface(color = DarkEmerald) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PureWhite.copy(alpha = 0.16f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Notifications,
                                                contentDescription = null,
                                                tint = PureWhite,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Notifications",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${activeNotifications.size} active • Auto-clears after 1 min",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmCream.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (activeNotifications.isNotEmpty()) {
                                        TextButton(
                                            onClick = onClearAllNotifications,
                                            modifier = Modifier.testTag("popup_clear_all_notifications_btn")
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteSweep,
                                                contentDescription = "Clear all",
                                                tint = WarmCream,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Clear", color = PureWhite, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.testTag("close_notifications_popup_btn")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                                    }
                                }
                            }
                        }

                        if (activeNotifications.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 38.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = CreamBeige.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                                    modifier = Modifier.size(62.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Notifications,
                                            contentDescription = null,
                                            tint = CreamBeige,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "All Caught Up!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Class alerts, teacher reminders, and academy updates appear here and automatically clear after 1 minute.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(activeNotifications, key = { it.id }) { item ->
                                    val createdMs = item.createdAt?.toDate()?.time ?: nowMillis
                                    val remainingSec = ((60_000L - (nowMillis - createdMs)).coerceAtLeast(0L) / 1000L)
                                    ParchmentCard(
                                        onClick = { if (!item.read) onMarkRead(item.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (!item.read) {
                                                    StatusPill("NEW", CreamBeige, DarkEmerald)
                                                }
                                                IconButton(
                                                    onClick = { onDeleteNotification(item.id) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Delete notification",
                                                        tint = StatusErrorText,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextForestMuted
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Timer,
                                                contentDescription = null,
                                                tint = SoftEmerald,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Auto-deletes in ${remainingSec}s",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SoftEmerald,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimatedWhatsAppAssistantPopup(
    studentName: String,
    whatsappNumber: String,
    whatsappChannelUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    var selectedTopic by remember { mutableStateOf("Course Admission") }
    var customNote by remember {
        mutableStateOf("Assalamu Alaikum AL MAQRA! I need guidance regarding Course Admission.")
    }

    LaunchedEffect(Unit) { visible = true }

    val topics = remember {
        listOf(
            "Course Admission" to "Assalamu Alaikum AL MAQRA! I would like details about enrolling in a Qur'an / Tajweed course.",
            "Fee & Payment Help" to "Assalamu Alaikum AL MAQRA! I need help with course fees or Razorpay payment confirmation.",
            "Live Class & Group ID" to "Assalamu Alaikum AL MAQRA! Please help me with my Group ID and Live Google Meet class link.",
            "Teacher Assessment" to "Assalamu Alaikum AL MAQRA! I would like to schedule my Tajweed placement interview."
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkEmerald.copy(alpha = 0.64f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 18.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.84f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + slideInVertically(
                    initialOffsetY = { it / 6 },
                    animationSpec = tween(250)
                ) + fadeIn(tween(220)),
                exit = scaleOut(targetScale = 0.9f, animationSpec = tween(150)) + fadeOut(tween(150))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SmokedSheetSurface,
                    shadowElevation = 14.dp,
                    border = BorderStroke(1.dp, SmokedGlassBorderTop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .testTag("whatsapp_assistant_popup_page")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(color = DarkEmerald) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PureWhite.copy(alpha = 0.16f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                                contentDescription = null,
                                                tint = PureWhite,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "WhatsApp Assistant",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "AL MAQRA Live Support • $whatsappNumber",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmCream.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_whatsapp_popup_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Choose a quick help topic:",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                topics.forEach { (topic, template) ->
                                    FilterChip(
                                        selected = selectedTopic == topic,
                                        onClick = {
                                            selectedTopic = topic
                                            customNote = template
                                        },
                                        label = { Text(topic, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CreamBeige,
                                            selectedLabelColor = DarkEmerald,
                                            containerColor = SmokedSheetSurfaceElevated,
                                            labelColor = CreamBeige
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = customNote,
                                onValueChange = { customNote = it },
                                label = { Text("Your WhatsApp message", color = OnGlassInkMuted) },
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CreamBeige,
                                    unfocusedBorderColor = com.example.ui.theme.GlassBorderCream,
                                    focusedContainerColor = SmokedSheetSurfaceElevated,
                                    unfocusedContainerColor = SmokedGlassPillFill,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    cursorColor = CreamBeige
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("whatsapp_popup_message_input")
                            )

                            Button(
                                onClick = {
                                    val finalText = buildString {
                                        append(customNote.trim().ifBlank { "Assalamu Alaikum AL MAQRA! I need help." })
                                        if (studentName.isNotBlank()) {
                                            append("\n— ")
                                            append(studentName)
                                        }
                                    }
                                    onDismiss()
                                    ExternalIntents.openWhatsApp(
                                        context = context,
                                        message = finalText,
                                        phoneNumber = whatsappNumber
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CreamBeige,
                                    contentColor = DarkEmerald
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("whatsapp_popup_send_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Chat with AL MAQRA on WhatsApp", fontWeight = FontWeight.Bold)
                            }

                            HorizontalDivider(color = ParchmentBorder)

                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    ExternalIntents.openWhatsAppGroup(context, whatsappChannelUrl)
                                },
                                border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SmokedGlassPillFill,
                                    contentColor = CreamBeige
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("whatsapp_popup_group_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Join Official WhatsApp Group", fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    ExternalIntents.openOfficialWhatsAppChannel(context)
                                },
                                border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SmokedGlassPillFill,
                                    contentColor = CreamBeige
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("whatsapp_popup_channel_btn")
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Follow Official WhatsApp Channel", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedOfficialWhatsAppJoinPopup(
    studentName: String,
    whatsappGroupUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkEmerald.copy(alpha = 0.66f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.84f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + slideInVertically(
                    initialOffsetY = { it / 6 },
                    animationSpec = tween(260)
                ) + fadeIn(tween(220)),
                exit = scaleOut(targetScale = 0.9f, animationSpec = tween(150)) + fadeOut(tween(150))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SmokedSheetSurface,
                    shadowElevation = 14.dp,
                    border = BorderStroke(1.dp, SmokedGlassBorderTop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .testTag("official_whatsapp_join_popup")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(color = DarkEmerald) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = SmokedGlassPillFill,
                                        border = BorderStroke(1.dp, SmokedGlassBorderTop),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Campaign,
                                                contentDescription = null,
                                                tint = CreamBeige,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "AL MAQRA Official Community",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CreamBeige,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Official WhatsApp Group & Channel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmCream.copy(alpha = 0.82f)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_official_wa_popup_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CreamBeige)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Assalamu Alaikum, $studentName!",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Join our Official AL MAQRA WhatsApp Group and follow our Official WhatsApp Channel for live Google Meet links, class schedules, special Islamic day reminders, and academy announcements.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnGlassInkMuted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    onDismiss()
                                    ExternalIntents.openWhatsAppGroup(context, whatsappGroupUrl)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CreamBeige,
                                    contentColor = DarkEmerald
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("join_official_wa_group_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Join Official WhatsApp Group", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    ExternalIntents.openOfficialWhatsAppChannel(context)
                                },
                                border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SmokedGlassPillFill,
                                    contentColor = CreamBeige
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("follow_official_wa_channel_btn")
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Follow Official WhatsApp Channel", fontWeight = FontWeight.Bold)
                            }

                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("dismiss_official_wa_group_btn")
                            ) {
                                Text(
                                    text = "Maybe Later",
                                    color = OnGlassInkMuted,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

