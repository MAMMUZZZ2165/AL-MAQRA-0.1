package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.core.configureAppCheck
import com.example.ui.AlMaqraApp
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.PureWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check BEFORE setContent or any Firebase/AI calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DeepForestGreen.toArgb()),
            navigationBarStyle = SystemBarStyle.light(PureWhite.toArgb(), DeepForestGreen.toArgb())
        )

        setContent {
            AlMaqraApp()
        }
    }
}
