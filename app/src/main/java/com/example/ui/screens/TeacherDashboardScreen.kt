package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoCall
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.core.ExternalIntents
import com.example.data.model.LiveClass
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.viewmodel.AdminViewModel

private enum class TeacherTab(val title: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Rounded.Dashboard),
    GROUPS("My Groups", Icons.Rounded.Groups),
    LIVE_CLASSES("Live Classes", Icons.Rounded.VideoCall),
    ASSESSMENTS("Assessments", Icons.Rounded.Quiz)
}

@Composable
fun TeacherDashboardScreen(
    teacherProfile: UserProfile,
    adminViewModel: AdminViewModel,
    onJoinAudioRoom: (LiveClass) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val courses by adminViewModel.allCourses.collectAsStateWithLifecycle()
    val groups by adminViewModel.allGroups.collectAsStateWithLifecycle()
    val liveClasses by adminViewModel.allLiveClasses.collectAsStateWithLifecycle()
    val assessments by adminViewModel.allAssessments.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(TeacherTab.OVERVIEW) }

    val teacherEmail = teacherProfile.email.trim().lowercase()
    val teacherName = teacherProfile.displayName.ifBlank { teacherEmail.substringBefore("@").ifBlank { "Teacher" } }

    val myGroups = remember(groups, teacherEmail, teacherName) {
        val matched = groups.filter {
            (teacherEmail.isNotBlank() && it.teacherEmail.equals(teacherEmail, ignoreCase = true)) ||
                it.teacherName.contains(teacherName, ignoreCase = true)
        }
        if (matched.isNotEmpty()) matched else groups
    }

    val myClasses = remember(liveClasses, teacherEmail, teacherName) {
        val matched = liveClasses.filter {
            (teacherEmail.isNotBlank() && it.teacherEmail.equals(teacherEmail, ignoreCase = true)) ||
                it.teacherName.contains(teacherName, ignoreCase = true)
        }
        if (matched.isNotEmpty()) matched else liveClasses
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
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

    Column(modifier = Modifier.fillMaxSize()) {
        // Teacher Dashboard Top Bar (Dark Emerald Canopy)
        Surface(color = DarkEmerald, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                }
                Icon(Icons.Rounded.School, contentDescription = null, tint = CreamBeige)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Teacher Dashboard", style = MaterialTheme.typography.titleMedium, color = CreamBeige, fontWeight = FontWeight.Bold)
                    Text(teacherName, style = MaterialTheme.typography.labelSmall, color = OnDarkCreamMuted)
                }
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth().background(SmokedSheetSurface.copy(alpha = 0.88f)).padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TeacherTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    leadingIcon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(tab.title) },
                    modifier = Modifier.testTag("teacher_tab_${tab.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SmokedGlassPillFill,
                        labelColor = CreamBeige,
                        iconColor = CreamBeige,
                        selectedContainerColor = CreamBeige,
                        selectedLabelColor = DarkEmerald,
                        selectedLeadingIconColor = DarkEmerald
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = activeTab == tab,
                        borderColor = GlassBorderCream,
                        selectedBorderColor = CreamBeige
                    )
                )
            }
        }
        HorizontalDivider(color = GlassBorderCream)

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                TeacherTab.OVERVIEW -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TeacherKpiCard("My Groups", "${myGroups.size}", Modifier.weight(1f))
                                TeacherKpiCard("Live Classes", "${myClasses.size}", Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TeacherKpiCard("Students", "${users.size}", Modifier.weight(1f))
                                TeacherKpiCard("Assessments", "${assessments.size}", Modifier.weight(1f))
                            }
                        }
                        item {
                            ParchmentCard {
                                Text("Assigned Courses (${courses.size})", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                courses.take(6).forEach { c ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(c.title, style = MaterialTheme.typography.bodyMedium, color = PureWhite, fontWeight = FontWeight.Medium)
                                        StatusPill(c.level, EmeraldSoftTint, CreamBeige)
                                    }
                                    HorizontalDivider(color = SmokedGlassBorderBottom)
                                }
                            }
                        }
                    }
                }

                TeacherTab.GROUPS -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (myGroups.isEmpty()) {
                            item { EmptyStateCard(Icons.Rounded.Groups, "No groups assigned yet", "HOD or Admin can assign Halaqah groups to your email.") }
                        } else {
                            items(myGroups, key = { it.id }) { g ->
                                var announcementText by remember(g.id) { mutableStateOf("") }
                                ParchmentCard {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(g.name, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                            Text("${g.courseFocus} • ${g.memberCount} members • ${g.schedule}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                                            Spacer(Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (g.groupCode.isNotBlank()) {
                                                    StatusPill("ID: ${g.groupCode}", SmokedGlassPillFill, CreamBeige)
                                                }
                                                StatusPill(
                                                    text = g.gender.ifBlank { "All" },
                                                    containerColor = EmeraldSoftTint,
                                                    contentColor = CreamBeige
                                                )
                                            }
                                        }
                                        StatusPill("${g.progressPercent}%", EmeraldSoftTint, SoftEmerald)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = announcementText,
                                            onValueChange = { announcementText = it },
                                            label = { Text("Post group announcement") },
                                            singleLine = true,
                                            colors = fieldColors,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                if (announcementText.isNotBlank()) {
                                                    adminViewModel.postGroupAnnouncement(g, announcementText)
                                                    announcementText = ""
                                                }
                                            },
                                            enabled = announcementText.isNotBlank(),
                                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald)
                                        ) {
                                            Icon(Icons.Rounded.Campaign, contentDescription = "Post", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TeacherTab.LIVE_CLASSES -> {
                    var title by remember { mutableStateOf("") }
                    var courseTitle by remember { mutableStateOf(courses.firstOrNull()?.title ?: "Tajweed Basics") }
                    var timeLabel by remember { mutableStateOf("Today • 8:00 PM IST") }
                    var meetLink by remember { mutableStateOf("") }
                    var isPublic by remember { mutableStateOf(false) }
                    var selectedGender by remember { mutableStateOf("Male") }
                    var selectedGroupId by remember { mutableStateOf("") }
                    var groupCode by remember { mutableStateOf("") }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            ParchmentCard {
                                Text("Schedule Google Meet Class", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Connected to ${ExternalIntents.OFFICIAL_MEET_ACCOUNT} • Auto-Attendance, Join & Left Time.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(title, { title = it }, label = { Text("Class Title") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Course") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                                    OutlinedTextField(timeLabel, { timeLabel = it }, label = { Text("Date & Time") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = meetLink,
                                    onValueChange = { meetLink = it },
                                    label = { Text("Real Google Meet Link (${ExternalIntents.OFFICIAL_MEET_ACCOUNT})") },
                                    placeholder = { Text("https://meet.google.com/abc-defg-hij") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { ExternalIntents.launchCreateGoogleMeet(context, ExternalIntents.OFFICIAL_MEET_ACCOUNT) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("1. Create Real Meet", style = MaterialTheme.typography.labelMedium, maxLines = 1, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val clip = ExternalIntents.readClipboardText(context)
                                            val extracted = clip?.let { ExternalIntents.normalizeRealGoogleMeetLink(it) }.orEmpty()
                                            if (extracted.isNotBlank()) {
                                                meetLink = extracted
                                                Toast.makeText(context, "Real Google Meet link pasted!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Create a room in Google Meet, copy its link (xxx-xxxx-xxx), then tap Paste.", Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, GlassBorderCream),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(0.85f)
                                    ) {
                                        Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste Link", tint = CreamBeige, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("2. Paste Link", color = CreamBeige, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isPublic) "Public Meeting (Open to All)" else "Private Meeting (Enrolled Only)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (isPublic) "Anyone signed in can join." else "Only enrolled students can join.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnGlassInkMuted
                                        )
                                    }
                                    Switch(
                                        checked = isPublic,
                                        onCheckedChange = { isPublic = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DarkEmerald,
                                            checkedTrackColor = CreamBeige,
                                            uncheckedThumbColor = CreamBeige,
                                            uncheckedTrackColor = SmokedGlassPillFill,
                                            uncheckedBorderColor = GlassBorderCream
                                        )
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Meeting Gender Access", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Male", "Female", "All").forEach { option ->
                                        val isChosen = selectedGender.equals(option, ignoreCase = true)
                                        FilterChip(
                                            selected = isChosen,
                                            onClick = { selectedGender = option },
                                            label = { Text(option) },
                                            modifier = Modifier.testTag("teacher_meeting_gender_${option.lowercase()}"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = SmokedGlassPillFill,
                                                labelColor = CreamBeige,
                                                selectedContainerColor = CreamBeige,
                                                selectedLabelColor = DarkEmerald
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isChosen,
                                                borderColor = GlassBorderCream,
                                                selectedBorderColor = CreamBeige
                                            )
                                        )
                                    }
                                }
                                if (!isPublic) {
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = groupCode,
                                        onValueChange = { groupCode = it },
                                        label = { Text("Group ID / Code (e.g., GRP-M101)") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (myGroups.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(myGroups, key = { it.id }) { grp ->
                                                val chosen = selectedGroupId == grp.id
                                                FilterChip(
                                                    selected = chosen,
                                                    onClick = {
                                                        selectedGroupId = if (chosen) "" else grp.id
                                                        if (!chosen) {
                                                            groupCode = grp.groupCode.ifBlank { grp.id.take(8).uppercase() }
                                                            if (grp.gender.isNotBlank()) selectedGender = grp.gender
                                                        }
                                                    },
                                                    label = { Text("${grp.name} (${grp.gender.ifBlank { "All" }})") },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        containerColor = SmokedGlassPillFill,
                                                        labelColor = CreamBeige,
                                                        selectedContainerColor = CreamBeige,
                                                        selectedLabelColor = DarkEmerald
                                                    ),
                                                    border = FilterChipDefaults.filterChipBorder(
                                                        enabled = true,
                                                        selected = chosen,
                                                        borderColor = GlassBorderCream,
                                                        selectedBorderColor = CreamBeige
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (title.isBlank()) return@Button
                                            val finalLink = ExternalIntents.normalizeRealGoogleMeetLink(meetLink)
                                            adminViewModel.scheduleLiveClass(
                                                title = title.trim(),
                                                teacherName = teacherName,
                                                courseTitle = courseTitle.trim(),
                                                scheduledLabel = timeLabel.trim(),
                                                durationMinutes = 45L,
                                                status = "upcoming",
                                                meetLink = finalLink,
                                                authorizedUids = emptyList(),
                                                notice = "",
                                                isPublic = isPublic,
                                                groupId = if (isPublic) "" else selectedGroupId,
                                                groupCode = if (isPublic) "" else groupCode.trim().uppercase(),
                                                gender = selectedGender
                                            )
                                            title = ""
                                            meetLink = ""
                                            isPublic = false
                                            selectedGroupId = ""
                                            groupCode = ""
                                        },
                                        enabled = title.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Publish Class", fontWeight = FontWeight.Bold) }
                                    OutlinedButton(
                                        onClick = {
                                            ExternalIntents.addToGoogleCalendar(
                                                context = context,
                                                title = "AL MAQRA: ${title.ifBlank { courseTitle }}",
                                                description = "Teacher: $teacherName\nTime: $timeLabel",
                                                meetLink = meetLink,
                                                startMillis = System.currentTimeMillis() + 3_600_000L,
                                                durationMinutes = 45L
                                            )
                                        },
                                        border = BorderStroke(1.dp, GlassBorderCream)
                                    ) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", tint = CreamBeige)
                                    }
                                }
                            }
                        }

                        items(myClasses, key = { it.id }) { lc ->
                            ParchmentCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lc.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                        Text("${lc.courseTitle} • ${lc.scheduledLabel} • Auto-Attended: ${lc.attendeeUids.size}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (lc.groupCode.isNotBlank()) {
                                                StatusPill("ID: ${lc.groupCode}", SmokedGlassPillFill, CreamBeige)
                                            }
                                            StatusPill(
                                                text = lc.gender.ifBlank { "All" },
                                                containerColor = EmeraldSoftTint,
                                                contentColor = CreamBeige
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusPill(lc.status.uppercase())
                                        StatusPill(
                                            text = if (lc.isPublic) "PUBLIC" else "PRIVATE",
                                            containerColor = if (lc.isPublic) EmeraldSoftTint else HeritageGoldSoft,
                                            contentColor = if (lc.isPublic) SoftEmerald else HeritageGold
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onJoinAudioRoom(lc) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                        modifier = Modifier.weight(1.2f)
                                    ) { Text("Join Meet", fontWeight = FontWeight.Bold) }
                                    OutlinedButton(
                                        onClick = { adminViewModel.updateLiveClassStatus(lc.id, "ongoing", "Google Meet is live now (${ExternalIntents.OFFICIAL_MEET_ACCOUNT})") },
                                        border = BorderStroke(1.dp, GlassBorderCream),
                                        modifier = Modifier.weight(0.9f)
                                    ) { Text("Go Live", color = CreamBeige) }
                                    OutlinedButton(
                                        onClick = { adminViewModel.updateLiveClassStatus(lc.id, "completed", "") },
                                        border = BorderStroke(1.dp, GlassBorderCream),
                                        modifier = Modifier.weight(0.8f)
                                    ) { Text("End", color = CreamBeige) }
                                }
                            }
                        }
                    }
                }

                TeacherTab.ASSESSMENTS -> {
                    var selectedStudent by remember { mutableStateOf(users.firstOrNull()) }
                    var course by remember { mutableStateOf("Tajweed Basics") }
                    var level by remember { mutableStateOf("Beginner") }
                    var score by remember { mutableStateOf("88") }
                    var feedback by remember { mutableStateOf("") }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            ParchmentCard {
                                Text("Record Student Assessment & Note", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(users, key = { it.id }) { u ->
                                        val selectedStu = selectedStudent?.userId == u.userId
                                        FilterChip(
                                            selected = selectedStu,
                                            onClick = { selectedStudent = u },
                                            label = { Text(u.displayName.ifBlank { u.email.take(14) }) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = SmokedGlassPillFill,
                                                labelColor = CreamBeige,
                                                selectedContainerColor = CreamBeige,
                                                selectedLabelColor = DarkEmerald
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = selectedStu,
                                                borderColor = GlassBorderCream,
                                                selectedBorderColor = CreamBeige
                                            )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(course, { course = it }, label = { Text("Course") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                                    OutlinedTextField(
                                        score,
                                        { score = it.filter(Char::isDigit) },
                                        label = { Text("Score %") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(0.55f)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(level, { level = it }, label = { Text("Recommended Level") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(feedback, { feedback = it }, label = { Text("Tajweed & Recitation Feedback") }, colors = fieldColors, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        val st = selectedStudent ?: return@Button
                                        adminViewModel.recordAssessment(
                                            userId = st.userId,
                                            studentName = st.displayName.ifBlank { st.email },
                                            teacherName = teacherName,
                                            courseTitle = course.trim(),
                                            recommendedCourse = course.trim(),
                                            levelAssigned = level.trim(),
                                            scorePercent = score.toLongOrNull()?.coerceIn(0L, 100L) ?: 85L,
                                            feedback = feedback.trim()
                                        )
                                        feedback = ""
                                    },
                                    enabled = selectedStudent != null && feedback.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Save Assessment & Teacher Note", fontWeight = FontWeight.Bold) }
                            }
                        }

                        items(assessments, key = { it.id }) { a ->
                            ParchmentCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${a.studentName} • ${a.courseTitle}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                    StatusPill("${a.scorePercent}%", EmeraldSoftTint, SoftEmerald)
                                }
                                Text("${a.levelAssigned} • By ${a.teacherName}", style = MaterialTheme.typography.labelSmall, color = CreamBeige)
                                if (a.feedback.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    ParchmentCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = OnGlassInkMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
    }
}
