package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.QuranProgressTracker
import com.example.data.model.UserProfile
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SmokedSheetSurfaceElevated
import kotlin.math.ceil

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DailyProgressGoalCard(
    profile: UserProfile,
    onEditGoal: () -> Unit,
    onQuickLogVerses: (Long) -> Unit,
    onQuickLogPages: (Long) -> Unit,
    onOpenQuran: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tour = LocalPrimaryTooltipTour.current
    var showGoalTip by remember { mutableStateOf(false) }
    var showReciteTip by remember { mutableStateOf(false) }
    val snapshot = remember(
        profile.dailyGoalUnit,
        profile.dailyGoalTarget,
        profile.todayRecitedVerses,
        profile.todayRecitedPages,
        profile.dailyProgressDateKey,
        profile.streakDays
    ) {
        QuranProgressTracker.resolveDailySnapshot(profile)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progressFraction,
        animationSpec = tween(durationMillis = 550),
        label = "daily_goal_ring"
    )

    GlassBentoCard(
        modifier = modifier.testTag("daily_progress_goal_card"),
        cornerRadius = 26.dp,
        contentPadding = 18.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CreamBeige.copy(alpha = 0.14f))
                        .border(1.dp, GlassBorderCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TrackChanges,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnGlassInk,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (snapshot.isGoalAchieved) {
                            "MashaAllah! Daily recitation target achieved"
                        } else {
                            "Auto-updates as you listen & recite Qur'an"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (snapshot.isGoalAchieved) EmeraldLive else OnGlassInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            GlassTooltipAnchor(
                tooltipId = PrimaryTooltipIds.HOME_DAILY_GOAL,
                title = "Daily Recitation Goal",
                description = "Choose daily verses or pages to recite—progress updates automatically as you read or listen.",
                icon = Icons.Rounded.Tune,
                placement = GlassTooltipPlacement.ABOVE,
                alignment = GlassTooltipAlign.END,
                forceVisible = showGoalTip,
                autoDismissMillis = 3800L,
                onDismissForced = { showGoalTip = false }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .combinedClickable(
                            onClick = {
                                tour.onTargetInteracted(PrimaryTooltipIds.HOME_DAILY_GOAL)
                                onEditGoal()
                            },
                            onLongClick = { showGoalTip = true }
                        )
                        .testTag("daily_goal_edit_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Configure daily goal",
                            tint = ChampagneGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Set Goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = CreamBeige,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(86.dp)) {
                    val strokePx = 8.dp.toPx()
                    drawArc(
                        color = CreamBeige.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (snapshot.isGoalAchieved) EmeraldLive else CreamBeige,
                        startAngle = -90f,
                        sweepAngle = (animatedProgress * 360f).coerceAtLeast(if (snapshot.completedToday > 0) 10f else 0f),
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${snapshot.progressPercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = snapshot.displayCountLabel,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Recited: ${snapshot.todayVerses} verses • ${snapshot.todayPages} pages",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SmokedGlassPillFill,
                        border = BorderStroke(1.dp, GlassBorderCream)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${snapshot.streakDays}d streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamBeige,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (snapshot.isGoalAchieved) CreamBeige else SmokedGlassPillFill,
                        border = BorderStroke(1.dp, if (snapshot.isGoalAchieved) CreamBeige else GlassBorderCream)
                    ) {
                        Text(
                            text = if (snapshot.isGoalAchieved) "Goal Met ✓" else "${snapshot.remainingToday} left",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (snapshot.isGoalAchieved) DarkEmerald else CreamBeige,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (snapshot.unit == QuranProgressTracker.UNIT_PAGES) {
                QuickLogChip(
                    label = "+1 Page",
                    onClick = { onQuickLogPages(1L) },
                    testTag = "quick_log_1_page"
                )
                QuickLogChip(
                    label = "+2 Pages",
                    onClick = { onQuickLogPages(2L) },
                    testTag = "quick_log_2_pages"
                )
                QuickLogChip(
                    label = "+5 Verses",
                    onClick = { onQuickLogVerses(5L) },
                    testTag = "quick_log_5_verses"
                )
            } else {
                QuickLogChip(
                    label = "+5 Verses",
                    onClick = { onQuickLogVerses(5L) },
                    testTag = "quick_log_5_verses"
                )
                QuickLogChip(
                    label = "+10 Verses",
                    onClick = { onQuickLogVerses(10L) },
                    testTag = "quick_log_10_verses"
                )
                QuickLogChip(
                    label = "+1 Page",
                    onClick = { onQuickLogPages(1L) },
                    testTag = "quick_log_1_page"
                )
            }

            if (onOpenQuran != null) {
                GlassTooltipAnchor(
                    tooltipId = "tooltip_daily_recite_btn",
                    title = "Recite & Auto-Track",
                    description = "Opens Mishary Rashid Qur'an Player and logs your recited verses automatically.",
                    icon = Icons.Rounded.Headphones,
                    placement = GlassTooltipPlacement.ABOVE,
                    alignment = GlassTooltipAlign.END,
                    forceVisible = showReciteTip,
                    autoDismissMillis = 3800L,
                    onDismissForced = { showReciteTip = false }
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CreamBeige,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .combinedClickable(
                                onClick = onOpenQuran,
                                onLongClick = { showReciteTip = true }
                            )
                            .testTag("daily_progress_open_quran_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = "Open Qur'an Player",
                                tint = DarkEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Recite",
                                style = MaterialTheme.typography.labelMedium,
                                color = DarkEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullQuranKhatmCard(
    profile: UserProfile,
    onEditTarget: () -> Unit,
    onSyncDailyGoal: (targetDays: Long, unit: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val khatm = remember(
        profile.khatmTargetDays,
        profile.khatmStartDateMillis,
        profile.khatmRecitedVerses,
        profile.khatmRecitedPages,
        profile.khatmCompletedCount,
        profile.dailyGoalUnit,
        profile.dailyGoalTarget
    ) {
        QuranProgressTracker.resolveKhatmSnapshot(profile)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = khatm.overallFraction,
        animationSpec = tween(durationMillis = 550),
        label = "khatm_progress_bar"
    )

    GlassBentoCard(
        modifier = modifier.testTag("full_quran_khatm_card"),
        cornerRadius = 26.dp,
        contentPadding = 18.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CreamBeige.copy(alpha = 0.14f))
                        .border(1.dp, GlassBorderCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Full Qur'an Complete Target",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnGlassInk,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${khatm.targetDays}-Day Khatm Plan • Juz ${khatm.currentJuz} of 30",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            var showKhatmTip by remember { mutableStateOf(false) }
            GlassTooltipAnchor(
                tooltipId = "tooltip_khatm_target_btn",
                title = "Full Qur'an Khatm Target",
                description = "Pick a 30, 60, or 90-day Khatm plan and sync your daily recitation target.",
                icon = Icons.Outlined.AutoStories,
                placement = GlassTooltipPlacement.ABOVE,
                alignment = GlassTooltipAlign.END,
                forceVisible = showKhatmTip,
                autoDismissMillis = 3800L,
                onDismissForced = { showKhatmTip = false }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SmokedGlassPillFill,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .combinedClickable(
                            onClick = onEditTarget,
                            onLongClick = { showKhatmTip = true }
                        )
                        .testTag("khatm_target_edit_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = "Set Full Qur'an target",
                            tint = ChampagneGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Set Target",
                            style = MaterialTheme.typography.labelMedium,
                            color = CreamBeige,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${khatm.overallPercent}% Complete",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            if (khatm.khatmCompletedCount > 0L) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CreamBeige
                ) {
                    Text(
                        text = "★ ${khatm.khatmCompletedCount} Khatm Done",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkEmerald,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            } else {
                Text(
                    text = "${khatm.recitedPages} / 604 Pages",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnGlassInkMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(50))
                .background(CreamBeige.copy(alpha = 0.14f))
                .border(1.dp, GlassBorderCream, RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction.coerceIn(0.02f, 1f))
                    .height(11.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            if (khatm.overallPercent >= 100) listOf(EmeraldLive, CreamBeige)
                            else listOf(CreamBeige, ChampagneGold)
                        )
                    )
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KhatmMiniStat(
                label = "Verses",
                value = "${khatm.recitedVerses}",
                sub = "of 6,236",
                modifier = Modifier.weight(1f)
            )
            KhatmMiniStat(
                label = "Daily Pace",
                value = "${khatm.requiredPagesPerDay} pg",
                sub = "${khatm.requiredVersesPerDay} ayat/d",
                modifier = Modifier.weight(1f)
            )
            KhatmMiniStat(
                label = "Target Date",
                value = khatm.estimatedCompletionDateLabel.substringBefore(","),
                sub = "${khatm.daysRemaining}d left",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${khatm.remainingPages} pages remaining",
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = SmokedGlassPillFill,
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        onSyncDailyGoal(
                            khatm.targetDays,
                            QuranProgressTracker.normalizeUnit(profile.dailyGoalUnit)
                        )
                    }
                    .testTag("sync_khatm_daily_goal_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = "Sync daily goal with Khatm pace",
                        tint = ChampagneGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Sync Daily Goal",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun QuranPlayerLiveProgressStrip(
    profile: UserProfile,
    onEditGoal: () -> Unit,
    onQuickLogPage: () -> Unit,
    onMarkSurahCompleted: (() -> Unit)? = null,
    surahLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val daily = remember(
        profile.dailyGoalUnit,
        profile.dailyGoalTarget,
        profile.todayRecitedVerses,
        profile.todayRecitedPages,
        profile.dailyProgressDateKey
    ) {
        QuranProgressTracker.resolveDailySnapshot(profile)
    }
    val khatm = remember(
        profile.khatmTargetDays,
        profile.khatmRecitedVerses,
        profile.khatmRecitedPages,
        profile.khatmCompletedCount
    ) {
        QuranProgressTracker.resolveKhatmSnapshot(profile)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quran_live_progress_strip"),
        shape = RoundedCornerShape(22.dp),
        color = SmokedGlassTop,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, GlassBorderCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (daily.isGoalAchieved) Icons.Rounded.CheckCircle else Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = if (daily.isGoalAchieved) EmeraldLive else ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Daily Goal: ${daily.displayCountLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Khatm ${khatm.overallPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CreamBeige.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(daily.progressFraction.coerceIn(if (daily.completedToday > 0) 0.04f else 0f, 1f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (daily.isGoalAchieved) EmeraldLive else CreamBeige)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickLogChip(
                    label = "+1 Page",
                    onClick = onQuickLogPage,
                    testTag = "quran_strip_add_page"
                )
                if (onMarkSurahCompleted != null) {
                    QuickLogChip(
                        label = if (!surahLabel.isNullOrBlank()) "Log $surahLabel" else "Log Surah",
                        onClick = onMarkSurahCompleted,
                        testTag = "quran_strip_log_surah"
                    )
                }
                QuickLogChip(
                    label = "Goal & Khatm",
                    onClick = onEditGoal,
                    testTag = "quran_strip_edit_goal"
                )
            }
        }
    }
}

@Composable
private fun QuickLogChip(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SmokedGlassPillFill,
        border = BorderStroke(1.dp, GlassBorderCream),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = CreamBeige,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun KhatmMiniStat(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SmokedGlassPillFill,
        border = BorderStroke(1.dp, GlassBorderCream)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyGoalConfigSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (unit: String, target: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedUnit by remember {
        mutableStateOf(QuranProgressTracker.normalizeUnit(profile.dailyGoalUnit))
    }
    var targetValue by remember {
        mutableLongStateOf(
            QuranProgressTracker.clampDailyTarget(
                selectedUnit,
                profile.dailyGoalTarget.takeIf { it > 0L } ?: 20L
            )
        )
    }
    var targetInputText by remember(targetValue) { mutableStateOf(targetValue.toString()) }

    val presets = if (selectedUnit == QuranProgressTracker.UNIT_PAGES) {
        QuranProgressTracker.pagePresets
    } else {
        QuranProgressTracker.versePresets
    }
    val stepDelta = if (selectedUnit == QuranProgressTracker.UNIT_PAGES) 1L else 5L
    val estimatedKhatmDays = remember(selectedUnit, targetValue) {
        val safe = targetValue.coerceAtLeast(1L).toDouble()
        if (selectedUnit == QuranProgressTracker.UNIT_PAGES) {
            ceil(QuranProgressTracker.TOTAL_QURAN_PAGES.toDouble() / safe).toLong()
        } else {
            ceil(QuranProgressTracker.TOTAL_QURAN_VERSES.toDouble() / safe).toLong()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SmokedSheetSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Daily Qur'an Recitation Goal",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose whether to track daily progress by Verses (Ayat) or Mushaf Pages (604 pages total).",
                style = MaterialTheme.typography.bodySmall,
                color = OnGlassInkMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    QuranProgressTracker.UNIT_VERSES to "Verses (Ayat)",
                    QuranProgressTracker.UNIT_PAGES to "Pages (Mushaf)"
                ).forEach { (unitKey, title) ->
                    val active = selectedUnit == unitKey
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) CreamBeige else SmokedSheetSurfaceElevated,
                        border = BorderStroke(1.dp, if (active) CreamBeige else GlassBorderCream),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (selectedUnit != unitKey) {
                                    selectedUnit = unitKey
                                    targetValue = if (unitKey == QuranProgressTracker.UNIT_PAGES) 2L else 20L
                                }
                            }
                            .testTag("goal_unit_$unitKey")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) DarkEmerald else CreamBeige,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Presets",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnGlassInkMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val active = targetValue == preset
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) CreamBeige else SmokedSheetSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) CreamBeige else GlassBorderCream),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { targetValue = preset }
                                .testTag("goal_preset_$preset")
                        ) {
                            Text(
                                text = "$preset ${if (selectedUnit == QuranProgressTracker.UNIT_PAGES) "pg" else "ayat"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) DarkEmerald else CreamBeige,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SmokedSheetSurfaceElevated,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            targetValue = QuranProgressTracker.clampDailyTarget(selectedUnit, targetValue - stepDelta)
                        },
                        modifier = Modifier.testTag("goal_stepper_minus")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease goal", tint = CreamBeige)
                    }
                }

                OutlinedTextField(
                    value = targetInputText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(4)
                        targetInputText = digits
                        digits.toLongOrNull()?.let { parsed ->
                            targetValue = QuranProgressTracker.clampDailyTarget(selectedUnit, parsed)
                        }
                    },
                    label = {
                        Text(
                            if (selectedUnit == QuranProgressTracker.UNIT_PAGES) "Pages per day (1–604)"
                            else "Verses per day (1–6236)",
                            color = OnGlassInkMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CreamBeige,
                        unfocusedBorderColor = GlassBorderCream,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedContainerColor = SmokedSheetSurfaceElevated,
                        unfocusedContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                        cursorColor = CreamBeige
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_custom_input")
                )

                Surface(
                    shape = CircleShape,
                    color = SmokedSheetSurfaceElevated,
                    border = BorderStroke(1.dp, GlassBorderCream),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            targetValue = QuranProgressTracker.clampDailyTarget(selectedUnit, targetValue + stepDelta)
                        },
                        modifier = Modifier.testTag("goal_stepper_plus")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase goal", tint = CreamBeige)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SmokedSheetSurfaceElevated,
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "At $targetValue ${if (selectedUnit == QuranProgressTracker.UNIT_PAGES) "pages" else "verses"}/day, you can complete the entire Qur'an in ~$estimatedKhatmDays days (${QuranProgressTracker.formatCompletionDate(estimatedKhatmDays)}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = CreamBeige,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Button(
                onClick = {
                    val finalVal = QuranProgressTracker.clampDailyTarget(
                        selectedUnit,
                        targetInputText.toLongOrNull() ?: targetValue
                    )
                    onSave(selectedUnit, finalVal)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_daily_goal_btn")
            ) {
                Text("Save Daily Goal", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhatmTargetConfigSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (targetDays: Long, applyAsDailyGoal: Boolean, unit: String) -> Unit,
    onResetKhatm: (targetDays: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedDays by remember {
        mutableLongStateOf(QuranProgressTracker.clampKhatmDays(profile.khatmTargetDays.takeIf { it > 0L } ?: 30L))
    }
    var daysInputText by remember(selectedDays) { mutableStateOf(selectedDays.toString()) }
    var applyAsDailyGoal by remember { mutableStateOf(true) }
    var syncUnit by remember {
        mutableStateOf(QuranProgressTracker.normalizeUnit(profile.dailyGoalUnit))
    }
    var confirmReset by remember { mutableStateOf(false) }

    val pagesPerDay = remember(selectedDays) {
        QuranProgressTracker.recommendedDailyTargetForKhatm(selectedDays, QuranProgressTracker.UNIT_PAGES)
    }
    val versesPerDay = remember(selectedDays) {
        QuranProgressTracker.recommendedDailyTargetForKhatm(selectedDays, QuranProgressTracker.UNIT_VERSES)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SmokedSheetSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Full Qur'an Complete Target",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Plan a complete Khatm of all 114 Surahs (6,236 verses • 604 pages • 30 Juz).",
                style = MaterialTheme.typography.bodySmall,
                color = OnGlassInkMuted
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuranProgressTracker.khatmPresets.forEach { preset ->
                    val active = selectedDays == preset.days
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) CreamBeige else SmokedSheetSurfaceElevated,
                        border = BorderStroke(1.dp, if (active) CreamBeige else GlassBorderCream),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDays = preset.days }
                            .testTag("khatm_preset_${preset.days}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active) DarkEmerald else PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = preset.paceSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) DarkEmerald.copy(alpha = 0.78f) else OnGlassInkMuted
                                )
                            }
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = DarkEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = daysInputText,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(3)
                    daysInputText = digits
                    digits.toLongOrNull()?.let { parsed ->
                        if (parsed >= QuranProgressTracker.MIN_KHATM_DAYS) {
                            selectedDays = QuranProgressTracker.clampKhatmDays(parsed)
                        }
                    }
                },
                label = { Text("Custom Target Days (7–730)", color = OnGlassInkMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CreamBeige,
                    unfocusedBorderColor = GlassBorderCream,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedContainerColor = SmokedSheetSurfaceElevated,
                    unfocusedContainerColor = SmokedSheetSurfaceElevated.copy(alpha = 0.72f),
                    cursorColor = CreamBeige
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("khatm_custom_days_input")
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SmokedSheetSurfaceElevated,
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Required Daily Pace for $selectedDays Days",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$pagesPerDay pages/day  •  $versesPerDay verses/day  •  Est. ${QuranProgressTracker.formatCompletionDate(selectedDays)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apply as Daily Progress Goal",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Automatically sets your daily target to ${if (syncUnit == QuranProgressTracker.UNIT_PAGES) "$pagesPerDay pages" else "$versesPerDay verses"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGlassInkMuted
                    )
                }
                Switch(
                    checked = applyAsDailyGoal,
                    onCheckedChange = { applyAsDailyGoal = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkEmerald,
                        checkedTrackColor = CreamBeige,
                        uncheckedThumbColor = CreamBeige,
                        uncheckedTrackColor = SmokedGlassPillFill,
                        uncheckedBorderColor = GlassBorderCream
                    )
                )
            }

            if (applyAsDailyGoal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        QuranProgressTracker.UNIT_PAGES to "Track by Pages ($pagesPerDay/d)",
                        QuranProgressTracker.UNIT_VERSES to "Track by Verses ($versesPerDay/d)"
                    ).forEach { (unitKey, label) ->
                        val active = syncUnit == unitKey
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) CreamBeige else SmokedSheetSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) CreamBeige else GlassBorderCream),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { syncUnit = unitKey }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) DarkEmerald else CreamBeige,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val safeDays = QuranProgressTracker.clampKhatmDays(
                        daysInputText.toLongOrNull() ?: selectedDays
                    )
                    onSave(safeDays, applyAsDailyGoal, syncUnit)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_khatm_target_btn")
            ) {
                Text("Save Full Qur'an Target", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = GlassBorderCream)

            if (!confirmReset) {
                TextButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = OnGlassInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Start Fresh Khatm (Reset Current Progress)", color = OnGlassInkMuted)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { confirmReset = false },
                        border = BorderStroke(1.dp, GlassBorderCream),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamBeige),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onResetKhatm(selectedDays)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Text("Confirm Reset", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
