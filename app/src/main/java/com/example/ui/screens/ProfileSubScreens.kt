package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AlMaqraNotificationManager
import android.widget.Toast
import com.example.core.ExternalIntents
import com.example.core.RazorpayCheckoutBridge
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
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurfaceElevated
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
                    "verified" -> Triple(strings.receiptVerified, EmeraldSoftTint, SoftEmerald)
                    "failed" -> Triple(strings.receiptFailed, StatusErrorBg, StatusErrorText)
                    "refunded" -> Triple(strings.receiptRefunded, SmokedGlassPillFill, OnGlassInkMuted)
                    else -> Triple(strings.receiptPending, StatusWarningBg, StatusWarningText)
                }
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(pay.courseTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                        StatusPill(pillLabel, pillBg, pillFg)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${pay.planLabel} • ₹${pay.amountInr} • ${pay.method}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    val paymentRef = pay.razorpayPaymentId.ifBlank { pay.upiReference }
                    if (paymentRef.isNotBlank()) {
                        Text("Razorpay / Ref ID: $paymentRef", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                    }
                    if (pay.receiptNumber.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Official Receipt: ${pay.receiptNumber}", style = MaterialTheme.typography.labelMedium, color = CreamBeige, fontWeight = FontWeight.Bold)
                    }
                    if (pay.adminNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Note: ${pay.adminNote}", style = MaterialTheme.typography.bodySmall, color = PureWhite)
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
                                    if (paymentRef.isNotBlank()) append("Razorpay ID: $paymentRef\n")
                                    append("Status: VERIFIED\n")
                                    append("Support WhatsApp: ${academyConfig.whatsappNumber}")
                                }
                                ExternalIntents.shareText(context, "AL MAQRA Receipt ${pay.receiptNumber}", receiptText)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.shareReceipt, fontWeight = FontWeight.Bold)
                        }
                    } else if (pay.status == "pending") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openWhatsApp(
                                    context,
                                    "Assalamu Alaikum! Checking verification for my Razorpay payment of ₹${pay.amountInr} for ${pay.courseTitle}. Payment ID: ${paymentRef.ifBlank { "Shared via receipt" }}",
                                    academyConfig.whatsappNumber
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.confirmOnWhatsapp, color = CreamBeige, fontWeight = FontWeight.SemiBold)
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
    profile: UserProfile = UserProfile(),
    onShowMessage: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedAmount by remember { mutableStateOf("500") }
    var lastDonationPayId by remember { mutableStateOf<String?>(null) }
    val hasSdkKey = remember(academyConfig.razorpayKeyId) {
        RazorpayCheckoutBridge.isSdkKeyConfigured(academyConfig.razorpayKeyId)
    }
    val hasPaymentPage = remember(academyConfig.razorpayPaymentLink) {
        RazorpayCheckoutBridge.isValidRazorpayPageUrl(academyConfig.razorpayPaymentLink)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader("${strings.donations} • ${strings.donationsSubtitle}", onBack) }
        item {
            ParchmentCard(containerColor = DeepForestGreen.copy(alpha = 0.78f), borderColor = GlassBorderCream) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Support Qur'an Education", style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sponsor deserving students who cannot afford monthly Qur'an & Tajweed classes. Every letter recited becomes ongoing charity (Sadaqah Jariyah).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkCreamMuted
                )
            }
        }
        item {
            ParchmentCard {
                Text("Donate Securely via Razorpay", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("250", "500", "1000", "2500").forEach { preset ->
                        val active = selectedAmount == preset
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CreamBeige else SmokedGlassPillFill,
                            border = BorderStroke(1.dp, if (active) CreamBeige else GlassBorderCream),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedAmount = preset }
                        ) {
                            Text(
                                text = "₹$preset",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) DarkEmerald else CreamBeige,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = selectedAmount,
                    onValueChange = { selectedAmount = it.filter(Char::isDigit).take(6) },
                    label = { Text("Contribution Amount (INR)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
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
                )
                if (!lastDonationPayId.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "JazakAllahu Khayran! Razorpay Payment ID: $lastDonationPayId",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val amount = selectedAmount.toLongOrNull()?.coerceAtLeast(10L) ?: 500L
                        if (hasSdkKey) {
                            RazorpayCheckoutBridge.startPayment(
                                context = context,
                                merchantName = academyConfig.razorpayMerchantName.ifBlank { "AL MAQRA Qur'an Academy" },
                                description = "Sadaqah Jariyah — Student Scholarship",
                                amountInr = amount,
                                customerName = profile.displayName.ifBlank { "AL MAQRA Supporter" },
                                customerEmail = profile.email,
                                customerPhone = profile.phone,
                                configKeyId = academyConfig.razorpayKeyId,
                                onSuccess = { payId ->
                                    lastDonationPayId = payId
                                    onShowMessage("JazakAllahu Khayran! Razorpay payment received.")
                                },
                                onError = { err ->
                                    onShowMessage(err)
                                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                }
                            )
                        } else if (hasPaymentPage) {
                            ExternalIntents.openRazorpayPaymentPage(context, academyConfig.razorpayPaymentLink)
                        } else {
                            val msg = "Razorpay is not linked yet. Ask Admin to add Razorpay Key ID (rzp_live_...) or Razorpay Link in Admin Settings, or use WhatsApp below."
                            onShowMessage(msg)
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = true,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("donate_razorpay_btn")
                ) {
                    Text(
                        text = if (hasSdkKey || hasPaymentPage) "Donate ₹${selectedAmount.ifBlank { "500" }} via Razorpay"
                        else "Pay via Razorpay (Setup in Admin Settings)",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        ExternalIntents.openWhatsApp(
                            context,
                            "Assalamu Alaikum AL MAQRA! I would like to contribute Sadaqah Jariyah (₹${selectedAmount.ifBlank { "500" }}) to sponsor Qur'an students.${if (!lastDonationPayId.isNullOrBlank()) " Razorpay ID: $lastDonationPayId" else ""}",
                            academyConfig.whatsappNumber
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CreamBeige)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm Sadaqah on WhatsApp", color = CreamBeige, fontWeight = FontWeight.SemiBold)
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
    val glassFieldColors = OutlinedTextFieldDefaults.colors(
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerStudyPlans, onBack) }
        item {
            ParchmentCard {
                Text("Create Personal Study Plan", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Plan Title (e.g., Juz 'Amma in 30 Days)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = glassFieldColors
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Daily Target (e.g., 1 page after Fajr)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = glassFieldColors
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
                        colors = glassFieldColors
                    )
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter(Char::isDigit) },
                        label = { Text("Total days") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = glassFieldColors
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
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_study_plan_btn")
                ) {
                    Text("Add Study Plan", fontWeight = FontWeight.Bold)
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
                        Text(plan.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                        StatusPill("${plan.completedDays}/${plan.totalDays}d")
                    }
                    Text("${plan.targetDescription} • ${plan.dailyMinutes} min/day", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                        color = CreamBeige,
                        trackColor = SmokedGlassPillFill
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onCheckIn(plan) },
                        enabled = plan.completedDays < plan.totalDays,
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (plan.completedDays >= plan.totalDays) "Plan Completed!" else "Mark Today Complete", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsSubScreen(
    notifications: List<AppNotification>,
    pushEnabled: Boolean = true,
    dailyReminderEnabled: Boolean = false,
    dailyReminderTime: Pair<Int, Int> = 6 to 30,
    onTogglePush: (Boolean) -> Unit = {},
    onUpdateDailyReminder: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
    onShowToast: (String) -> Unit = {},
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onDeleteNotification: (String) -> Unit = {},
    onClearAllNotifications: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(AlMaqraNotificationManager.hasNotificationPermission(context))
    }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(notifications.size) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val activeNotifications = remember(notifications, nowMillis) {
        notifications.filter { item ->
            val createdMs = item.createdAt?.toDate()?.time ?: nowMillis
            (nowMillis - createdMs) < 60_000L
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            onTogglePush(true)
            AlMaqraNotificationManager.showNotification(
                context = context,
                notificationId = 7701,
                title = "AL MAQRA Notifications Active",
                body = "You will now receive live class alerts, academy announcements, and Qur'an reminders.",
                channelId = AlMaqraNotificationManager.CHANNEL_CLASSES
            )
            onShowToast("Notifications enabled on this device!")
        } else {
            onShowToast("Notification permission was denied. Enable it in Android Settings anytime.")
        }
    }

    fun ensurePermissionThen(action: () -> Unit) {
        if (AlMaqraNotificationManager.hasNotificationPermission(context)) {
            permissionGranted = true
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionGranted = true
            action()
        }
    }

    val reminderPresets = listOf(
        Triple("Fajr • 6:30 AM", 6, 30),
        Triple("Asr • 5:00 PM", 17, 0),
        Triple("Isha • 8:30 PM", 20, 30)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.notificationsTitle, onBack) }

        item {
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = CreamBeige)
                        Text("Push Alerts & Reminders", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    StatusPill(
                        text = if (permissionGranted && pushEnabled) "Active" else if (!permissionGranted) "Allow" else "Paused",
                        containerColor = if (permissionGranted && pushEnabled) EmeraldSoftTint else StatusWarningBg,
                        contentColor = if (permissionGranted && pushEnabled) SoftEmerald else StatusWarningText
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Academy & Live Class Alerts", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                        Text("Show system alerts for classes, payments & announcements", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    Switch(
                        checked = pushEnabled && permissionGranted,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                ensurePermissionThen { onTogglePush(true) }
                            } else {
                                onTogglePush(false)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill
                        ),
                        modifier = Modifier.testTag("toggle_push_notifications")
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SmokedGlassBorderBottom)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                            Text("Daily Qur'an Wird Reminder", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Works offline — reminds you daily to recite", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    Switch(
                        checked = dailyReminderEnabled && permissionGranted,
                        onCheckedChange = { enable ->
                            if (enable) {
                                ensurePermissionThen {
                                    AlMaqraNotificationManager.scheduleDailyQuranReminder(
                                        context,
                                        dailyReminderTime.first,
                                        dailyReminderTime.second
                                    )
                                    onUpdateDailyReminder(true, dailyReminderTime.first, dailyReminderTime.second)
                                }
                            } else {
                                AlMaqraNotificationManager.cancelDailyQuranReminder(context)
                                onUpdateDailyReminder(false, dailyReminderTime.first, dailyReminderTime.second)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkEmerald,
                            checkedTrackColor = CreamBeige,
                            uncheckedThumbColor = CreamBeige,
                            uncheckedTrackColor = SmokedGlassPillFill
                        ),
                        modifier = Modifier.testTag("toggle_daily_reminder")
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reminderPresets.forEach { (label, h, m) ->
                        val selected = dailyReminderTime.first == h && dailyReminderTime.second == m
                        FilterChip(
                            selected = selected,
                            onClick = {
                                ensurePermissionThen {
                                    AlMaqraNotificationManager.scheduleDailyQuranReminder(context, h, m)
                                    onUpdateDailyReminder(true, h, m)
                                }
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        ensurePermissionThen {
                            val sent = AlMaqraNotificationManager.showNotification(
                                context = context,
                                notificationId = (System.currentTimeMillis() % 10000).toInt(),
                                title = "AL MAQRA • Qur'an Recitation Alert",
                                body = "Assalamu Alaikum! Your AL MAQRA notifications are working smoothly.",
                                channelId = AlMaqraNotificationManager.CHANNEL_CLASSES
                            )
                            onShowToast(
                                if (sent) "Test notification sent! Check your notification bar."
                                else "Please allow notifications in Android Settings."
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_test_notification_btn")
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Test Notification", color = CreamBeige, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Auto-deletes after 1 min (${activeNotifications.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (notifications.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearAllNotifications,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("clear_all_notifications_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear All", color = StatusErrorText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (activeNotifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Notifications,
                    title = strings.notificationsTitle,
                    subtitle = "No active alerts. New academy updates, payment confirmations, and live class reminders appear here and auto-delete after 1 minute."
                )
            }
        } else {
            items(activeNotifications, key = { it.id }) { item ->
                val createdMs = item.createdAt?.toDate()?.time ?: nowMillis
                val remainingSec = ((60_000L - (nowMillis - createdMs)) / 1000L).coerceIn(1L, 60L)
                ParchmentCard(
                    borderColor = if (item.read) GlassBorderCream else CreamBeige.copy(alpha = 0.72f),
                    onClick = { if (!item.read) onMarkRead(item.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!item.read) StatusPill("New", CreamBeige, DarkEmerald)
                            IconButton(
                                onClick = { onDeleteNotification(item.id) },
                                modifier = Modifier.size(34.dp).testTag("delete_notification_${item.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete notification",
                                    tint = StatusErrorText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.body, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(13.dp))
                        Text(
                            text = "Auto-deletes in ${remainingSec}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            fontWeight = FontWeight.Medium
                        )
                    }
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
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
                    Text(lc.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text("${lc.teacherName} • ${lc.scheduledLabel} (${lc.durationMinutes} min)", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                }
            }
            items(enrollments, key = { "enr_${it.id}" }) { enr ->
                ParchmentCard {
                    Text(enr.courseTitle, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text("Preferred Slot: ${enr.preferredTiming.ifBlank { "To be finalized after assessment" }}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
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
                        Text(a.courseTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                        StatusPill("${a.scorePercent}%")
                    }
                    Text("Teacher: ${a.teacherName} • Level: ${a.levelAssigned.ifBlank { "Assessed" }}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    if (a.recommendedCourse.isNotBlank()) {
                        Text("Recommended Track: ${a.recommendedCourse}", style = MaterialTheme.typography.labelMedium, color = CreamBeige, fontWeight = FontWeight.SemiBold)
                    }
                    if (a.feedback.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(a.feedback, style = MaterialTheme.typography.bodySmall, color = PureWhite)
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubScreenHeader(strings.achievements, onBack) }
        items(badges) { (title, desc, unlocked) ->
            ParchmentCard(borderColor = if (unlocked) HeritageGold.copy(alpha = 0.65f) else GlassBorderCream) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) HeritageGold else OnGlassInkMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    }
                    StatusPill(
                        text = if (unlocked) "Unlocked" else "Locked",
                        containerColor = if (unlocked) CreamBeige else SmokedGlassPillFill,
                        contentColor = if (unlocked) DarkEmerald else OnGlassInkMuted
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
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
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
                ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.65f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(cert.courseTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text("Certificate No: ${cert.certificateNumber}", style = MaterialTheme.typography.labelSmall, color = HeritageGold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Awarded to ${cert.studentName}", style = MaterialTheme.typography.bodyMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                    Text("Instructor: ${cert.teacherName} • Issued: ${cert.issuedDateLabel}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                    if (cert.remarks.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(cert.remarks, style = MaterialTheme.typography.bodySmall, color = CreamBeige)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        com.example.core.CertificatePdfExporter.downloadCertificatePdf(context, cert)
                                    }
                                    res.onSuccess { savedAt ->
                                        Toast.makeText(context, "Saved PDF: $savedAt", Toast.LENGTH_LONG).show()
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.localizedMessage ?: "Download failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("profile_download_cert_${cert.id}")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download PDF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.shareText(
                                    context,
                                    "AL MAQRA Certificate",
                                    "AL MAQRA QUR'AN ACADEMY CERTIFICATE\nAwarded to: ${cert.studentName}\nProgram: ${cert.courseTitle}\nCertificate No: ${cert.certificateNumber}\nTeacher: ${cert.teacherName}\nIssued: ${cert.issuedDateLabel}"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.testTag("profile_share_cert_${cert.id}")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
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
                    Text(header, style = MaterialTheme.typography.titleSmall, color = CreamBeige, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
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
    val singleReferralLink = "https://almaqra.academy/invite?ref=$code"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(strings.drawerInviteFriends, onBack) }
        item {
            ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.referralTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    StatusPill(
                        text = "1 Link / Account",
                        containerColor = EmeraldSoftTint,
                        contentColor = SoftEmerald
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Each email account (${profile.email.ifBlank { "your account" }}) is assigned one permanent referral link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Permanent Referral Link", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
                            Text(
                                text = singleReferralLink,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Code: $code",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamBeige,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = { ExternalIntents.copyToClipboard(context, "Referral Link", singleReferralLink) },
                            modifier = Modifier.testTag("copy_referral_link_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy referral link", tint = CreamBeige)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Earned Referral Credit: ₹${profile.referralCreditsInr}", style = MaterialTheme.typography.labelLarge, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRecordShare()
                        ExternalIntents.shareText(
                            context,
                            "Join AL MAQRA Qur'an Academy",
                            "Assalamu Alaikum! Join AL MAQRA to recite the Holy Qur'an with proper Tajweed. Use my permanent referral link $singleReferralLink (Code: $code) to book a Free Trial & earn ₹${academyConfig.referralRewardInr} off! WhatsApp: ${academyConfig.whatsappNumber}"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_permanent_referral_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareReferralCta, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(invitations.take(1), key = { it.id }) { inv ->
            ParchmentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Account Referral Record", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    StatusPill(inv.status.replaceFirstChar { it.uppercaseChar() })
                }
                Spacer(Modifier.height(4.dp))
                Text("Link: https://almaqra.academy/invite?ref=${inv.referralCode}", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                Text("Code: ${inv.referralCode} • Reward: ₹${inv.discountInr}", style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
            }
        }
    }
}
