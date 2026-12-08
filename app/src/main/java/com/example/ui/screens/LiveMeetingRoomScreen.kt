package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ExternalIntents
import com.example.core.VoiceNoteManager
import com.example.data.model.ClassAttendanceLog
import com.example.data.model.LiveClass
import com.example.data.model.LiveClassMessage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Live Google Meet Session Hub connected to permanent host account (maqra.official26@gmail.com)
 * with automatic Join Time, Left Time, Session Duration, Auto-Attendance log, and Live Class Chat/Mic.
 */
@Composable
fun LiveMeetingRoomScreen(
    liveClass: LiveClass,
    currentUserId: String,
    canModerate: Boolean,
    observeAttendanceLogs: (String) -> Flow<List<ClassAttendanceLog>>,
    observeMessages: (String) -> Flow<List<LiveClassMessage>>,
    onJoinRoom: (LiveClass, (String, Long) -> Unit) -> Unit,
    onLeaveRoom: (String, String, Long) -> Unit,
    onSendTextMessage: (String, String) -> Unit,
    onSendVoiceMessage: (String, String, Long) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onSaveMeetLink: ((String, String) -> Unit)? = null,
    onExitScreen: () -> Unit
) {
    val context = LocalContext.current
    val voiceManager = remember { VoiceNoteManager(context) }
    val attendanceFlow = remember(liveClass.id) { observeAttendanceLogs(liveClass.id) }
    val messagesFlow = remember(liveClass.id) { observeMessages(liveClass.id) }
    val attendanceLogs by attendanceFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val cleanMeetUrl = remember(liveClass.meetLink) {
        ExternalIntents.normalizeRealGoogleMeetLink(liveClass.meetLink)
    }
    val hasValidMeetLink = cleanMeetUrl.isNotBlank()
    var meetLinkInput by remember(liveClass.id, cleanMeetUrl) { mutableStateOf(cleanMeetUrl) }
    var editingMeetLink by remember(liveClass.id) { mutableStateOf(false) }

    var attendanceLogId by remember(liveClass.id) { mutableStateOf("") }
    var joinedAtMillis by remember(liveClass.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var hasLoggedLeave by remember(liveClass.id) { mutableStateOf(false) }
    var elapsedSeconds by remember(liveClass.id) { mutableLongStateOf(0L) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Class Chat, 1 = Auto-Attendance
    var draftMessage by remember { mutableStateOf("") }
    var isRecordingMic by remember { mutableStateOf(false) }
    var micSeconds by remember { mutableLongStateOf(0L) }
    val playingMessageId by voiceManager.playingMessageId.collectAsStateWithLifecycle()
    var showLeaveDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Automatically record Joining Time & mark Auto-Attendance upon entering session
    LaunchedEffect(liveClass.id) {
        onJoinRoom(liveClass) { logId, joinTs ->
            attendanceLogId = logId
            joinedAtMillis = joinTs
        }
    }

    // Live session timer
    LaunchedEffect(joinedAtMillis) {
        while (true) {
            elapsedSeconds = ((System.currentTimeMillis() - joinedAtMillis) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    // Mic recording timer
    LaunchedEffect(isRecordingMic) {
        micSeconds = 0L
        while (isRecordingMic) {
            delay(1000L)
            micSeconds += 1L
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && selectedTab == 0) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun performLeaveAndRecordTime() {
        if (!hasLoggedLeave) {
            hasLoggedLeave = true
            onLeaveRoom(liveClass.id, attendanceLogId, joinedAtMillis)
        }
        voiceManager.release()
        onExitScreen()
    }

    DisposableEffect(liveClass.id) {
        onDispose {
            if (!hasLoggedLeave && attendanceLogId.isNotBlank()) {
                hasLoggedLeave = true
                onLeaveRoom(liveClass.id, attendanceLogId, joinedAtMillis)
            }
            voiceManager.release()
        }
    }

    BackHandler { showLeaveDialog = true }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (voiceManager.startRecording().isSuccess) {
                isRecordingMic = true
            } else {
                Toast.makeText(context, "Unable to start microphone.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission is needed to send class audio.", Toast.LENGTH_SHORT).show()
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = SmokedSheetSurface,
            title = { Text("Leave Live Class?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your Left Time (${formatClockTime(System.currentTimeMillis())}) and total attendance duration (${formatElapsed(elapsedSeconds)}) will be saved automatically.",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        performLeaveAndRecordTime()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("confirm_leave_meeting_btn")
                ) {
                    Text("Leave & Save Time", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text("Stay in Class", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val activeCount = attendanceLogs.count { it.status == "in_room" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .imePadding()
    ) {
        // Dark Emerald Live Header
        Surface(color = SmokedSheetSurface.copy(alpha = 0.92f), border = BorderStroke(1.dp, GlassBorderCream)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showLeaveDialog = true }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave", tint = CreamBeige)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = liveClass.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${liveClass.teacherName} • ${liveClass.courseTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkCreamMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StatusErrorBg,
                        modifier = Modifier.testTag("meeting_live_timer")
                    ) {
                        Text(
                            text = "LIVE • ${formatElapsed(elapsedSeconds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusErrorText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Auto-Attendance Join Time Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Auto-Attended • Joined ${formatClockTime(joinedAtMillis)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${activeCount.coerceAtLeast(1)} active",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Permanent Google Meet Connection Card (Dark Smoked Glass)
        Surface(
            color = SmokedGlassTop,
            border = BorderStroke(1.dp, GlassBorderCream),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Google Meet • Host: ${ExternalIntents.OFFICIAL_MEET_ACCOUNT}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                            Text(
                                text = if (hasValidMeetLink) cleanMeetUrl else "Waiting for live Meet link (xxx-xxxx-xxx)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hasValidMeetLink) PureWhite else HeritageGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (hasValidMeetLink) {
                        IconButton(
                            onClick = { ExternalIntents.copyToClipboard(context, "Google Meet Link", cleanMeetUrl) },
                            modifier = Modifier.testTag("copy_meet_url_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Google Meet Link", tint = CreamBeige)
                        }
                    }
                    if (canModerate && onSaveMeetLink != null && hasValidMeetLink) {
                        IconButton(onClick = { editingMeetLink = !editingMeetLink }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Update Meet link", tint = CreamBeige)
                        }
                    }
                }

                if (hasValidMeetLink && !editingMeetLink) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                ExternalIntents.openGoogleMeet(
                                    context = context,
                                    meetLink = cleanMeetUrl,
                                    hostAccount = ExternalIntents.OFFICIAL_MEET_ACCOUNT
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("launch_google_meet_btn")
                        ) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Join Meet", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openGoogleMeetInBrowser(
                                    context = context,
                                    meetLink = cleanMeetUrl,
                                    hostAccount = ExternalIntents.OFFICIAL_MEET_ACCOUNT
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = "Open in browser", tint = CreamBeige, modifier = Modifier.size(18.dp))
                        }
                        OutlinedButton(
                            onClick = { showLeaveDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("leave_meeting_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Leave", color = StatusErrorText, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                } else if (canModerate && onSaveMeetLink != null) {
                    Text(
                        text = "1. Tap 'Start New Meet' to open Google Meet under ${ExternalIntents.OFFICIAL_MEET_ACCOUNT}. 2. Copy the real link (xxx-xxxx-xxx) and tap Paste & Save so students can join immediately.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted
                    )
                    OutlinedTextField(
                        value = meetLinkInput,
                        onValueChange = { meetLinkInput = it },
                        placeholder = { Text("https://meet.google.com/abc-defg-hij", color = OnGlassInkMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("live_room_meet_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CreamBeige,
                            unfocusedBorderColor = GlassBorderCream,
                            focusedContainerColor = SmokedSheetSurfaceElevated,
                            unfocusedContainerColor = SmokedGlassPillFill,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            cursorColor = CreamBeige
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { ExternalIntents.launchCreateGoogleMeet(context, ExternalIntents.OFFICIAL_MEET_ACCOUNT) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("1. Start New Meet", color = CreamBeige, style = MaterialTheme.typography.labelSmall, maxLines = 1, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                val clip = ExternalIntents.readClipboardText(context)
                                val extracted = clip?.let { ExternalIntents.normalizeRealGoogleMeetLink(it) }.orEmpty()
                                if (extracted.isNotBlank()) {
                                    meetLinkInput = extracted
                                    onSaveMeetLink(liveClass.id, extracted)
                                    editingMeetLink = false
                                } else {
                                    Toast.makeText(context, "No valid Google Meet link (xxx-xxxx-xxx) in clipboard.", Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste & Save", tint = CreamBeige, modifier = Modifier.size(16.dp))
                        }
                        Button(
                            onClick = {
                                val normalized = ExternalIntents.normalizeRealGoogleMeetLink(meetLinkInput)
                                if (normalized.isNotBlank()) {
                                    onSaveMeetLink(liveClass.id, normalized)
                                    editingMeetLink = false
                                } else {
                                    Toast.makeText(context, "Enter a real Google Meet link like meet.google.com/abc-defg-hij", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.85f).height(44.dp).testTag("save_live_meet_link_btn")
                        ) {
                            Text("Save Link", style = MaterialTheme.typography.labelMedium, maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { showLeaveDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("leave_meeting_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Leave Class & Save Attendance Time", color = StatusErrorText, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        color = HeritageGoldSoft,
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Waiting for your teacher to post the live Google Meet link. Your Join Time & Auto-Attendance are active — the Join button will appear automatically as soon as it is posted.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { showLeaveDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("leave_meeting_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Leave Class & Save Left Time", color = StatusErrorText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        HorizontalDivider(color = SmokedGlassBorderBottom)

        // Two Tabs: Class Messages & Auto-Attendance (Join / Left Time)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SmokedSheetSurface.copy(alpha = 0.88f),
            contentColor = CreamBeige,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = CreamBeige
                )
            },
            divider = { HorizontalDivider(color = SmokedGlassBorderBottom) }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("meeting_tab_chat"),
                text = { Text("Class Chat (${messages.size})", color = if (selectedTab == 0) CreamBeige else OnGlassInkMuted, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("meeting_tab_attendance"),
                text = { Text("Attendance (${attendanceLogs.size})", color = if (selectedTab == 1) CreamBeige else OnGlassInkMuted, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.VideoCall,
                            title = "Live Class Ready",
                            subtitle = "Tap Open Google Meet above to join under ${ExternalIntents.OFFICIAL_MEET_ACCOUNT}, or send class notes and recitation voice clips here."
                        )
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderUid == currentUserId
                        val isPlaying = playingMessageId == msg.id
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp
                                ),
                                color = if (isMine) CreamBeige else SmokedGlassTop,
                                border = if (isMine) null else BorderStroke(1.dp, GlassBorderCream),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth(0.84f)
                            ) {
                                val bubblePrimaryInk = if (isMine) DarkEmerald else PureWhite
                                val bubbleMutedInk = if (isMine) DarkEmerald.copy(alpha = 0.72f) else OnGlassInkMuted
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isMine) "You" else msg.senderName.ifBlank { "Participant" },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isMine) DarkEmerald else CreamBeige,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isMine || canModerate) {
                                            IconButton(
                                                onClick = { onDeleteMessage(liveClass.id, msg.id) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = if (isMine) DarkEmerald.copy(alpha = 0.75f) else StatusErrorText, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }

                                    if ((msg.type == "voice" || msg.type == "audio") && msg.audioBase64.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isMine) DarkEmerald else CreamBeige,
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        voiceManager.togglePlayback(msg.id, msg.audioBase64) { err ->
                                                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play voice",
                                                        tint = if (isMine) CreamBeige else DarkEmerald,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isPlaying) "Playing voice clip..." else "Recitation Audio",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = bubblePrimaryInk,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = formatElapsed(msg.durationSeconds),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = bubbleMutedInk
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = bubblePrimaryInk
                                        )
                                    }
                                    val msgMillis = msg.createdAt?.toDate()?.time ?: 0L
                                    Text(
                                        text = if (msgMillis > 0L) formatClockTime(msgMillis) else "Just now",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bubbleMutedInk,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Mic + Message Composer (Dark Smoked Glass)
            Surface(
                color = SmokedSheetSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, GlassBorderCream),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isRecordingMic) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(StatusErrorBg)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Recording mic... ${formatElapsed(micSeconds)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusErrorText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { draftMessage = it },
                            placeholder = { Text("Send class message...", color = OnGlassInkMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("meeting_chat_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SmokedSheetSurfaceElevated,
                                unfocusedContainerColor = SmokedGlassPillFill,
                                focusedBorderColor = CreamBeige,
                                unfocusedBorderColor = GlassBorderCream,
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                cursorColor = CreamBeige
                            )
                        )
                    }

                    if (draftMessage.isNotBlank() && !isRecordingMic) {
                        Surface(shape = CircleShape, color = CreamBeige, modifier = Modifier.size(48.dp)) {
                            IconButton(
                                onClick = {
                                    onSendTextMessage(liveClass.id, draftMessage.trim())
                                    draftMessage = ""
                                },
                                modifier = Modifier.testTag("meeting_send_text_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = DarkEmerald)
                            }
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = if (isRecordingMic) StatusErrorText else CreamBeige,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (isRecordingMic) {
                                        isRecordingMic = false
                                        voiceManager.stopRecording()
                                            .onSuccess { recorded ->
                                                onSendVoiceMessage(liveClass.id, recorded.audioBase64, recorded.durationSeconds)
                                            }
                                            .onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Could not save audio.", Toast.LENGTH_SHORT).show()
                                            }
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            if (voiceManager.startRecording().isSuccess) isRecordingMic = true
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("meeting_mic_btn")
                            ) {
                                Icon(
                                    imageVector = if (isRecordingMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isRecordingMic) "Stop & Send" else "Voice Note",
                                    tint = DarkEmerald
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Auto-Attendance Log Tab (Join Time, Left Time, Duration)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (attendanceLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.People,
                            title = "Recording Auto-Attendance...",
                            subtitle = "Participants' exact joining time, leaving time, and total session duration are logged automatically."
                        )
                    }
                } else {
                    items(attendanceLogs, key = { it.id }) { log ->
                        val isActive = log.status == "in_room"
                        ParchmentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.userName.ifBlank { log.userEmail.ifBlank { "Student" } },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (log.userEmail.isNotBlank()) {
                                        Text(log.userEmail, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                                    }
                                }
                                StatusPill(
                                    text = if (isActive) "IN CLASS" else "LEFT",
                                    containerColor = if (isActive) EmeraldSoftTint else SmokedGlassPillFill,
                                    contentColor = if (isActive) SoftEmerald else OnGlassInkMuted
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = SmokedGlassBorderBottom)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AttendanceMetaColumn("Joined Time", log.joinedAtLabel.ifBlank { formatClockTime(log.joinedAtMillis) })
                                AttendanceMetaColumn(
                                    "Left Time",
                                    if (log.leftAtMillis > 0L) log.leftAtLabel.ifBlank { formatClockTime(log.leftAtMillis) } else "Active now"
                                )
                                AttendanceMetaColumn(
                                    "Duration",
                                    when {
                                        log.durationMinutes > 0L -> "${log.durationMinutes} min"
                                        log.leftAtMillis > log.joinedAtMillis && log.joinedAtMillis > 0L ->
                                            formatElapsed(((log.leftAtMillis - log.joinedAtMillis) / 1000L).coerceAtLeast(1L))
                                        else -> formatElapsed(((System.currentTimeMillis() - log.joinedAtMillis) / 1000L).coerceAtLeast(0L))
                                    }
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
private fun AttendanceMetaColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
        }
        Text(value, style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.Bold)
    }
}

internal fun formatClockTime(millis: Long): String {
    if (millis <= 0L) return "--:--"
    return SimpleDateFormat("hh:mm a", Locale.US).format(Date(millis))
}

internal fun formatElapsed(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
