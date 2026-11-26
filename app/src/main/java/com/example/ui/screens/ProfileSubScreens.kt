package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.PaymentRecord
import com.example.data.model.StudyPlan
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted

@Composable
fun PaymentsReceiptsSubScreen(
    payments: List<PaymentRecord>,
    academyConfig: AcademyConfig,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.payments, onBack) }
        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = strings.payments,
                    subtitle = "Once you submit a course enrollment, its verification status and official receipts will appear here."
                )
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                val (pillLabel, pillBg, pillFg) = when (pay.status) {
                    "verified" -> Triple(strings.receiptVerified, EmeraldSoftTint, DeepForestGreen)
                    "failed" -> Triple(strings.receiptFailed, StatusErrorBg, StatusErrorText)
                    "refunded" -> Triple(strings.receiptRefunded, SecondaryParchment, TextForestMuted)
                    else -> Triple(strings.receiptPending, StatusWarningBg, StatusWarningText)
                }
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(pay.courseTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill(pillLabel, pillBg, pillFg)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${pay.planLabel} • ₹${pay.amountInr} • ${pay.method}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    if (pay.upiReference.isNotBlank()) {
                        Text("UTR / Reference: ${pay.upiReference}", style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                    }
                    if (pay.receiptNumber.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Official Receipt: ${pay.receiptNumber}", style = MaterialTheme.typography.labelMedium, color = SoftEmerald, fontWeight = FontWeight.Bold)
                    }
                    if (pay.adminNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Note: ${pay.adminNote}", style = MaterialTheme.typography.bodySmall, color = DeepForestGreen)
                    }
                    if (pay.status == "verified") {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val receiptText = buildString {
                                    append("AL MAQRA — OFFICIAL PAYMENT RECEIPT\n")
                                    append("Receipt No: ${pay.receiptNumber}\n")
                                    append("Student: ${pay.studentName}\n")
                                    append("Course: ${pay.courseTitle} (${pay.planLabel})\n")
                                    append("Amount Paid: ₹${pay.amountInr} via ${pay.method}\n")
                                    if (pay.upiReference.isNotBlank()) append("UTR Ref: ${pay.upiReference}\n")
                                    append("Status: VERIFIED\n")
                                    append("Support WhatsApp: ${academyConfig.whatsappNumber}")
                                }
                                ExternalIntents.shareText(context, "AL MAQRA Receipt ${pay.receiptNumber}", receiptText)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.shareReceipt)
                        }
                    } else if (pay.status == "pending") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openWhatsApp(
                                    context,
                                    "Assalamu Alaikum! Checking verification for my payment of ₹${pay.amountInr} for ${pay.courseTitle}. UTR: ${pay.upiReference.ifBlank { "Shared via screenshot" }}",
                                    academyConfig.whatsappNumber
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.confirmOnWhatsapp, color = DeepForestGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonationsSubScreen(
    academyConfig: AcademyConfig,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader("${strings.donations} • ${strings.donationsSubtitle}", onBack) }
        item {
            ParchmentCard(containerColor = DeepForestGreen, borderColor = DeepForestGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Support Qur'an Education", style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sponsor deserving students who cannot afford monthly Qur'an & Tajweed classes. Every letter recited becomes ongoing charity (Sadaqah Jariyah).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryParchment.copy(alpha = 0.9f)
                )
            }
        }
        item {
            ParchmentCard {
                Text("Official Academy UPI", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = SecondaryParchment,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(academyConfig.upiPayeeName, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                            Text(academyConfig.upiId, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { ExternalIntents.copyToClipboard(context, "AL MAQRA UPI", academyConfig.upiId) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", tint = DeepForestGreen)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        ExternalIntents.openWhatsApp(
                            context,
                            "Assalamu Alaikum AL MAQRA! I would like to contribute Sadaqah Jariyah to sponsor Qur'an students.",
                            academyConfig.whatsappNumber
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm Sadaqah on WhatsApp")
                }
            }
        }
    }
}

@Composable
fun StudyPlansSubScreen(
    plans: List<StudyPlan>,
    onBack: () -> Unit,
    onCreatePlan: (String, String, Long, Long) -> Unit,
    onCheckIn: (StudyPlan) -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("20") }
    var daysText by remember { mutableStateOf("30") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerStudyPlans, onBack) }
        item {
            ParchmentCard {
                Text("Create Personal Study Plan", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Plan Title (e.g., Juz 'Amma in 30 Days)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Daily Target (e.g., 1 page after Fajr)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter(Char::isDigit) },
                        label = { Text("Min/day") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                    )
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter(Char::isDigit) },
                        label = { Text("Total days") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        onCreatePlan(
                            title.trim(),
                            target.trim().ifBlank { "Daily Qur'an recitation" },
                            minutesText.toLongOrNull()?.coerceIn(5L, 240L) ?: 20L,
                            daysText.toLongOrNull()?.coerceIn(1L, 365L) ?: 30L
                        )
                        title = ""
                        target = ""
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_study_plan_btn")
                ) {
                    Text("Add Study Plan")
                }
            }
        }
        if (plans.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.MenuBook,
                    title = strings.drawerStudyPlans,
                    subtitle = "Create a structured daily recitation or Hifz habit plan above."
                )
            }
        } else {
            items(plans, key = { it.id }) { plan ->
                val frac = (plan.completedDays.toFloat() / plan.totalDays.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(plan.title, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill("${plan.completedDays}/${plan.totalDays}d")
                    }
                    Text("${plan.targetDescription} • ${plan.dailyMinutes} min/day", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                        color = SoftEmerald,
                        trackColor = SecondaryParchment
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onCheckIn(plan) },
                        enabled = plan.completedDays < plan.totalDays,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (plan.completedDays >= plan.totalDays) "Plan Completed!" else "Mark Today Complete")
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsSubScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubScreenHeader(strings.notificationsTitle, onBack) }
        if (notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Notifications,
                    title = strings.notificationsTitle,
                    subtitle = "Academy updates, payment verifications, and live class reminders will arrive here."
                )
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                ParchmentCard(
                    containerColor = if (item.read) PureWhite else EmeraldSoftTint,
                    onClick = { if (!item.read) onMarkRead(item.id) }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        if (!item.read) StatusPill("New", DeepForestGreen, PureWhite)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.body, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
            }
        }
    }
}

