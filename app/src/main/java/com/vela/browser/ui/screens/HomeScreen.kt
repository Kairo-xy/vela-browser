package com.vela.browser.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.FavoriteItem
import com.vela.browser.ui.components.FaviconBadge
import com.vela.browser.ui.components.LayeredWaveBackground
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.theme.LocalAppearanceSettings
import com.vela.browser.ui.theme.LocalVelaColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    favorites: List<FavoriteItem>,
    isIncognito: Boolean,
    onOpenUrl: (String) -> Unit,
    onFocusSearch: () -> Unit,
    onAddFavorite: (title: String, url: String) -> Unit,
    onUpdateFavorite: (id: String, title: String, url: String) -> Unit,
    onRemoveFavorite: (id: String) -> Unit,
    onMoveFavorite: (id: String, delta: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    val appearance = LocalAppearanceSettings.current
    var isEditingFavorites by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<FavoriteItem?>(null) }

    val headerProgress = remember { Animatable(if (appearance.reducedMotion) 1f else 0f) }
    val cardsProgress = remember { Animatable(if (appearance.reducedMotion) 1f else 0f) }

    LaunchedEffect(appearance.reducedMotion) {
        if (appearance.reducedMotion) {
            headerProgress.snapTo(1f)
            cardsProgress.snapTo(1f)
        } else {
            headerProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    LaunchedEffect(appearance.reducedMotion) {
        if (!appearance.reducedMotion) {
            kotlinx.coroutines.delay(50)
            cardsProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isIncognito) Color(0xFF0E101A) else colors.background)
    ) {
        if (appearance.ambientWavesEnabled) {
            LayeredWaveBackground(isIncognito = isIncognito)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(appearance.homeColumns.coerceIn(2, 3)),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 56.dp,
                bottom = 128.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = headerProgress.value.coerceIn(0f, 1f)
                            translationY = (1f - headerProgress.value) * 32f
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isIncognito) "Vela Private" else "Vela",
                            style = MaterialTheme.typography.displaySmall,
                            color = if (isIncognito) Color.White else colors.textPrimary
                        )
                        if (isIncognito) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Private browsing",
                                tint = colors.incognitoAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (isIncognito) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tabs and history in private mode are not saved.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Favorites",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isIncognito) Color.White else colors.textPrimary
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (favorites.isNotEmpty()) {
                                IconButton(
                                    onClick = { isEditingFavorites = !isEditingFavorites },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isEditingFavorites) Icons.Rounded.Check else Icons.Rounded.Edit,
                                        contentDescription = if (isEditingFavorites) "Done editing" else "Edit favorites",
                                        tint = if (isEditingFavorites) colors.accent else colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add favorite",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (!appearance.showFavoritesOnHome) {
                // Hidden by user preference in Appearance Studio
            } else if (favorites.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val cardInteraction = remember { MutableInteractionSource() }
                    val cardPressed by cardInteraction.collectIsPressedAsState()
                    val cardScale by animateFloatAsState(
                        targetValue = if (cardPressed) 0.965f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "emptyCardScale"
                    )

                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = cardsProgress.value.coerceIn(0f, 1f)
                                translationY = (1f - cardsProgress.value) * 44f
                                val s = (0.94f + 0.06f * cardsProgress.value) * cardScale
                                scaleX = s
                                scaleY = s
                            }
                            .clickable(
                                interactionSource = cardInteraction,
                                indication = null,
                                onClick = onFocusSearch
                            ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = 8.dp,
                        isIncognito = isIncognito,
                        pressed = cardPressed
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = if (isIncognito) Color(0xFFCBD5E1) else colors.textPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Your favorite places, all together.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isIncognito) Color(0xFFCBD5E1) else colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = if (isIncognito) Color.White else colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Search or enter website",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isIncognito) Color.White else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(favorites, key = { _, item -> item.id }) { index, item ->
                    val favInteraction = remember { MutableInteractionSource() }
                    val favPressed by favInteraction.collectIsPressedAsState()
                    val favScale by animateFloatAsState(
                        targetValue = if (favPressed) 0.95f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "favScale"
                    )

                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = cardsProgress.value.coerceIn(0f, 1f)
                                translationY = (1f - cardsProgress.value) * (36f + index * 10f)
                                val s = (0.94f + 0.06f * cardsProgress.value) * favScale
                                scaleX = s
                                scaleY = s
                            }
                            .combinedClickable(
                                interactionSource = favInteraction,
                                indication = null,
                                onClick = {
                                    if (!isEditingFavorites) {
                                        onOpenUrl(item.url)
                                    } else {
                                        editingTarget = item
                                    }
                                },
                                onLongClick = { isEditingFavorites = !isEditingFavorites }
                            ),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 6.dp,
                        isIncognito = isIncognito,
                        pressed = favPressed
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                FaviconBadge(
                                    url = item.url,
                                    title = item.title,
                                    favicon = null,
                                    size = 38.dp
                                )
                                if (isEditingFavorites) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(colors.divider)
                                            .clickable { onRemoveFavorite(item.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove favorite",
                                            tint = if (isIncognito) Color.White else colors.textPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 14.5.sp,
                                color = if (isIncognito) Color.White else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = UrlUtils.displayHost(item.url),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (isEditingFavorites) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { onMoveFavorite(item.id, -1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Move earlier",
                                            tint = if (index > 0) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingTarget = item },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit favorite",
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveFavorite(item.id, 1) },
                                        enabled = index < favorites.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Move later",
                                            tint = if (index < favorites.lastIndex) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        FavoriteEditorDialog(
            initialTitle = "",
            initialUrl = "",
            dialogTitle = "Add Favorite",
            onDismiss = { showAddDialog = false },
            onSave = { title, url ->
                onAddFavorite(title, url)
                showAddDialog = false
            }
        )
    }

    editingTarget?.let { target ->
        FavoriteEditorDialog(
            initialTitle = target.title,
            initialUrl = target.url,
            dialogTitle = "Edit Favorite",
            onDismiss = { editingTarget = null },
            onSave = { title, url ->
                onUpdateFavorite(target.id, title, url)
                editingTarget = null
            }
        )
    }
}

@Composable
private fun FavoriteEditorDialog(
    initialTitle: String,
    initialUrl: String,
    dialogTitle: String,
    onDismiss: () -> Unit,
    onSave: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var url by remember { mutableStateOf(initialUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Website URL") },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (url.isNotBlank()) {
                        onSave(title.trim(), url.trim())
                    }
                },
                enabled = url.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
