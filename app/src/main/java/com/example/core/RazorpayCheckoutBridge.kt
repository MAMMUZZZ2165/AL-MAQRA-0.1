package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.example.BuildConfig
import com.razorpay.Checkout
import org.json.JSONObject

/**
 * Clean bridge for Razorpay Android Checkout SDK.
 * Uses only the publishable RAZORPAY_KEY_ID from Admin Settings (rzp_test_ / rzp_live_)
 * or BuildConfig (configured in AI Studio Secrets).
 * Never stores or transmits Razorpay Key Secret on the client.
 */
object RazorpayCheckoutBridge {
    private const val PLACEHOLDER_KEY = "YOUR_RAZORPAY_KEY_ID"

    private var onSuccessCallback: ((String) -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null

    fun isValidPublishableKey(rawKey: String): Boolean {
        val key = rawKey.trim()
        return key.isNotBlank() &&
            key != PLACEHOLDER_KEY &&
            (key.startsWith("rzp_test_") || key.startsWith("rzp_live_")) &&
            key.length in 14..80
    }

    fun resolveKeyId(configKeyId: String = ""): String {
        val fromConfig = configKeyId.trim()
        if (isValidPublishableKey(fromConfig)) return fromConfig
        val fromBuild = BuildConfig.RAZORPAY_KEY_ID.trim()
        if (isValidPublishableKey(fromBuild)) return fromBuild
        return ""
    }

    fun isSdkKeyConfigured(configKeyId: String = ""): Boolean =
        resolveKeyId(configKeyId).isNotBlank()

    fun isValidRazorpayPageUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        val normalized = ExternalIntents.normalizeUrl(trimmed)
        if (!normalized.startsWith("https://", ignoreCase = true)) return false
        val host = android.net.Uri.parse(normalized).host?.lowercase().orEmpty()
        return host == "rzp.io" ||
            host.endsWith(".rzp.io") ||
            host == "pages.razorpay.com" ||
            host == "razorpay.me"
    }

    fun startPayment(
        context: Context,
        merchantName: String,
        description: String,
        amountInr: Long,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        configKeyId: String = "",
        onSuccess: (razorpayPaymentId: String) -> Unit,
        onError: (message: String) -> Unit
    ): Boolean {
        val resolvedKey = resolveKeyId(configKeyId)
        if (resolvedKey.isBlank()) {
            onError("Razorpay Key ID is not configured yet. Ask Admin to set a Razorpay Key ID (rzp_live_...) or Razorpay Payment Link in Admin Settings.")
            return false
        }
        val activity = context.findActivity()
        if (activity == null) {
            onError("Unable to open Razorpay checkout from this screen.")
            return false
        }
        val safeAmountPaise = (amountInr.coerceAtLeast(1L)) * 100L
        onSuccessCallback = onSuccess
        onErrorCallback = onError
        return try {
            val checkout = Checkout()
            checkout.setKeyID(resolvedKey)
            val options = JSONObject().apply {
                put("name", merchantName.ifBlank { "AL MAQRA Qur'an Academy" })
                put("description", description.take(120))
                put("currency", "INR")
                put("amount", safeAmountPaise)
                put("retry", JSONObject().apply {
                    put("enabled", true)
                    put("max_count", 2)
                })
                put("theme", JSONObject().apply {
                    put("color", "#1A422F")
                })
                put("prefill", JSONObject().apply {
                    if (customerEmail.isNotBlank()) put("email", customerEmail.trim())
                    val cleanDigits = customerPhone.filter { it.isDigit() }.takeLast(10)
                    if (cleanDigits.length == 10) put("contact", cleanDigits)
                })
                put("notes", JSONObject().apply {
                    put("student_name", customerName.take(60))
                    put("academy", "AL MAQRA")
                })
            }
            checkout.open(activity, options)
            true
        } catch (t: Throwable) {
            clearCallbacks()
            onError(t.message ?: "Unable to launch Razorpay Checkout.")
            false
        }
    }

    fun clearCallbacks() {
        onSuccessCallback = null
        onErrorCallback = null
    }

    fun dispatchSuccess(razorpayPaymentId: String?) {
        val cb = onSuccessCallback
        clearCallbacks()
        val id = razorpayPaymentId?.trim().orEmpty()
        if (id.isNotBlank()) {
            cb?.invoke(id)
        }
    }

    fun dispatchError(code: Int, description: String?) {
        val cb = onErrorCallback
        clearCallbacks()
        val msg = when (code) {
            Checkout.PAYMENT_CANCELED -> "Razorpay payment was cancelled."
            Checkout.NETWORK_ERROR -> "Network error during Razorpay payment. Please try again."
            else -> description?.takeIf { it.isNotBlank() && !it.startsWith("{") }
                ?: "Razorpay payment could not be completed."
        }
        cb?.invoke(msg)
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
