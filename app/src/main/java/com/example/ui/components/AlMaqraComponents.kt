package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import android.graphics.BlurMaskFilter
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldDepthMid
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassBottom
import com.example.ui.theme.SmokedGlassElevatedBottom
import com.example.ui.theme.SmokedGlassElevatedTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedGlassTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luxury Dark Emerald & Gold Silk Wave Background:
 * Renders the flowing emerald-green and champagne-gold satin silk texture full-bleed behind
 * every screen, finished with a subtle dark emerald vignette and delicate 8-point Islamic
 * geometric filigree so dark frosted glass cards with 1px Cream Beige borders shine crisply.
 */
@Composable
fun CinematicAlMaqraBackground(
    modifier: Modifier = Modifier,
    darkHero: Boolean = false,
    fullCream: Boolean = false
) {
    Box(
        modifier = modifier
            .background(DarkEmerald)
    ) {
        // 1. Luxury Dark Emerald & Champagne-Gold Silk satin wave backdrop glowing vividly behind glass
        Image(
            painter = painterResource(id = R.drawable.bg_emerald_gold_silk),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.92f,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Whisper-thin atmospheric emerald vignette preserving champagne-gold silk highlights
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val topAlpha = if (darkHero) 0.22f else if (fullCream) 0.24f else 0.14f
            val midAlpha = if (fullCream) 0.12f else 0.04f
            val bottomAlpha = if (darkHero) 0.34f else 0.22f

            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to DarkEmerald.copy(alpha = topAlpha),
                        0.34f to EmeraldDepthMid.copy(alpha = midAlpha),
                        0.72f to DarkEmerald.copy(alpha = midAlpha + 0.05f),
                        1.0f to DarkEmerald.copy(alpha = bottomAlpha)
                    )
                )
            )
        }
    }
}

/**
 * Soft outer drop shadow tailored for translucent dark glassmorphic containers.
 * Clips out the card interior so the blurred shadow floats cleanly behind the outer edges
 * without darkening the translucent glass fill.
 */
fun Modifier.glassDropShadow(
    cornerRadius: Dp = 24.dp,
    blurRadius: Dp = 18.dp,
    offsetY: Dp = 8.dp,
    spread: Dp = 1.dp,
    color: Color = Color.Black.copy(alpha = 0.54f)
): Modifier = this.drawBehind {
    if (size.width <= 0f || size.height <= 0f) return@drawBehind
    val radiusPx = minOf(cornerRadius.toPx(), size.width / 2f, size.height / 2f)
    val blurPx = blurRadius.toPx()
    val offsetYPx = offsetY.toPx()
    val spreadPx = spread.toPx()

    val cardPath = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        )
    }

    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.isAntiAlias = true
        frameworkPaint.color = color.toArgb()
        if (blurPx > 0f) {
            frameworkPaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.save()
        canvas.clipPath(cardPath, ClipOp.Difference)
        canvas.drawRoundRect(
            left = -spreadPx,
            top = offsetYPx - spreadPx,
            right = size.width + spreadPx,
            bottom = size.height + offsetYPx + spreadPx,
            radiusX = radiusPx,
            radiusY = radiusPx,
            paint = paint
        )
        canvas.restore()
    }
}

/**
 * Signature Dark Tinted Glassmorphism Bento Container:
 * Semi-transparent dark emerald glass with subtle top champagne-cream specular sheen,
 * crisp thin 1dp Cream Beige border, smooth outer drop shadow, and high-contrast typography.
 */
