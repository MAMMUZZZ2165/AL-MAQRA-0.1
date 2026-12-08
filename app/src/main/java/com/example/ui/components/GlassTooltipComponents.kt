package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import kotlinx.coroutines.delay

enum class GlassTooltipPlacement {
    ABOVE,
    BELOW
}

enum class GlassTooltipAlign {
    START,
    CENTER,
    END
}

/**
 * Shared tour state for first-time guided tooltips across AL MAQRA primary action buttons.
 * When [activeTooltipId] matches an anchor's ID, its animated Cream Beige glassmorphic tooltip
 * floats softly beside that button with Next / Skip controls.
 */
data class PrimaryTooltipTourState(
    val activeTooltipId: String? = null,
    val stepIndex: Int = 0,
    val totalSteps: Int = 0,
    val onNext: () -> Unit = {},
    val onSkipAll: () -> Unit = {},
    val onTargetInteracted: (String) -> Unit = {}
)

val LocalPrimaryTooltipTour = compositionLocalOf { PrimaryTooltipTourState() }

object PrimaryTooltipIds {
    const val TOP_MENU = "tooltip_top_menu"
    const val TOP_NOTIFICATIONS = "tooltip_top_notifications"
    const val HOME_DAILY_GOAL = "tooltip_home_daily_goal"
    const val HOME_EXPLORE_COURSES = "tooltip_home_explore_courses"
    const val BOTTOM_NAV = "tooltip_bottom_nav"

    val orderedTourSteps: List<String> = listOf(
        TOP_MENU,
        TOP_NOTIFICATIONS,
        HOME_DAILY_GOAL,
        HOME_EXPLORE_COURSES,
        BOTTOM_NAV
    )
}

/**
 * Anchors a subtle, animated Cream Beige glassmorphic tooltip above or below any primary action
 * button. Automatically participates in [LocalPrimaryTooltipTour] for new users and can also be
 * triggered explicitly via [forceVisible] (for example, on long-press or contextual hint taps).
 */
