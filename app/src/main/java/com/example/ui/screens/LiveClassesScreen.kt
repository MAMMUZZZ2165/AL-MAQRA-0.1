package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LiveClass
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted
import kotlin.math.abs

@Composable
fun LiveClassesScreen(
    currentUserId: String,
    liveClasses: List<LiveClass>,
    onJoinMeet: (LiveClass) -> Unit,
    onReminderToggled: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val reminderIds = remember { mutableStateMapOf<String, Boolean>() }

    val upcoming = remember(liveClasses) {
        liveClasses.filter { it.status == "upcoming" || it.status == "rescheduled" }
    }
    val ongoing = remember(liveClasses) {
        liveClasses.filter { it.status == "ongoing" }
    }
    val completed = remember(liveClasses) {
        liveClasses.filter { it.status == "completed" || it.status == "cancelled" }
    }

    val displayed = when (selectedTab) {
        0 -> upcoming
        1 -> ongoing
        else -> completed
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PureWhite,
            contentColor = DeepForestGreen,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = DeepForestGreen
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("tab_live_upcoming"),
                text = { Text("${strings.tabUpcoming} (${upcoming.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_live_ongoing"),
                text = { Text("${strings.tabOngoing} (${ongoing.size})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.testTag("tab_live_completed"),
                text = { Text("${strings.tabCompleted} (${completed.size})") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayed.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.VideoCall,
                        title = strings.liveClasses,
                        subtitle = strings.noLiveClasses
                    )
                }
            } else {
                items(displayed, key = { it.id }) { session ->
                    val isAuthorized = currentUserId in session.authorizedStudentUids
                    val isAttended = currentUserId in session.attendeeUids
                    val reminderOn = reminderIds[session.id] == true
                    LiveClassSessionCard(
                        session = session,
                        isAuthorized = isAuthorized,
                        isAttended = isAttended,
                        reminderOn = reminderOn,
                        onToggleReminder = {
                            val next = !reminderOn
                            reminderIds[session.id] = next
                            onReminderToggled(
                                if (next) "Reminder enabled for ${session.title}" else "Reminder muted for ${session.title}"
                            )
                        },
                        onJoinMeet = { onJoinMeet(session) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveClassSessionCard(
    session: LiveClass,
    isAuthorized: Boolean,
    isAttended: Boolean,
    reminderOn: Boolean,
    onToggleReminder: () -> Unit,
    onJoinMeet: () -> Unit
) {
    val strings = LocalAppStrings.current
    val countdownLabel = remember(session.scheduledAtMillis, session.status) {
        if (session.status != "upcoming" || session.scheduledAtMillis <= 0L) null
        else {
            val diffMinutes = (session.scheduledAtMillis - System.currentTimeMillis()) / 60_000L
            when {
                diffMinutes <= 0L -> "Starting shortly"
                diffMinutes < 60L -> "Starts in ${diffMinutes}m"
                diffMinutes < 1440L -> "Starts in ${diffMinutes / 60}h ${diffMinutes % 60}m"
                else -> "In ${abs(diffMinutes / 1440)} day(s)"
            }
        }
    }

    ParchmentCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (session.status == "ongoing") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingLiveDot()
                    Spacer(Modifier.width(6.dp))
                    Text(strings.liveNow, style = MaterialTheme.typography.labelMedium, color = SoftEmerald, fontWeight = FontWeight.Bold)
                }
            } else {
                StatusPill(
                    text = countdownLabel ?: session.status.replaceFirstChar { it.uppercaseChar() },
                    containerColor = when (session.status) {
                        "rescheduled", "cancelled" -> StatusWarningBg
                        "completed" -> SecondaryParchment
                        else -> EmeraldSoftTint
                    },
                    contentColor = when (session.status) {
                        "rescheduled", "cancelled" -> StatusWarningText
                        else -> DeepForestGreen
                    }
                )
            }

            if (session.status == "upcoming" || session.status == "rescheduled") {
                IconButton(onClick = onToggleReminder) {
                    Icon(
                        imageVector = if (reminderOn) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Toggle class reminder",
                        tint = if (reminderOn) SoftEmerald else TextForestMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(session.title, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
        if (session.courseTitle.isNotBlank()) {
            Text(session.courseTitle, style = MaterialTheme.typography.labelMedium, color = SoftEmerald)
        }
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(session.teacherName, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("${session.scheduledLabel} • ${session.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
        }

        if (session.updateNotice.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StatusWarningBg)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = StatusWarningText, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(session.updateNotice, style = MaterialTheme.typography.bodySmall, color = StatusWarningText)
            }
        }

        if (isAttended) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.attendanceMarked, style = MaterialTheme.typography.labelMedium, color = SoftEmerald, fontWeight = FontWeight.SemiBold)
            }
        }

        if (isAuthorized && session.meetLink.isNotBlank() && session.status != "completed" && session.status != "cancelled") {
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onJoinMeet,
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("join_meet_btn_${session.id}")
            ) {
                Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.joinGoogleMeet)
            }
        } else if (!isAuthorized && session.status != "completed") {
            Spacer(Modifier.height(10.dp))
            StatusPill(
                text = "Restricted to enrolled students",
                containerColor = HeritageGoldSoft,
                contentColor = HeritageGoldDark
            )
        }
    }
}