@Composable
fun GlassBentoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    darkGlass: Boolean = false,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (darkGlass) {
        Brush.linearGradient(
            colors = listOf(
                DarkEmerald.copy(alpha = 0.72f),
                OliveGreen.copy(alpha = 0.58f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(SmokedGlassTop, SmokedGlassBottom)
        )
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            SmokedGlassBorderTop,
            SmokedGlassBorderBottom
        )
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .glassDropShadow(
                cornerRadius = cornerRadius,
                blurRadius = if (darkGlass) 22.dp else 18.dp,
                offsetY = if (darkGlass) 10.dp else 8.dp,
                color = Color.Black.copy(alpha = if (darkGlass) 0.60f else 0.52f)
            )
            .clip(shape)
            .background(fillBrush)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to CreamBeige.copy(alpha = 0.15f),
                        0.32f to Color.Transparent,
                        0.85f to Color.Transparent,
                        1.0f to CreamBeige.copy(alpha = 0.05f)
                    )
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickableModifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides OnGlassInk) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Circular dark frosted-glass action button with crisp 1dp Cream Beige border and Cream Beige icon.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    darkBackdrop: Boolean = true,
    size: Dp = 44.dp,
    onLongClick: (() -> Unit)? = null,
    testTag: String = ""
) {
    val baseModifier = if (testTag.isNotBlank()) {
        modifier.testTag(testTag)
    } else {
        modifier
    }

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            SmokedGlassElevatedTop,
            SmokedGlassBottom
        )
    )

    val tapModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Box(
        modifier = baseModifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .then(tapModifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .glassDropShadow(
                    cornerRadius = size / 2,
                    blurRadius = 12.dp,
                    offsetY = 5.dp,
                    color = Color.Black.copy(alpha = 0.52f)
                )
                .clip(CircleShape)
                .background(fillBrush)
                .border(1.dp, GlassBorderCream, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = CreamBeige,
                modifier = Modifier.size(20.dp)
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(CreamBeige)
                    .border(1.2.dp, DarkEmerald, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = DarkEmerald,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Full-width dark glass search pill with crisp 1dp Cream Beige border and cream search icon.
 */
@Composable
fun GlassSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .glassDropShadow(
                cornerRadius = 25.dp,
                blurRadius = 14.dp,
                offsetY = 5.dp,
                color = Color.Black.copy(alpha = 0.36f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SmokedGlassTop,
                        SmokedGlassBottom
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                shape = shape
            )
            .padding(start = 16.dp, end = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = CreamBeige.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = PureWhite,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(CreamBeige),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = CreamBeige,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Wide dark glass pill row for Profile & Settings lists with crisp 1dp Cream Beige border,
 * golden-cream circular icon badge, off-white title, and right-aligned chevron or switch.
 */
@Composable
fun GlassSettingPillRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val corner = if (embedded) 18.dp else 24.dp
    val shape = RoundedCornerShape(corner)
    val shadowMod = if (embedded) {
        Modifier
    } else {
        Modifier.glassDropShadow(
            cornerRadius = corner,
            blurRadius = 14.dp,
            offsetY = 5.dp,
            color = Color.Black.copy(alpha = 0.38f)
        )
    }
    val fillBrush = if (embedded) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF425E51).copy(alpha = 0.36f),
                Color(0xFF1F362C).copy(alpha = 0.38f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(SmokedGlassTop, SmokedGlassBottom)
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = if (embedded) 56.dp else 62.dp)
            .then(shadowMod)
            .clip(shape)
            .background(fillBrush)
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(listOf(SmokedGlassBorderTop, SmokedGlassBorderBottom)),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CreamBeige.copy(alpha = 0.12f))
                .border(0.8.dp, GlassBorderCream, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CreamBeige,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = OnGlassInk,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGlassInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = CreamBeige.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun IslamicGeometricPatternOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = CreamBeige.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val radius = step * 0.36f
        var y = 0f
        while (y < size.height + step) {
            var x = 0f
            while (x < size.width + step) {
                val path = Path()
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * PI / 180.0
                    val r = if (i % 2 == 0) radius else radius * 0.62f
                    val px = x + (r * cos(angle)).toFloat()
                    val py = y + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = lineColor, style = Stroke(width = 1.1f))
                x += step
            }
            y += step
        }
    }
}

@Composable
fun AlMaqraCrestLogo(
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = CreamGlowSoft,
        shadowElevation = 8.dp,
        border = BorderStroke(1.5.dp, ChampagneGold)
    ) {
        Image(
            painter = painterResource(id = R.drawable.al_maqra_logo),
            contentDescription = "AL MAQRA emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun UserAvatar(
    name: String,
    photoUrl: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "M" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(OliveGreen, DarkEmerald))
            )
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(listOf(CreamBeige, ChampagneGold)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl.isNotBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                color = CreamBeige,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Unified Dark Glassmorphic ParchmentCard: renders semi-transparent dark emerald glass
 * with crisp 1dp Cream Beige borders and subtle specular top glow.
 */
@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SmokedGlassTop,
    borderColor: Color = SmokedGlassBorderBottom,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val isExplicitDeep = containerColor == DarkEmerald || containerColor == OliveGreen || containerColor == DeepForestGreen
    val bgBrush = if (isExplicitDeep) {
        Brush.linearGradient(
            colors = listOf(
                DarkEmerald.copy(alpha = 0.78f),
                OliveGreen.copy(alpha = 0.62f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(SmokedGlassTop, SmokedGlassBottom)
        )
    }
    val resolvedBorder = Brush.linearGradient(
        colors = listOf(
            SmokedGlassBorderTop,
            if (borderColor != SmokedGlassBorderBottom && borderColor.alpha > 0.1f) borderColor else SmokedGlassBorderBottom
        )
    )
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassDropShadow(
                cornerRadius = 24.dp,
                blurRadius = 18.dp,
                offsetY = 8.dp,
                color = Color.Black.copy(alpha = 0.52f)
            )
            .clip(shape)
            .background(bgBrush)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to CreamBeige.copy(alpha = 0.10f),
                        0.24f to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = resolvedBorder,
                shape = shape
            )
            .then(clickMod)
    ) {
        CompositionLocalProvider(LocalContentColor provides OnGlassInk) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color = SmokedGlassPillFill,
    contentColor: Color = CreamBeige,
    modifier: Modifier = Modifier
) {
    val isCreamFill = containerColor == CreamBeige || containerColor == CreamGlowSoft || containerColor == PureWhite
    val isDeepFill = containerColor == DarkEmerald || containerColor == OliveGreen || containerColor == DeepForestGreen
    val resolvedBg = when {
        isCreamFill -> CreamBeige
        isDeepFill -> OliveGreen.copy(alpha = 0.72f)
        containerColor.alpha > 0.02f -> containerColor
        else -> SmokedGlassPillFill
    }
    val resolvedFg = when {
        isCreamFill -> DarkEmerald
        contentColor == DarkEmerald || contentColor == OliveGreen || contentColor == DeepForestGreen -> CreamBeige
        else -> contentColor
    }
    val pillBorder = if (isCreamFill) {
        CreamBeige
    } else {
        GlassBorderCream
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = resolvedBg,
        border = BorderStroke(1.dp, pillBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = resolvedFg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PulsingLiveDot(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = modifier.size(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(EmeraldLive.copy(alpha = alpha * 0.42f))
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(EmeraldLive)
        )
    }
}

@Composable
fun InstantSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    GlassSearchPill(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        modifier = modifier,
        testTag = testTag
    )
}

@Composable
fun ShimmerSkeletonCard(
    height: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .glassDropShadow(
                cornerRadius = 24.dp,
                blurRadius = 14.dp,
                offsetY = 6.dp,
                color = Color.Black.copy(alpha = 0.42f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(SmokedGlassElevatedTop.copy(alpha = alpha))
            .border(1.dp, GlassBorderCream, RoundedCornerShape(24.dp))
    )
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlassBentoCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(CreamBeige.copy(alpha = 0.14f))
                    .border(1.dp, GlassBorderCream, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = OnGlassInk,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = OnGlassInkMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CreamBeige,
                        contentColor = DarkEmerald
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    onDarkSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = OnDarkCream,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = CreamBeige,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