@Composable
fun ScheduleSubScreen(
    liveClasses: List<LiveClass>,
    enrollments: List<Enrollment>,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.schedule, onBack) }
        if (liveClasses.isEmpty() && enrollments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CalendarMonth,
                    title = strings.schedule,
                    subtitle = "No live classes or preferred schedules recorded yet."
                )
            }
        } else {
            items(liveClasses, key = { it.id }) { lc ->
                ParchmentCard {
                    Text(lc.title, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text("${lc.teacherName} • ${lc.scheduledLabel} (${lc.durationMinutes} min)", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
            }
            items(enrollments, key = { "enr_${it.id}" }) { enr ->
                ParchmentCard(containerColor = SecondaryParchment) {
                    Text(enr.courseTitle, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text("Preferred Slot: ${enr.preferredTiming.ifBlank { "To be finalized after assessment" }}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
            }
        }
    }
}

@Composable
fun AssessmentsSubScreen(
    assessments: List<Assessment>,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.tests, onBack) }
        if (assessments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Quiz,
                    title = strings.tests,
                    subtitle = "Your teacher placement evaluations and recitation test scores will appear here."
                )
            }
        } else {
            items(assessments, key = { it.id }) { a ->
                ParchmentCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(a.courseTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        StatusPill("${a.scorePercent}%")
                    }
                    Text("Teacher: ${a.teacherName} • Level: ${a.levelAssigned.ifBlank { "Assessed" }}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    if (a.recommendedCourse.isNotBlank()) {
                        Text("Recommended Track: ${a.recommendedCourse}", style = MaterialTheme.typography.labelMedium, color = SoftEmerald)
                    }
                    if (a.feedback.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = DeepForestGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsSubScreen(
    profile: UserProfile,
    juzList: List<JuzProgress>,
    certificates: List<Certificate>,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val completedJuz = juzList.count { it.status == "completed" }
    val badges = listOf(
        Triple("First Recitation", "Started your AL MAQRA Qur'an journey", true),
        Triple("7-Day Consistency", "Maintain a 7-day daily reading streak", profile.streakDays >= 7L),
        Triple("First Juz Mastered", "Complete any 1 full Juz in your tracker", completedJuz >= 1),
        Triple("5 Juz Milestone", "Complete 5 full Juz of the Holy Qur'an", completedJuz >= 5),
        Triple("Active Attendee", "Attend 5 or more live teacher sessions", profile.attendedSessionsCount >= 5L),
        Triple("Certified Scholar", "Earn your first AL MAQRA certificate", certificates.isNotEmpty())
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubScreenHeader(strings.achievements, onBack) }
        items(badges) { (title, desc, unlocked) ->
            ParchmentCard(containerColor = if (unlocked) HeritageGoldSoft else PureWhite) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) HeritageGoldDark else TextForestMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    }
                    StatusPill(
                        text = if (unlocked) "Unlocked" else "Locked",
                        containerColor = if (unlocked) DeepForestGreen else SecondaryParchment,
                        contentColor = if (unlocked) PureWhite else TextForestMuted
                    )
                }
            }
        }
    }
}

