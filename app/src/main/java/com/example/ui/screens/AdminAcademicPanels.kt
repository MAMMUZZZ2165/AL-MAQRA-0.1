package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.core.ExternalIntents
import com.example.data.model.Course
import com.example.data.model.HalaqahGroup
import com.example.data.model.LiveClass
import com.example.data.model.StaffRoleRecord
import com.example.data.model.Teacher
import com.example.data.model.UserProfile
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningText
import com.example.viewmodel.AdminViewModel

@Composable
private fun academicFieldColors() = OutlinedTextFieldDefaults.colors(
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

@Composable
fun AdminTeachersPanel(
    teachers: List<Teacher>,
    staffRoles: List<StaffRoleRecord>,
    vm: AdminViewModel
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }
    var langs by remember { mutableStateOf("English, Arabic") }
    var country by remember { mutableStateOf("India") }
    var active by remember { mutableStateOf(true) }
    var pendingDeleteTeacher by remember { mutableStateOf<Pair<Teacher, StaffRoleRecord?>?>(null) }

    val teacherRoleByEmail = remember(staffRoles) {
        staffRoles.filter { it.hasRole("teacher") }.associateBy { it.email.lowercase() }
    }

    if (pendingDeleteTeacher != null) {
        val (targetTeacher, linkedRole) = pendingDeleteTeacher!!
        AdminDeleteConfirmDialog(
            title = "Delete Teacher?",
            message = "Immediately remove ${targetTeacher.name} (${targetTeacher.email.ifBlank { "no email" }}) from the academy?",
            onConfirm = {
                if (linkedRole != null && linkedRole.secondaryRole.isBlank() && linkedRole.role == "teacher") {
                    vm.deleteStaffRole(linkedRole)
                }
                vm.deleteTeacher(targetTeacher.id)
                pendingDeleteTeacher = null
            },
            onDismiss = { pendingDeleteTeacher = null }
        )
    }

    val fieldColors = academicFieldColors()

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text(
                    text = if (editingId == null) "Add Teacher (with Email)" else "Edit Teacher",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Teacher Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("teacher_name_input"),
                    colors = fieldColors
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Teacher Email (Google Sign-In)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("teacher_email_input"),
                    colors = fieldColors
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = spec,
                    onValueChange = { spec = it },
                    label = { Text("Specialization (Tajweed / Hifz / Nazira)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(langs, { langs = it }, label = { Text("Languages") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(0.7f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (name.isBlank()) return@Button
                            val id = editingId
                            if (id != null) {
                                vm.updateTeacher(id, name.trim(), email.trim().lowercase(), spec.trim(), langs.trim(), country.trim(), active)
                            } else {
                                vm.createTeacher(name.trim(), email.trim().lowercase(), spec.trim(), langs.trim(), country.trim())
                            }
                            editingId = null; name = ""; email = ""; spec = ""; active = true
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f).testTag("save_teacher_btn")
                    ) { Text(if (editingId == null) "Save Teacher" else "Update Teacher", fontWeight = FontWeight.Bold) }
                    if (editingId != null) {
                        OutlinedButton(
                            onClick = { editingId = null; name = ""; email = ""; spec = ""; active = true },
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) {
                            Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        items(teachers, key = { it.id }) { t ->
            val linkedRole = teacherRoleByEmail[t.email.lowercase()]
            val isOn = linkedRole?.active ?: t.active
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.name, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        if (t.email.isNotBlank()) {
                            Text(t.email, style = MaterialTheme.typography.labelMedium, color = CreamBeige)
                        }
                        Text("${t.specialization} • ${t.languages} • ${t.country}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = isOn,
                            onCheckedChange = { checked ->
                                if (linkedRole != null) {
                                    vm.toggleStaffRole(linkedRole, checked)
                                }
                                vm.updateTeacher(t.id, t.name, t.email, t.specialization, t.languages, t.country, checked)
                            },
                            modifier = Modifier.testTag("toggle_teacher_${t.id}"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkEmerald,
                                checkedTrackColor = CreamBeige,
                                uncheckedThumbColor = CreamBeige,
                                uncheckedTrackColor = SmokedGlassPillFill,
                                uncheckedBorderColor = GlassBorderCream
                            )
                        )
                        IconButton(onClick = {
                            editingId = t.id
                            name = t.name
                            email = t.email
                            spec = t.specialization
                            langs = t.languages
                            country = t.country
                            active = isOn
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit teacher", tint = CreamBeige)
                        }
                        IconButton(
                            onClick = { pendingDeleteTeacher = t to linkedRole },
                            modifier = Modifier.testTag("delete_teacher_${t.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete teacher", tint = StatusErrorText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCoursesPanel(courses: List<Course>, vm: AdminViewModel) {
    var editingDocId by remember { mutableStateOf<String?>(null) }
    var courseCode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("Beginner") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var teacherEmail by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("Mon, Wed, Fri • 8:00 PM") }
    var groupFee by remember { mutableStateOf("1000") }
    var indFee by remember { mutableStateOf("1500") }
    var showGroupFee by remember { mutableStateOf(true) }
    var showIndividualFee by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }
    var pendingDeleteCourse by remember { mutableStateOf<Course?>(null) }

    if (pendingDeleteCourse != null) {
        val target = pendingDeleteCourse!!
        AdminDeleteConfirmDialog(
            title = "Delete Course?",
            message = "Immediately delete \"${target.title}\" from the AL MAQRA course catalog?",
            onConfirm = {
                vm.deleteCourse(target.id)
                pendingDeleteCourse = null
            },
            onDismiss = { pendingDeleteCourse = null }
        )
    }

    val fieldColors = academicFieldColors()

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text(
                    text = if (editingDocId == null) "Add Course (with ID & Email)" else "Edit Course",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { courseCode = it },
                        label = { Text("Course ID (e.g. TAJ-101)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(0.85f).testTag("course_code_input")
                    )
                    OutlinedTextField(
                        value = level,
                        onValueChange = { level = it },
                        label = { Text("Level") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Course Title") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("course_title_input"))
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(arabic, { arabic = it }, label = { Text("Arabic Title (Optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(teacherEmail, { teacherEmail = it }, label = { Text("Teacher Email") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1.1f).testTag("course_teacher_email_input"))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(schedule, { schedule = it }, label = { Text("Schedule") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(groupFee, { groupFee = it.filter(Char::isDigit) }, label = { Text("Group ₹/mo") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(indFee, { indFee = it.filter(Char::isDigit) }, label = { Text("1-on-1 ₹/mo") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Text("Displayed Fee Plans (Choose Group, Individual, or Both)", style = MaterialTheme.typography.labelSmall, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = showGroupFee,
                            onCheckedChange = { checked -> if (checked || showIndividualFee) showGroupFee = checked },
                            modifier = Modifier.testTag("admin_course_show_group_fee"),
                            colors = CheckboxDefaults.colors(checkedColor = CreamBeige, checkmarkColor = DarkEmerald, uncheckedColor = OnGlassInkMuted)
                        )
                        Text("Group Fee", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = showIndividualFee,
                            onCheckedChange = { checked -> if (checked || showGroupFee) showIndividualFee = checked },
                            modifier = Modifier.testTag("admin_course_show_individual_fee"),
                            colors = CheckboxDefaults.colors(checkedColor = CreamBeige, checkmarkColor = DarkEmerald, uncheckedColor = OnGlassInkMuted)
                        )
                        Text("Individual Fee", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (title.isBlank()) return@Button
                            vm.saveCourse(
                                existingDocId = editingDocId,
                                courseCode = courseCode.trim().uppercase(),
                                title = title.trim(),
                                arabicTitle = arabic.trim(),
                                category = "Qur'an Program",
                                level = level.trim(),
                                teacherName = teacher.trim(),
                                teacherEmail = teacherEmail.trim().lowercase(),
                                schedule = schedule.trim(),
                                groupFee = groupFee.toLongOrNull() ?: 1000L,
                                individualFee = indFee.toLongOrNull() ?: 1500L,
                                active = active,
                                showGroupFee = showGroupFee,
                                showIndividualFee = showIndividualFee
                            )
                            editingDocId = null; courseCode = ""; title = ""; arabic = ""; teacherEmail = ""; active = true
                            showGroupFee = true; showIndividualFee = true
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f).testTag("save_course_btn")
                    ) { Text(if (editingDocId == null) "Create Course" else "Save Changes", fontWeight = FontWeight.Bold) }
                    if (editingDocId != null) {
                        OutlinedButton(
                            onClick = {
                                editingDocId = null; courseCode = ""; title = ""; arabic = ""; teacherEmail = ""; active = true
                                showGroupFee = true; showIndividualFee = true
                            },
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) {
                            Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        items(courses, key = { it.id }) { c ->
            val feeSummary = buildList {
                if (c.showGroupFee) add("Group ₹${c.groupFeeInr}")
                if (c.showIndividualFee) add("1-on-1 ₹${c.individualFeeInr}")
            }.ifEmpty { listOf("Group ₹${c.groupFeeInr}") }.joinToString(" • ")
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(c.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            if (c.courseCode.isNotBlank()) {
                                StatusPill(c.courseCode, EmeraldSoftTint, SoftEmerald)
                            }
                        }
                        Text("${c.level} • ${c.teacherName} • $feeSummary", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        if (c.teacherEmail.isNotBlank()) {
                            Text("Email: ${c.teacherEmail}", style = MaterialTheme.typography.labelSmall, color = CreamBeige)
                        }
                    }
                    Row {
                        IconButton(onClick = {
                            editingDocId = c.id
                            courseCode = c.courseCode
                            title = c.title
                            arabic = c.arabicTitle
                            level = c.level
                            teacher = c.teacherName
                            teacherEmail = c.teacherEmail
                            schedule = c.schedule
                            groupFee = c.groupFeeInr.toString()
                            indFee = c.individualFeeInr.toString()
                            showGroupFee = c.showGroupFee
                            showIndividualFee = c.showIndividualFee
                            active = c.active
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit course", tint = CreamBeige)
                        }
                        IconButton(
                            onClick = { pendingDeleteCourse = c },
                            modifier = Modifier.testTag("delete_course_${c.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete course", tint = StatusErrorText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminGroupsPanel(groups: List<HalaqahGroup>, users: List<UserProfile>, vm: AdminViewModel) {
    var editingDocId by remember { mutableStateOf<String?>(null) }
    var groupCode by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var teacherEmail by remember { mutableStateOf("") }
    var focus by remember { mutableStateOf("Tajweed Basics") }
    var language by remember { mutableStateOf("English & Arabic") }
    var schedule by remember { mutableStateOf("Mon, Wed, Fri • 8:00 PM") }
    var isPublic by remember { mutableStateOf(true) }
    var gender by remember { mutableStateOf("All") }
    var editingMembersUids by remember { mutableStateOf<List<String>>(emptyList()) }
    var editingMembersEmails by remember { mutableStateOf<List<String>>(emptyList()) }
    var expandedMembersGroupId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteGroup by remember { mutableStateOf<HalaqahGroup?>(null) }

    val userById = remember(users) { users.associateBy { it.userId } }

    if (pendingDeleteGroup != null) {
        val target = pendingDeleteGroup!!
        AdminDeleteConfirmDialog(
            title = "Delete Class Group?",
            message = "Immediately delete group \"${target.name}\" and remove its listing?",
            onConfirm = {
                vm.deleteGroup(target.id)
                pendingDeleteGroup = null
            },
            onDismiss = { pendingDeleteGroup = null }
        )
    }

    val fieldColors = academicFieldColors()

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text(
                    text = if (editingDocId == null) "Create Class Group (with ID & Email)" else "Edit Class Group",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(groupCode, { groupCode = it }, label = { Text("Group ID (e.g. GRP-01)") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(0.85f).testTag("group_code_input"))
                    OutlinedTextField(name, { name = it }, label = { Text("Group Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1.2f).testTag("group_name_input"))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(teacherEmail, { teacherEmail = it }, label = { Text("Teacher Email") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1.1f).testTag("group_teacher_email_input"))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(focus, { focus = it }, label = { Text("Course Focus") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(language, { language = it }, label = { Text("Language") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(schedule, { schedule = it }, label = { Text("Schedule") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isPublic) "Public (Discoverable)" else "Private (Assigned Group ID & Gender)", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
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
                Spacer(Modifier.height(6.dp))
                Text("Gender Segregation", style = MaterialTheme.typography.labelSmall, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Male", "Female").forEach { gOpt ->
                        val isSel = gender == gOpt
                        FilterChip(
                            selected = isSel,
                            onClick = { gender = gOpt },
                            label = { Text(gOpt) },
                            modifier = Modifier.testTag("admin_group_gender_${gOpt.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSel,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (name.isBlank()) return@Button
                            vm.saveGroup(
                                existingDocId = editingDocId,
                                groupCode = groupCode.trim().uppercase(),
                                name = name.trim(),
                                arabicName = "",
                                teacherName = teacher.trim(),
                                teacherEmail = teacherEmail.trim().lowercase(),
                                courseFocus = focus.trim(),
                                language = language.trim(),
                                level = "All Levels",
                                schedule = schedule.trim(),
                                publicGroup = isPublic,
                                memberUids = editingMembersUids,
                                memberEmails = editingMembersEmails,
                                gender = gender
                            )
                            editingDocId = null; groupCode = ""; name = ""; teacherEmail = ""; gender = "All"; editingMembersUids = emptyList(); editingMembersEmails = emptyList()
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f).testTag("save_group_btn")
                    ) { Text(if (editingDocId == null) "Create Group" else "Save Changes", fontWeight = FontWeight.Bold) }
                    if (editingDocId != null) {
                        OutlinedButton(
                            onClick = {
                                editingDocId = null; groupCode = ""; name = ""; teacherEmail = ""; gender = "All"
                                editingMembersUids = emptyList(); editingMembersEmails = emptyList()
                            },
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) { Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }

        items(groups, key = { it.id }) { g ->
            val isMembersOpen = expandedMembersGroupId == g.id
            var addEmail by remember(g.id) { mutableStateOf("") }

            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.name, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (g.publicGroup) "PUBLIC" else "PRIVATE",
                                containerColor = if (g.publicGroup) EmeraldSoftTint else HeritageGoldSoft,
                                contentColor = if (g.publicGroup) SoftEmerald else HeritageGold
                            )
                            val gGenderLabel = when {
                                g.gender.equals("Male", ignoreCase = true) -> "MALE"
                                g.gender.equals("Female", ignoreCase = true) -> "FEMALE"
                                else -> "ALL"
                            }
                            StatusPill(
                                text = gGenderLabel,
                                containerColor = SmokedGlassPillFill,
                                contentColor = CreamBeige
                            )
                            if (g.groupCode.isNotBlank()) {
                                StatusPill(g.groupCode, SmokedGlassPillFill, CreamBeige)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${g.teacherName} • ${g.schedule} • ${g.memberCount} members", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        if (g.teacherEmail.isNotBlank()) {
                            Text("Email: ${g.teacherEmail}", style = MaterialTheme.typography.labelSmall, color = CreamBeige)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { expandedMembersGroupId = if (isMembersOpen) null else g.id },
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isMembersOpen) "Hide Members" else "Add / Remove Members", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = {
                        editingDocId = g.id
                        groupCode = g.groupCode
                        name = g.name
                        teacher = g.teacherName
                        teacherEmail = g.teacherEmail
                        focus = g.courseFocus
                        language = g.language
                        schedule = g.schedule
                        isPublic = g.publicGroup
                        gender = g.gender.ifBlank { "All" }
                        editingMembersUids = g.memberUids
                        editingMembersEmails = g.memberEmails
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit group", tint = CreamBeige)
                    }
                    IconButton(
                        onClick = { pendingDeleteGroup = g },
                        modifier = Modifier.testTag("delete_group_${g.id}")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete group", tint = StatusErrorText)
                    }
                }

                if (isMembersOpen) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = SmokedGlassBorderBottom)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = addEmail,
                            onValueChange = { addEmail = it },
                            label = { Text("Student Email") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val mail = addEmail.trim().lowercase()
                                if (mail.isBlank()) return@Button
                                val matched = users.firstOrNull { it.email.equals(mail, ignoreCase = true) }
                                vm.addMemberToGroup(g, matched?.userId.orEmpty(), mail)
                                addEmail = ""
                            },
                            enabled = addEmail.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald)
                        ) { Text("Add", fontWeight = FontWeight.Bold) }
                    }
                    if (users.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { vm.addAllStudentsToGroup(g, users) },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_group_add_all_${g.id}")
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add All Registered Members (${users.size})", fontWeight = FontWeight.Bold)
                        }
                    }

                    val quickStudents = users.filter { u ->
                        u.userId.isNotBlank() && u.userId !in g.memberUids
                    }
                    if (quickStudents.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickStudents.take(6), key = { it.userId }) { st ->
                                FilterChip(
                                    selected = false,
                                    onClick = { vm.addMemberToGroup(g, st.userId, st.email) },
                                    label = { Text("+ ${st.displayName.ifBlank { st.email }.take(16)}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SmokedGlassPillFill,
                                        labelColor = CreamBeige
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = false,
                                        borderColor = GlassBorderCream
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    val allPairs = buildList {
                        val seen = mutableSetOf<String>()
                        g.memberUids.forEach { uid ->
                            val u = userById[uid]
                            val mail = u?.email.orEmpty()
                            if (mail.isNotBlank()) seen.add(mail.lowercase())
                            add(Triple(uid, mail, u?.displayName?.ifBlank { mail.ifBlank { uid.take(10) } } ?: uid.take(10)))
                        }
                        g.memberEmails.forEach { mail ->
                            if (mail.lowercase() !in seen) add(Triple("", mail, mail))
                        }
                    }
                    if (allPairs.isEmpty()) {
                        Text("No members in this group yet.", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    } else {
                        allPairs.forEach { (uid, mail, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodySmall, color = PureWhite, modifier = Modifier.weight(1f))
                                IconButton(onClick = { vm.removeMemberFromGroup(g, uid, mail) }) {
                                    Icon(Icons.Rounded.PersonRemove, contentDescription = "Remove member", tint = StatusErrorText, modifier = Modifier.size(18.dp))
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
fun AdminLiveClassesPanel(
    liveClasses: List<LiveClass>,
    users: List<UserProfile>,
    groups: List<HalaqahGroup>,
    vm: AdminViewModel,
    onJoinAudioRoom: (LiveClass) -> Unit
) {
    val context = LocalContext.current
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("Al Shaikh Salman") }
    var teacherEmail by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("Tajweed Basics") }
    var timeLabel by remember { mutableStateOf("Tomorrow • 8:30 PM IST") }
    var durationStr by remember { mutableStateOf("45") }
    var meetLink by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("upcoming") }
    var isPublic by remember { mutableStateOf(false) }
    var groupId by remember { mutableStateOf("") }
    var groupCode by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("All") }
    var pendingDeleteClass by remember { mutableStateOf<LiveClass?>(null) }

    if (pendingDeleteClass != null) {
        val target = pendingDeleteClass!!
        AdminDeleteConfirmDialog(
            title = "Delete Live Class?",
            message = "Immediately delete \"${target.title}\" (${target.scheduledLabel})?",
            onConfirm = {
                vm.deleteLiveClass(target.id)
                pendingDeleteClass = null
            },
            onDismiss = { pendingDeleteClass = null }
        )
    }

    val fieldColors = academicFieldColors()

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text(
                    text = if (editingId == null) "Schedule Google Meet Live Class" else "Edit Live Class",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Permanent Host: ${ExternalIntents.OFFICIAL_MEET_ACCOUNT} • Auto-Attendance, Join & Left Time.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamBeige
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Session Title") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("live_title_input"))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(teacherEmail, { teacherEmail = it }, label = { Text("Teacher Email") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1.1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(course, { course = it }, label = { Text("Course") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter(Char::isDigit) },
                        label = { Text("Mins") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.45f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(timeLabel, { timeLabel = it }, label = { Text("Date & Time") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = meetLink,
                    onValueChange = { meetLink = it },
                    label = { Text("Real Google Meet Link (${ExternalIntents.OFFICIAL_MEET_ACCOUNT})") },
                    placeholder = { Text("https://meet.google.com/abc-defg-hij") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("live_meet_link_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { ExternalIntents.launchCreateGoogleMeet(context, ExternalIntents.OFFICIAL_MEET_ACCOUNT) },
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).testTag("open_google_meet_new_btn")
                    ) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("1. Create Real Meet", style = MaterialTheme.typography.labelMedium, maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val pasted = ExternalIntents.readClipboardText(context)
                            val extracted = pasted?.let { ExternalIntents.normalizeRealGoogleMeetLink(it) }.orEmpty()
                            if (extracted.isNotBlank()) {
                                meetLink = extracted
                                Toast.makeText(context, "Real Google Meet link pasted!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Create a room in Google Meet, copy its link (xxx-xxxx-xxx), then tap Paste.", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorderCream),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(0.85f).testTag("paste_meet_link_btn")
                    ) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste link", tint = CreamBeige, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("2. Paste Link", color = CreamBeige, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        val linkForCal = ExternalIntents.normalizeRealGoogleMeetLink(meetLink)
                        ExternalIntents.addToGoogleCalendar(
                            context = context,
                            title = "AL MAQRA: ${title.ifBlank { course }}",
                            description = "Teacher: $teacher\nSchedule: $timeLabel",
                            meetLink = linkForCal,
                            startMillis = System.currentTimeMillis() + 3_600_000L,
                            durationMinutes = durationStr.toLongOrNull() ?: 45L
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.fillMaxWidth().testTag("open_google_calendar_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add to Google Calendar (${ExternalIntents.OFFICIAL_MEET_ACCOUNT})", color = CreamBeige, maxLines = 1)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPublic) "Public Meeting (Visible to All)" else "Private Meeting (Group ID + Gender)",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isPublic) "Publicly tagged meeting — choose All, Male, or Female section below."
                            else "Visible & joinable only by students matching both Group ID and Gender.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassInkMuted
                        )
                    }
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        modifier = Modifier.testTag("live_class_public_toggle"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
                if (!isPublic) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = groupCode,
                        onValueChange = { groupCode = it },
                        label = { Text("Target Group ID (e.g. GRP-01)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("live_class_group_code_input")
                    )
                    if (groups.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(groups, key = { it.id }) { g ->
                                val code = g.groupCode.ifBlank { g.id }.uppercase()
                                val isSel = groupCode.equals(code, ignoreCase = true) || groupId == g.id
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        groupId = g.id
                                        groupCode = code
                                        if (g.gender.equals("Male", true) || g.gender.equals("Female", true)) {
                                            gender = g.gender
                                        }
                                    },
                                    label = { Text("$code • ${g.name.take(16)}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SmokedGlassPillFill,
                                        labelColor = CreamBeige,
                                        selectedContainerColor = CreamBeige,
                                        selectedLabelColor = DarkEmerald
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSel,
                                        borderColor = GlassBorderCream,
                                        selectedBorderColor = CreamBeige
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Target Section (Male / Female / All)", style = MaterialTheme.typography.labelSmall, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Male", "Female").forEach { gOpt ->
                        val isSel = gender == gOpt
                        FilterChip(
                            selected = isSel,
                            onClick = { gender = gOpt },
                            label = { Text(gOpt) },
                            modifier = Modifier.testTag("live_class_gender_${gOpt.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSel,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("upcoming", "ongoing").forEach { s ->
                        val isSel = status == s
                        FilterChip(
                            selected = isSel,
                            onClick = { status = s },
                            label = { Text(s.replaceFirstChar { it.uppercaseChar() }) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSel,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (title.isBlank()) return@Button
                            val dur = durationStr.toLongOrNull()?.coerceIn(10L, 180L) ?: 45L
                            val finalLink = ExternalIntents.normalizeRealGoogleMeetLink(meetLink)
                            val finalGroupId = if (isPublic) "" else groupId
                            val finalGroupCode = if (isPublic) "" else groupCode.trim().uppercase()
                            val finalGender = gender
                            val id = editingId
                            if (id != null) {
                                vm.editLiveClass(
                                    id = id,
                                    title = title.trim(),
                                    teacherName = teacher.trim(),
                                    teacherEmail = teacherEmail.trim().lowercase(),
                                    courseTitle = course.trim(),
                                    scheduledLabel = timeLabel.trim(),
                                    durationMinutes = dur,
                                    status = status,
                                    meetLink = finalLink,
                                    notice = "",
                                    isPublic = isPublic,
                                    groupId = finalGroupId,
                                    groupCode = finalGroupCode,
                                    gender = finalGender
                                )
                            } else {
                                vm.scheduleLiveClass(
                                    title = title.trim(),
                                    teacherName = teacher.trim(),
                                    courseTitle = course.trim(),
                                    scheduledLabel = timeLabel.trim(),
                                    durationMinutes = dur,
                                    status = status,
                                    meetLink = finalLink,
                                    authorizedUids = emptyList(),
                                    notice = "",
                                    isPublic = isPublic,
                                    groupId = finalGroupId,
                                    groupCode = finalGroupCode,
                                    gender = finalGender
                                )
                            }
                            editingId = null; title = ""; teacherEmail = ""; meetLink = ""; isPublic = false
                            groupId = ""; groupCode = ""; gender = "All"
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f).testTag("publish_live_class_btn")
                    ) { Text(if (editingId == null) "Publish Live Class" else "Update Class", fontWeight = FontWeight.Bold) }
                    if (editingId != null) {
                        OutlinedButton(
                            onClick = {
                                editingId = null; title = ""; teacherEmail = ""; meetLink = ""; isPublic = false
                                groupId = ""; groupCode = ""; gender = "All"
                            },
                            border = BorderStroke(1.dp, GlassBorderCream)
                        ) {
                            Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        items(liveClasses, key = { it.id }) { lc ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lc.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        Text("${lc.teacherName} • ${lc.scheduledLabel} • Auto-Attended: ${lc.attendeeUids.size}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (lc.isPublic) "PUBLIC" else "PRIVATE",
                                containerColor = if (lc.isPublic) EmeraldSoftTint else HeritageGoldSoft,
                                contentColor = if (lc.isPublic) SoftEmerald else HeritageGold
                            )
                            val lcGenderTag = when {
                                lc.gender.equals("Male", ignoreCase = true) -> "MALE"
                                lc.gender.equals("Female", ignoreCase = true) -> "FEMALE"
                                else -> "ALL"
                            }
                            StatusPill(
                                text = lcGenderTag,
                                containerColor = SmokedGlassPillFill,
                                contentColor = CreamBeige
                            )
                            if (!lc.isPublic && lc.groupCode.isNotBlank()) {
                                StatusPill("ID: ${lc.groupCode}", SmokedGlassPillFill, CreamBeige)
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(lc.status.uppercase())
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { onJoinAudioRoom(lc) },
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f).testTag("admin_open_room_${lc.id}")
                    ) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Join Meet & Attendance", fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        editingId = lc.id
                        title = lc.title
                        teacher = lc.teacherName
                        teacherEmail = lc.teacherEmail
                        course = lc.courseTitle
                        timeLabel = lc.scheduledLabel
                        durationStr = lc.durationMinutes.toString()
                        meetLink = lc.meetLink
                        status = lc.status
                        isPublic = lc.isPublic
                        groupId = lc.groupId
                        groupCode = lc.groupCode
                        gender = lc.gender.ifBlank { "All" }
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit live class", tint = CreamBeige)
                    }
                    IconButton(
                        onClick = { pendingDeleteClass = lc },
                        modifier = Modifier.testTag("delete_live_class_${lc.id}")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete live class", tint = StatusErrorText)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { vm.updateLiveClassStatus(lc.id, "ongoing", "Google Meet is live now (${ExternalIntents.OFFICIAL_MEET_ACCOUNT})") },
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Go Live", color = CreamBeige)
                    }
                    OutlinedButton(
                        onClick = { vm.updateLiveClassStatus(lc.id, "completed", "") },
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Complete", color = CreamBeige)
                    }
                    OutlinedButton(
                        onClick = { vm.updateLiveClassStatus(lc.id, "rescheduled", "Rescheduled by academy admin.") },
                        border = BorderStroke(1.dp, StatusWarningText.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reschedule", color = StatusWarningText)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDeleteConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SmokedSheetSurface,
        title = { Text(title, color = PureWhite, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = OnGlassInkMuted) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                modifier = Modifier.testTag("admin_confirm_delete_btn")
            ) {
                Text("Delete Now", color = DarkEmerald, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
