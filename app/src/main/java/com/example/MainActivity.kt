package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.core.AlMaqraNotificationManager
import com.example.core.RazorpayCheckoutBridge
import com.example.core.configureAppCheck
import com.example.ui.AlMaqraApp
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.DarkEmerald
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check BEFORE setContent or any Firebase/AI calls.
        configureAppCheck(this, intent)
        AlMaqraNotificationManager.createNotificationChannels(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(CreamBeige.toArgb(), DarkEmerald.toArgb())
        )

        setContent {
            AlMaqraApp()
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            RazorpayCheckoutBridge.clearCallbacks()
        }
        super.onDestroy()
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpayCheckoutBridge.dispatchSuccess(razorpayPaymentId)
    }

    override fun onPaymentError(code: Int, description: String?, paymentData: PaymentData?) {
        RazorpayCheckoutBridge.dispatchError(code, description)
    }
}
