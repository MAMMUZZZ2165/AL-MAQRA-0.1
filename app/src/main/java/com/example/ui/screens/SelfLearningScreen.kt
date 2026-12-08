package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.VoiceNoteManager
import com.example.data.model.AcademyConfig
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.viewmodel.QuranViewModel
import com.example.viewmodel.SelfLearningViewModel

@Composable
fun SelfLearningScreen(
    selfLearningViewModel: SelfLearningViewModel,
    quranViewModel: QuranViewModel,
    academyConfig: AcademyConfig,
    isAdmin: Boolean,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    // Strictly Admin-Only access
    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldSoftTint,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Admin Only",
                                tint = CreamBeige,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = "Admin Access Only",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "Self-Learning Alif Ba Voice is restricted exclusively to AL MAQRA Administrators.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnGlassInkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("self_learning_admin_only_back"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CreamBeige,
                            contentColor = DarkEmerald
                        )
                    ) {
                        Text("Go Back", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val voiceNoteManager = remember { VoiceNoteManager(context) }
    DisposableEffect(Unit) {
        onDispose { voiceNoteManager.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkEmerald,
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("self_learning_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CreamBeige
                    )
                }
                Column {
                    Text(
                        text = "Self-Learning • Alif Ba Voice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CreamBeige
                    )
                    Text(
                        text = "All 28 Arabic Letters Audio • Admin Only",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnDarkCreamMuted
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            KidsQaidaSection(
                viewModel = selfLearningViewModel,
                voiceNoteManager = voiceNoteManager
            )
        }
    }
}
