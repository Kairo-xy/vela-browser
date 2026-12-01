package com.vela.browser.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.BrowserTab
import com.vela.browser.model.FavoriteItem
import com.vela.browser.model.HistoryItem
import com.vela.browser.ui.theme.LocalAppearanceSettings
import com.vela.browser.ui.theme.LocalVelaColors

private data class PillSuggestion(
    val title: String,
    val url: String,
    val isFavorite: Boolean
)

@Composable
fun FloatingBottomBar(
    visible: Boolean,
    isEditing: Boolean,
    activeTab: BrowserTab,
    tabCount: Int,
    favorites: List<FavoriteItem>,
    history: List<HistoryItem>,
    onBack: () -> Unit,
    onStartEditing: () -> Unit,
    onStopEditing: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onRefreshOrStop: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onSwipeTab: (delta: Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    val appearance = LocalAppearanceSettings.current
    val clipboard = LocalClipboardManager.current
    val focusRequester = remember { FocusRequester() }

    val isIncognito = activeTab.isIncognito
    val iconTint = if (isIncognito) Color.White else colors.textPrimary
    val mutedTint = if (isIncognito) Color(0xFF94A3B8) else colors.textSecondary
    val backEnabled = !activeTab.isHome || activeTab.canGoBack

    val pillInteraction = remember { MutableInteractionSource() }
    val pillPressed by pillInteraction.collectIsPressedAsState()
    val pillScale by animateFloatAsState(
        targetValue = if (pillPressed && !isEditing && !appearance.reducedMotion) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pillScale"
    )
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val pillShape = RoundedCornerShape(appearance.toolbarCornerRadiusDp.dp)

    val initialUrl = if (activeTab.isHome) "" else activeTab.url
    var textState by remember(isEditing, initialUrl) {
        mutableStateOf(
            TextFieldValue(
                text = initialUrl,
                selection = TextRange(0, initialUrl.length)
            )
        )
    }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            focusRequester.requestFocus()
        }
    }

    val query = textState.text.trim()
    val copiedUrl = remember(isEditing, initialUrl) {
        if (!isEditing) null
        else {
            val clip = clipboard.getText()?.text?.trim().orEmpty()
            if (clip.isNotBlank() && clip != initialUrl && UrlUtils.isLikelyUrl(clip)) clip else null
        }
    }
    val suggestions = remember(isEditing, query, favorites, history) {
        if (!isEditing) emptyList()
        else {
            val favMatches = favorites
                .filter {
                    query.isEmpty() ||
                        it.title.contains(query, ignoreCase = true) ||
                        it.url.contains(query, ignoreCase = true)
                }
                .map { PillSuggestion(it.title, it.url, isFavorite = true) }
            val histMatches = history
                .filter {
                    query.isNotEmpty() && (
                        it.title.contains(query, ignoreCase = true) ||
                            it.url.contains(query, ignoreCase = true)
                        )
                }
                .distinctBy { it.url }
                .map { PillSuggestion(it.title, it.url, isFavorite = false) }
            (favMatches + histMatches).distinctBy { it.url }.take(6)
        }
    }

    AnimatedVisibility(
        visible = visible || isEditing,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!appearance.toolbarFloating && !isEditing) {
                        Modifier.background(colors.surface.copy(alpha = 0.94f))
                    } else {
                        Modifier
                    }
                )
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    horizontal = if (appearance.toolbarFloating || isEditing) 16.dp else 12.dp,
                    vertical = if (appearance.toolbarFloating || isEditing) 12.dp else 8.dp
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = isEditing && copiedUrl != null && query.isEmpty(),
                enter = fadeIn(tween(150)) + slideInVertically(initialOffsetY = { it / 3 }),
                exit = fadeOut(tween(120))
            ) {
                copiedUrl?.let { clipUrl ->
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStopEditing()
                                onSubmitUrl(clipUrl)
                            },
                        shape = RoundedCornerShape(18.dp),
                        elevation = 8.dp,
                        isIncognito = isIncognito
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Link you copied",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                                Text(
                                    text = clipUrl,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isIncognito) Color.White else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isEditing && suggestions.isNotEmpty() && query.isNotEmpty(),
                enter = fadeIn(tween(150)) + slideInVertically(initialOffsetY = { it / 3 }),
                exit = fadeOut(tween(120))
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    shape = RoundedCornerShape(22.dp),
                    elevation = 10.dp,
                    isIncognito = isIncognito
                ) {
                    LazyColumn(contentPadding = PaddingValues(vertical = 6.dp)) {
                        items(suggestions, key = { it.url }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onStopEditing()
                                        onSubmitUrl(item.url)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = if (item.isFavorite) colors.accent else colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title.ifBlank { UrlUtils.displayHost(item.url) },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isIncognito) Color.White else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.url,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = !isEditing && appearance.showBackButton,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                    exit = fadeOut(tween(120)) + shrinkHorizontally(tween(180))
                ) {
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
                            if (!isEditing && appearance.swipePillToSwitchTabs && tabCount > 1) {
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
                        .then(
                            if (!isEditing) {
                                Modifier.clickable(
                                    interactionSource = pillInteraction,
                                    indication = null,
                                    onClick = onStartEditing
                                )
                            } else {
                                Modifier
                            }
                        ),
                    shape = pillShape,
                    elevation = if (appearance.toolbarFloating || isEditing) 10.dp else 2.dp,
                    isIncognito = isIncognito,
                    pressed = pillPressed && !isEditing
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        if (isEditing) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .padding(start = 16.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (textState.text.isEmpty()) {
                                        Text(
                                            text = "Search or enter website",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = mutedTint
                                        )
                                    }
                                    BasicTextField(
                                        value = textState,
                                        onValueChange = { textState = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = iconTint),
                                        cursorBrush = SolidColor(colors.accent),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Uri,
                                            imeAction = ImeAction.Go
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onGo = {
                                                if (textState.text.isNotBlank()) {
                                                    val target = textState.text
                                                    onStopEditing()
                                                    onSubmitUrl(target)
                                                }
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(focusRequester)
                                    )
                                }
                                if (initialUrl.isNotBlank() && textState.text == initialUrl) {
                                    IconButton(
                                        onClick = { clipboard.setText(AnnotatedString(initialUrl)) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy URL",
                                            tint = mutedTint,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (textState.text.isNotEmpty()) {
                                            textState = TextFieldValue("")
                                        } else {
                                            onStopEditing()
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear or close",
                                        tint = mutedTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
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
                                        if (activeTab.isHome) onStartEditing() else onRefreshOrStop()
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
                        }

                        if (activeTab.isLoading && !isEditing) {
                            val animatedProgress by animateFloatAsState(
                                targetValue = (activeTab.progress / 100f).coerceIn(0.08f, 1f),
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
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

                AnimatedVisibility(
                    visible = !isEditing && appearance.showTabsButton,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                    exit = fadeOut(tween(120)) + shrinkHorizontally(tween(180))
                ) {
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

                AnimatedVisibility(
                    visible = !isEditing,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                    exit = fadeOut(tween(120)) + shrinkHorizontally(tween(180))
                ) {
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
    }
}
