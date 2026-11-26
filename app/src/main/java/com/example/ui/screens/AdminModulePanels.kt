package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.ExternalIntents
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.Enrollment
import com.example.data.model.Invitation
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted
import com.example.viewmodel.AdminViewModel

@Composable
fun AdminPaymentsPanel(payments: List<PaymentRecord>, vm: AdminViewModel) {
    var filter by remember { mutableStateOf("all") }
    val filtered = remember(payments, filter) {
        if (filter == "all") payments else payments.filter { it.status == filter }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all", "pending", "verified", "failed", "refunded").forEach { st ->
                    FilterChip(
                        selected = filter == st,
                        onClick = { filter = st },
                        label = { Text(st.replaceFirstChar { it.uppercaseChar() }) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepForestGreen,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.ReceiptLong, "No payment records", "Submitted UPI/WhatsApp payment verification requests appear here.") }
        } else {
            items(filtered, key = { it.id }) { pay ->
                val (bg, fg) = when (pay.status) {
                    "verified" -> EmeraldSoftTint to DeepForestGreen
                    "failed" -> StatusErrorBg to StatusErrorText
                    "refunded" -> SecondaryParchment to TextForestMuted
                    else -> StatusWarningBg to StatusWarningText
                }
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${pay.studentName} • ₹${pay.amountInr}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill(pay.status.uppercase(), bg, fg)
                    }
                    Text("${pay.courseTitle} (${pay.planLabel}) • ${pay.method}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    if (pay.upiReference.isNotBlank()) {
                        Text("UTR: ${pay.upiReference}", style = MaterialTheme.typography.labelSmall, color = DeepForestGreen)
                    }
                    if (pay.receiptNumber.isNotBlank()) {
                        Text("Receipt: ${pay.receiptNumber}", style = MaterialTheme.typography.labelSmall, color = SoftEmerald, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { vm.updatePaymentStatus(pay, "verified", "Verified by AL MAQRA Admin.") },
                            enabled = pay.status != "verified",
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                            modifier = Modifier.weight(1f).testTag("verify_pay_${pay.id}")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Verify")
                        }
                        OutlinedButton(
                            onClick = { vm.updatePaymentStatus(pay, "failed", "UTR could not be matched. Please re-confirm on WhatsApp.") },
                            enabled = pay.status != "failed",
                            modifier = Modifier.weight(0.8f)
                        ) { Text("Fail", color = StatusErrorText) }
                        OutlinedButton(
                            onClick = { vm.updatePaymentStatus(pay, "refunded", "Refund processed.") },
                            enabled = pay.status != "refunded",
                            modifier = Modifier.weight(0.9f)
                        ) { Text("Refund", color = TextForestMuted) }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInvitationsPanel(invitations: List<Invitation>, vm: AdminViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (invitations.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.CardGiftcard, "No referral invitations yet", "Student referral shares appear here so you can award ₹250 discounts.") }
        } else {
            items(invitations, key = { it.id }) { inv ->
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${inv.referrerName} (${inv.referralCode})", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill(inv.status.uppercase(), if (inv.status == "rewarded") EmeraldSoftTint else HeritageGoldSoft, if (inv.status == "rewarded") DeepForestGreen else HeritageGoldDark)
                    }
                    Text("Invitee: ${inv.inviteeLabel} • Discount: ₹${inv.discountInr}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    if (inv.status != "rewarded") {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { vm.rewardInvitation(inv) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Award ₹${inv.discountInr} Credit to Referrer") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAttendancePanel(liveClasses: List<LiveClass>, users: List<UserProfile>) {
    val userMap = remember(users) { users.associateBy { it.userId } }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (liveClasses.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Checklist, "No attendance records", "Attendance is recorded automatically when authorized students join Google Meet sessions.") }
        } else {
            items(liveClasses, key = { it.id }) { lc ->
                val attendeeNames = lc.attendeeUids.mapNotNull { userMap[it]?.displayName?.ifBlank { it } }
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(lc.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill("${lc.attendeeUids.size}/${lc.authorizedStudentUids.size.coerceAtLeast(1)}")
                    }
                    Text("${lc.teacherName} • ${lc.scheduledLabel}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (attendeeNames.isEmpty()) "No attendees marked yet." else "Present: ${attendeeNames.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAssessmentsPanel(assessments: List<Assessment>, users: List<UserProfile>, vm: AdminViewModel) {
    var selectedUid by remember(users) { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
    var courseTitle by remember { mutableStateOf("Tajweed Basics") }
    var recommended by remember { mutableStateOf("Tajweed Basics") }
    var level by remember { mutableStateOf("Beginner") }
    var score by remember { mutableStateOf("85") }
    var feedback by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Record Teacher Assessment", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    users.take(4).forEach { u ->
                        FilterChip(
                            selected = selectedUid == u.userId,
                            onClick = { selectedUid = u.userId },
                            label = { Text(u.displayName.ifBlank { "Student" }.take(14)) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Assessed For") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(recommended, { recommended = it }, label = { Text("Recommended") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(level, { level = it }, label = { Text("Assigned Level") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(score, { score = it.filter(Char::isDigit) }, label = { Text("Score %") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.6f))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(feedback, { feedback = it }, label = { Text("Teacher Remarks") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val student = users.firstOrNull { it.userId == selectedUid } ?: return@Button
                        vm.recordAssessment(
                            student.userId, student.displayName.ifBlank { "Student" }, "AL MAQRA Faculty",
                            courseTitle.trim(), recommended.trim(), level.trim(),
                            score.toLongOrNull()?.coerceIn(0L, 100L) ?: 80L, feedback.trim()
                        )
                        feedback = ""
                    },
                    enabled = selectedUid.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Assessment") }
            }
        }
        items(assessments, key = { it.id }) { a ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${a.studentName} • ${a.courseTitle}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    StatusPill("${a.scorePercent}%")
                }
                Text("Recommended: ${a.recommendedCourse} (${a.levelAssigned})", style = MaterialTheme.typography.bodySmall, color = SoftEmerald)
                if (a.feedback.isNotBlank()) Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}

@Composable
fun AdminCertificatesPanel(certificates: List<Certificate>, users: List<UserProfile>, vm: AdminViewModel) {
    var selectedUid by remember(users) { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
    var courseTitle by remember { mutableStateOf("Tajweed Basics") }
    var teacherName by remember { mutableStateOf("Al Shaikh Salman") }
    var remarks by remember { mutableStateOf("Completed with excellence in Makharij and fluency.") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Issue Official Certificate", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    users.take(4).forEach { u ->
                        FilterChip(
                            selected = selectedUid == u.userId,
                            onClick = { selectedUid = u.userId },
                            label = { Text(u.displayName.ifBlank { "Student" }.take(14)) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Course Completed") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(teacherName, { teacherName = it }, label = { Text("Certifying Teacher") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(remarks, { remarks = it }, label = { Text("Remarks") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val student = users.firstOrNull { it.userId == selectedUid } ?: return@Button
                        vm.issueCertificate(student.userId, student.displayName.ifBlank { "Student" }, courseTitle.trim(), teacherName.trim(), remarks.trim())
                    },
                    enabled = selectedUid.isNotBlank() && courseTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Issue Certificate") }
            }
        }
        items(certificates, key = { it.id }) { c ->
            ParchmentCard(containerColor = HeritageGoldSoft) {
                Text("${c.studentName} • ${c.courseTitle}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Text("${c.certificateNumber} • ${c.issuedDateLabel} • ${c.teacherName}", style = MaterialTheme.typography.bodySmall, color = HeritageGoldDark)
            }
        }
    }
}

@Composable
fun AdminNotificationsPanel(notifications: List<AppNotification>, users: List<UserProfile>, vm: AdminViewModel) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Broadcast Academy Announcement", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Notification Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(body, { body = it }, label = { Text("Announcement Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (title.isBlank() || body.isBlank()) return@Button
                        val uids = users.map { it.userId }.filter { it.isNotBlank() }
                        vm.broadcastNotification(uids, title.trim(), body.trim(), "announcement")
                        title = ""; body = ""
                    },
                    enabled = title.isNotBlank() && body.isNotBlank() && users.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Send to All Students (${users.size})") }
            }
        }
        items(notifications.take(25), key = { it.id }) { n ->
            ParchmentCard {
                Text(n.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}

@Composable
fun AdminReportsPanel(
    users: List<UserProfile>,
    enrollments: List<Enrollment>,
    payments: List<PaymentRecord>,
    liveClasses: List<LiveClass>,
    certificates: List<Certificate>
) {
    val context = LocalContext.current
    val verifiedRevenue = payments.filter { it.status == "verified" }.sumOf { it.amountInr }
    val pendingRevenue = payments.filter { it.status == "pending" }.sumOf { it.amountInr }
    val totalAttendance = liveClasses.sumOf { it.attendeeUids.size }

    val reportText = buildString {
        append("AL MAQRA — ACADEMY PERFORMANCE REPORT\n")
        append("Total Registered Students: ${users.size}\n")
        append("Total Course Enrollments: ${enrollments.size}\n")
        append("Verified Revenue: ₹$verifiedRevenue\n")
        append("Pending Verification Revenue: ₹$pendingRevenue\n")
        append("Scheduled Live Classes: ${liveClasses.size}\n")
        append("Total Live Attendance Check-ins: $totalAttendance\n")
        append("Issued Certificates: ${certificates.size}\n")
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Academy Executive Summary", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(reportText, style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { ExternalIntents.shareText(context, "AL MAQRA Academy Report", reportText) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export / Share Report")
                }
            }
        }
    }
}

@Composable
fun AdminSettingsPanel(config: AcademyConfig, vm: AdminViewModel) {
    var whatsapp by remember(config) { mutableStateOf(config.whatsappNumber) }
    var upiId by remember(config) { mutableStateOf(config.upiId) }
    var upiPayee by remember(config) { mutableStateOf(config.upiPayeeName) }
    var notice by remember(config) { mutableStateOf(config.assessmentNotice) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Academy Payment & Support Configuration", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Support & Enrollment Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("Official Academy UPI ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = upiPayee,
                    onValueChange = { upiPayee = it },
                    label = { Text("UPI Payee Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notice,
                    onValueChange = { notice = it },
                    label = { Text("Student Teacher Assessment Notice") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { vm.saveSettings(whatsapp.trim(), upiId.trim(), upiPayee.trim(), notice.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_settings_btn")
                ) {
                    Text("Save Academy Configuration", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
