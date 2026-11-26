package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ExternalIntents
import com.example.data.model.AcademyCatalogDefaults
import com.example.data.model.AcademyConfig
import com.example.data.model.Enrollment
import com.example.data.model.JuzProgress
import com.example.data.model.LiveClass
import com.example.data.model.UserProfile
import com.example.ui.components.IslamicGeometricPatternOverlay
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.TextForestMuted
import java.util.Calendar

private data class QuickTileItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val highlighted: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    profile: UserProfile,
    enrollments: List<Enrollment>,
    liveClasses: List<LiveClass>,
    juzList: List<JuzProgress>,
    academyConfig: AcademyConfig,
    onOpenQuran: (Int?) -> Unit,
    onOpenAiMentor: () -> Unit,
    onOpenLiveClasses: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenDonations: () -> Unit,
    onLogReadingMinutes: () -> Unit,
    onJoinLiveClass: (LiveClass) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    val nextLive = remember(liveClasses) {
        liveClasses.firstOrNull { it.status == "ongoing" }
            ?: liveClasses.firstOrNull { it.status == "upcoming" }
    }
    val completedJuzCount = remember(juzList) { juzList.count { it.status == "completed" } }
    val inProgressJuzCount = remember(juzList) { juzList.count { it.status == "in_progress" } }
    val dailyWisdom = remember {
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % AcademyCatalogDefaults.dailyWisdoms.size
        AcademyCatalogDefaults.dailyWisdoms[dayIndex]
    }

    val quickTiles = listOf(
        QuickTileItem(strings.holyQuran, strings.quranSubtitle, Icons.Rounded.AutoStories, true, "quick_quran") {
            onOpenQuran(null)
        },
        QuickTileItem(strings.aiTajweedMentor, strings.aiSubtitle, Icons.Rounded.AutoAwesome, false, "quick_ai") {
            onOpenAiMentor()
        },
        QuickTileItem(strings.liveClasses, "${liveClasses.count { it.status != "completed" }} active", Icons.Rounded.VideoCall, false, "quick_live") {
            onOpenLiveClasses()
        },
        QuickTileItem(strings.myCourses, "${enrollments.size} enrolled", Icons.Rounded.School, false, "quick_courses") {
            onOpenCourses()
        },
        QuickTileItem(strings.myGroups, strings.tabMyGroups, Icons.Rounded.Groups, false, "quick_groups") {
            onOpenGroups()
        },
        QuickTileItem(strings.progress, "$completedJuzCount/30 Juz", Icons.Rounded.BarChart, false, "quick_progress") {
            onOpenProgress()
        },
        QuickTileItem(strings.whatsappSupport, academyConfig.whatsappNumber, Icons.AutoMirrored.Rounded.Chat, false, "quick_whatsapp") {
            ExternalIntents.openWhatsApp(
                context = context,
                message = "Assalamu Alaikum AL MAQRA team! My name is ${profile.displayName}. I need support with my Qur'an learning.",
                phoneNumber = academyConfig.whatsappNumber
            )
        },
        QuickTileItem(strings.donations, strings.donationsSubtitle, Icons.Rounded.VolunteerActivism, false, "quick_donations") {
            onOpenDonations()
        }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Personalized Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    UserAvatar(
                        name = profile.displayName.ifBlank { "Student" },
                        photoUrl = profile.photoUrl,
                        size = 48.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${strings.greetingBack} ${profile.displayName.ifBlank { "Learner" }}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.greetingSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextForestMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = profile.role.replaceFirstChar { it.uppercaseChar() },
                    containerColor = DeepForestGreen,
                    contentColor = PureWhite
                )
            }
        }

        // Quick Access Carousel (2-row crisp cards inspired by AL MAQRA reference)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(title = strings.quickAccess)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(quickTiles) { tile ->
                        QuickAccessTileCard(tile = tile)
                    }
                }
            }
        }

        // Continue Learning Card
        item {
            ParchmentCard(
                onClick = { onOpenQuran(profile.lastReadSurah.toInt()) },
                modifier = Modifier.testTag("continue_learning_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = strings.continueLearning)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = profile.lastReadSurahName.ifBlank { "Al-Fatihah" },
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Surah ${profile.lastReadSurah} • Ayah ${profile.lastReadAyah}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextForestMuted
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = DeepForestGreen,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = strings.continueLearning,
                                tint = PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Upcoming / Ongoing Live Class Card
        item {
            ParchmentCard(onClick = onOpenLiveClasses) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.upcomingLiveClass,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextForestMuted
                    )
                    if (nextLive?.status == "ongoing") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingLiveDot()
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.liveNow,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (nextLive != null) {
                    Text(
                        text = nextLive.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${nextLive.teacherName} • ${nextLive.scheduledLabel} (${nextLive.durationMinutes} min)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextForestMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onJoinLiveClass(nextLive) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.joinGoogleMeet)
                    }
                } else {
                    Text(
                        text = strings.noLiveClasses,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextForestMuted
                    )
                }
            }
        }

        // Daily Qur'an Goal & Memorization Progress Row
        item {
            val goal = profile.dailyGoalMinutes.coerceAtLeast(5L)
            val progressFraction = (profile.todayReadingMinutes.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
            ParchmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.dailyQuranGoal,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile.todayReadingMinutes} / $goal min • ${profile.streakDays} ${strings.streakLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextForestMuted
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSoftTint,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onLogReadingMinutes)
                    ) {
                        Text(
                            text = "+10 min",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SoftEmerald,
                    trackColor = SecondaryParchment
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SecondaryParchment)
                        .clickable(onClick = onOpenProgress)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.memorizationProgress,
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepForestGreen
                        )
                        Text(
                            text = "$completedJuzCount ${strings.statusCompleted} • $inProgressJuzCount ${strings.statusInProgress}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextForestMuted
                        )
                    }
                    Text(
                        text = "${(completedJuzCount * 100) / 30}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Recent Activities Card
        if (enrollments.isNotEmpty()) {
            item {
                ParchmentCard {
                    SectionHeaderRow(
                        title = strings.recentActivities,
                        actionText = strings.myCourses,
                        onActionClick = onOpenCourses
                    )
                    Spacer(Modifier.height(8.dp))
                    enrollments.take(3).forEach { enr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = enr.courseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepForestGreen
                                )
                                Text(
                                    text = enr.feePlan.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextForestMuted
                                )
                            }
                            StatusPill(
                                text = enr.status.replace('_', ' '),
                                containerColor = HeritageGoldSoft,
                                contentColor = HeritageGoldDark
                            )
                        }
                    }
                }
            }
        }

        // Daily Wisdom Card
        item {
            ParchmentCard(containerColor = SecondaryParchment) {
                StatusPill(
                    text = strings.dailyWisdom,
                    containerColor = PureWhite,
                    contentColor = DeepForestGreen
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = dailyWisdom.arabic,
                    fontFamily = AmiriArabic,
                    fontSize = 24.sp,
                    lineHeight = 40.sp,
                    color = DeepForestGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "\"${dailyWisdom.translation}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepForestGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dailyWisdom.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextForestMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Why Choose AL MAQRA Card
        item {
            ParchmentCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill(
                        text = strings.whyChooseUs,
                        containerColor = SecondaryParchment,
                        contentColor = HeritageGoldDark
                    )
                    Text(
                        text = strings.whyChooseTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.whyChooseBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextForestMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onOpenCourses,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.exploreCoursesCta)
                    }
                }
            }
        }

        // Our Mission Deep Forest Green Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepForestGreen)
            ) {
                IslamicGeometricPatternOverlay(modifier = Modifier.matchParentSize())
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = strings.ourMission,
                        containerColor = PureWhite.copy(alpha = 0.14f),
                        contentColor = HeritageGold
                    )
                    Text(
                        text = strings.ourMissionTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.ourMissionBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryParchment.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTileCard(tile: QuickTileItem) {
    val bgColor = if (tile.highlighted) DeepForestGreen else PureWhite
    val textColor = if (tile.highlighted) PureWhite else DeepForestGreen
    val subColor = if (tile.highlighted) SecondaryParchment.copy(alpha = 0.85f) else TextForestMuted
    val iconTint = if (tile.highlighted) HeritageGold else DeepForestGreen

    Surface(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = tile.onClick)
            .testTag(tile.testTag),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (tile.highlighted) DeepForestGreen else com.example.ui.theme.ParchmentBorder
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = tile.title,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = tile.title,
                style = MaterialTheme.typography.titleSmall,
                color = textColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tile.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
