package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ExternalIntents
import com.example.data.model.Enrollment
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted

@Composable
fun LiveClassesScreen(
    currentUserId: String,
    userGender: String = "",
    assignedGroupIds: List<String> = emptyList(),
    myGroups: List<HalaqahGroup> = emptyList(),
    liveClasses: List<LiveClass>,
    enrollments: List<Enrollment> = emptyList(),
    isStaff: Boolean = false,
    onJoinAudioRoom: (LiveClass) -> Unit,
    onOpenCourses: () -> Unit = {},
    onReminderToggled: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedStatus by remember { mutableStateOf("all") }
    var selectedAccess by remember { mutableStateOf("all") } // all, public, private
    var selectedGender by remember { mutableStateOf("All") } // All, Male, Female
    var remindedIds by remember { mutableStateOf(setOf<String>()) }

    val activeEnrollments = remember(enrollments) {
        enrollments.filter { it.status != "cancelled" }
    }

    val myGroupIds = remember(myGroups) { myGroups.map { it.id }.toSet() }
    val myGroupCodes = remember(myGroups) {
        myGroups.mapNotNull { it.groupCode.trim().uppercase().takeIf(String::isNotBlank) }.toSet()
    }
    val assignedUpper = remember(assignedGroupIds) {
        assignedGroupIds.map { it.trim().uppercase() }.filter(String::isNotBlank).toSet()
    }

    val visibleLiveClasses = remember(liveClasses, isStaff, userGender, assignedUpper, myGroupIds, myGroupCodes, currentUserId, activeEnrollments) {
        liveClasses.filter { lc ->
            if (isStaff || lc.isPublic) {
                true
            } else {
                val genderMatches = lc.gender.isBlank() ||
                    lc.gender.equals("All", ignoreCase = true) ||
                    (userGender.isNotBlank() && lc.gender.equals(userGender, ignoreCase = true))

                val hasGroupTarget = lc.groupId.isNotBlank() || lc.groupCode.isNotBlank()
                val groupMatches = if (hasGroupTarget) {
                    (lc.groupId.isNotBlank() && (lc.groupId in myGroupIds || lc.groupId.uppercase() in assignedUpper)) ||
                        (lc.groupCode.isNotBlank() && (lc.groupCode.uppercase() in myGroupCodes || lc.groupCode.uppercase() in assignedUpper))
                } else {
                    activeEnrollments.any { enr ->
                        (lc.courseId.isNotBlank() && enr.courseId == lc.courseId) ||
                            (lc.courseTitle.isNotBlank() && enr.courseTitle.equals(lc.courseTitle, ignoreCase = true))
                    }
                }
                genderMatches && groupMatches
            }
        }
    }

    val filtered = remember(visibleLiveClasses, selectedStatus, selectedAccess, selectedGender) {
        visibleLiveClasses.filter { lc ->
            val statusOk = selectedStatus == "all" || lc.status.equals(selectedStatus, true)
            val accessOk = when (selectedAccess) {
                "public" -> lc.isPublic
                "private" -> !lc.isPublic
                else -> true
            }
            val genderOk = selectedGender == "All" ||
                lc.gender.equals(selectedGender, ignoreCase = true) ||
                (lc.isPublic && (lc.gender.equals("All", ignoreCase = true) || lc.gender.isBlank()))
            statusOk && accessOk && genderOk
        }
    }

    val smokedChipColors = FilterChipDefaults.filterChipColors(
        containerColor = SmokedGlassPillFill,
        labelColor = CreamBeige,
        selectedContainerColor = CreamBeige,
        selectedLabelColor = DarkEmerald
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ParchmentCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.liveClasses, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Google Meet connected to ${ExternalIntents.OFFICIAL_MEET_ACCOUNT} • Public meetings open to all; Private meetings require course enrollment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnGlassInkMuted
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to "All", "ongoing" to "Live", "upcoming" to "Upcoming", "completed" to "Done").forEach { (key, label) ->
                            FilterChip(
                                selected = selectedStatus == key,
                                onClick = { selectedStatus = key },
                                label = { Text(label) },
                                colors = smokedChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedStatus == key,
                                    borderColor = com.example.ui.theme.GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to "All Access", "public" to "Public", "private" to "Private (Enrolled)").forEach { (key, label) ->
                            FilterChip(
                                selected = selectedAccess == key,
                                onClick = { selectedAccess = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = smokedChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedAccess == key,
                                    borderColor = com.example.ui.theme.GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Section:", style = MaterialTheme.typography.labelMedium, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        listOf("All", "Male", "Female").forEach { option ->
                            FilterChip(
                                selected = selectedGender == option,
                                onClick = { selectedGender = option },
                                modifier = Modifier.testTag("live_gender_filter_${option.lowercase()}"),
                                label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                                colors = smokedChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedGender == option,
                                    borderColor = com.example.ui.theme.GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                )
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.VideoCall,
                        title = "No live classes scheduled",
                        subtitle = "Public sessions and private meetings for your enrolled courses will appear here with automatic attendance tracking."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { liveClass ->
                    val attended = currentUserId in liveClass.attendeeUids
                    val isReminded = liveClass.id in remindedIds
                    val canJoinMeeting = true
                    LiveAudioClassCard(
                        liveClass = liveClass,
                        attended = attended,
                        isReminded = isReminded,
                        canJoin = canJoinMeeting,
                        onJoinAudioRoom = { onJoinAudioRoom(liveClass) },
                        onEnrollToJoin = onOpenCourses,
                        onToggleReminder = {
                            remindedIds = if (isReminded) remindedIds - liveClass.id else remindedIds + liveClass.id
                            onReminderToggled(
                                if (!isReminded) "Reminder enabled for ${liveClass.title}" else "Reminder removed"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LiveAudioClassCard(
    liveClass: LiveClass,
    attended: Boolean,
    isReminded: Boolean,
    canJoin: Boolean = true,
    onJoinAudioRoom: () -> Unit,
    onEnrollToJoin: () -> Unit = {},
    onToggleReminder: () -> Unit
) {
    val strings = LocalAppStrings.current
    val (pillBg, pillFg) = when (liveClass.status.lowercase()) {
        "ongoing" -> CreamBeige to DarkEmerald
        "rescheduled" -> StatusWarningBg to StatusWarningText
        "cancelled" -> StatusErrorBg to StatusErrorText
        "completed" -> SmokedGlassPillFill to OnGlassInkMuted
        else -> HeritageGoldSoft to CreamBeige
    }

    ParchmentCard(modifier = Modifier.testTag("live_class_card_${liveClass.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(liveClass.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Text(liveClass.courseTitle, style = MaterialTheme.typography.labelMedium, color = CreamBeige)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusPill(text = liveClass.status.uppercase(), containerColor = pillBg, contentColor = pillFg)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = if (liveClass.isPublic) "PUBLIC" else "PRIVATE",
                containerColor = if (liveClass.isPublic) EmeraldSoftTint else HeritageGoldSoft,
                contentColor = if (liveClass.isPublic) SoftEmerald else HeritageGold
            )
            val genderTagLabel = when {
                liveClass.gender.equals("Male", ignoreCase = true) -> "MALE"
                liveClass.gender.equals("Female", ignoreCase = true) -> "FEMALE"
                else -> "MALE & FEMALE"
            }
            StatusPill(
                text = genderTagLabel,
                containerColor = SmokedGlassPillFill,
                contentColor = CreamBeige
            )
            if (!liveClass.isPublic && liveClass.groupCode.isNotBlank()) {
                StatusPill(
                    text = "ID: ${liveClass.groupCode}",
                    containerColor = SmokedGlassPillFill,
                    contentColor = CreamBeige
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = OnGlassInkMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(liveClass.teacherName, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = OnGlassInkMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${liveClass.scheduledLabel} • ${liveClass.durationMinutes}m", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = if (liveClass.isPublic) Icons.Rounded.Public else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (liveClass.isPublic) SoftEmerald else HeritageGold,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (liveClass.isPublic) {
                    "Public Meeting — Open for all signed-in learners"
                } else if (canJoin) {
                    "Private Meeting — Unlocked via your enrollment"
                } else {
                    "Private Meeting — Enroll in ${liveClass.courseTitle.ifBlank { "this course" }} to join"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (liveClass.isPublic || canJoin) SoftEmerald else HeritageGold,
                fontWeight = FontWeight.Medium
            )
        }
        if (liveClass.updateNotice.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(liveClass.updateNotice, style = MaterialTheme.typography.bodySmall, color = HeritageGold)
        }
        if (attended) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Auto-Attendance logged (${liveClass.attendeeUids.size} attended)", style = MaterialTheme.typography.labelMedium, color = SoftEmerald, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (canJoin) {
                Button(
                    onClick = onJoinAudioRoom,
                    enabled = liveClass.status != "cancelled",
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("join_meet_btn_${liveClass.id}")
                ) {
                    Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.joinGoogleMeet, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onEnrollToJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("enroll_to_join_btn_${liveClass.id}")
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enroll to Join Private", fontWeight = FontWeight.Bold)
                }
            }
            OutlinedButton(
                onClick = onToggleReminder,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Reminder",
                    tint = if (isReminded) CreamBeige else OnGlassInkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
