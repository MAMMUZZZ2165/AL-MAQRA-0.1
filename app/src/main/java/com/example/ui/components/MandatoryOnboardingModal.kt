package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Man
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Woman
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ExternalIntents
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorText

@Composable
fun MandatoryOnboardingModal(
    displayName: String,
    initialGender: String,
    initialWhatsapp: String,
    whatsappChannelUrl: String,
    onSubmit: (gender: String, whatsappNumber: String) -> Unit
) {
    val context = LocalContext.current
    var selectedGender by remember(initialGender) {
        mutableStateOf(
            when {
                initialGender.equals("Male", ignoreCase = true) -> "Male"
                initialGender.equals("Female", ignoreCase = true) -> "Female"
                else -> ""
            }
        )
    }
    var whatsappInput by remember(initialWhatsapp) { mutableStateOf(initialWhatsapp) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val digitsCount = whatsappInput.count { it.isDigit() }
    val isFormValid = selectedGender in listOf("Male", "Female") && digitsCount >= 8

    Dialog(
        onDismissRequest = { /* Mandatory before accessing dashboard/courses */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = SmokedSheetSurface,
            border = BorderStroke(1.dp, SmokedGlassBorderBottom),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CreamBeige.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CreamBeige,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Complete Your AL MAQRA Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.PureWhite,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Assalamu Alaikum${if (displayName.isNotBlank()) " $displayName" else ""}! Please confirm your Gender and WhatsApp Number for proper class placement and updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Select Gender *",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.PureWhite
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GenderSelectCard(
                            label = "Male",
                            icon = Icons.Rounded.Man,
                            selected = selectedGender == "Male",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_gender_male"),
                            onClick = {
                                selectedGender = "Male"
                                validationError = null
                            }
                        )
                        GenderSelectCard(
                            label = "Female",
                            icon = Icons.Rounded.Woman,
                            selected = selectedGender == "Female",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_gender_female"),
                            onClick = {
                                selectedGender = "Female"
                                validationError = null
                            }
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "WhatsApp Number *",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.PureWhite
                    )
                    OutlinedTextField(
                        value = whatsappInput,
                        onValueChange = {
                            whatsappInput = it.take(24)
                            validationError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_whatsapp_input"),
                        placeholder = { Text("e.g., +91 9876543210", color = OnGlassInkMuted) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = CreamBeige)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CreamBeige,
                            unfocusedBorderColor = com.example.ui.theme.GlassBorderCream,
                            focusedTextColor = com.example.ui.theme.PureWhite,
                            unfocusedTextColor = com.example.ui.theme.PureWhite,
                            focusedContainerColor = SmokedSheetSurfaceElevated,
                            unfocusedContainerColor = com.example.ui.theme.SmokedGlassPillFill,
                            cursorColor = CreamBeige
                        )
                    )
                }

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusErrorText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StatusErrorBg, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                OutlinedButton(
                    onClick = {
                        ExternalIntents.openWhatsAppGroup(context, whatsappChannelUrl)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("onboarding_join_whatsapp_group"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = com.example.ui.theme.SmokedGlassPillFill,
                        contentColor = CreamBeige
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Join Official WhatsApp Group",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        ExternalIntents.openOfficialWhatsAppChannel(context)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("onboarding_join_whatsapp_channel"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, com.example.ui.theme.GlassBorderCream),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = com.example.ui.theme.SmokedGlassPillFill,
                        contentColor = CreamBeige
                    )
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Follow Official WhatsApp Channel",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        when {
                            selectedGender !in listOf("Male", "Female") -> {
                                validationError = "Please select Male or Female to continue."
                            }
                            digitsCount < 8 -> {
                                validationError = "Please enter a valid WhatsApp number (at least 8 digits)."
                            }
                            else -> {
                                onSubmit(selectedGender, whatsappInput.trim())
                            }
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_continue_btn"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CreamBeige,
                        contentColor = DarkEmerald,
                        disabledContainerColor = CreamBeige.copy(alpha = 0.25f),
                        disabledContentColor = CreamBeige.copy(alpha = 0.65f)
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Save & Continue",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun GenderSelectCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) CreamBeige else com.example.ui.theme.SmokedGlassPillFill,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) CreamBeige else com.example.ui.theme.GlassBorderCream
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) DarkEmerald else CreamBeige,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) DarkEmerald else com.example.ui.theme.PureWhite
            )
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = DarkEmerald,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
