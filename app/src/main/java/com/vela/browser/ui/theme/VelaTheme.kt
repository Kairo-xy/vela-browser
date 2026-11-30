package com.vela.browser.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.model.ThemeMode

data class VelaColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val divider: Color,
    val incognitoAccent: Color
)

private val LightVelaColors = VelaColors(
    isDark = false,
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1F5F9),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    accent = Color(0xFF2563EB),
    accentSoft = Color(0xFFDBEAFE),
    divider = Color(0x140F172A),
    incognitoAccent = Color(0xFF6366F1)
)

private val DarkVelaColors = VelaColors(
    isDark = true,
    background = Color(0xFF0B0F17),
    surface = Color(0xFF151B26),
    surfaceElevated = Color(0xFF1E2636),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    accent = Color(0xFF60A5FA),
    accentSoft = Color(0xFF1E3A5F),
    divider = Color(0x1FFFFFFF),
    incognitoAccent = Color(0xFF818CF8)
)

val LocalVelaColors = staticCompositionLocalOf { LightVelaColors }
val LocalSurfaceStyle = staticCompositionLocalOf { SurfaceStyle.LIQUID_GLASS }

private val LightColorScheme = lightColorScheme(
    primary = LightVelaColors.accent,
    onPrimary = Color.White,
    background = LightVelaColors.background,
    onBackground = LightVelaColors.textPrimary,
    surface = LightVelaColors.surface,
    onSurface = LightVelaColors.textPrimary,
    surfaceVariant = LightVelaColors.surfaceElevated,
    onSurfaceVariant = LightVelaColors.textSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkVelaColors.accent,
    onPrimary = Color(0xFF081426),
    background = DarkVelaColors.background,
    onBackground = DarkVelaColors.textPrimary,
    surface = DarkVelaColors.surface,
    onSurface = DarkVelaColors.textPrimary,
    surfaceVariant = DarkVelaColors.surfaceElevated,
    onSurfaceVariant = DarkVelaColors.textSecondary
)

private val VelaTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        letterSpacing = (-0.8).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun VelaTheme(
    themeMode: ThemeMode,
    surfaceStyle: SurfaceStyle,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val velaColors = if (isDark) DarkVelaColors else LightVelaColors
    val materialColors = if (isDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalVelaColors provides velaColors,
        LocalSurfaceStyle provides surfaceStyle
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = VelaTypography,
            content = content
        )
    }
}
