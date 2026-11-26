package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.TextForestMuted

@Composable
fun GroupsScreen(
    currentUserId: String,
    myGroups: List<HalaqahGroup>,
    publicGroups: List<HalaqahGroup>,
    liveClasses: List<LiveClass>,
    onJoinGroup: (HalaqahGroup) -> Unit,
    onLeaveGroup: (HalaqahGroup) -> Unit,
    onJoinGroupLiveClass: (LiveClass) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroupId by remember { mutableStateOf<String?>(null) }

    val allAccessibleGroups = remember(myGroups, publicGroups) {
        (myGroups + publicGroups).distinctBy { it.id }
    }
    val openedGroup = allAccessibleGroups.firstOrNull { it.id == selectedGroupId }

    if (openedGroup != null) {
        BackHandler { selectedGroupId = null }
        GroupDetailView(
            group = openedGroup,
            isMember = currentUserId in openedGroup.memberUids,
            groupLiveClass = liveClasses.firstOrNull { it.groupId == openedGroup.id || it.id == openedGroup.liveClassId },
            onBack = { selectedGroupId = null },
            onJoin = { onJoinGroup(openedGroup) },
            onLeave = { onLeaveGroup(openedGroup) },
            onJoinLive = onJoinGroupLiveClass
        )
        return
    }

    val displayed = remember(selectedTab, myGroups, publicGroups, searchQuery) {
        val base = if (selectedTab == 0) myGroups else publicGroups
        if (searchQuery.isBlank()) base
        else base.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.teacherName.contains(searchQuery, ignoreCase = true) ||
                it.courseFocus.contains(searchQuery, ignoreCase = true) ||
                it.language.contains(searchQuery, ignoreCase = true)
        }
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
                modifier = Modifier.testTag("tab_my_groups"),
                text = { Text("${strings.tabMyGroups} (${myGroups.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_discover_groups"),
                text = { Text("${strings.tabDiscoverGroups} (${publicGroups.size})") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InstantSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = strings.searchPlaceholder,
                    testTag = "groups_search_bar"
                )
            }

            if (displayed.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Groups,
                        title = if (selectedTab == 0) strings.tabMyGroups else strings.tabDiscoverGroups,
                        subtitle = if (selectedTab == 0) {
                            "You haven't joined any Halaqah circle yet. Explore public groups or enroll in a course to be allocated to a private group."
                        } else {
                            "No public groups match your search right now."
                        },
                        actionLabel = if (selectedTab == 0) strings.tabDiscoverGroups else null,
                        onAction = if (selectedTab == 0) ({ selectedTab = 1 }) else null
                    )
                }
            } else {
                items(displayed, key = { it.id }) { group ->
                    val isMember = currentUserId in group.memberUids
                    GroupCard(
                        group = group,
                        isMember = isMember,
                        onView = { selectedGroupId = group.id },
                        onJoin = { onJoinGroup(group) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupCard(
    group: HalaqahGroup,
    isMember: Boolean,
    onView: () -> Unit,
    onJoin: () -> Unit
) {
    val strings = LocalAppStrings.current
    ParchmentCard(onClick = onView) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (group.arabicName.isNotBlank()) {
                    Text(
                        text = group.arabicName,
                        fontFamily = AmiriArabic,
                        fontSize = 18.sp,
                        color = SoftEmerald
                    )
                }
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            StatusPill(
                text = if (group.publicGroup) group.level else "Private",
                containerColor = if (group.publicGroup) EmeraldSoftTint else HeritageGoldSoft,
                contentColor = if (group.publicGroup) DeepForestGreen else HeritageGoldDark
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(name = group.teacherName, photoUrl = "", size = 34.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = group.teacherName,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen
                )
                Text(
                    text = group.courseFocus,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextForestMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(group.language, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("${group.memberCount}/${group.maxMembers}", style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
            }
        }
        if (group.schedule.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(group.schedule, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isMember && group.publicGroup) {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.joinGroup)
                }
            }
            OutlinedButton(
                onClick = onView,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(strings.viewGroup, color = DeepForestGreen)
            }
        }
    }
}

@Composable
private fun GroupDetailView(
    group: HalaqahGroup,
    isMember: Boolean,
    groupLiveClass: LiveClass?,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onJoinLive: (LiveClass) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepForestGreen)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.name, style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    if (group.arabicName.isNotBlank()) {
                        Text(group.arabicName, fontFamily = AmiriArabic, fontSize = 18.sp, color = SoftEmerald)
                    }
                }
                if (!group.publicGroup) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Private group", tint = HeritageGoldDark)
                }
            }
        }

        // Teacher Profile Card
        item {
            ParchmentCard {
                Text(strings.teacherProfile, style = MaterialTheme.typography.labelLarge, color = SoftEmerald)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(name = group.teacherName, photoUrl = "", size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(group.teacherName, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        Text(group.teacherBio.ifBlank { group.courseFocus }, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    }
                }
            }
        }

        // Schedule & Group Progress
        item {
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.groupProgress, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                    Text("${group.progressPercent}%", style = MaterialTheme.typography.titleSmall, color = SoftEmerald, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (group.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SoftEmerald,
                    trackColor = SecondaryParchment
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.classSchedule}: ${group.schedule.ifBlank { "Weekly" }}", style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.School, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${group.courseFocus} • ${group.language} • ${group.level}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.members}: ${group.memberCount} / ${group.maxMembers}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
            }
        }

        // Group Live Class Access
        if (groupLiveClass != null && isMember) {
            item {
                ParchmentCard(containerColor = EmeraldSoftTint) {
                    Text(strings.liveClasses, style = MaterialTheme.typography.labelLarge, color = DeepForestGreen)
                    Spacer(Modifier.height(4.dp))
                    Text(groupLiveClass.title, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text(groupLiveClass.scheduledLabel, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onJoinLive(groupLiveClass) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.joinGoogleMeet)
                    }
                }
            }
        }

        // Announcements & Class Updates
        item {
            ParchmentCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = DeepForestGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.announcements, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                }
                if (group.latestUpdate.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = group.latestUpdate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepForestGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SecondaryParchment)
                            .padding(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (group.announcements.isEmpty()) {
                    Text(strings.emptyGeneric, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                } else {
                    group.announcements.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextForestMuted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Join / Leave Button
        if (group.publicGroup) {
            item {
                if (isMember) {
                    OutlinedButton(
                        onClick = onLeave,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.leaveGroup, color = DeepForestGreen)
                    }
                } else {
                    Button(
                        onClick = onJoin,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.joinGroup)
                    }
                }
            }
        }
    }
}
