package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipAnchor
import com.example.ui.components.GlassTooltipPlacement
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ExternalIntents
import com.example.core.VoiceNoteManager
import com.example.data.model.Enrollment
import com.example.data.model.GroupMessage
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassBentoCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import java.io.ByteArrayOutputStream
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.TextForestMuted
import com.example.ui.theme.WarmParchment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GroupsScreen(
    currentUserId: String,
    userGender: String = "",
    assignedGroupIds: List<String> = emptyList(),
    myGroups: List<HalaqahGroup>,
    publicGroups: List<HalaqahGroup>,
    liveClasses: List<LiveClass>,
    enrollments: List<Enrollment> = emptyList(),
    canManageMembers: Boolean = false,
    allUsers: List<UserProfile> = emptyList(),
    observeGroupMessages: (String) -> Flow<List<GroupMessage>>,
    onSendTextMessage: (groupId: String, text: String) -> Unit,
    onSendVoiceMessage: (groupId: String, audioBase64: String, durationSeconds: Long) -> Unit,
    onDeleteGroupMessage: (groupId: String, messageId: String) -> Unit,
    onJoinGroup: (HalaqahGroup) -> Unit,
    onLeaveGroup: (HalaqahGroup) -> Unit,
    onJoinGroupLiveClass: (LiveClass) -> Unit,
    onOpenCourses: () -> Unit = {},
    onAddMemberToGroup: ((HalaqahGroup, String, String) -> Unit)? = null,
    onAddAllMembersToGroup: ((HalaqahGroup) -> Unit)? = null,
    onRemoveMemberFromGroup: ((HalaqahGroup, String, String) -> Unit)? = null,
    onUpdateGroupProfile: ((groupId: String, name: String, arabicName: String, description: String, courseFocus: String, schedule: String, publicGroup: Boolean, avatarBase64: String, gender: String) -> Unit)? = null,
    onGroupChatOpenChanged: (Boolean) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var genderFilter by remember { mutableStateOf("All") } // All, Male, Female
    var selectedGroupId by remember { mutableStateOf<String?>(null) }

    val assignedUpper = remember(assignedGroupIds) {
        assignedGroupIds.map { it.trim().uppercase() }.filter(String::isNotBlank).toSet()
    }

    fun matchesStudentGender(targetGender: String): Boolean =
        targetGender.isBlank() ||
            targetGender.equals("All", ignoreCase = true) ||
            (userGender.isNotBlank() && targetGender.equals(userGender, ignoreCase = true))

    // Strict Student Access: Students only see Groups matching BOTH their Gender and assigned Group ID(s)/membership.
    val visibleMyGroups = remember(myGroups, publicGroups, canManageMembers, userGender, assignedUpper, currentUserId) {
        if (canManageMembers) {
            myGroups
        } else {
            val combined = (myGroups + publicGroups).distinctBy { it.id }
            combined.filter { g ->
                val isAssignedOrMember = currentUserId in g.memberUids ||
                    g.id in assignedGroupIds ||
                    g.id.uppercase() in assignedUpper ||
                    (g.groupCode.isNotBlank() && g.groupCode.uppercase() in assignedUpper)
                isAssignedOrMember && matchesStudentGender(g.gender)
            }
        }
    }

    val visiblePublicGroups = remember(publicGroups, canManageMembers, userGender) {
        if (canManageMembers) publicGroups
        else publicGroups.filter { g -> g.publicGroup && matchesStudentGender(g.gender) }
    }

    val myGroupIds = remember(visibleMyGroups) { visibleMyGroups.map { it.id }.toSet() }
    val myGroupCodes = remember(visibleMyGroups) {
        visibleMyGroups.mapNotNull { it.groupCode.trim().uppercase().takeIf(String::isNotBlank) }.toSet()
    }
    val activeEnrollments = remember(enrollments) { enrollments.filter { it.status != "cancelled" } }

    // Public meetings open to all; Private meetings strictly filtered by Group ID + Gender for students.
    val visibleLiveClasses = remember(liveClasses, canManageMembers, userGender, assignedUpper, myGroupIds, myGroupCodes, activeEnrollments) {
        liveClasses.filter { lc ->
            if (canManageMembers || lc.isPublic) {
                true
            } else {
                val genderOk = matchesStudentGender(lc.gender)
                val hasGroupTarget = lc.groupId.isNotBlank() || lc.groupCode.isNotBlank()
                val groupOk = if (hasGroupTarget) {
                    (lc.groupId.isNotBlank() && (lc.groupId in myGroupIds || lc.groupId.uppercase() in assignedUpper)) ||
                        (lc.groupCode.isNotBlank() && (lc.groupCode.uppercase() in myGroupCodes || lc.groupCode.uppercase() in assignedUpper))
                } else {
                    activeEnrollments.any { enr ->
                        (lc.courseId.isNotBlank() && enr.courseId == lc.courseId) ||
                            (lc.courseTitle.isNotBlank() && enr.courseTitle.equals(lc.courseTitle, ignoreCase = true))
                    }
                }
                genderOk && groupOk
            }
        }
    }

    val allAccessibleGroups = remember(visibleMyGroups, visiblePublicGroups) {
        (visibleMyGroups + visiblePublicGroups).distinctBy { it.id }
    }
    val openedGroup = allAccessibleGroups.firstOrNull { it.id == selectedGroupId }

    LaunchedEffect(openedGroup != null) {
        onGroupChatOpenChanged(openedGroup != null)
    }
    DisposableEffect(Unit) {
        onDispose { onGroupChatOpenChanged(false) }
    }

    if (openedGroup != null) {
        BackHandler { selectedGroupId = null }
        WhatsAppGroupChatRoom(
            group = openedGroup,
            currentUserId = currentUserId,
            isMember = currentUserId in openedGroup.memberUids,
            groupLiveClass = visibleLiveClasses.firstOrNull { it.groupId == openedGroup.id || it.id == openedGroup.liveClassId },
            canManageMembers = canManageMembers,
            allUsers = allUsers,
            messagesFlow = remember(openedGroup.id) { observeGroupMessages(openedGroup.id) },
            onBack = { selectedGroupId = null },
            onSendText = { txt -> onSendTextMessage(openedGroup.id, txt) },
            onSendVoice = { b64, dur -> onSendVoiceMessage(openedGroup.id, b64, dur) },
            onDeleteMessage = { msgId -> onDeleteGroupMessage(openedGroup.id, msgId) },
            onJoin = { onJoinGroup(openedGroup) },
            onExitGroup = {
                onLeaveGroup(openedGroup)
                selectedGroupId = null
            },
            onJoinLive = onJoinGroupLiveClass,
            onAddMember = onAddMemberToGroup,
            onAddAllMembers = onAddAllMembersToGroup,
            onRemoveMember = onRemoveMemberFromGroup,
            onUpdateGroupProfile = onUpdateGroupProfile
        )
        return
    }

    val displayed = remember(selectedTab, visibleMyGroups, visiblePublicGroups, searchQuery, genderFilter) {
        val base = (if (selectedTab == 0) visibleMyGroups else visiblePublicGroups).filter { g ->
            genderFilter == "All" || g.gender.equals(genderFilter, ignoreCase = true)
        }
        if (searchQuery.isBlank()) base
        else base.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.groupCode.contains(searchQuery, ignoreCase = true) ||
                it.teacherName.contains(searchQuery, ignoreCase = true) ||
                it.courseFocus.contains(searchQuery, ignoreCase = true) ||
                it.language.contains(searchQuery, ignoreCase = true) ||
                it.gender.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InstantSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchPlaceholder,
                testTag = "groups_search_bar"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("tab_my_groups"),
                    shape = RoundedCornerShape(50),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTab == 0,
                        borderColor = CreamBeige.copy(alpha = 0.34f),
                        selectedBorderColor = CreamBeige
                    ),
                    label = { Text("Groups (${visibleMyGroups.size})", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CreamBeige,
                        selectedLabelColor = DarkEmerald,
                        containerColor = DarkEmerald.copy(alpha = 0.42f),
                        labelColor = CreamBeige
                    )
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("tab_discover_groups"),
                    shape = RoundedCornerShape(50),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTab == 1,
                        borderColor = CreamBeige.copy(alpha = 0.34f),
                        selectedBorderColor = CreamBeige
                    ),
                    label = { Text("${strings.tabDiscoverGroups} (${visiblePublicGroups.size})", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CreamBeige,
                        selectedLabelColor = DarkEmerald,
                        containerColor = DarkEmerald.copy(alpha = 0.42f),
                        labelColor = CreamBeige
                    )
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("tab_live_audio_rooms"),
                    shape = RoundedCornerShape(50),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTab == 2,
                        borderColor = CreamBeige.copy(alpha = 0.34f),
                        selectedBorderColor = CreamBeige
                    ),
                    label = { Text("Live (${visibleLiveClasses.size})", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CreamBeige,
                        selectedLabelColor = DarkEmerald,
                        containerColor = DarkEmerald.copy(alpha = 0.42f),
                        labelColor = CreamBeige
                    )
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DarkEmerald.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = "Section",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                listOf("All", "Male", "Female").forEach { option ->
                    FilterChip(
                        selected = genderFilter == option,
                        onClick = { genderFilter = option },
                        modifier = Modifier.testTag("groups_gender_filter_${option.lowercase()}"),
                        shape = RoundedCornerShape(50),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = genderFilter == option,
                            borderColor = GlassBorderCream,
                            selectedBorderColor = CreamBeige
                        ),
                        label = { Text(option, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CreamBeige,
                            selectedLabelColor = DarkEmerald,
                            containerColor = SmokedGlassPillFill,
                            labelColor = CreamBeige
                        )
                    )
                }
            }
        }

        if (selectedTab == 2) {
            val filteredLive = remember(visibleLiveClasses, searchQuery, genderFilter) {
                val genderFiltered = visibleLiveClasses.filter { lc ->
                    genderFilter == "All" || lc.gender.equals(genderFilter, ignoreCase = true)
                }
                if (searchQuery.isBlank()) genderFiltered
                else genderFiltered.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                        it.teacherName.contains(searchQuery, ignoreCase = true) ||
                        it.courseTitle.contains(searchQuery, ignoreCase = true) ||
                        it.groupCode.contains(searchQuery, ignoreCase = true) ||
                        it.gender.contains(searchQuery, ignoreCase = true)
                }
            }
            if (filteredLive.isEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
                ) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Mic,
                            title = strings.noLiveClasses,
                            subtitle = "Public sessions and private meetings matching your assigned Group ID & Gender will appear here."
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredLive, key = { it.id }) { lc ->
                        LiveAudioClassCard(
                            liveClass = lc,
                            attended = currentUserId in lc.attendeeUids,
                            isReminded = false,
                            canJoin = true,
                            onJoinAudioRoom = { onJoinGroupLiveClass(lc) },
                            onEnrollToJoin = onOpenCourses,
                            onToggleReminder = {}
                        )
                    }
                }
            }
        } else if (displayed.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
            ) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Groups,
                        title = if (selectedTab == 0) "No Class Groups Joined Yet" else strings.tabDiscoverGroups,
                        subtitle = if (selectedTab == 0) {
                            "Explore Discover groups or enroll in a course to join your class Halaqah group."
                        } else {
                            "No public class groups match your search right now."
                        },
                        actionLabel = if (selectedTab == 0) strings.tabDiscoverGroups else null,
                        onAction = if (selectedTab == 0) ({ selectedTab = 1 }) else null
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayed, key = { it.id }) { group ->
                    val isMember = currentUserId in group.memberUids
                    val isLive = liveClasses.any {
                        (it.groupId == group.id || it.id == group.liveClassId) && it.status == "ongoing"
                    }
                    GlassBentoCard(cornerRadius = 24.dp, contentPadding = 2.dp) {
                        WhatsAppGroupRow(
                            group = group,
                            isMember = isMember,
                            isLive = isLive,
                            onClick = { selectedGroupId = group.id },
                            onQuickJoin = { onJoinGroup(group) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppGroupRow(
    group: HalaqahGroup,
    isMember: Boolean,
    isLive: Boolean,
    onClick: () -> Unit,
    onQuickJoin: () -> Unit
) {
    val strings = LocalAppStrings.current
    val previewLine = group.latestUpdate.ifBlank {
        "${group.teacherName} • ${group.courseFocus}"
    }
    val shortSchedule = remember(group.schedule) {
        group.schedule.substringAfter("•", group.schedule).trim().ifBlank { group.level }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag("group_row_${group.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            GroupAvatarBadge(name = group.name, avatarBase64 = group.avatarBase64, size = 54.dp)
            if (isLive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(DarkEmerald)
                        .padding(2.dp)
                ) {
                    PulsingLiveDot()
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!group.publicGroup) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Private group",
                            tint = HeritageGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = shortSchedule,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLive) SoftEmerald else OnGlassInkMuted,
                    fontWeight = if (isLive) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (group.publicGroup) EmeraldSoftTint else HeritageGoldSoft,
                    border = BorderStroke(0.8.dp, GlassBorderCream)
                ) {
                    Text(
                        text = if (group.publicGroup) "PUBLIC" else "PRIVATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (group.publicGroup) SoftEmerald else HeritageGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                val genderTag = when {
                    group.gender.equals("Male", ignoreCase = true) -> "MALE"
                    group.gender.equals("Female", ignoreCase = true) -> "FEMALE"
                    else -> "MALE & FEMALE"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(0.8.dp, GlassBorderCream)
                ) {
                    Text(
                        text = genderTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (group.groupCode.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SmokedGlassPillFill,
                        border = BorderStroke(0.8.dp, GlassBorderCream)
                    ) {
                        Text(
                            text = group.groupCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassInkMuted,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = previewLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (!isMember && group.publicGroup) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CreamBeige,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onQuickJoin)
                    ) {
                        Text(
                            text = strings.joinGroup,
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkEmerald,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = SmokedGlassPillFill,
                        border = BorderStroke(0.8.dp, GlassBorderCream)
                    ) {
                        Text(
                            text = "${group.memberCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WhatsAppGroupChatRoom(
    group: HalaqahGroup,
    currentUserId: String,
    isMember: Boolean,
    groupLiveClass: LiveClass?,
    canManageMembers: Boolean,
    allUsers: List<UserProfile>,
    messagesFlow: Flow<List<GroupMessage>>,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendVoice: (String, Long) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onJoin: () -> Unit,
    onExitGroup: () -> Unit,
    onJoinLive: (LiveClass) -> Unit,
    onAddMember: ((HalaqahGroup, String, String) -> Unit)?,
    onAddAllMembers: ((HalaqahGroup) -> Unit)?,
    onRemoveMember: ((HalaqahGroup, String, String) -> Unit)?,
    onUpdateGroupProfile: ((groupId: String, name: String, arabicName: String, description: String, courseFocus: String, schedule: String, publicGroup: Boolean, avatarBase64: String, gender: String) -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val voiceManager = remember(context) { VoiceNoteManager(context.applicationContext) }
    val isRecording by voiceManager.isRecording.collectAsStateWithLifecycle()
    val playingMessageId by voiceManager.playingMessageId.collectAsStateWithLifecycle()

    var showGroupInfo by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showAdminExitWarningStep2 by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    val listState = rememberLazyListState()

    DisposableEffect(voiceManager) {
        onDispose { voiceManager.release() }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (true) {
                delay(1000L)
                recordingSeconds += 1
                if (recordingSeconds >= 28) {
                    voiceManager.stopRecording()
                        .onSuccess { note -> onSendVoice(note.audioBase64, note.durationSeconds) }
                        .onFailure { err -> Toast.makeText(context, err.localizedMessage ?: "Recording error", Toast.LENGTH_SHORT).show() }
                    break
                }
            }
        } else {
            recordingSeconds = 0
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && !showGroupInfo) {
            listState.animateScrollToItem(messages.size)
        }
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceManager.startRecording().onFailure { err ->
                Toast.makeText(context, err.localizedMessage ?: "Microphone unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission is needed to record voice messages.", Toast.LENGTH_SHORT).show()
        }
    }

    fun startVoiceNote() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            voiceManager.startRecording().onFailure { err ->
                Toast.makeText(context, err.localizedMessage ?: "Could not start recording", Toast.LENGTH_SHORT).show()
            }
        } else {
            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Step 1 Exit Confirmation (for Group Admins/staff, proceeds to Step 2 Privilege Warning modal)
    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = SmokedSheetSurface,
            title = { Text("Leave ${group.name}?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (canManageMembers) {
                        "Are you sure you want to leave this group? Because you hold Group Admin / Staff privileges, an extra confirmation is required."
                    } else {
                        "You will leave this Halaqah group and can rejoin public groups anytime."
                    },
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        if (canManageMembers) {
                            showAdminExitWarningStep2 = true
                        } else {
                            onExitGroup()
                        }
                    },
                    modifier = Modifier.testTag("exit_group_step1_confirm")
                ) {
                    Text(
                        text = if (canManageMembers) "Continue" else "Exit Group",
                        color = StatusErrorText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(strings.cancel, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // Step 2 Admin Privilege Warning Modal
    if (showAdminExitWarningStep2) {
        AlertDialog(
            onDismissRequest = { showAdminExitWarningStep2 = false },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Warning: Losing Admin Privileges",
                    color = StatusErrorText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "If you exit \"${group.name}\", you will lose your active Group Admin presence and member participation in this circle. Are you completely sure you want to confirm exit?",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdminExitWarningStep2 = false
                        onExitGroup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("exit_group_admin_final_confirm")
                ) {
                    Text("Confirm Exit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminExitWarningStep2 = false }) {
                    Text("Stay in Group", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
    ) {
        // Dark Emerald Top Chat Header Bar
        Surface(
            color = DarkEmerald,
            border = BorderStroke(1.dp, CreamBeige.copy(alpha = 0.14f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (showGroupInfo) showGroupInfo = false else onBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showGroupInfo = !showGroupInfo }
                        .padding(vertical = 2.dp)
                ) {
                    GroupAvatarBadge(name = group.name, avatarBase64 = group.avatarBase64, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${group.memberCount} ${strings.members} • Tap for group profile",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkCreamMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (groupLiveClass != null && (isMember || canManageMembers)) {
                    IconButton(onClick = { onJoinLive(groupLiveClass) }) {
                        Icon(Icons.Rounded.Mic, contentDescription = strings.joinGoogleMeet, tint = PureWhite)
                    }
                }
                IconButton(
                    onClick = { showGroupInfo = !showGroupInfo },
                    modifier = Modifier.testTag("group_info_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (showGroupInfo) Icons.Rounded.Close else Icons.Rounded.Info,
                        contentDescription = "Group Profile and Members",
                        tint = PureWhite
                    )
                }
            }
        }

        if (showGroupInfo) {
            GroupInfoAndMembersPanel(
                group = group,
                isMember = isMember,
                groupLiveClass = groupLiveClass,
                canManageMembers = canManageMembers,
                allUsers = allUsers,
                onJoin = onJoin,
                onRequestExit = { showExitConfirm = true },
                onJoinLive = onJoinLive,
                onAddMember = onAddMember,
                onAddAllMembers = onAddAllMembers,
                onRemoveMember = onRemoveMember,
                onUpdateGroupProfile = onUpdateGroupProfile
            )
            return
        }

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Pinned Teacher Update / Live Class Strip
            if (groupLiveClass != null && (isMember || canManageMembers)) {
                item(key = "live_banner") {
                    ParchmentCard(borderColor = GlassBorderCream) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Audio Class: ${groupLiveClass.title}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                Text("${groupLiveClass.scheduledLabel} • Mic & Auto-Attendance", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                            }
                            Button(
                                onClick = { onJoinLive(groupLiveClass) },
                                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Join", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (group.latestUpdate.isNotBlank()) {
                item(key = "pinned_announcement") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SmokedGlassTop,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${group.teacherName}: ${group.latestUpdate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (messages.isEmpty()) {
                item(key = "empty_chat") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ParchmentCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Assalamu Alaikum! Welcome to ${group.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Send a text message or tap the microphone to share a Qur'an recitation voice note.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderUid == currentUserId
                    val isPlayingVoice = playingMessageId == msg.id
                    GroupChatMessageBubble(
                        message = msg,
                        isMine = isMine,
                        canDelete = isMine || canManageMembers,
                        isPlayingVoice = isPlayingVoice,
                        onToggleVoicePlay = {
                            voiceManager.togglePlayback(msg.id, msg.audioBase64) { err ->
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDelete = { onDeleteMessage(msg.id) }
                    )
                }
            }
        }

        // Dark Glass Text & Voice Composer Bar
        if (isMember || canManageMembers) {
            Surface(
                color = SmokedSheetSurface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, GlassBorderCream),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isRecording) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { voiceManager.cancelRecording() },
                            modifier = Modifier.testTag("cancel_voice_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel recording", tint = StatusErrorText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PulsingLiveDot()
                            Text(
                                text = "Recording voice... 0:${recordingSeconds.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = CreamBeige,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    voiceManager.stopRecording()
                                        .onSuccess { note -> onSendVoice(note.audioBase64, note.durationSeconds) }
                                        .onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: "Voice note failed", Toast.LENGTH_SHORT).show()
                                        }
                                }
                                .testTag("send_voice_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send voice message", tint = DarkEmerald)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftText,
                            onValueChange = { draftText = it },
                            placeholder = { Text("Message ${group.name}...", color = OnGlassInkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("group_chat_input"),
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
                        var showComposerTip by remember { mutableStateOf(false) }
                        GlassTooltipAnchor(
                            tooltipId = "tooltip_group_composer_action",
                            title = if (draftText.isNotBlank()) "Send Class Message" else "Recitation Voice Note",
                            description = if (draftText.isNotBlank()) {
                                "Tap to send your message instantly to ${group.name}."
                            } else {
                                "Tap to record a Qur'an recitation voice note for your teacher and class."
                            },
                            icon = if (draftText.isNotBlank()) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                            placement = GlassTooltipPlacement.ABOVE,
                            alignment = GlassTooltipAlign.END,
                            forceVisible = showComposerTip,
                            autoDismissMillis = 4200L,
                            onDismissForced = { showComposerTip = false }
                        ) {
                            if (draftText.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = CreamBeige,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = {
                                                val clean = draftText.trim()
                                                if (clean.isNotEmpty()) {
                                                    onSendText(clean)
                                                    draftText = ""
                                                }
                                            },
                                            onLongClick = { showComposerTip = true }
                                        )
                                        .testTag("group_send_text_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = DarkEmerald)
                                    }
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = CreamBeige,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = { startVoiceNote() },
                                            onLongClick = { showComposerTip = true }
                                        )
                                        .testTag("group_record_voice_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Mic, contentDescription = "Record voice message", tint = DarkEmerald)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (group.publicGroup) {
            Surface(
                color = SmokedSheetSurface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, GlassBorderCream),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .height(48.dp)
                ) {
                    Text("${strings.joinGroup} to Message & Send Voice Notes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GroupChatMessageBubble(
    message: GroupMessage,
    isMine: Boolean,
    canDelete: Boolean,
    isPlayingVoice: Boolean,
    onToggleVoicePlay: () -> Unit,
    onDelete: () -> Unit
) {
    val timeLabel = remember(message.createdAt) {
        val millis = message.createdAt?.toDate()?.time
        if (millis != null) SimpleDateFormat("h:mm a", Locale.US).format(Date(millis)) else "Just now"
    }
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    }
    val bubblePrimaryInk = if (isMine) DarkEmerald else PureWhite
    val bubbleMutedInk = if (isMine) DarkEmerald.copy(alpha = 0.72f) else OnGlassInkMuted

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = bubbleShape,
            color = if (isMine) CreamBeige else SmokedGlassTop,
            border = if (isMine) null else BorderStroke(1.dp, GlassBorderCream),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(min = 120.dp, max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = if (isMine) "You" else message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isMine) DarkEmerald else CreamBeige,
                            fontWeight = FontWeight.Bold
                        )
                        if (message.senderRole != "student") {
                            Surface(color = if (isMine) DarkEmerald.copy(alpha = 0.14f) else HeritageGoldSoft, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = message.senderRole.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = if (isMine) DarkEmerald else HeritageGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete message",
                                tint = bubbleMutedInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (message.type == "voice") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isMine) DarkEmerald else CreamBeige,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleVoicePlay)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingVoice) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlayingVoice) "Pause voice note" else "Play voice note",
                                    tint = if (isMine) CreamBeige else DarkEmerald
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val bars = listOf(8, 16, 12, 20, 14, 18, 10, 16, 12, 18, 10, 14)
                                bars.forEach { h ->
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(h.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(if (isPlayingVoice) (if (isMine) DarkEmerald else CreamBeige) else bubblePrimaryInk.copy(alpha = 0.55f))
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (isPlayingVoice) "Playing • 0:${message.durationSeconds.toString().padStart(2, '0')}" else "Voice note • 0:${message.durationSeconds.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = bubbleMutedInk
                            )
                        }
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = bubblePrimaryInk
                    )
                }

                Spacer(Modifier.height(3.dp))
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = bubbleMutedInk,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun GroupInfoAndMembersPanel(
    group: HalaqahGroup,
    isMember: Boolean,
    groupLiveClass: LiveClass?,
    canManageMembers: Boolean,
    allUsers: List<UserProfile>,
    onJoin: () -> Unit,
    onRequestExit: () -> Unit,
    onJoinLive: (LiveClass) -> Unit,
    onAddMember: ((HalaqahGroup, String, String) -> Unit)?,
    onAddAllMembers: ((HalaqahGroup) -> Unit)?,
    onRemoveMember: ((HalaqahGroup, String, String) -> Unit)?,
    onUpdateGroupProfile: ((groupId: String, name: String, arabicName: String, description: String, courseFocus: String, schedule: String, publicGroup: Boolean, avatarBase64: String, gender: String) -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var memberEmailInput by remember { mutableStateOf("") }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    val userById = remember(allUsers) { allUsers.associateBy { it.userId } }
    val userByEmail = remember(allUsers) { allUsers.associateBy { it.email.lowercase() } }

    // Zero-permission Android Photo Picker for quick group profile avatar update
    val quickPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && onUpdateGroupProfile != null) {
            val encoded = encodeUriToGroupAvatarBase64(context, uri)
            if (encoded != null) {
                onUpdateGroupProfile(
                    group.id,
                    group.name,
                    group.arabicName,
                    group.description,
                    group.courseFocus,
                    group.schedule,
                    group.publicGroup,
                    encoded,
                    group.gender.ifBlank { "All" }
                )
            } else {
                Toast.makeText(context, "Could not process selected photo.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showEditProfileDialog && onUpdateGroupProfile != null) {
        EditGroupProfileDialog(
            group = group,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, arabicName, description, courseFocus, schedule, publicGroup, avatarBase64, gender ->
                onUpdateGroupProfile(group.id, name, arabicName, description, courseFocus, schedule, publicGroup, avatarBase64, gender)
                showEditProfileDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ParchmentCard(modifier = Modifier.testTag("group_profile_card")) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clickable(enabled = canManageMembers && onUpdateGroupProfile != null) {
                                quickPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("group_profile_avatar_box")
                    ) {
                        GroupAvatarBadge(
                            name = group.name,
                            avatarBase64 = group.avatarBase64,
                            size = 86.dp
                        )
                        if (canManageMembers && onUpdateGroupProfile != null) {
                            Surface(
                                shape = CircleShape,
                                color = CreamBeige,
                                border = BorderStroke(2.dp, DarkEmerald),
                                modifier = Modifier
                                    .size(30.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = "Change group photo",
                                        tint = DarkEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (group.arabicName.isNotBlank()) {
                        Text(group.arabicName, fontFamily = AmiriArabic, fontSize = 20.sp, color = CreamBeige)
                    }
                    Text(group.name, style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = if (group.publicGroup) "Public Group" else "Private Group",
                            containerColor = if (group.publicGroup) EmeraldSoftTint else HeritageGoldSoft,
                            contentColor = if (group.publicGroup) SoftEmerald else HeritageGold
                        )
                        if (group.groupCode.isNotBlank()) {
                            StatusPill(
                                text = "ID: ${group.groupCode}",
                                containerColor = SmokedGlassPillFill,
                                contentColor = CreamBeige
                            )
                        }
                        if (group.gender.isNotBlank() && !group.gender.equals("All", true)) {
                            StatusPill(
                                text = group.gender,
                                containerColor = EmeraldSoftTint,
                                contentColor = CreamBeige
                            )
                        }
                    }
                    if (group.description.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = group.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted
                        )
                    }
                    if (canManageMembers && onUpdateGroupProfile != null) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showEditProfileDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("edit_group_profile_btn")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Group Profile & Photo", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = SmokedGlassBorderBottom)
                Spacer(Modifier.height(10.dp))
                Text("${group.courseFocus} • ${group.language}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${group.teacherName} • ${group.schedule.ifBlank { "Weekly Halaqah" }}", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.groupProgress, style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    Text("${group.progressPercent}%", style = MaterialTheme.typography.labelMedium, color = CreamBeige, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (group.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                    color = CreamBeige,
                    trackColor = SmokedGlassPillFill
                )
            }
        }

        if (groupLiveClass != null && (isMember || canManageMembers)) {
            item {
                ParchmentCard(borderColor = GlassBorderCream) {
                    Text(groupLiveClass.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text(groupLiveClass.scheduledLabel, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onJoinLive(groupLiveClass) },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.joinGoogleMeet, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.addToGoogleCalendar(
                                    context = context,
                                    title = "AL MAQRA: ${groupLiveClass.title}",
                                    description = "Group: ${group.name}\nTeacher: ${group.teacherName}",
                                    meetLink = groupLiveClass.meetLink,
                                    startMillis = groupLiveClass.scheduledAtMillis,
                                    durationMinutes = groupLiveClass.durationMinutes
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.addToGoogleCalendar, tint = CreamBeige)
                        }
                    }
                }
            }
        }

        // Members Directory & Management
        if (group.publicGroup || (canManageMembers && onAddMember != null && onRemoveMember != null)) {
            item {
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Members (${group.memberCount})", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                        if (canManageMembers && onAddAllMembers != null && allUsers.isNotEmpty()) {
                            Button(
                                onClick = { onAddAllMembers(group) },
                                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("group_add_all_members_btn")
                            ) {
                                Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add All (${allUsers.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (canManageMembers && onAddMember != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = memberEmailInput,
                                onValueChange = { memberEmailInput = it },
                                label = { Text("Add member email", color = OnGlassInkMuted) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("group_add_member_email"),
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
                            Button(
                                onClick = {
                                    val cleanEmail = memberEmailInput.trim().lowercase()
                                    if (cleanEmail.isBlank()) return@Button
                                    val matched = allUsers.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
                                    onAddMember(group, matched?.userId.orEmpty(), cleanEmail)
                                    memberEmailInput = ""
                                },
                                enabled = memberEmailInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(52.dp).testTag("group_add_member_btn")
                            ) { Text("Add", fontWeight = FontWeight.Bold) }
                        }

                        val candidates = allUsers.filter { u ->
                            u.userId.isNotBlank() && u.userId !in group.memberUids && !group.memberEmails.any { it.equals(u.email, ignoreCase = true) }
                        }
                        if (candidates.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Quick add student:", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                            Spacer(Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(candidates.take(10), key = { it.userId }) { student ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onAddMember(group, student.userId, student.email) },
                                        label = { Text("+ ${student.displayName.ifBlank { student.email }.take(18)}", color = CreamBeige) },
                                        colors = FilterChipDefaults.filterChipColors(containerColor = SmokedGlassPillFill),
                                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = GlassBorderCream)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val memberRows = remember(group.memberUids, group.memberEmails, userById, userByEmail) {
                        val list = mutableListOf<Array<String>>()
                        val seenEmails = mutableSetOf<String>()
                        group.memberUids.forEach { uid ->
                            val u = userById[uid]
                            val mail = u?.email.orEmpty()
                            if (mail.isNotBlank()) seenEmails.add(mail.lowercase())
                            val phone = u?.whatsappNumber?.ifBlank { u.phone }.orEmpty()
                            val label = u?.displayName?.ifBlank { mail.ifBlank { uid.take(10) } } ?: uid.take(10)
                            list.add(arrayOf(uid, mail, label, phone))
                        }
                        group.memberEmails.forEach { email ->
                            if (email.lowercase() !in seenEmails) {
                                val u = userByEmail[email.lowercase()]
                                val phone = u?.whatsappNumber?.ifBlank { u.phone }.orEmpty()
                                val label = u?.displayName?.ifBlank { email } ?: email
                                list.add(arrayOf(u?.userId.orEmpty(), email, label, phone))
                            }
                        }
                        list
                    }

                    if (memberRows.isEmpty()) {
                        Text("No members added yet.", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    } else {
                        memberRows.forEach { row ->
                            val uid = row[0]
                            val email = row[1]
                            val displayLabel = row[2]
                            val memberPhone = row[3]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(displayLabel, style = MaterialTheme.typography.bodyMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                                    if (email.isNotBlank() && email != displayLabel) {
                                        Text(email, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                                    }
                                    if (memberPhone.isNotBlank()) {
                                        Text(
                                            text = "Phone / WhatsApp: $memberPhone",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CreamBeige,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (memberPhone.isNotBlank()) {
                                        IconButton(
                                            onClick = { ExternalIntents.dialPhoneNumber(context, memberPhone) },
                                            modifier = Modifier.size(48.dp).testTag("call_member_${uid.ifBlank { email }}")
                                        ) {
                                            Icon(Icons.Rounded.Phone, contentDescription = "Call $displayLabel", tint = CreamBeige, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                ExternalIntents.openWhatsApp(
                                                    context = context,
                                                    message = "Assalamu Alaikum $displayLabel! Reaching out from AL MAQRA (${group.name}).",
                                                    phoneNumber = memberPhone
                                                )
                                            },
                                            modifier = Modifier.size(48.dp).testTag("whatsapp_member_${uid.ifBlank { email }}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "WhatsApp $displayLabel", tint = SoftEmerald, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    if (canManageMembers && onRemoveMember != null) {
                                        IconButton(
                                            onClick = { onRemoveMember(group, uid, email) },
                                            modifier = Modifier.size(48.dp).testTag("remove_member_${uid.ifBlank { email }}")
                                        ) {
                                            Icon(Icons.Rounded.PersonRemove, contentDescription = "Remove member", tint = StatusErrorText, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = SmokedGlassBorderBottom)
                        }
                    }
                }
            }
        }

        // Universal Exit Group OR Join Group
        item {
            if (isMember) {
                OutlinedButton(
                    onClick = onRequestExit,
                    border = BorderStroke(1.2.dp, StatusErrorText),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("exit_group_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Exit Group", color = StatusErrorText, fontWeight = FontWeight.Bold)
                }
            } else if (group.publicGroup) {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.joinGroup, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GroupAvatarBadge(
    name: String,
    avatarBase64: String,
    size: Dp
) {
    val decodedBitmap = remember(avatarBase64) {
        if (avatarBase64.isBlank()) null
        else runCatching {
            val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = "$name group photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(SmokedGlassPillFill)
        )
    } else {
        UserAvatar(name = name, photoUrl = "", size = size)
    }
}

@Composable
private fun EditGroupProfileDialog(
    group: HalaqahGroup,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Boolean, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember(group.id) { mutableStateOf(group.name) }
    var arabicName by remember(group.id) { mutableStateOf(group.arabicName) }
    var description by remember(group.id) { mutableStateOf(group.description) }
    var courseFocus by remember(group.id) { mutableStateOf(group.courseFocus) }
    var schedule by remember(group.id) { mutableStateOf(group.schedule) }
    var publicGroup by remember(group.id) { mutableStateOf(group.publicGroup) }
    var avatarBase64 by remember(group.id) { mutableStateOf(group.avatarBase64) }
    var gender by remember(group.id) { mutableStateOf(group.gender.ifBlank { "All" }) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = encodeUriToGroupAvatarBase64(context, uri)
            if (encoded != null) {
                avatarBase64 = encoded
            } else {
                Toast.makeText(context, "Unable to read selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SmokedSheetSurface,
        title = { Text("Edit Group Profile", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GroupAvatarBadge(name = name.ifBlank { group.name }, avatarBase64 = avatarBase64, size = 60.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("pick_group_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Choose Photo", color = CreamBeige, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                        if (avatarBase64.isNotBlank()) {
                            TextButton(
                                onClick = { avatarBase64 = "" },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text("Remove Photo", color = StatusErrorText, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                val dialogFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CreamBeige,
                    unfocusedBorderColor = GlassBorderCream,
                    focusedContainerColor = SmokedSheetSurfaceElevated,
                    unfocusedContainerColor = SmokedGlassPillFill,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = CreamBeige,
                    unfocusedLabelColor = OnGlassInkMuted,
                    cursorColor = CreamBeige
                )
                OutlinedTextField(name, { name = it }, label = { Text("Group Name") }, singleLine = true, colors = dialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(arabicName, { arabicName = it }, label = { Text("Arabic Name (Optional)") }, singleLine = true, colors = dialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Group Description / Bio") }, minLines = 2, maxLines = 4, colors = dialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(courseFocus, { courseFocus = it }, label = { Text("Course Focus") }, singleLine = true, colors = dialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(schedule, { schedule = it }, label = { Text("Schedule") }, singleLine = true, colors = dialogFieldColors, modifier = Modifier.fillMaxWidth())
                Text("Gender Segregation", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Male", "Female").forEach { g ->
                        FilterChip(
                            selected = gender.equals(g, ignoreCase = true),
                            onClick = { gender = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = gender.equals(g, ignoreCase = true),
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (publicGroup) "Public (Discoverable)" else "Private (Invite Only)",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = publicGroup,
                        onCheckedChange = { publicGroup = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), arabicName.trim(), description.trim(), courseFocus.trim(), schedule.trim(), publicGroup, avatarBase64, gender)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                modifier = Modifier.testTag("save_group_profile_btn")
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = CreamBeige) }
        }
    )
}

private fun encodeUriToGroupAvatarBase64(context: Context, uri: Uri): String? = runCatching {
    val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
    val maxDim = 256
    val scale = minOf(maxDim.toFloat() / raw.width.coerceAtLeast(1), maxDim.toFloat() / raw.height.coerceAtLeast(1), 1f)
    val targetW = (raw.width * scale).toInt().coerceAtLeast(1)
    val targetH = (raw.height * scale).toInt().coerceAtLeast(1)
    val resized = if (scale < 1f) Bitmap.createScaledBitmap(raw, targetW, targetH, true) else raw
    val out = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 72, out)
    if (resized !== raw) resized.recycle()
    raw.recycle()
    val bytes = out.toByteArray()
    if (bytes.size > 160_000) return null
    Base64.encodeToString(bytes, Base64.NO_WRAP)
}.getOrNull()
