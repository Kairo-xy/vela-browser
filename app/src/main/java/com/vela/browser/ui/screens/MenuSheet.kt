package com.vela.browser.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vela.browser.model.BrowserTab
import com.vela.browser.model.UserAgentMode
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.theme.LocalVelaColors

@Composable
fun FloatingMenuPopover(
    visible: Boolean,
    activeTab: BrowserTab,
    tabCount: Int,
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
    onOpenTabs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalVelaColors.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(130))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.08f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(end = 16.dp, bottom = 72.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                initialScale = 0.35f,
                transformOrigin = TransformOrigin(0.92f, 1.0f),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(150)),
            exit = scaleOut(
                targetScale = 0.4f,
                transformOrigin = TransformOrigin(0.92f, 1.0f),
                animationSpec = tween(140)
            ) + fadeOut(tween(120))
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .width(276.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(26.dp),
                elevation = 16.dp,
                isIncognito = activeTab.isIncognito
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!activeTab.isHome) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = { onDismiss(); onForward() },
                                enabled = activeTab.canGoForward
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Forward",
                                    tint = if (activeTab.canGoForward) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onDismiss(); onToggleFavorite() }) {
                                Icon(
                                    imageVector = if (isFavorited) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorited) colors.accent else colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onDismiss(); onShare() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onDismiss(); onFindInPage() }) {
                                Icon(
                                    imageVector = Icons.Rounded.FindInPage,
                                    contentDescription = "Find",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onDismiss(); onGoHome() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = "Home",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = colors.divider)
                    }

                    MenuRow(
                        icon = Icons.Rounded.Add,
                        title = "New tab",
                        onClick = { onDismiss(); onNewTab(false) }
                    )
                    MenuRow(
                        icon = Icons.Rounded.Shield,
                        title = "New private tab",
                        onClick = { onDismiss(); onNewTab(true) }
                    )
                    MenuRow(
                        icon = Icons.Rounded.History,
                        title = "History",
                        onClick = { onDismiss(); onOpenHistory() }
                    )
                    MenuRow(
                        icon = Icons.Rounded.Download,
                        title = "Downloads",
                        onClick = { onDismiss(); onOpenDownloads() }
                    )
                    if (!activeTab.isHome) {
                        MenuRow(
                            icon = if (userAgentMode == UserAgentMode.DESKTOP) {
                                Icons.Rounded.Smartphone
                            } else {
                                Icons.Rounded.Computer
                            },
                            title = if (userAgentMode == UserAgentMode.DESKTOP) {
                                "Mobile site"
                            } else {
                                "Desktop site"
                            },
                            onClick = { onDismiss(); onToggleDesktopSite() }
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PopoverBottomTile(
                            icon = Icons.Rounded.Tab,
                            label = "Tabs ($tabCount)",
                            onClick = { onDismiss(); onOpenTabs() },
                            modifier = Modifier.weight(1f)
                        )
                        PopoverBottomTile(
                            icon = Icons.Rounded.Bookmarks,
                            label = "Bookmarks",
                            onClick = { onDismiss(); onOpenBookmarks() },
                            modifier = Modifier.weight(1f)
                        )
                        PopoverBottomTile(
                            icon = Icons.Rounded.Tune,
                            label = "Settings",
                            onClick = { onDismiss(); onOpenSettings() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = LocalVelaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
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

@Composable
private fun PopoverBottomTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
