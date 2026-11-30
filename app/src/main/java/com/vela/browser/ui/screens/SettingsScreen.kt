package com.vela.browser.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vela.browser.R
import com.vela.browser.model.AppIcon
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.SearchEngine
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.model.ThemeMode
import com.vela.browser.model.UserAgentMode
import com.vela.browser.ui.components.LiquidGlassIconButton
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.theme.LocalVelaColors

@Composable
fun SettingsScreen(
    settings: BrowserSettings,
    blockedCount: Int,
    onBack: () -> Unit,
    onOpenAppearanceStudio: () -> Unit,
    onSurfaceStyleChange: (SurfaceStyle) -> Unit,
    onAppIconChange: (AppIcon) -> Unit,
    onSearchEngineChange: (SearchEngine) -> Unit,
    onUserAgentChange: (UserAgentMode) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onRestoreTabsChange: (Boolean) -> Unit,
    onSaveHistoryChange: (Boolean) -> Unit,
    onAdBlockChange: (Boolean) -> Unit,
    onJavascriptChange: (Boolean) -> Unit,
    onAutoHideToolbarChange: (Boolean) -> Unit,
    onClearBrowsingData: () -> Unit
) {
    val colors = LocalVelaColors.current
    var showSearchEnginePicker by remember { mutableStateOf(false) }
    var showUserAgentPicker by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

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
                Text(
                    text = "Browser settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Palette,
                            title = "Appearance Studio",
                            value = settings.glassPreset.label,
                            onClick = onOpenAppearanceStudio
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Surface style",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SurfaceStyleOption(
                                icon = Icons.Outlined.WaterDrop,
                                label = SurfaceStyle.LIQUID_GLASS.label,
                                selected = settings.surfaceStyle == SurfaceStyle.LIQUID_GLASS,
                                onClick = { onSurfaceStyleChange(SurfaceStyle.LIQUID_GLASS) },
                                modifier = Modifier.weight(1f)
                            )
                            SurfaceStyleOption(
                                icon = Icons.Outlined.Layers,
                                label = SurfaceStyle.FROSTED.label,
                                selected = settings.surfaceStyle == SurfaceStyle.FROSTED,
                                onClick = { onSurfaceStyleChange(SurfaceStyle.FROSTED) },
                                modifier = Modifier.weight(1f)
                            )
                            SurfaceStyleOption(
                                icon = Icons.Outlined.CheckBoxOutlineBlank,
                                label = SurfaceStyle.SOLID.label,
                                selected = settings.surfaceStyle == SurfaceStyle.SOLID,
                                onClick = { onSurfaceStyleChange(SurfaceStyle.SOLID) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "App icon",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(AppIcon.entries) { icon ->
                                val selected = settings.appIcon == icon
                                Column(
                                    modifier = Modifier
                                        .width(76.dp)
                                        .clickable { onAppIconChange(icon) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .then(
                                                if (selected) {
                                                    Modifier.border(
                                                        width = 2.dp,
                                                        color = colors.accent,
                                                        shape = RoundedCornerShape(18.dp)
                                                    )
                                                } else {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = colors.divider,
                                                        shape = RoundedCornerShape(18.dp)
                                                    )
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (icon == AppIcon.VELA) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color(0xFF0F172A)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    painter = painterResource(R.drawable.ic_launcher_foreground),
                                                    contentDescription = icon.label,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        } else {
                                            Image(
                                                painter = painterResource(icon.previewRes),
                                                contentDescription = icon.label,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                    Text(
                                        text = icon.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.textPrimary else colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsNavRow(
                                icon = Icons.Rounded.Search,
                                title = "Search engine",
                                value = settings.searchEngine.label,
                                onClick = { showSearchEnginePicker = true }
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsNavRow(
                                icon = Icons.Rounded.Computer,
                                title = "User agent",
                                value = settings.userAgentMode.label,
                                onClick = { showUserAgentPicker = true }
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsNavRow(
                                icon = Icons.Rounded.Brightness6,
                                title = "Theme",
                                value = settings.themeMode.label,
                                onClick = { showThemePicker = true }
                            )
                        }
                    }
                }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsToggleRow(
                                icon = Icons.Rounded.Tab,
                                title = "Restore tabs",
                                subtitle = "Reopen your tabs when Vela starts.",
                                checked = settings.restoreTabs,
                                onCheckedChange = onRestoreTabsChange
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsToggleRow(
                                icon = Icons.Rounded.History,
                                title = "Save history",
                                subtitle = "Keep a local record of the pages you visit.",
                                checked = settings.saveHistory,
                                onCheckedChange = onSaveHistoryChange
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsToggleRow(
                                icon = Icons.Rounded.ViewStream,
                                title = "Auto-hide bottom bar",
                                subtitle = "Collapse floating controls while scrolling down.",
                                checked = settings.autoHideToolbar,
                                onCheckedChange = onAutoHideToolbarChange
                            )
                        }
                    }
                }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsToggleRow(
                                icon = Icons.Rounded.Block,
                                title = "Ad & tracker blocking",
                                subtitle = "Blocked $blockedCount requests this session.",
                                checked = settings.adBlockEnabled,
                                onCheckedChange = onAdBlockChange
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsToggleRow(
                                icon = Icons.Rounded.Code,
                                title = "Enable JavaScript",
                                subtitle = "Allow websites to run interactive scripts.",
                                checked = settings.javascriptEnabled,
                                onCheckedChange = onJavascriptChange
                            )
                            HorizontalDivider(color = colors.divider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showClearConfirm = true }
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Clear browsing data",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Clear history, cookies, and WebView cache.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showSearchEnginePicker) {
        OptionPickerDialog(
            title = "Search engine",
            options = SearchEngine.entries,
            selected = settings.searchEngine,
            labelOf = { it.label },
            onSelect = {
                onSearchEngineChange(it)
                showSearchEnginePicker = false
            },
            onDismiss = { showSearchEnginePicker = false }
        )
    }

    if (showUserAgentPicker) {
        OptionPickerDialog(
            title = "User agent",
            options = UserAgentMode.entries,
            selected = settings.userAgentMode,
            labelOf = { it.label },
            onSelect = {
                onUserAgentChange(it)
                showUserAgentPicker = false
            },
            onDismiss = { showUserAgentPicker = false }
        )
    }

    if (showThemePicker) {
        OptionPickerDialog(
            title = "Theme",
            options = ThemeMode.entries,
            selected = settings.themeMode,
            labelOf = { it.label },
            onSelect = {
                onThemeModeChange(it)
                showThemePicker = false
            },
            onDismiss = { showThemePicker = false }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear browsing data?") },
            text = { Text("This will clear your local history, WebView cookies, and cache. Your favorites will remain.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearBrowsingData()
                        showClearConfirm = false
                    }
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SurfaceStyleOption(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .then(
                    if (selected) {
                        Modifier.border(1.5.dp, colors.accent, RoundedCornerShape(20.dp))
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(20.dp),
            elevation = if (selected) 8.dp else 3.dp
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) colors.accent else colors.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) colors.textPrimary else colors.textSecondary
        )
        Icon(
            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) colors.accent else colors.textSecondary.copy(alpha = 0.6f),
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val colors = LocalVelaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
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
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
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
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun <T> OptionPickerDialog(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(item) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = item == selected, onClick = { onSelect(item) })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = labelOf(item), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