@Composable
fun GlassTooltipAnchor(
    tooltipId: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    placement: GlassTooltipPlacement = GlassTooltipPlacement.BELOW,
    alignment: GlassTooltipAlign = GlassTooltipAlign.CENTER,
    forceVisible: Boolean = false,
    autoDismissMillis: Long = 0L,
    onDismissForced: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val tour = LocalPrimaryTooltipTour.current
    val isTourActiveForMe = tour.activeTooltipId == tooltipId
    val shouldShow = isTourActiveForMe || forceVisible

    var animateVisible by remember { mutableStateOf(false) }

    LaunchedEffect(shouldShow) {
        if (shouldShow) {
            delay(80L)
            animateVisible = true
            if (!isTourActiveForMe && autoDismissMillis > 0L) {
                delay(autoDismissMillis)
                animateVisible = false
                delay(200L)
                onDismissForced()
            }
        } else {
            animateVisible = false
        }
    }

    val density = LocalDensity.current
    val marginPx = with(density) { 10.dp.roundToPx() }
    val screenEdgePx = with(density) { 14.dp.roundToPx() }

    val positionProvider = remember(placement, alignment, marginPx, screenEdgePx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val rawX = when (alignment) {
                    GlassTooltipAlign.START -> anchorBounds.left
                    GlassTooltipAlign.CENTER -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                    GlassTooltipAlign.END -> anchorBounds.right - popupContentSize.width
                }
                val clampedX = rawX.coerceIn(
                    screenEdgePx,
                    (windowSize.width - popupContentSize.width - screenEdgePx).coerceAtLeast(screenEdgePx)
                )

                val preferredY = when (placement) {
                    GlassTooltipPlacement.BELOW -> anchorBounds.bottom + marginPx
                    GlassTooltipPlacement.ABOVE -> anchorBounds.top - popupContentSize.height - marginPx
                }
                val fallbackY = when (placement) {
                    GlassTooltipPlacement.BELOW -> anchorBounds.top - popupContentSize.height - marginPx
                    GlassTooltipPlacement.ABOVE -> anchorBounds.bottom + marginPx
                }
                val y = when {
                    preferredY >= screenEdgePx && preferredY + popupContentSize.height <= windowSize.height - screenEdgePx -> preferredY
                    fallbackY >= screenEdgePx && fallbackY + popupContentSize.height <= windowSize.height - screenEdgePx -> fallbackY
                    else -> preferredY.coerceIn(screenEdgePx, (windowSize.height - popupContentSize.height - screenEdgePx).coerceAtLeast(screenEdgePx))
                }
                return IntOffset(clampedX, y)
            }
        }
    }

    Box(modifier = modifier) {
        content()

        if (shouldShow) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = {
                    if (isTourActiveForMe) {
                        tour.onNext()
                    } else {
                        onDismissForced()
                    }
                },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = !isTourActiveForMe
                )
            ) {
                AnimatedVisibility(
                    visible = animateVisible,
                    enter = fadeIn(tween(220)) +
                        scaleIn(
                            initialScale = 0.90f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) +
                        slideInVertically(
                            initialOffsetY = { if (placement == GlassTooltipPlacement.BELOW) -10 else 10 },
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        ),
                    exit = fadeOut(tween(170)) +
                        scaleOut(targetScale = 0.94f, animationSpec = tween(170)) +
                        slideOutVertically(
                            targetOffsetY = { if (placement == GlassTooltipPlacement.BELOW) -8 else 8 },
                            animationSpec = tween(170)
                        )
                ) {
                    GlassTooltipCard(
                        tooltipId = tooltipId,
                        title = title,
                        description = description,
                        icon = icon,
                        caretOnTop = placement == GlassTooltipPlacement.BELOW,
                        caretAlign = alignment,
                        stepLabel = if (isTourActiveForMe && tour.totalSteps > 1) {
                            "${tour.stepIndex + 1}/${tour.totalSteps}"
                        } else null,
                        primaryActionLabel = if (isTourActiveForMe) {
                            if (tour.stepIndex + 1 >= tour.totalSteps) "Done" else "Next"
                        } else "Got it",
                        showSkip = isTourActiveForMe && tour.totalSteps > 1 && tour.stepIndex + 1 < tour.totalSteps,
                        onPrimaryAction = {
                            if (isTourActiveForMe) tour.onNext() else onDismissForced()
                        },
                        onSkip = {
                            if (isTourActiveForMe) tour.onSkipAll() else onDismissForced()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Small frosted glassmorphic tooltip card styled in warm Cream Beige (#F3EBD6 -> #FAF7EF),
 * crisp specular glass rim, soft emerald-tinted shadow, subtle floating motion, and directional caret.
 */
@Composable
fun GlassTooltipCard(
    tooltipId: String,
    title: String,
    description: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    caretOnTop: Boolean = true,
    caretAlign: GlassTooltipAlign = GlassTooltipAlign.CENTER,
    stepLabel: String? = null,
    primaryActionLabel: String = "Got it",
    showSkip: Boolean = false,
    onPrimaryAction: () -> Unit = {},
    onSkip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val floatTransition = rememberInfiniteTransition(label = "tooltip_float_$tooltipId")
    val floatOffsetDp by floatTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooltip_float_y"
    )

    val cardShape = RoundedCornerShape(18.dp)
    val caretHorizontalAlignment = when (caretAlign) {
        GlassTooltipAlign.START -> Alignment.Start
        GlassTooltipAlign.CENTER -> Alignment.CenterHorizontally
        GlassTooltipAlign.END -> Alignment.End
    }
    val caretHorizontalPadding = when (caretAlign) {
        GlassTooltipAlign.START -> Modifier.padding(start = 22.dp)
        GlassTooltipAlign.CENTER -> Modifier
        GlassTooltipAlign.END -> Modifier.padding(end = 22.dp)
    }

    Column(
        modifier = modifier
            .offset(y = floatOffsetDp.dp)
            .widthIn(min = 196.dp, max = 276.dp)
            .testTag(tooltipId),
        horizontalAlignment = caretHorizontalAlignment
    ) {
        if (caretOnTop) {
            GlassTooltipCaret(
                pointingUp = true,
                modifier = caretHorizontalPadding
            )
        }

        Box(
            modifier = Modifier
                .shadow(
                    elevation = 14.dp,
                    shape = cardShape,
                    ambientColor = DarkEmerald.copy(alpha = 0.18f),
                    spotColor = OliveGreen.copy(alpha = 0.22f)
                )
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CreamGlowSoft.copy(alpha = 0.96f),
                            CreamBeige.copy(alpha = 0.93f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = 0.92f),
                            OliveGreen.copy(alpha = 0.24f)
                        )
                    ),
                    shape = cardShape
                )
                .clickable(onClick = onPrimaryAction)
                .padding(horizontal = 13.dp, vertical = 11.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(OliveGreen, DarkEmerald))
                            )
                            .border(1.dp, CreamGlowSoft.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = CreamBeige,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = DarkEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (stepLabel != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = OliveGreen.copy(alpha = 0.12f),
                                    border = BorderStroke(0.8.dp, OliveGreen.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = stepLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = OliveGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.5.sp
                            ),
                            color = OliveGreen,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!showSkip && stepLabel == null) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss tip",
                            tint = OliveGreen.copy(alpha = 0.72f),
                            modifier = Modifier
                                .size(16.dp)
                                .clickable(onClick = onPrimaryAction)
                        )
                    }
                }

                if (stepLabel != null || showSkip) {
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showSkip) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = OliveGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onSkip)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("${tooltipId}_skip")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OliveGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onPrimaryAction)
                                .testTag("${tooltipId}_next")
                        ) {
                            Text(
                                text = primaryActionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = CreamBeige,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!caretOnTop) {
            GlassTooltipCaret(
                pointingUp = false,
                modifier = caretHorizontalPadding
            )
        }
    }
}

@Composable
private fun GlassTooltipCaret(
    pointingUp: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .width(16.dp)
            .height(8.dp)
    ) {
        val path = Path().apply {
            if (pointingUp) {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
            } else {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
            }
            close()
        }
        drawPath(
            path = path,
            color = if (pointingUp) CreamGlowSoft.copy(alpha = 0.95f) else CreamBeige.copy(alpha = 0.93f)
        )
        drawPath(
            path = path,
            color = OliveGreen.copy(alpha = 0.22f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Subtle tappable glass hint badge ("?") placed gently alongside secondary screen primary CTAs
 * so new users can inspect a floating Cream Beige glassmorphic tooltip on demand.
 */
@Composable
fun GlassTooltipHintTrigger(
    tooltipId: String,
    title: String,
    description: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    placement: GlassTooltipPlacement = GlassTooltipPlacement.ABOVE,
    alignment: GlassTooltipAlign = GlassTooltipAlign.END,
    darkBackdrop: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    GlassTooltipAnchor(
        tooltipId = tooltipId,
        title = title,
        description = description,
        icon = icon,
        placement = placement,
        alignment = alignment,
        forceVisible = expanded,
        autoDismissMillis = 4200L,
        onDismissForced = { expanded = false },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(DarkEmerald.copy(alpha = 0.52f))
                .border(
                    width = 1.dp,
                    color = CreamBeige.copy(alpha = 0.42f),
                    shape = CircleShape
                )
                .clickable { expanded = !expanded }
                .testTag("${tooltipId}_trigger"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CreamBeige
            )
        }
    }
}