@Composable
fun CertificatesSubScreen(
    certificates: List<Certificate>,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.certificates, onBack) }
        if (certificates.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = strings.certificates,
                    subtitle = "Certificates issued by AL MAQRA administrators upon completing courses will appear here."
                )
            }
        } else {
            items(certificates, key = { it.id }) { cert ->
                ParchmentCard(containerColor = HeritageGoldSoft, borderColor = HeritageGold) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HeritageGoldDark, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(cert.courseTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            Text("Certificate No: ${cert.certificateNumber}", style = MaterialTheme.typography.labelSmall, color = HeritageGoldDark)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Awarded to ${cert.studentName}", style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen, fontWeight = FontWeight.SemiBold)
                    Text("Instructor: ${cert.teacherName} • Issued: ${cert.issuedDateLabel}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                    if (cert.remarks.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(cert.remarks, style = MaterialTheme.typography.bodySmall, color = DeepForestGreen)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            ExternalIntents.shareText(
                                context,
                                "AL MAQRA Certificate",
                                "AL MAQRA QUR'AN ACADEMY CERTIFICATE\nAwarded to: ${cert.studentName}\nProgram: ${cert.courseTitle}\nCertificate No: ${cert.certificateNumber}\nTeacher: ${cert.teacherName}\nIssued: ${cert.issuedDateLabel}"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share Certificate")
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherNotesSubScreen(
    profile: UserProfile,
    assessments: List<Assessment>,
    juzList: List<JuzProgress>,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val notes = buildList {
        if (profile.teacherNotesSummary.isNotBlank()) add("General Guidance" to profile.teacherNotesSummary)
        assessments.filter { it.feedback.isNotBlank() }.forEach {
            add("${it.courseTitle} • ${it.teacherName}" to it.feedback)
        }
        juzList.filter { it.teacherNotes.isNotBlank() }.forEach {
            add("Juz ${it.juzNumber}" to it.teacherNotes)
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.teacherNotes, onBack) }
        if (notes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.EditNote,
                    title = strings.teacherNotes,
                    subtitle = "Teacher notes on your Tajweed pronunciation and memorization milestones will appear here."
                )
            }
        } else {
            items(notes) { (header, body) ->
                ParchmentCard {
                    Text(header, style = MaterialTheme.typography.titleSmall, color = SoftEmerald, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                }
            }
        }
    }
}

@Composable
fun InviteFriendsSubScreen(
    profile: UserProfile,
    invitations: List<Invitation>,
    academyConfig: AcademyConfig,
    onBack: () -> Unit,
    onRecordShare: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val code = profile.referralCode.ifBlank { "MAQRA-FRIEND" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerInviteFriends, onBack) }
        item {
            ParchmentCard(containerColor = HeritageGoldSoft, borderColor = HeritageGold) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = HeritageGoldDark, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(strings.referralTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(strings.referralBody, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Your Referral Code", style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                        Text(code, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { ExternalIntents.copyToClipboard(context, "Referral Code", code) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code", tint = DeepForestGreen)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Earned Referral Credit: ₹${profile.referralCreditsInr}", style = MaterialTheme.typography.labelLarge, color = DeepForestGreen)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRecordShare()
                        ExternalIntents.shareText(
                            context,
                            "Join AL MAQRA Qur'an Academy",
                            "Assalamu Alaikum! Join AL MAQRA to recite the Holy Qur'an with proper Tajweed. Use my referral code $code to book a Free Trial & earn ₹${academyConfig.referralRewardInr} off! WhatsApp: ${academyConfig.whatsappNumber}"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareReferralCta)
                }
            }
        }
        items(invitations, key = { it.id }) { inv ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(inv.inviteeLabel.ifBlank { "Referral Share" }, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                    StatusPill(inv.status.replaceFirstChar { it.uppercaseChar() })
                }
                Text("Code: ${inv.referralCode} • Reward: ₹${inv.discountInr}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
    }
}
