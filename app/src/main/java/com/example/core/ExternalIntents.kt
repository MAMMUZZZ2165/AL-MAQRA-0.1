package com.example.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object ExternalIntents {
    const val DEFAULT_WHATSAPP_NUMBER = "9497577616"
    const val OFFICIAL_WHATSAPP_BROADCAST_CHANNEL_URL = "https://whatsapp.com/channel/0029VbCfp7UHgZWk09TcOT2l"
    const val OFFICIAL_WHATSAPP_GROUP_URL = "https://chat.whatsapp.com/KO6snCbqcA86GkQZMfrg4f?s=cl&p=a&iam=2"
    const val LEGACY_WHATSAPP_CHANNEL_URL = OFFICIAL_WHATSAPP_BROADCAST_CHANNEL_URL
    const val OFFICIAL_WHATSAPP_CHANNEL_URL = OFFICIAL_WHATSAPP_GROUP_URL
    const val OFFICIAL_MEET_ACCOUNT = "maqra.official26@gmail.com"
    private const val GOOGLE_MEET_PACKAGE = "com.google.android.apps.meetings"
    private const val CHROME_PACKAGE = "com.android.chrome"

    // Real Google Meet meeting codes always have the 3-4-3 lowercase letter pattern (e.g. abc-defg-hij)
    private val REAL_MEET_CODE_REGEX = Regex(
        """(?:https?://)?meet\.google\.com/([a-z]{3}-[a-z]{4}-[a-z]{3})""",
        RegexOption.IGNORE_CASE
    )
    private val RAW_CODE_ONLY_REGEX = Regex("""\b([a-z]{3}-[a-z]{4}-[a-z]{3})\b""", RegexOption.IGNORE_CASE)

    fun resolveOfficialWhatsAppGroupUrl(configuredUrl: String?): String {
        val trimmed = configuredUrl?.trim().orEmpty()
        return if (trimmed.isBlank() || trimmed.equals(LEGACY_WHATSAPP_CHANNEL_URL, ignoreCase = true)) {
            OFFICIAL_WHATSAPP_GROUP_URL
        } else {
            trimmed
        }
    }

    fun openWhatsAppGroup(
        context: Context,
        groupUrl: String = OFFICIAL_WHATSAPP_GROUP_URL
    ) {
        val target = resolveOfficialWhatsAppGroupUrl(groupUrl)
        openUrl(context, target)
    }

    fun openOfficialWhatsAppChannel(
        context: Context,
        channelUrl: String = OFFICIAL_WHATSAPP_BROADCAST_CHANNEL_URL
    ) {
        val target = channelUrl.trim().ifBlank { OFFICIAL_WHATSAPP_BROADCAST_CHANNEL_URL }
        openUrl(context, target)
    }

    fun openWhatsAppChannel(
        context: Context,
        channelUrl: String = OFFICIAL_WHATSAPP_GROUP_URL
    ) {
        openWhatsAppGroup(context, channelUrl)
    }

    fun openWhatsApp(
        context: Context,
        message: String,
        phoneNumber: String = DEFAULT_WHATSAPP_NUMBER
    ) {
        val digits = phoneNumber.filter { it.isDigit() }
        val international = if (digits.length == 10) "91$digits" else digits
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$international?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "WhatsApp or browser not available.", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhoneNumber(context: Context, phoneNumber: String) {
        val clean = phoneNumber.filter { it.isDigit() || it == '+' }
        if (clean.isBlank()) {
            Toast.makeText(context, "Phone number is not available.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No phone dialer available.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(context: Context, url: String) {
        if (url.isBlank()) {
            Toast.makeText(context, "Link is not available yet.", Toast.LENGTH_SHORT).show()
            return
        }
        val normalized = normalizeUrl(url)
        if (!normalized.startsWith("https://", ignoreCase = true) &&
            !normalized.startsWith("http://", ignoreCase = true)
        ) {
            Toast.makeText(context, "Unsupported link format.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link in browser.", Toast.LENGTH_SHORT).show()
        }
    }

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    /**
     * Extracts a real Google Meet code (xxx-xxxx-xxx) from a URL, raw code,
     * or pasted Google Meet "Copy joining info" block.
     * Rejects synthetic `/lookup/...` links that fail on personal @gmail.com accounts.
     */
    fun extractRealGoogleMeetCode(raw: String): String? {
        val text = raw.trim()
        if (text.isBlank()) return null
        if (text.contains("/lookup/", ignoreCase = true)) return null
        val urlMatch = REAL_MEET_CODE_REGEX.find(text)
        if (urlMatch != null) return urlMatch.groupValues[1].lowercase(Locale.US)
        val codeMatch = RAW_CODE_ONLY_REGEX.find(text)
        return codeMatch?.groupValues?.getOrNull(1)?.lowercase(Locale.US)
    }

    /**
     * Returns a clean, verified Google Meet URL (https://meet.google.com/xxx-xxxx-xxx)
     * without query parameters that break the native Meet Android app.
     */
    fun normalizeRealGoogleMeetLink(raw: String): String {
        val code = extractRealGoogleMeetCode(raw) ?: return ""
        return "https://meet.google.com/$code"
    }

    fun isValidRealGoogleMeetUrl(raw: String): Boolean = extractRealGoogleMeetCode(raw) != null

    /**
     * Attaches the permanent AL MAQRA Google Meet host account (maqra.official26@gmail.com)
     * for browser-based Meet creation and Google Calendar web links.
     */
    fun withPermanentGoogleAccount(
        url: String,
        accountEmail: String = OFFICIAL_MEET_ACCOUNT
    ): String {
        val normalized = normalizeUrl(url)
        if (normalized.isBlank()) return ""
        val cleanAccount = accountEmail.trim().ifBlank { OFFICIAL_MEET_ACCOUNT }
        if (!normalized.contains("google.com", ignoreCase = true)) return normalized
        if (normalized.contains("authuser=", ignoreCase = true)) return normalized
        val separator = if (normalized.contains("?")) "&" else "?"
        return "$normalized${separator}authuser=${Uri.encode(cleanAccount)}"
    }

    /**
     * Opens a verified real Google Meet room (xxx-xxxx-xxx) cleanly.
     * Uses the bare https://meet.google.com/xxx-xxxx-xxx URI for the native Google Meet app
     * so Android never displays "No such meeting", falling back to browser with authuser.
     */
    fun openGoogleMeet(
        context: Context,
        meetLink: String,
        hostAccount: String = OFFICIAL_MEET_ACCOUNT
    ) {
        val cleanMeetUrl = normalizeRealGoogleMeetLink(meetLink)
        if (cleanMeetUrl.isBlank()) {
            Toast.makeText(
                context,
                "Please wait for the teacher to paste a live Google Meet link (xxx-xxxx-xxx).",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        val meetAppIntent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanMeetUrl)).apply {
            setPackage(GOOGLE_MEET_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(meetAppIntent)
        } catch (_: Exception) {
            openGoogleMeetInBrowser(context, cleanMeetUrl, hostAccount)
        }
    }

    fun openGoogleMeetInBrowser(
        context: Context,
        meetLink: String,
        hostAccount: String = OFFICIAL_MEET_ACCOUNT
    ) {
        val cleanMeetUrl = normalizeRealGoogleMeetLink(meetLink)
        if (cleanMeetUrl.isBlank()) {
            Toast.makeText(context, "No valid Google Meet link yet.", Toast.LENGTH_SHORT).show()
            return
        }
        val browserTarget = withPermanentGoogleAccount(cleanMeetUrl, hostAccount)
        openInBrowserPreferChrome(context, browserTarget)
    }

    /**
     * Launches Google Meet's official room generator (`meet.google.com/new`) under
     * the permanent academy account (`maqra.official26@gmail.com`) in Chrome/browser
     * (bypassing Meet's intent filter that rejects `/new`) so the host immediately gets
     * a real working `meet.google.com/xxx-xxxx-xxx` link to copy & paste.
     */
    fun launchCreateGoogleMeet(
        context: Context,
        hostAccount: String = OFFICIAL_MEET_ACCOUNT
    ) {
        val cleanAccount = hostAccount.trim().ifBlank { OFFICIAL_MEET_ACCOUNT }
        val newMeetUrl = "https://meet.google.com/new?authuser=${Uri.encode(cleanAccount)}"
        val opened = openInBrowserPreferChrome(context, newMeetUrl)
        if (opened) {
            Toast.makeText(
                context,
                "Creating real Google Meet under $cleanAccount. Copy the generated link and tap Paste.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            val meetLaunch = context.packageManager.getLaunchIntentForPackage(GOOGLE_MEET_PACKAGE)
            if (meetLaunch != null) {
                meetLaunch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(meetLaunch)
                Toast.makeText(
                    context,
                    "In Google Meet ($cleanAccount), tap New -> Create link, copy it, then tap Paste here.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(context, "Unable to open Google Meet.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openInBrowserPreferChrome(context: Context, url: String): Boolean {
        val chromeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage(CHROME_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chromeIntent)
            true
        } catch (_: Exception) {
            try {
                val genericIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(genericIntent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun addToGoogleCalendar(
        context: Context,
        title: String,
        description: String,
        meetLink: String,
        startMillis: Long,
        durationMinutes: Long,
        hostAccount: String = OFFICIAL_MEET_ACCOUNT
    ) {
        val safeStart = if (startMillis > 0L) startMillis else System.currentTimeMillis() + 3_600_000L
        val safeEnd = safeStart + (durationMinutes.coerceAtLeast(15L) * 60_000L)
        val cleanMeet = normalizeRealGoogleMeetLink(meetLink)
        val fullDescription = buildString {
            append(description.ifBlank { "AL MAQRA Live Qur'an Class" })
            append("\nHost Account: $hostAccount")
            if (cleanMeet.isNotBlank()) {
                append("\n\nGoogle Meet Link: $cleanMeet")
            }
        }

        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title.ifBlank { "AL MAQRA Live Class" })
            putExtra(CalendarContract.Events.DESCRIPTION, fullDescription)
            if (cleanMeet.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, cleanMeet)
            }
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, safeStart)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, safeEnd)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(calendarIntent)
        } catch (_: Exception) {
            val fmt = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val dates = "${fmt.format(Date(safeStart))}/${fmt.format(Date(safeEnd))}"
            val webUrl = "https://calendar.google.com/calendar/render?action=TEMPLATE" +
                "&authuser=${Uri.encode(hostAccount)}" +
                "&text=${Uri.encode(title.ifBlank { "AL MAQRA Live Class" })}" +
                "&details=${Uri.encode(fullDescription)}" +
                if (cleanMeet.isNotBlank()) "&location=${Uri.encode(cleanMeet)}" else "" +
                "&dates=$dates"
            openUrl(context, webUrl)
        }
    }

    fun openRazorpayPaymentPage(context: Context, paymentPageUrl: String) {
        if (!RazorpayCheckoutBridge.isValidRazorpayPageUrl(paymentPageUrl)) {
            Toast.makeText(
                context,
                "Please ask Admin to configure a valid Razorpay link (https://rzp.io/...).",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        openUrl(context, normalizeUrl(paymentPageUrl))
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        try {
            context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open share sheet.", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun readClipboardText(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotBlank() }
    }
}
