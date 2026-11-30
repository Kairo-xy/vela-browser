package com.vela.browser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vela.browser.model.AccentPreset
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.GlassPreset
import com.vela.browser.ui.components.LiquidGlassIconButton
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.theme.LocalVelaColors
import kotlin.math.roundToInt

@Composable
fun AppearanceStudioScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onApplyPreset: (GlassPreset) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onBorderOpacityChange: (Float) -> Unit,
    onBorderWidthChange: (Float) -> Unit,
    onShadowIntensityChange: (Float) -> Unit,
    onAccentPresetChange: (AccentPreset) -> Unit,
    onAmoledDarkChange: (Boolean) -> Unit,
    onToolbarFloatingChange: (Boolean) -> Unit,
    onToolbarCornerRadiusChange: (Float) -> Unit,
    onShowBackButtonChange: (Boolean) -> Unit,
    onShowTabsButtonChange: (Boolean) -> Unit,
    onHomeColumnsChange: (Int) -> Unit,
    onShowFavoritesOnHomeChange: (Boolean) -> Unit,
    onAmbientWavesChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSwipePillTabsChange: (Boolean) -> Unit
) {
    val colors = LocalVelaColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassIconButton(onClick = onBack, size = 42.dp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Appearance Studio",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Live Liquid Glass & layout customization",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Live Preview
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colors.accent.copy(alpha = 0.24f),
                                        colors.surfaceElevated,
                                        colors.accent.copy(alpha = 0.14f)
                                    )
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Vela Preview",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = settings.glassPreset.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                            }

                            LiquidGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(settings.toolbarCornerRadiusDp.dp),
                                elevation = 8.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "vela.browser",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.Explore,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Glass Presets
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Glass presets",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(GlassPreset.entries.filter { it != GlassPreset.CUSTOM }) { preset ->
                                val selected = settings.glassPreset == preset
                                LiquidGlassSurface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onApplyPreset(preset) }
                                        .then(
                                            if (selected) {
                                                Modifier.border(
                                                    1.5.dp,
                                                    colors.accent,
                                                    RoundedCornerShape(16.dp)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = if (selected) 6.dp else 2.dp
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colors.accent else colors.textPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Glass Sliders
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StudioSliderRow(
                                label = "Glass opacity",
                                valueLabel = "${(settings.glassOpacity * 100).roundToInt()}%",
                                value = settings.glassOpacity,
                                valueRange = 0.35f..1.0f,
                                onValueChange = onGlassOpacityChange
                            )
                            StudioSliderRow(
                                label = "Border opacity",
                                valueLabel = "${(settings.borderOpacity * 100).roundToInt()}%",
                                value = settings.borderOpacity,
                                valueRange = 0.0f..1.0f,
                                onValueChange = onBorderOpacityChange
                            )
                            StudioSliderRow(
                                label = "Border thickness",
                                valueLabel = "${String.format("%.1f", settings.borderWidthDp)}dp",
                                value = settings.borderWidthDp,
                                valueRange = 0.5f..2.0f,
                                onValueChange = onBorderWidthChange
                            )
                            StudioSliderRow(
                                label = "Shadow intensity",
                                valueLabel = "${(settings.shadowIntensity * 100).roundToInt()}%",
                                value = settings.shadowIntensity,
                                valueRange = 0.0f..1.0f,
                                onValueChange = onShadowIntensityChange
                            )
                        }
                    }
                }

                // Accent Colors & AMOLED
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Accent color",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(AccentPreset.entries) { preset ->
                                val swatchColor = Color(
                                    if (colors.isDark) preset.darkColorHex else preset.lightColorHex
                                )
                                val selected = settings.accentPreset == preset
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { onAccentPresetChange(preset) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(2.5.dp, colors.textPrimary, CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = preset.label,
                                                tint = if (preset == AccentPreset.MONOCHROME && colors.isDark) {
                                                    Color(0xFF0F172A)
                                                } else {
                                                    Color.White
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.textPrimary else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Toolbar Customization
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            StudioToggleRow(
                                title = "AMOLED pure black",
                                subtitle = "Use true #000000 background in dark mode.",
                                checked = settings.amoledDark,
                                onCheckedChange = onAmoledDarkChange
                            )
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Floating toolbar",
                                subtitle = "Float the bottom bar above navigation insets.",
                                checked = settings.toolbarFloating,
                                onCheckedChange = onToolbarFloatingChange
                            )
                            HorizontalDivider(color = colors.divider)
                            Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                                StudioSliderRow(
                                    label = "Toolbar corner radius",
                                    valueLabel = "${settings.toolbarCornerRadiusDp.roundToInt()}dp",
                                    value = settings.toolbarCornerRadiusDp,
                                    valueRange = 10f..28f,
                                    onValueChange = onToolbarCornerRadiusChange
                                )
                            }
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Show Back button",
                                subtitle = "Display the circular Back button on the toolbar.",
                                checked = settings.showBackButton,
                                onCheckedChange = onShowBackButtonChange
                            )
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Show Tabs button",
                                subtitle = "Display the tab counter button on the toolbar.",
                                checked = settings.showTabsButton,
                                onCheckedChange = onShowTabsButtonChange
                            )
                        }
                    }
                }

                // Homepage, Gestures & Motion
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Favorites grid columns",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Columns on the homepage favorites grid.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(2, 3).forEach { count ->
                                        val selected = settings.homeColumns == count
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) colors.accent else colors.surfaceElevated)
                                                .clickable { onHomeColumnsChange(count) }
                                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "$count",
                                                color = if (selected) Color.White else colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Show Favorites on homepage",
                                subtitle = "Display saved favorites on new tabs.",
                                checked = settings.showFavoritesOnHome,
                                onCheckedChange = onShowFavoritesOnHomeChange
                            )
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Ambient background waves",
                                subtitle = "Soft flowing waves at the bottom of the homepage.",
                                checked = settings.ambientWavesEnabled,
                                onCheckedChange = onAmbientWavesChange
                            )
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Reduced motion",
                                subtitle = "Minimize animations for maximum battery & speed.",
                                checked = settings.reducedMotion,
                                onCheckedChange = onReducedMotionChange
                            )
                            HorizontalDivider(color = colors.divider)
                            StudioToggleRow(
                                title = "Swipe address pill to switch tabs",
                                subtitle = "Swipe left or right on the URL bar to change tabs.",
                                checked = settings.swipePillToSwitchTabs,
                                onCheckedChange = onSwipePillTabsChange
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = LocalVelaColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.accent,
                fontWeight = FontWeight.Medium
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalVelaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
