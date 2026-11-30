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
import com.vela.browser.model.AccentPreset
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.model.ThemeMode

data class VelaColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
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

private fun lightColors(accent: Color) = VelaColors(
    isDark = false,
    isAmoled = false,
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1F5F9),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    accent = accent,
    accentSoft = accent.copy(alpha = 0.14f),
    divider = Color(0x140F172A),
    incognitoAccent = Color(0xFF6366F1)
)

private fun darkColors(accent: Color, amoled: Boolean) = VelaColors(
    isDark = true,
    isAmoled = amoled,
    background = if (amoled) Color(0xFF000000) else Color(0xFF0B0F17),
    surface = if (amoled) Color(0xFF0B0D12) else Color(0xFF151B26),
    surfaceElevated = if (amoled) Color(0xFF141821) else Color(0xFF1E2636),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    accent = accent,
    accentSoft = accent.copy(alpha = 0.18f),
    divider = Color(0x1FFFFFFF),
    incognitoAccent = Color(0xFF818CF8)
)

val LocalVelaColors = staticCompositionLocalOf { lightColors(Color(0xFF2563EB)) }
val LocalSurfaceStyle = staticCompositionLocalOf { SurfaceStyle.LIQUID_GLASS }
val LocalAppearanceSettings = staticCompositionLocalOf { BrowserSettings() }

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
    settings: BrowserSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val accentColor = Color(
        if (isDark) settings.accentPreset.darkColorHex else settings.accentPreset.lightColorHex
    )

    val velaColors = if (isDark) {
        darkColors(accentColor, settings.amoledDark)
    } else {
        lightColors(accentColor)
    }

    val materialColors = if (isDark) {
        darkColorScheme(
            primary = velaColors.accent,
            onPrimary = if (settings.accentPreset == AccentPreset.MONOCHROME) Color(0xFF0F172A) else Color(0xFF081426),
            background = velaColors.background,
            onBackground = velaColors.textPrimary,
            surface = velaColors.surface,
            onSurface = velaColors.textPrimary,
            surfaceVariant = velaColors.surfaceElevated,
            onSurfaceVariant = velaColors.textSecondary
        )
    } else {
        lightColorScheme(
            primary = velaColors.accent,
            onPrimary = Color.White,
            background = velaColors.background,
            onBackground = velaColors.textPrimary,
            surface = velaColors.surface,
            onSurface = velaColors.textPrimary,
            surfaceVariant = velaColors.surfaceElevated,
            onSurfaceVariant = velaColors.textSecondary
        )
    }

    CompositionLocalProvider(
        LocalVelaColors provides velaColors,
        LocalSurfaceStyle provides settings.surfaceStyle,
        LocalAppearanceSettings provides settings
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = VelaTypography,
            content = content
        )
    }
}
