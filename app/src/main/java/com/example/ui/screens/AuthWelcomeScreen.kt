package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.core.attemptAutoSignIn
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.AlMaqraCrestLogo
import com.example.ui.components.CinematicAlMaqraBackground
import com.example.ui.components.GlassBentoCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import kotlinx.coroutines.delay

private data class LoginFeatureSlide(
    val badge: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun AuthWelcomeScreen(
    onAuthSuccess: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val featureSlides = remember {
        listOf(
            LoginFeatureSlide(
                badge = "OUR MISSION",
                title = "Our Mission",
                description = "To help people worldwide recite the Holy Qur’an with proper Tajweed through accessible online learning in Qur’an reading, recitation, and pronunciation.",
                icon = Icons.Outlined.MenuBook
            ),
            LoginFeatureSlide(
                badge = "OUR VISION",
                title = "Our Vision",
                description = "To become a trusted global platform for Qur’anic education, empowering people of all ages and backgrounds to read, recite, understand, and connect with the Holy Qur’an through authentic Islamic teachings and proper Tajweed.",
                icon = Icons.Rounded.Public
            ),
            LoginFeatureSlide(
                badge = "LIVE CLASSES",
                title = "Interactive Live Google Meet Sessions",
                description = "Join public academy sessions and dedicated male & female Halaqah groups with live attendance tracking and certified teachers.",
                icon = Icons.Outlined.VideoCall
            ),
            LoginFeatureSlide(
                badge = "OFFLINE AUDIO",
                title = "Mishary Rashid Full Qur'an MP3",
                description = "Listen to all 114 Surahs offline with Mishary Alafasy recitation, Surah download cache, and precision Ayat repeat controls.",
                icon = Icons.Outlined.Headphones
            ),
            LoginFeatureSlide(
                badge = "AI TAJWEED MENTOR",
                title = "Instant Tajweed & Makharij Guidance",
                description = "Ask Tajweed rules, recitation tips, and Qur'an study questions anytime with concise, structured notes from your AI Mentor.",
                icon = Icons.Outlined.AutoAwesome
            ),
            LoginFeatureSlide(
                badge = "ACADEMY TRACKS",
                title = "Structured Courses & Global Community",
                description = "Enroll in guided Qur'an programs, track your 30-Juz progress, receive certificates, and connect with learners worldwide.",
                icon = Icons.Outlined.School
            )
        )
    }

    val featurePagerState = rememberPagerState(pageCount = { featureSlides.size })

    LaunchedEffect(featurePagerState) {
        while (true) {
            delay(4000L)
            if (!featurePagerState.isScrollInProgress) {
                val nextPage = (featurePagerState.currentPage + 1) % featureSlides.size
                featurePagerState.animateScrollToPage(nextPage)
            }
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CinematicAlMaqraBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Minimalist Centered AL MAQRA Brand Header
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AlMaqraCrestLogo(size = 86.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "المَقرأ",
                    fontFamily = AmiriArabic,
                    fontSize = 36.sp,
                    color = OnDarkCream,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "AL MAQRA",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = OnDarkCream,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnDarkCreamMuted
                )
            }

            // 2. Frosted Cream Glass Feature Showcase Slider
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Discover AL MAQRA",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SmokedGlassPillFill,
                        border = BorderStroke(1.dp, GlassBorderCream)
                    ) {
                        Text(
                            text = "${featurePagerState.currentPage + 1} / ${featureSlides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamBeige,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalPager(
                    state = featurePagerState,
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_features_pager")
                ) { page ->
                    val slide = featureSlides[page]
                    GlassBentoCard(
                        cornerRadius = 28.dp,
                        contentPadding = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(CreamBeige.copy(alpha = 0.14f))
                                    .border(1.dp, GlassBorderCream, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slide.icon,
                                    contentDescription = slide.title,
                                    tint = CreamBeige,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CreamBeige
                            ) {
                                Text(
                                    text = slide.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = DarkEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                color = OnGlassInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = slide.description,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = OnGlassInkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Animated pill page indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("login_features_indicators")
                ) {
                    repeat(featureSlides.size) { idx ->
                        val selected = featurePagerState.currentPage == idx
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 24.dp else 8.dp,
                            animationSpec = tween(260),
                            label = "slide_dot_width"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (selected) CreamBeige else CreamBeige.copy(alpha = 0.30f),
                            animationSpec = tween(260),
                            label = "slide_dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(RoundedCornerShape(50))
                                .background(dotColor)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = CreamBeige,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.welcomePill,
                        style = MaterialTheme.typography.labelMedium,
                        color = OnGlassInkMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (authError != null) {
                    GlassBentoCard(cornerRadius = 18.dp, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.StatusErrorText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // 3. Pill-Shaped Luxury Cream Beige Sign-In CTA
            Button(
                onClick = {
                    authError = null
                    isSigningIn = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isSigningIn = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isSigningIn = false
                        }
                    )
                },
                enabled = !isSigningIn,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CreamBeige,
                    contentColor = DarkEmerald
                )
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = DarkEmerald,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = DarkEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.continueWithGoogle,
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
