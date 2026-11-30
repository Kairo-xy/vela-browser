package com.vela.browser.ui.components

import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.ui.theme.LocalSurfaceStyle
import com.vela.browser.ui.theme.LocalVelaColors
import kotlin.math.abs

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 8.dp,
    isIncognito: Boolean = false,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalVelaColors.current
    val surfaceStyle = LocalSurfaceStyle.current

    val fillBrush = remember(surfaceStyle, colors.isDark, isIncognito) {
        when (surfaceStyle) {
            SurfaceStyle.LIQUID_GLASS -> {
                if (isIncognito) {
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xDC2A3048),
                            0.45f to Color(0xBD1B2033),
                            1.0f to Color(0xCC141826)
                        )
                    )
                } else if (colors.isDark) {
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xD42A3549),
                            0.45f to Color(0xB21A2232),
                            1.0f to Color(0xC4141B28)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xE8FFFFFF),
                            0.5f to Color(0xBDF4F8FC),
                            1.0f to Color(0xD4E9F0F8)
                        )
                    )
                }
            }
            SurfaceStyle.FROSTED -> {
                val base = when {
                    isIncognito -> Color(0xEB1D2130)
                    colors.isDark -> Color(0xEB1C2331)
                    else -> Color(0xECFFFFFF)
                }
                Brush.verticalGradient(listOf(base, base))
            }
            SurfaceStyle.SOLID -> {
                val base = when {
                    isIncognito -> Color(0xFF1A1E2B)
                    colors.isDark -> Color(0xFF1A202C)
                    else -> Color(0xFFFFFFFF)
                }
                Brush.verticalGradient(listOf(base, base))
            }
        }
    }

    val borderBrush = remember(surfaceStyle, colors.isDark, isIncognito, pressed) {
        when (surfaceStyle) {
            SurfaceStyle.LIQUID_GLASS -> {
                if (colors.isDark || isIncognito) {
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = if (pressed) 0.45f else 0.30f),
                            0.45f to Color.White.copy(alpha = 0.08f),
                            1.0f to Color.White.copy(alpha = 0.16f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.96f),
                            0.5f to Color(0x4094A3B8),
                            1.0f to Color.White.copy(alpha = 0.70f)
                        )
                    )
                }
            }
            SurfaceStyle.FROSTED -> {
                val stroke = if (colors.isDark || isIncognito) Color.White.copy(alpha = 0.14f) else Color(0x2694A3B8)
                Brush.verticalGradient(listOf(stroke, stroke))
            }
            SurfaceStyle.SOLID -> {
                val stroke = if (colors.isDark || isIncognito) Color.White.copy(alpha = 0.08f) else Color(0x1A0F172A)
                Brush.verticalGradient(listOf(stroke, stroke))
            }
        }
    }

    val shadowColor = if (colors.isDark || isIncognito) {
        Color.Black.copy(alpha = 0.42f)
    } else {
        Color(0x1E0F172A)
    }

    val specularAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.22f else 0.10f,
        animationSpec = tween(durationMillis = 140),
        label = "specularAlpha"
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(fillBrush)
            .drawWithCache {
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = specularAlpha),
                        Color.Transparent,
                        Color.White.copy(alpha = specularAlpha * 0.45f)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                onDrawWithContent {
                    drawContent()
                    if (surfaceStyle == SurfaceStyle.LIQUID_GLASS) {
                        drawRect(brush = sheenBrush)
                    }
                }
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    enabled: Boolean = true,
    isIncognito: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iconScale"
    )

    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        elevation = 6.dp,
        isIncognito = isIncognito,
        pressed = pressed && enabled
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun LayeredWaveBackground(
    modifier: Modifier = Modifier,
    isIncognito: Boolean = false
) {
    val colors = LocalVelaColors.current
    val context = LocalContext.current
    val animatorsEnabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        } catch (_: Exception) {
            true
        }
    }

    val drift = if (animatorsEnabled) {
        val transition = rememberInfiniteTransition(label = "waveDrift")
        val value by transition.animateFloat(
            initialValue = -18f,
            targetValue = 18f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "waveShift"
        )
        value
    } else {
        0f
    }

    val wavePalette = remember(isIncognito, colors.isDark) {
        when {
            isIncognito -> listOf(
                Color(0x1E6366F1),
                Color(0x284F46E5),
                Color(0x333730A3),
                Color(0x401E1B4B)
            )
            colors.isDark -> listOf(
                Color(0x1638BDF8),
                Color(0x1F2563EB),
                Color(0x261E3A8A),
                Color(0x330F172A)
            )
            else -> listOf(
                Color(0x1264748B),
                Color(0x1A94A3B8),
                Color(0x24CBD5E1),
                Color(0x33E2E8F0)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = drift
                scaleX = 1.08f
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val baseHeights = listOf(0.64f, 0.71f, 0.78f, 0.85f)
                val paths = baseHeights.mapIndexed { index, ratio ->
                    val yStart = h * ratio
                    val amp = h * (0.045f + index * 0.006f)
                    val dir = if (index % 2 == 0) 1f else -1f
                    Path().apply {
                        moveTo(0f, yStart + amp * 0.35f * dir)
                        cubicTo(
                            w * 0.28f,
                            yStart - amp * dir,
                            w * 0.68f,
                            yStart + amp * 1.15f * dir,
                            w,
                            yStart - amp * 0.2f * dir
                        )
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                }
                onDrawBehind {
                    paths.forEachIndexed { index, path ->
                        drawPath(path = path, color = wavePalette[index])
                    }
                }
            }
    )
}

@Composable
fun FaviconBadge(
    url: String,
    title: String,
    favicon: Bitmap?,
    size: Dp = 36.dp
) {
    val host = remember(url) { UrlUtils.displayHost(url).ifBlank { title } }
    val letter = host.firstOrNull()?.uppercaseChar()?.toString() ?: "V"
    val badgeColor = remember(host) {
        val palette = listOf(
            Color(0xFF2563EB),
            Color(0xFF0D9488),
            Color(0xFF7C3AED),
            Color(0xFFD97706),
            Color(0xFFDB2777),
            Color(0xFF059669),
            Color(0xFF4F46E5)
        )
        palette[abs(host.hashCode()) % palette.size]
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(if (favicon != null) Color.Transparent else badgeColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        if (favicon != null) {
            Image(
                bitmap = favicon.asImageBitmap(),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = letter,
                color = badgeColor,
                fontSize = (size.value * 0.44f).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
