package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.StaffRoleRecord
import com.example.ui.components.EmptyStateCard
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
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.viewmodel.AdminViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminStaffRolesPanel(
    staffRoles: List<StaffRoleRecord>,
    isPrimaryAdmin: Boolean,
    isAdmin: Boolean,
    vm: AdminViewModel
) {
    val allowedRolesToAdd = remember(isPrimaryAdmin, isAdmin) {
        when {
            isPrimaryAdmin -> listOf("co_admin", "hod", "teacher")
            isAdmin -> listOf("hod", "teacher")
            else -> listOf("teacher")
        }
    }

    var selectedPrimaryRole by remember(allowedRolesToAdd) { mutableStateOf(allowedRolesToAdd.first()) }
    var selectedSecondaryRole by remember { mutableStateOf("") } // Optional 2nd role for one-time 2-role management
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var roleFilter by remember { mutableStateOf("all") }
    var isEditing by remember { mutableStateOf(false) }
    var pendingDeleteStaff by remember { mutableStateOf<StaffRoleRecord?>(null) }

    val filtered = remember(staffRoles, roleFilter, isPrimaryAdmin, isAdmin) {
        val visible = if (isAdmin) staffRoles else staffRoles.filter { it.role == "teacher" || it.secondaryRole == "teacher" }
        if (roleFilter == "all") visible else visible.filter { it.role == roleFilter || it.secondaryRole == roleFilter }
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

    // Immediate Deletion Confirmation Dialog
    if (pendingDeleteStaff != null) {
        val target = pendingDeleteStaff!!
        AlertDialog(
            onDismissRequest = { pendingDeleteStaff = null },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Confirm Staff Removal",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Immediately remove ${target.name.ifBlank { target.email }} (${target.displayRoleLabel()}) from academy staff roles?",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteStaffRole(target)
                        pendingDeleteStaff = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("confirm_delete_staff_btn")
                ) {
                    Text("Delete Now", color = DarkEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteStaff = null }) {
                    Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Primary Admin Banner
        if (isAdmin) {
            item {
                ParchmentCard(containerColor = SmokedGlassTop, borderColor = HeritageGold.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Primary Admin", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(AcademyCatalogDefaults.OWNER_ADMIN_EMAIL, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        }
                        StatusPill("ALWAYS ON", containerColor = HeritageGoldSoft, contentColor = HeritageGold)
                    }
                }
            }
        }

        // Assign 1 or 2 Roles Simultaneously by Email Form
        item {
            ParchmentCard {
                Text(
                    text = if (isEditing) "Edit Dual / Single Staff Role"
                    else if (isPrimaryAdmin) "Assign 1 or 2 Roles (Co-Admin / HOD / Teacher)"
                    else if (isAdmin) "Assign 1 or 2 Roles (HOD / Teacher)"
                    else "Add Teacher by Email",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Manage up to 2 roles at once for one email (e.g., HOD + Teacher or Co-Admin + HOD).",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(10.dp))

                Text("Primary Role", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    allowedRolesToAdd.forEach { roleKey ->
                        val isSel = selectedPrimaryRole == roleKey
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedPrimaryRole = roleKey
                                if (selectedSecondaryRole == roleKey) selectedSecondaryRole = ""
                            },
                            modifier = Modifier.testTag("select_staff_role_$roleKey"),
                            label = { Text(roleDisplayLabel(roleKey)) },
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

                if (allowedRolesToAdd.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    Text("Secondary Role (Optional — 2nd Role)", style = MaterialTheme.typography.labelMedium, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val noneSel = selectedSecondaryRole.isBlank()
                        FilterChip(
                            selected = noneSel,
                            onClick = { selectedSecondaryRole = "" },
                            modifier = Modifier.testTag("select_secondary_role_none"),
                            label = { Text("None (1 Role)") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = noneSel,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                        allowedRolesToAdd.filter { it != selectedPrimaryRole }.forEach { roleKey ->
                            val secSel = selectedSecondaryRole == roleKey
                            FilterChip(
                                selected = secSel,
                                onClick = { selectedSecondaryRole = roleKey },
                                modifier = Modifier.testTag("select_secondary_role_$roleKey"),
                                label = { Text("+ ${roleDisplayLabel(roleKey)}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SmokedGlassPillFill,
                                    labelColor = CreamBeige,
                                    selectedContainerColor = CreamBeige,
                                    selectedLabelColor = DarkEmerald
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = secSel,
                                    borderColor = GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Google Email Address") },
                    singleLine = true,
                    enabled = !isEditing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("staff_email_input"),
                    colors = fieldColors
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("staff_name_input"),
                    colors = fieldColors
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = specialization,
                    onValueChange = { specialization = it },
                    label = { Text("Department / Specialization (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(Modifier.height(10.dp))
                val roleComboLabel = if (selectedSecondaryRole.isBlank()) {
                    roleDisplayLabel(selectedPrimaryRole)
                } else {
                    "${roleDisplayLabel(selectedPrimaryRole)} + ${roleDisplayLabel(selectedSecondaryRole)}"
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val cleanEmail = email.trim().lowercase()
                            if (cleanEmail.isBlank() || !cleanEmail.contains("@")) return@Button
                            vm.saveStaffRole(
                                email = cleanEmail,
                                name = name.trim().ifBlank { cleanEmail.substringBefore("@") },
                                role = selectedPrimaryRole,
                                secondaryRole = selectedSecondaryRole,
                                specialization = specialization.trim(),
                                active = true
                            )
                            email = ""
                            name = ""
                            specialization = ""
                            selectedSecondaryRole = ""
                            isEditing = false
                        },
                        enabled = email.trim().contains("@"),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("save_staff_role_btn")
                    ) {
                        Text(
                            text = if (isEditing) "Update $roleComboLabel" else "Save $roleComboLabel (ON)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isEditing) {
                        OutlinedButton(
                            onClick = {
                                isEditing = false
                                email = ""
                                name = ""
                                specialization = ""
                                selectedSecondaryRole = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancel", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Filter Chips
        if (isAdmin) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all", "co_admin", "hod", "teacher").forEach { key ->
                        val isSel = roleFilter == key
                        FilterChip(
                            selected = isSel,
                            onClick = { roleFilter = key },
                            label = { Text(if (key == "all") "All (${staffRoles.size})" else roleDisplayLabel(key)) },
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

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "No staff accounts assigned yet",
                    subtitle = "Assign 1 or 2 roles by email above and toggle their access ON or OFF anytime."
                )
            }
        } else {
            items(filtered, key = { it.email }) { record ->
                val canModify = when {
                    isPrimaryAdmin -> true
                    isAdmin -> record.role != "co_admin" && record.secondaryRole != "co_admin"
                    else -> record.role == "teacher" && record.secondaryRole.isBlank()
                }
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.name.ifBlank { record.email.substringBefore("@") },
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPill(
                                    text = roleDisplayLabel(record.role),
                                    containerColor = if (record.active) EmeraldSoftTint else SmokedGlassPillFill,
                                    contentColor = if (record.active) SoftEmerald else OnGlassInkMuted
                                )
                                if (record.secondaryRole.isNotBlank()) {
                                    StatusPill(
                                        text = "+ ${roleDisplayLabel(record.secondaryRole)}",
                                        containerColor = if (record.active) HeritageGoldSoft else SmokedGlassPillFill,
                                        contentColor = if (record.active) HeritageGold else OnGlassInkMuted
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(record.email, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                            if (record.specialization.isNotBlank()) {
                                Text(record.specialization, style = MaterialTheme.typography.labelSmall, color = CreamBeige)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (record.active) "ON" else "OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (record.active) SoftEmerald else OnGlassInkMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Switch(
                                checked = record.active,
                                enabled = canModify,
                                onCheckedChange = { checked -> vm.toggleStaffRole(record, checked) },
                                modifier = Modifier.testTag("toggle_staff_${record.email}"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DarkEmerald,
                                    checkedTrackColor = CreamBeige,
                                    uncheckedThumbColor = CreamBeige,
                                    uncheckedTrackColor = SmokedGlassPillFill,
                                    uncheckedBorderColor = GlassBorderCream
                                )
                            )
                            if (canModify) {
                                IconButton(
                                    onClick = {
                                        isEditing = true
                                        email = record.email
                                        name = record.name
                                        specialization = record.specialization
                                        if (record.role in allowedRolesToAdd) {
                                            selectedPrimaryRole = record.role
                                        }
                                        selectedSecondaryRole = if (record.secondaryRole in allowedRolesToAdd && record.secondaryRole != selectedPrimaryRole) {
                                            record.secondaryRole
                                        } else ""
                                    },
                                    modifier = Modifier.testTag("edit_staff_${record.email}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit staff roles", tint = CreamBeige)
                                }
                                IconButton(
                                    onClick = { pendingDeleteStaff = record },
                                    modifier = Modifier.testTag("delete_staff_${record.email}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove staff", tint = StatusErrorText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun roleDisplayLabel(roleKey: String): String = when (roleKey) {
    "co_admin" -> "Co-Admin"
    "hod" -> "HOD"
    "teacher" -> "Teacher"
    else -> roleKey.replaceFirstChar { it.uppercaseChar() }
}
