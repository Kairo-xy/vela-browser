package com.vela.browser.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vela.browser.model.BrowserTab
import com.vela.browser.model.UserAgentMode
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.theme.LocalVelaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMenuSheet(
    activeTab: BrowserTab,
    isFavorited: Boolean,
    userAgentMode: UserAgentMode,
    onDismiss: () -> Unit,
    onForward: () -> Unit,
    onGoHome: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onFindInPage: () -> Unit,
    onToggleDesktopSite: () -> Unit,
    onNewTab: (Boolean) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalVelaColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!activeTab.isHome) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        label = "Forward",
                        enabled = activeTab.canGoForward,
                        onClick = { onDismiss(); onForward() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = if (isFavorited) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        label = if (isFavorited) "Saved" else "Favorite",
                        enabled = true,
                        onClick = { onDismiss(); onToggleFavorite() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        enabled = true,
                        onClick = { onDismiss(); onShare() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Home,
                        label = "Home",
                        enabled = true,
                        onClick = { onDismiss(); onGoHome() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuListRow(
                        icon = Icons.Rounded.Add,
                        title = "New Tab",
                        onClick = { onDismiss(); onNewTab(false) }
                    )
                    HorizontalDivider(color = colors.divider)
                    MenuListRow(
                        icon = Icons.Rounded.Shield,
                        title = "New Private Tab",
                        onClick = { onDismiss(); onNewTab(true) }
                    )
                    if (!activeTab.isHome) {
                        HorizontalDivider(color = colors.divider)
                        MenuListRow(
                            icon = Icons.Rounded.FindInPage,
                            title = "Find in Page",
                            onClick = { onDismiss(); onFindInPage() }
                        )
                        HorizontalDivider(color = colors.divider)
                        MenuListRow(
                            icon = if (userAgentMode == UserAgentMode.DESKTOP) {
                                Icons.Rounded.Smartphone
                            } else {
                                Icons.Rounded.Computer
                            },
                            title = if (userAgentMode == UserAgentMode.DESKTOP) {
                                "Switch to Mobile Site"
                            } else {
                                "Request Desktop Site"
                            },
                            onClick = { onDismiss(); onToggleDesktopSite() }
                        )
                    }
                }
            }

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuListRow(
                        icon = Icons.Rounded.Bookmarks,
                        title = "Favorites",
                        onClick = { onDismiss(); onOpenBookmarks() }
                    )
                    HorizontalDivider(color = colors.divider)
                    MenuListRow(
                        icon = Icons.Rounded.History,
                        title = "History",
                        onClick = { onDismiss(); onOpenHistory() }
                    )
                    HorizontalDivider(color = colors.divider)
                    MenuListRow(
                        icon = Icons.Rounded.Download,
                        title = "Downloads",
                        onClick = { onDismiss(); onOpenDownloads() }
                    )
                    HorizontalDivider(color = colors.divider)
                    MenuListRow(
                        icon = Icons.Rounded.Settings,
                        title = "Browser Settings",
                        onClick = { onDismiss(); onOpenSettings() }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    LiquidGlassSurface(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MenuListRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = LocalVelaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary
        )
    }
}
