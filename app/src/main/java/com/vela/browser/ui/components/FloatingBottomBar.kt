package com.vela.browser.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.BrowserTab
import com.vela.browser.ui.theme.LocalAppearanceSettings
import com.vela.browser.ui.theme.LocalVelaColors

@Composable
fun FloatingBottomBar(
    visible: Boolean,
    activeTab: BrowserTab,
    tabCount: Int,
    onBack: () -> Unit,
    onAddressClick: () -> Unit,
    onRefreshOrStop: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onSwipeTab: (delta: Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    val appearance = LocalAppearanceSettings.current
    val isIncognito = activeTab.isIncognito
    val iconTint = if (isIncognito) Color.White else colors.textPrimary
    val mutedTint = if (isIncognito) Color(0xFF94A3B8) else colors.textSecondary
    val backEnabled = !activeTab.isHome || activeTab.canGoBack

    val pillInteraction = remember { MutableInteractionSource() }
    val pillPressed by pillInteraction.collectIsPressedAsState()
    val pillScale by animateFloatAsState(
        targetValue = if (pillPressed && !appearance.reducedMotion) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pillScale"
    )
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val pillShape = RoundedCornerShape(appearance.toolbarCornerRadiusDp.dp)

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(if (appearance.reducedMotion) 0 else 200, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(if (appearance.reducedMotion) 0 else 180)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(if (appearance.reducedMotion) 0 else 170, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(if (appearance.reducedMotion) 0 else 140)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!appearance.toolbarFloating) {
                        Modifier.background(colors.surface.copy(alpha = 0.94f))
                    } else {
                        Modifier
                    }
                )
                .navigationBarsPadding()
                .padding(
                    horizontal = if (appearance.toolbarFloating) 16.dp else 12.dp,
                    vertical = if (appearance.toolbarFloating) 12.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (appearance.showBackButton) {
                LiquidGlassIconButton(
                    onClick = onBack,
                    enabled = backEnabled,
                    size = 46.dp,
                    isIncognito = isIncognito
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = if (backEnabled) iconTint else mutedTint.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .then(
                        if (appearance.swipePillToSwitchTabs && tabCount > 1) {
                            Modifier.pointerInput(tabCount) {
                                detectHorizontalDragGestures(
                                    onDragStart = { dragAccum = 0f },
                                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                    onDragEnd = {
                                        if (dragAccum > 72f) onSwipeTab(-1)
                                        else if (dragAccum < -72f) onSwipeTab(1)
                                        dragAccum = 0f
                                    }
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .clickable(
                        interactionSource = pillInteraction,
                        indication = null,
                        onClick = onAddressClick
                    ),
                shape = pillShape,
                elevation = if (appearance.toolbarFloating) 10.dp else 2.dp,
                isIncognito = isIncognito,
                pressed = pillPressed
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val leadingIcon = when {
                            activeTab.isHome -> Icons.Outlined.Explore
                            UrlUtils.isSecureUrl(activeTab.url) -> Icons.Rounded.Lock
                            activeTab.url.startsWith("http://") -> Icons.Rounded.Public
                            else -> Icons.Rounded.Search
                        }
                        val leadingTint = when {
                            activeTab.isHome -> iconTint
                            UrlUtils.isSecureUrl(activeTab.url) -> colors.accent
                            else -> mutedTint
                        }
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = leadingTint,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        val displayText = if (activeTab.isHome || activeTab.url.isBlank()) {
                            "Search or enter..."
                        } else {
                            UrlUtils.displayHost(activeTab.url).ifBlank { activeTab.url }
                        }

                        Text(
                            text = displayText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (activeTab.isHome) mutedTint else iconTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                if (activeTab.isHome) onAddressClick() else onRefreshOrStop()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            AnimatedContent(
                                targetState = activeTab.isLoading,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.75f)) togetherWith
                                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.75f))
                                },
                                label = "reloadStopIcon"
                            ) { loading ->
                                Icon(
                                    imageVector = if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                    contentDescription = if (loading) "Stop loading" else "Reload",
                                    tint = if (activeTab.isHome) mutedTint.copy(alpha = 0.55f) else iconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (activeTab.isLoading) {
                        val animatedProgress by animateFloatAsState(
                            targetValue = (activeTab.progress / 100f).coerceIn(0.08f, 1f),
                            animationSpec = tween(160),
                            label = "loadProgress"
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth(animatedProgress)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(colors.accent)
                        )
                    }
                }
            }

            if (appearance.showTabsButton) {
                LiquidGlassIconButton(
                    onClick = onTabsClick,
                    size = 46.dp,
                    isIncognito = isIncognito
                ) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .border(
                                width = 1.6.dp,
                                color = iconTint,
                                shape = RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tabCount > 99) "∞" else tabCount.toString(),
                            color = iconTint,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 10.5.sp
                        )
                    }
                }
            }

            LiquidGlassIconButton(
                onClick = onMenuClick,
                size = 46.dp,
                isIncognito = isIncognito
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Browser menu",
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
