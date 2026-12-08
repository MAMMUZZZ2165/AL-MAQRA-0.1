package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.CertificatePdfExporter
import com.example.core.DailyQuotesCodec
import com.example.core.ExternalIntents
import com.example.core.RazorpayCheckoutBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.model.AcademyConfig
import com.example.data.model.AppNotification
import com.example.data.model.Assessment
import com.example.data.model.Certificate
import com.example.data.model.DailyWisdomItem
import com.example.data.model.Enrollment
import com.example.data.model.FeedbackEntry
import com.example.data.model.Invitation
import com.example.data.model.LiveClass
import com.example.data.model.LoginLog
import com.example.data.model.PaymentRecord
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun moduleFieldColors() = OutlinedTextFieldDefaults.colors(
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
fun AdminPaymentsPanel(payments: List<PaymentRecord>, vm: AdminViewModel) {
    var filter by remember { mutableStateOf("all") }
    val filtered = remember(payments, filter) {
        if (filter == "all") payments else payments.filter { it.status == filter }
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("all", "pending", "verified", "failed", "refunded")) { st ->
                    FilterChip(
                        selected = filter == st,
                        onClick = { filter = st },
                        label = { Text(st.replaceFirstChar { it.uppercaseChar() }) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SmokedGlassPillFill,
                            labelColor = CreamBeige,
                            selectedContainerColor = CreamBeige,
                            selectedLabelColor = DarkEmerald
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filter == st,
                            borderColor = GlassBorderCream,
                            selectedBorderColor = CreamBeige
                        )
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.ReceiptLong, "No payment records", "Submitted Razorpay & WhatsApp payment verification requests appear here.") }
        } else {
            items(filtered, key = { it.id }) { pay ->
                val (bg, fg) = when (pay.status) {
                    "verified" -> EmeraldSoftTint to SoftEmerald
                    "failed" -> StatusErrorBg to StatusErrorText
                    "refunded" -> SmokedGlassPillFill to OnGlassInkMuted
                    else -> StatusWarningBg to StatusWarningText
                }
                val paymentRef = pay.razorpayPaymentId.ifBlank { pay.upiReference }
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${pay.studentName} • ₹${pay.amountInr}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        StatusPill(pay.status.uppercase(), bg, fg)
                    }
                    Text("${pay.courseTitle} (${pay.planLabel}) • ${pay.method}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    if (paymentRef.isNotBlank()) {
                        Text("Razorpay ID: $paymentRef", style = MaterialTheme.typography.labelSmall, color = CreamBeige)
                    }
                    if (pay.receiptNumber.isNotBlank()) {
                        Text("Receipt: ${pay.receiptNumber}", style = MaterialTheme.typography.labelSmall, color = SoftEmerald, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { vm.updatePaymentStatus(pay, "verified", "Verified by AL MAQRA Admin.") },
                            enabled = pay.status != "verified",
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            modifier = Modifier.weight(1f).testTag("verify_pay_${pay.id}")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Verify", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { vm.updatePaymentStatus(pay, "failed", "Razorpay payment ID could not be matched. Please confirm on WhatsApp.") },
                            enabled = pay.status != "failed",
                            border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(0.8f)
                        ) { Text("Fail", color = StatusErrorText) }
                        OutlinedButton(
                            onClick = { vm.updatePaymentStatus(pay, "refunded", "Refund processed.") },
                            enabled = pay.status != "refunded",
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.weight(0.9f)
                        ) { Text("Refund", color = CreamBeige) }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInvitationsPanel(invitations: List<Invitation>, vm: AdminViewModel) {
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (invitations.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.CardGiftcard, "No referral invitations yet", "Student referral shares appear here so you can award ₹250 discounts.") }
        } else {
            items(invitations, key = { it.id }) { inv ->
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${inv.referrerName} (${inv.referralCode})", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        StatusPill(inv.status.uppercase(), if (inv.status == "rewarded") EmeraldSoftTint else HeritageGoldSoft, if (inv.status == "rewarded") SoftEmerald else HeritageGold)
                    }
                    Text("Invitee: ${inv.inviteeLabel} • Discount: ₹${inv.discountInr}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    if (inv.status != "rewarded") {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { vm.rewardInvitation(inv) },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Award ₹${inv.discountInr} Credit to Referrer", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAttendancePanel(
    liveClasses: List<LiveClass>,
    users: List<UserProfile>,
    vm: AdminViewModel
) {
    val userMap = remember(users) { users.associateBy { it.userId } }
    var expandedClassId by remember { mutableStateOf<String?>(liveClasses.firstOrNull()?.id) }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (liveClasses.isEmpty()) {
            item {
                EmptyStateCard(
                    Icons.Rounded.Checklist,
                    "No attendance records",
                    "Auto-attendance with Joining Time, Left Time, and duration is logged automatically whenever students join a class."
                )
            }
        } else {
            items(liveClasses, key = { it.id }) { lc ->
                val isExpanded = expandedClassId == lc.id
                val attendeeNames = lc.attendeeUids.mapNotNull { userMap[it]?.displayName?.ifBlank { it } }
                ParchmentCard(
                    onClick = { expandedClassId = if (isExpanded) null else lc.id }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lc.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text("${lc.teacherName} • ${lc.scheduledLabel}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill("${lc.attendeeUids.size}/${lc.authorizedStudentUids.size.coerceAtLeast(1)}")
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle attendance logs",
                                tint = CreamBeige
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (attendeeNames.isEmpty()) "No attendees marked yet." else "Present: ${attendeeNames.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamBeige
                    )
                    if (isExpanded) {
                        val logsFlow = remember(lc.id) { vm.observeClassAttendanceLogs(lc.id) }
                        val logs by logsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = GlassBorderCream)
                        Spacer(Modifier.height(8.dp))
                        if (logs.isEmpty()) {
                            Text("Detailed Join & Left Time entries appear once participants join this session.", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                        } else {
                            logs.forEach { log ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.userName.ifBlank { log.userEmail.ifBlank { "Student" } },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val isLive = log.status == "in_room"
                                        val leftLabel = if (log.leftAtMillis > 0L) formatClockTime(log.leftAtMillis) else "In Class"
                                        val durLabel = when {
                                            log.durationMinutes > 0L -> "${log.durationMinutes} min"
                                            log.leftAtMillis > log.joinedAtMillis && log.joinedAtMillis > 0L ->
                                                formatElapsed(((log.leftAtMillis - log.joinedAtMillis) / 1000L).coerceAtLeast(1L))
                                            else -> "Active"
                                        }
                                        Text(
                                            text = "Joined: ${formatClockTime(log.joinedAtMillis)} • Left: $leftLabel • $durLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnGlassInkMuted
                                        )
                                    }
                                    StatusPill(
                                        text = if (log.status == "in_room") "LIVE" else "DONE",
                                        containerColor = if (log.status == "in_room") EmeraldSoftTint else SmokedGlassPillFill,
                                        contentColor = if (log.status == "in_room") SoftEmerald else OnGlassInkMuted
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

@Composable
fun AdminAssessmentsPanel(assessments: List<Assessment>, users: List<UserProfile>, vm: AdminViewModel) {
    var selectedUid by remember(users) { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
    var courseTitle by remember { mutableStateOf("Tajweed Basics") }
    var recommended by remember { mutableStateOf("Tajweed Basics") }
    var level by remember { mutableStateOf("Beginner") }
    var score by remember { mutableStateOf("85") }
    var feedback by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Record Teacher Assessment", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(users.take(4), key = { it.userId.ifBlank { it.id } }) { u ->
                        FilterChip(
                            selected = selectedUid == u.userId,
                            onClick = { selectedUid = u.userId },
                            label = { Text(u.displayName.ifBlank { "Student" }.take(14)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedUid == u.userId,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Assessed For") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(recommended, { recommended = it }, label = { Text("Recommended") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(level, { level = it }, label = { Text("Assigned Level") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(score, { score = it.filter(Char::isDigit) }, label = { Text("Score %") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.6f))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(feedback, { feedback = it }, label = { Text("Teacher Remarks") }, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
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
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Assessment", fontWeight = FontWeight.Bold) }
            }
        }
        items(assessments, key = { it.id }) { a ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${a.studentName} • ${a.courseTitle}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    StatusPill("${a.scorePercent}%")
                }
                Text("Recommended: ${a.recommendedCourse} (${a.levelAssigned})", style = MaterialTheme.typography.bodySmall, color = CreamBeige)
                if (a.feedback.isNotBlank()) Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
        }
    }
}

@Composable
fun AdminCertificatesPanel(certificates: List<Certificate>, users: List<UserProfile>, vm: AdminViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var studentSearch by remember { mutableStateOf("") }
    var selectedUid by remember(users) { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
    var courseTitle by remember { mutableStateOf("Tajweed Basics") }
    var teacherName by remember { mutableStateOf("Al Shaikh Salman") }
    var remarks by remember { mutableStateOf("Completed with excellence in Makharij and fluency.") }

    val matchingUsers = remember(users, studentSearch) {
        if (studentSearch.isBlank()) users
        else users.filter { u ->
            u.displayName.contains(studentSearch, ignoreCase = true) ||
                u.email.contains(studentSearch, ignoreCase = true)
        }
    }
    val selectedStudent = remember(users, selectedUid) {
        users.firstOrNull { it.userId == selectedUid }
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Issue Official Certificate", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                InstantSearchBar(
                    query = studentSearch,
                    onQueryChange = { studentSearch = it },
                    placeholder = "Search student by name or email...",
                    testTag = "admin_cert_student_search"
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(matchingUsers, key = { it.userId.ifBlank { it.id } }) { u ->
                        val uid = u.userId.ifBlank { u.id }
                        FilterChip(
                            selected = selectedUid == uid,
                            onClick = { selectedUid = uid },
                            label = { Text(u.displayName.ifBlank { u.email.substringBefore("@").ifBlank { "Student" } }.take(18)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedUid == uid,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                if (selectedStudent != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Selected: ${selectedStudent.displayName.ifBlank { "Student" }} (${selectedStudent.email})",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Course Completed") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(teacherName, { teacherName = it }, label = { Text("Certifying Teacher") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(remarks, { remarks = it }, label = { Text("Remarks") }, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val student = selectedStudent ?: return@Button
                        vm.issueCertificate(
                            student.userId.ifBlank { student.id },
                            student.displayName.ifBlank { "Student" },
                            courseTitle.trim(),
                            teacherName.trim(),
                            remarks.trim()
                        )
                    },
                    enabled = selectedStudent != null && courseTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_issue_certificate_btn")
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Issue Certificate", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Text(
                text = "Issued Certificates (${certificates.size})",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
        }
        if (certificates.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "No Certificates Issued Yet",
                    subtitle = "Select a student above and issue an official AL MAQRA certificate."
                )
            }
        } else {
            items(certificates, key = { it.id }) { c ->
                ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${c.studentName} • ${c.courseTitle}", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text("${c.certificateNumber} • ${c.issuedDateLabel} • ${c.teacherName}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        }
                    }
                    if (c.remarks.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(c.remarks, style = MaterialTheme.typography.bodySmall, color = CreamBeige)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val res = withContext(Dispatchers.IO) {
                                        CertificatePdfExporter.downloadCertificatePdf(context, c)
                                    }
                                    res.onSuccess { savedAt ->
                                        Toast.makeText(context, "Saved PDF: $savedAt", Toast.LENGTH_LONG).show()
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.localizedMessage ?: "Download failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("admin_download_cert_${c.id}")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download PDF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.shareText(
                                    context,
                                    "AL MAQRA Certificate",
                                    "AL MAQRA QUR'AN ACADEMY CERTIFICATE\nAwarded to: ${c.studentName}\nProgram: ${c.courseTitle}\nCertificate No: ${c.certificateNumber}\nTeacher: ${c.teacherName}\nIssued: ${c.issuedDateLabel}"
                                )
                            },
                            border = BorderStroke(1.dp, GlassBorderCream),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("admin_share_cert_${c.id}")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share certificate", tint = CreamBeige, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsPanel(notifications: List<AppNotification>, users: List<UserProfile>, vm: AdminViewModel) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var confirmClearAll by remember { mutableStateOf(false) }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            containerColor = SmokedSheetSurface,
            title = { Text("Clear All Notifications?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently delete all ${notifications.size} notifications across all student accounts.",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClearAll = false
                        vm.clearAllNotifications()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("admin_confirm_clear_all_notifications_btn")
                ) { Text("Clear All", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Broadcast Academy Announcement", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Notification Title") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(body, { body = it }, label = { Text("Announcement Message") }, minLines = 2, shape = RoundedCornerShape(14.dp), colors = moduleFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (title.isBlank() || body.isBlank()) return@Button
                        val uids = users.map { it.userId }.filter { it.isNotBlank() }
                        vm.broadcastNotification(uids, title.trim(), body.trim(), "announcement")
                        title = ""; body = ""
                    },
                    enabled = title.isNotBlank() && body.isNotBlank() && users.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Send to All Students (${users.size})", fontWeight = FontWeight.Bold) }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sent Notifications (${notifications.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                if (notifications.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { confirmClearAll = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_clear_all_notifications_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear All", color = StatusErrorText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Campaign,
                    title = "No Active Notifications",
                    subtitle = "Broadcast an announcement above to notify students immediately."
                )
            }
        } else {
            items(notifications.take(40), key = { it.id }) { n ->
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                        }
                        IconButton(
                            onClick = { vm.deleteNotification(n.id) },
                            modifier = Modifier.testTag("admin_delete_notification_${n.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete notification", tint = StatusErrorText)
                        }
                    }
                }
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

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard {
                Text("Academy Executive Summary", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(reportText, style = MaterialTheme.typography.bodyMedium, color = CreamBeige)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { ExternalIntents.shareText(context, "AL MAQRA Academy Report", reportText) },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export / Share Report", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminSettingsPanel(config: AcademyConfig, vm: AdminViewModel) {
    var whatsapp by remember(config) { mutableStateOf(config.whatsappNumber) }
    var whatsappChannelUrl by remember(config) {
        mutableStateOf(ExternalIntents.resolveOfficialWhatsAppGroupUrl(config.whatsappChannelUrl))
    }
    var merchantName by remember(config) { mutableStateOf(config.razorpayMerchantName) }
    var razorpayKeyId by remember(config) { mutableStateOf(config.razorpayKeyId) }
    var razorpayLink by remember(config) { mutableStateOf(config.razorpayPaymentLink) }
    var specialDayBadge by remember(config) { mutableStateOf(config.specialDayBadge) }
    var specialDayTitle by remember(config) { mutableStateOf(config.specialDayTitle) }
    var specialDayArabic by remember(config) { mutableStateOf(config.specialDayArabic) }
    var specialDayNote by remember(config) { mutableStateOf(config.specialDayNote) }
    var notice by remember(config) { mutableStateOf(config.assessmentNotice) }
    var quranEnabled by remember(config) { mutableStateOf(config.quranEnabled) }
    var specialDayEnabled by remember(config) { mutableStateOf(config.specialDayEnabled) }
    var dailyQuotesEnabled by remember(config) { mutableStateOf(config.dailyQuotesEnabled) }

    val activeQuotes = remember(config.customDailyQuotes) {
        DailyQuotesCodec.resolveQuotes(config.customDailyQuotes)
    }
    val isUsingCustomQuotes = config.customDailyQuotes.isNotEmpty()
    var showQuoteDialog by remember { mutableStateOf(false) }
    var editingQuoteIndex by remember { mutableStateOf<Int?>(null) }
    var quoteArabicInput by remember { mutableStateOf("") }
    var quoteTranslationInput by remember { mutableStateOf("") }
    var quoteReferenceInput by remember { mutableStateOf("") }

    if (showQuoteDialog) {
        AlertDialog(
            onDismissRequest = { showQuoteDialog = false },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = if (editingQuoteIndex == null) "Add Daily Qur'an Quote" else "Edit Daily Qur'an Quote",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quoteArabicInput,
                        onValueChange = { quoteArabicInput = it },
                        label = { Text("Arabic Verse / Quote") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_quote_arabic_input"),
                        colors = moduleFieldColors()
                    )
                    OutlinedTextField(
                        value = quoteTranslationInput,
                        onValueChange = { quoteTranslationInput = it },
                        label = { Text("English Translation / Message") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_quote_translation_input"),
                        colors = moduleFieldColors()
                    )
                    OutlinedTextField(
                        value = quoteReferenceInput,
                        onValueChange = { quoteReferenceInput = it },
                        label = { Text("Reference (e.g. Surah Al-Muzzammil 73:4)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_quote_reference_input"),
                        colors = moduleFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tr = quoteTranslationInput.trim()
                        val ar = quoteArabicInput.trim()
                        if (tr.isNotBlank() || ar.isNotBlank()) {
                            val updatedList = activeQuotes.toMutableList()
                            val newItem = DailyWisdomItem(
                                arabic = ar.ifBlank { "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيم" },
                                translation = tr.ifBlank { ar },
                                reference = quoteReferenceInput.trim().ifBlank { "AL MAQRA Daily Wisdom" }
                            )
                            val idx = editingQuoteIndex
                            if (idx != null && idx in updatedList.indices) {
                                updatedList[idx] = newItem
                            } else {
                                updatedList.add(0, newItem)
                            }
                            vm.saveCustomDailyQuotes(config, DailyQuotesCodec.toEncodedList(updatedList))
                            showQuoteDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("admin_save_quote_confirm_btn")
                ) {
                    Text("Save Quote", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuoteDialog = false }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    val razorpayStatusText = remember(razorpayKeyId, razorpayLink) {
        when {
            RazorpayCheckoutBridge.isSdkKeyConfigured(razorpayKeyId) ->
                "Razorpay In-App Checkout: ACTIVE"
            RazorpayCheckoutBridge.isValidRazorpayPageUrl(razorpayLink) ->
                "Razorpay Hosted Payment Link: ACTIVE"
            else ->
                "Configure a publishable Razorpay Key ID (rzp_live_... / rzp_test_...) or Payment Link (https://rzp.io/...) below."
        }
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ParchmentCard(
                borderColor = if (quranEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Mishary Qur'an Offline MP3 Audio", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (quranEnabled) "ON — Visible on Home & Side Panel for offline listening"
                                else "OFF — Hidden from Home, available in Side Panel for Admin",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                        }
                    }
                    Switch(
                        checked = quranEnabled,
                        onCheckedChange = { checked ->
                            quranEnabled = checked
                            vm.toggleQuranEnabled(config, checked)
                        },
                        modifier = Modifier.testTag("settings_quran_toggle"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
            }
        }

        item {
            ParchmentCard(
                borderColor = if (specialDayEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Special Day Banner (Home)", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (specialDayEnabled) "ON — Jumu'ah / Hijri / Custom Special Day card shown on Home"
                                else "OFF — Hidden from Home page",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                        }
                    }
                    Switch(
                        checked = specialDayEnabled,
                        onCheckedChange = { checked ->
                            specialDayEnabled = checked
                            vm.toggleSpecialDayEnabled(config, checked)
                        },
                        modifier = Modifier.testTag("settings_special_day_toggle"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
            }
        }

        // Dedicated Admin Special Day Banner Editor
        item {
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Edit Special Day Banner",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Customize the Home Special Day banner for all users, or reset to automatic Hijri / Jumu'ah detection.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassInkMuted
                        )
                    }
                    IconButton(
                        onClick = {
                            specialDayBadge = ""
                            specialDayTitle = ""
                            specialDayArabic = ""
                            specialDayNote = ""
                            vm.saveSpecialDayBanner(config, "", "", "", "")
                        },
                        modifier = Modifier.testTag("admin_reset_special_day_btn")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset to automatic Hijri banner", tint = CreamBeige)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = specialDayBadge,
                    onValueChange = { specialDayBadge = it },
                    label = { Text("Banner Badge (e.g. JUMU'AH MUBARAK, RAMADAN SPECIAL)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_special_day_badge_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = specialDayArabic,
                    onValueChange = { specialDayArabic = it },
                    label = { Text("Arabic Greeting (e.g. جُمُعَةٌ مُبَارَكَة)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_special_day_arabic_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = specialDayTitle,
                    onValueChange = { specialDayTitle = it },
                    label = { Text("Banner Headline Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_special_day_title_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = specialDayNote,
                    onValueChange = { specialDayNote = it },
                    label = { Text("Special Day Message / Note") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_special_day_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        vm.saveSpecialDayBanner(
                            currentConfig = config,
                            badge = specialDayBadge.trim(),
                            title = specialDayTitle.trim(),
                            arabic = specialDayArabic.trim(),
                            note = specialDayNote.trim()
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_special_day_btn")
                ) {
                    Text("Save Special Day Banner", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            ParchmentCard(
                borderColor = if (dailyQuotesEnabled) CreamBeige.copy(alpha = 0.65f) else GlassBorderCream
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Daily Qur'an Quotes (Home)", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (dailyQuotesEnabled) "ON — Auto-sliding Qur'an quotes shown on Home"
                                else "OFF — Hidden from Home page",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                        }
                    }
                    Switch(
                        checked = dailyQuotesEnabled,
                        onCheckedChange = { checked ->
                            dailyQuotesEnabled = checked
                            vm.toggleDailyQuotesEnabled(config, checked)
                        },
                        modifier = Modifier.testTag("settings_daily_quotes_toggle"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill,
                            uncheckedBorderColor = GlassBorderCream
                        )
                    )
                }
            }
        }

        // Dedicated Admin Daily Quotes Editor
        item {
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Manage Daily Qur'an Quotes (${activeQuotes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isUsingCustomQuotes) "Showing custom Admin quotes on Home"
                            else "Showing default quotes — add or edit to customize",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassInkMuted
                        )
                    }
                    if (isUsingCustomQuotes) {
                        TextButton(
                            onClick = { vm.saveCustomDailyQuotes(config, emptyList()) },
                            modifier = Modifier.testTag("admin_reset_quotes_btn")
                        ) {
                            Text("Reset", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        editingQuoteIndex = null
                        quoteArabicInput = ""
                        quoteTranslationInput = ""
                        quoteReferenceInput = ""
                        showQuoteDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_daily_quote_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add New Daily Quote", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                activeQuotes.forEachIndexed { idx, quote ->
                    if (idx > 0) HorizontalDivider(color = GlassBorderCream, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (quote.arabic.isNotBlank()) {
                                Text(
                                    text = quote.arabic,
                                    fontFamily = AmiriArabic,
                                    fontSize = 18.sp,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "\"${quote.translation}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                            Text(
                                text = quote.reference,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    editingQuoteIndex = idx
                                    quoteArabicInput = quote.arabic
                                    quoteTranslationInput = quote.translation
                                    quoteReferenceInput = quote.reference
                                    showQuoteDialog = true
                                },
                                modifier = Modifier.testTag("admin_edit_quote_$idx")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit quote", tint = CreamBeige, modifier = Modifier.size(18.dp))
                            }
                            if (activeQuotes.size > 1) {
                                IconButton(
                                    onClick = {
                                        val remaining = activeQuotes.toMutableList().apply { removeAt(idx) }
                                        vm.saveCustomDailyQuotes(config, DailyQuotesCodec.toEncodedList(remaining))
                                    },
                                    modifier = Modifier.testTag("admin_delete_quote_$idx")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete quote", tint = StatusErrorText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ParchmentCard {
                Text("WhatsApp Community, Razorpay & Notices", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Permanent Google Meet Host: ${ExternalIntents.OFFICIAL_MEET_ACCOUNT}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamBeige
                )
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    text = razorpayStatusText,
                    containerColor = if (RazorpayCheckoutBridge.isSdkKeyConfigured(razorpayKeyId) || RazorpayCheckoutBridge.isValidRazorpayPageUrl(razorpayLink)) EmeraldSoftTint else StatusWarningBg,
                    contentColor = if (RazorpayCheckoutBridge.isSdkKeyConfigured(razorpayKeyId) || RazorpayCheckoutBridge.isValidRazorpayPageUrl(razorpayLink)) SoftEmerald else StatusWarningText
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Support & Enrollment Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = whatsappChannelUrl,
                    onValueChange = { whatsappChannelUrl = it },
                    label = { Text("Official AL MAQRA WhatsApp Group / Channel Link (Post-Login Popup)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_whatsapp_channel_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = merchantName,
                    onValueChange = { merchantName = it },
                    label = { Text("Razorpay Merchant Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = razorpayKeyId,
                    onValueChange = { razorpayKeyId = it },
                    label = { Text("Razorpay Publishable Key ID (rzp_live_... or rzp_test_...)") },
                    supportingText = { Text("Publishable Key ID only — never enter your Razorpay Key Secret.", color = OnGlassInkMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = CreamBeige) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_razorpay_key_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = razorpayLink,
                    onValueChange = { razorpayLink = it },
                    label = { Text("Razorpay Payment Page Link (Optional, https://rzp.io/...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_razorpay_link_input"),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notice,
                    onValueChange = { notice = it },
                    label = { Text("Student Teacher Assessment Notice") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = moduleFieldColors()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        vm.saveSettings(
                            whatsapp = whatsapp.trim(),
                            razorpayMerchantName = merchantName.trim(),
                            razorpayPaymentLink = razorpayLink.trim(),
                            notice = notice.trim(),
                            specialDayNote = specialDayNote.trim(),
                            quranEnabled = quranEnabled,
                            razorpayKeyId = razorpayKeyId.trim(),
                            selfLearningEnabled = config.selfLearningEnabled,
                            kidsQaidaEnabled = config.kidsQaidaEnabled,
                            specialDayEnabled = specialDayEnabled,
                            dailyQuotesEnabled = dailyQuotesEnabled,
                            whatsappChannelUrl = whatsappChannelUrl.trim().ifBlank { ExternalIntents.OFFICIAL_WHATSAPP_CHANNEL_URL },
                            specialDayBadge = specialDayBadge.trim(),
                            specialDayTitle = specialDayTitle.trim(),
                            specialDayArabic = specialDayArabic.trim(),
                            customDailyQuotes = config.customDailyQuotes
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_settings_btn")
                ) {
                    Text("Save Academy Configuration", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminLoginInfoPanel(
    loginLogs: List<LoginLog>,
    users: List<UserProfile>,
    vm: AdminViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var pendingDeleteLog by remember { mutableStateOf<LoginLog?>(null) }

    val now = remember(loginLogs.size) { System.currentTimeMillis() }
    val last24hCount = remember(loginLogs, now) {
        loginLogs.count { now - it.loggedInAtMillis <= 86_400_000L }
    }
    val uniqueSignedInUsers = remember(loginLogs) {
        loginLogs.map { it.userId.ifBlank { it.email } }.filter { it.isNotBlank() }.distinct().size
    }
    val userById = remember(users) { users.associateBy { it.userId } }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()) }

    val filteredLogs = remember(loginLogs, searchQuery) {
        if (searchQuery.isBlank()) loginLogs
        else loginLogs.filter { log ->
            log.displayName.contains(searchQuery, ignoreCase = true) ||
                log.email.contains(searchQuery, ignoreCase = true) ||
                log.role.contains(searchQuery, ignoreCase = true) ||
                log.deviceModel.contains(searchQuery, ignoreCase = true)
        }
    }

    if (pendingDeleteLog != null) {
        val target = pendingDeleteLog!!
        AlertDialog(
            onDismissRequest = { pendingDeleteLog = null },
            containerColor = SmokedSheetSurface,
            title = { Text("Delete Login Record?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Remove login record for ${target.displayName.ifBlank { target.email }}?", color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteLoginLog(target.id)
                        pendingDeleteLog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald)
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLog = null }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ParchmentCard(modifier = Modifier.weight(1f), borderColor = GlassBorderCream) {
                    Text("Total Logins", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text("${loginLogs.size}", style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                ParchmentCard(modifier = Modifier.weight(1f), borderColor = HeritageGold.copy(alpha = 0.40f)) {
                    Text("Last 24h", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text("$last24hCount", style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                ParchmentCard(modifier = Modifier.weight(1f)) {
                    Text("Accounts", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text("${uniqueSignedInUsers.coerceAtLeast(users.size)}", style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            InstantSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search by name, email, role, or device...",
                testTag = "admin_login_info_search"
            )
        }

        if (filteredLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Login,
                    title = "No Login Activity Recorded Yet",
                    subtitle = "Whenever a student, teacher, HOD, or admin signs in, their name, email, role, device, and timestamp appear here automatically."
                )
            }
        } else {
            items(filteredLogs, key = { it.id }) { log ->
                val userProfile = userById[log.userId]
                val totalLogins = userProfile?.loginCount?.takeIf { it > 0L }
                val roleLabel = log.role.ifBlank { "student" }.replace('_', ' ').uppercase()
                val timeText = if (log.loggedInAtMillis > 0L) dateFmt.format(Date(log.loggedInAtMillis)) else "Just now"
                ParchmentCard(modifier = Modifier.testTag("login_log_card_${log.id}")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.displayName.ifBlank { log.email.substringBefore("@").ifBlank { "User" } },
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = log.email.ifBlank { "UID: ${log.userId.take(10)}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = CreamBeige
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(
                                text = roleLabel,
                                containerColor = if (log.role == "student") SmokedGlassPillFill else HeritageGoldSoft,
                                contentColor = if (log.role == "student") CreamBeige else HeritageGold
                            )
                            IconButton(
                                onClick = { pendingDeleteLog = log },
                                modifier = Modifier.testTag("delete_login_log_${log.id}")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete login record", tint = StatusErrorText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Devices, contentDescription = null, tint = OnGlassInkMuted, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${log.deviceModel.ifBlank { "Android" }} (${log.androidVersion.ifBlank { "Android" }})",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassInkMuted
                            )
                        }
                        if (totalLogins != null) {
                            Text(
                                text = "$totalLogins login${if (totalLogins == 1L) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamBeige,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Signed in: $timeText • Google Sign-In",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun AdminFeedbackPanel(
    feedbacks: List<FeedbackEntry>,
    vm: AdminViewModel
) {
    var filterStatus by remember { mutableStateOf("all") } // all, new, reviewed
    var searchQuery by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<FeedbackEntry?>(null) }
    var replyingFeedback by remember { mutableStateOf<FeedbackEntry?>(null) }
    var replyText by remember { mutableStateOf("") }
    var confirmClearAll by remember { mutableStateOf(false) }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()) }
    val newCount = remember(feedbacks) { feedbacks.count { it.status == "new" } }
    val avgRating = remember(feedbacks) {
        if (feedbacks.isEmpty()) 0.0 else feedbacks.map { it.rating }.average()
    }

    val filtered = remember(feedbacks, filterStatus, searchQuery) {
        feedbacks.filter { fb ->
            val statusOk = filterStatus == "all" || fb.status.equals(filterStatus, ignoreCase = true)
            val searchOk = searchQuery.isBlank() ||
                fb.studentName.contains(searchQuery, ignoreCase = true) ||
                fb.studentEmail.contains(searchQuery, ignoreCase = true) ||
                fb.category.contains(searchQuery, ignoreCase = true) ||
                fb.message.contains(searchQuery, ignoreCase = true)
            statusOk && searchOk
        }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SmokedSheetSurface,
            title = { Text("Delete Feedback?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Remove feedback from ${target.studentName.ifBlank { "Student" }}?", color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteFeedback(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald)
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            containerColor = SmokedSheetSurface,
            title = { Text("Clear All Feedbacks?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently delete all ${feedbacks.size} student feedback entries.",
                    color = OnGlassInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClearAll = false
                        vm.clearAllFeedbacks()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("admin_confirm_clear_all_feedbacks_btn")
                ) { Text("Clear All", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    if (replyingFeedback != null) {
        val target = replyingFeedback!!
        AlertDialog(
            onDismissRequest = { replyingFeedback = null },
            containerColor = SmokedSheetSurface,
            title = {
                Text(
                    text = "Reply to ${target.studentName.ifBlank { "Student" }}",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SmokedGlassPillFill,
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${target.message}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Your reply from AL MAQRA Admin") },
                        placeholder = { Text("JazakAllah Khair for your valuable feedback...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_feedback_reply_input"),
                        colors = moduleFieldColors()
                    )
                    Text(
                        text = "This reply will appear under the student's feedback and send them an in-app notification.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            vm.replyToFeedback(target, replyText.trim())
                            replyingFeedback = null
                            replyText = ""
                        }
                    },
                    enabled = replyText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    modifier = Modifier.testTag("admin_send_feedback_reply_btn")
                ) { Text("Send Reply", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { replyingFeedback = null }) {
                    Text("Cancel", color = CreamBeige)
                }
            }
        )
    }

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ParchmentCard(modifier = Modifier.weight(1f), borderColor = GlassBorderCream) {
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text("${feedbacks.size}", style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                ParchmentCard(modifier = Modifier.weight(1f), borderColor = HeritageGold.copy(alpha = 0.40f)) {
                    Text("New", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text("$newCount", style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                ParchmentCard(modifier = Modifier.weight(1f)) {
                    Text("Avg Rating", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    Text(
                        text = if (feedbacks.isEmpty()) "—" else String.format(Locale.US, "%.1f ★", avgRating),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            InstantSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search feedback by student, category, or text...",
                testTag = "admin_feedback_search"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    listOf(
                        "all" to "All (${feedbacks.size})",
                        "new" to "New ($newCount)",
                        "reviewed" to "Reviewed (${feedbacks.size - newCount})"
                    )
                ) { (key, label) ->
                    FilterChip(
                        selected = filterStatus == key,
                        onClick = { filterStatus = key },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("admin_feedback_filter_$key"),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SmokedGlassPillFill,
                            labelColor = CreamBeige,
                            selectedContainerColor = CreamBeige,
                            selectedLabelColor = DarkEmerald
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filterStatus == key,
                            borderColor = GlassBorderCream,
                            selectedBorderColor = CreamBeige
                        )
                    )
                }
            }
        }

        if (feedbacks.isNotEmpty()) {
            item {
                OutlinedButton(
                    onClick = { confirmClearAll = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().testTag("admin_clear_all_feedbacks_btn")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Clear All Feedbacks (${feedbacks.size})", color = StatusErrorText, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.RateReview,
                    title = "No Student Feedback Yet",
                    subtitle = "Feedback submitted from the Home page is saved directly here for Admin review and reply."
                )
            }
        } else {
            items(filtered, key = { it.id }) { fb ->
                val isReviewed = fb.status == "reviewed"
                val timeLabel = fb.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now"
                ParchmentCard(
                    modifier = Modifier.testTag("admin_feedback_card_${fb.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fb.studentName.ifBlank { "Student" },
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            if (fb.studentEmail.isNotBlank()) {
                                Text(
                                    text = fb.studentEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(
                                text = fb.category.ifBlank { "General" },
                                containerColor = SmokedGlassPillFill,
                                contentColor = CreamBeige
                            )
                            StatusPill(
                                text = if (isReviewed) "REVIEWED" else "NEW",
                                containerColor = if (isReviewed) EmeraldSoftTint else HeritageGoldSoft,
                                contentColor = if (isReviewed) SoftEmerald else HeritageGold
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (idx < fb.rating) HeritageGold else SmokedGlassBorderBottom,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassInkMuted
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = fb.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )

                    if (fb.adminNote.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SmokedGlassPillFill,
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Admin Reply",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = fb.adminNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                replyingFeedback = fb
                                replyText = fb.adminNote
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("reply_feedback_${fb.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (fb.adminNote.isNotBlank()) "Edit Reply" else "Reply",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { vm.markFeedbackReviewed(fb.id, !isReviewed, fb.adminNote) },
                            border = BorderStroke(1.dp, GlassBorderCream),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("toggle_feedback_review_${fb.id}")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isReviewed) "Reopen" else "Reviewed",
                                color = CreamBeige,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = { pendingDelete = fb },
                            modifier = Modifier.testTag("delete_feedback_${fb.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete feedback", tint = StatusErrorText)
                        }
                    }
                }
            }
        }
    }
}
