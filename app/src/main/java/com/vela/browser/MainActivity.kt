package com.vela.browser

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebStorage
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.vela.browser.browser.WebViewManager
import com.vela.browser.model.ThemeMode
import com.vela.browser.model.UserAgentMode
import com.vela.browser.ui.BrowserViewModel
import com.vela.browser.ui.components.FloatingBottomBar
import com.vela.browser.ui.components.LiquidGlassSurface
import com.vela.browser.ui.screens.AppearanceStudioScreen
import com.vela.browser.ui.screens.BookmarksSheet
import com.vela.browser.ui.screens.DownloadsSheet
import com.vela.browser.ui.screens.FloatingMenuPopover
import com.vela.browser.ui.screens.HistorySheet
import com.vela.browser.ui.screens.HomeScreen
import com.vela.browser.ui.screens.SettingsScreen
import com.vela.browser.ui.screens.TabSwitcherOverlay
import com.vela.browser.ui.theme.LocalVelaColors
import com.vela.browser.ui.theme.VelaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BrowserViewModel by viewModels()
    private lateinit var webViewManager: WebViewManager

    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var pendingGeoOrigin: String? = null
    private var pendingGeoCallback: GeolocationPermissions.Callback? = null

    private var customVideoView by mutableStateOf<View?>(null)
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        filePathCallback?.onReceiveValue(uris.toTypedArray())
        filePathCallback = null
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        pendingGeoCallback?.invoke(pendingGeoOrigin, granted, false)
        pendingGeoOrigin = null
        pendingGeoCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        webViewManager = WebViewManager(
            context = this,
            onTabUpdated = { tabId, url, title, isLoading, progress, canGoBack, canGoForward, errorMessage, clearError, favicon ->
                viewModel.updateTabState(
                    tabId, url, title, isLoading, progress, canGoBack, canGoForward, errorMessage, clearError, favicon
                )
            },
            onRecordHistory = { tabId, title, url ->
                viewModel.recordHistory(tabId, title, url)
            },
            onAdBlocked = {
                viewModel.incrementBlockedCount()
            },
            onDownloadStarted = { fileName, url, mimeType, downloadId ->
                viewModel.recordDownload(fileName, url, mimeType, downloadId)
                Toast.makeText(this, "Downloading $fileName", Toast.LENGTH_SHORT).show()
            },
            onShowFileChooser = { callback ->
                filePathCallback?.onReceiveValue(null)
                filePathCallback = callback
                fileChooserLauncher.launch(arrayOf("*/*"))
                true
            },
            onGeolocationPrompt = { origin, callback ->
                val fineGranted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (fineGranted) {
                    callback.invoke(origin, true, false)
                } else {
                    pendingGeoOrigin = origin
                    pendingGeoCallback = callback
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            onCustomViewToggle = { view, callback ->
                if (view != null) {
                    customVideoView = view
                    customViewCallback = callback
                } else {
                    customViewCallback?.onCustomViewHidden()
                    customVideoView = null
                    customViewCallback = null
                }
            },
            onScrollDirection = { scrollingDown ->
                if (viewModel.settings.value.autoHideToolbar) {
                    viewModel.setToolbarVisible(!scrollingDown)
                }
            }
        )

        handleIncomingIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsState()
            val tabs by viewModel.tabs.collectAsState()
            val recentlyClosedTabs by viewModel.recentlyClosedTabs.collectAsState()
            val activeTabId by viewModel.activeTabId.collectAsState()
            val favorites by viewModel.favorites.collectAsState()
            val history by viewModel.history.collectAsState()
            val downloads by viewModel.downloads.collectAsState()
            val isToolbarVisible by viewModel.isToolbarVisible.collectAsState()
            val blockedCount by viewModel.blockedCount.collectAsState()

            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(settings, isDark) {
                webViewManager.applySettings(settings, isDark)
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            LaunchedEffect(activeTabId) {
                webViewManager.onActiveTabChanged(activeTabId)
            }

            VelaTheme(settings = settings) {
                val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
                var showAddressOverlay by remember { mutableStateOf(false) }
                var showTabSwitcher by remember { mutableStateOf(false) }
                var showMenuSheet by remember { mutableStateOf(false) }
                var showBookmarksSheet by remember { mutableStateOf(false) }
                var showHistorySheet by remember { mutableStateOf(false) }
                var showDownloadsSheet by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var showAppearanceStudio by remember { mutableStateOf(false) }
                var showFindInPage by remember { mutableStateOf(false) }
                var findQuery by remember { mutableStateOf("") }

                val openUrlInActiveTab: (String) -> Unit = { input ->
                    val target = viewModel.navigateActiveTab(input)
                    if (target != null) {
                        val wv = webViewManager.getOrCreateWebView(activeTab.id, activeTab.isIncognito)
                        wv.loadUrl(target)
                    }
                }

                val handleBack: () -> Unit = {
                    when {
                        customVideoView != null -> {
                            customViewCallback?.onCustomViewHidden()
                            customVideoView = null
                            customViewCallback = null
                        }
                        showAddressOverlay -> showAddressOverlay = false
                        showAppearanceStudio -> showAppearanceStudio = false
                        showSettings -> showSettings = false
                        showTabSwitcher -> showTabSwitcher = false
                        showFindInPage -> {
                            showFindInPage = false
                            findQuery = ""
                            webViewManager.getWebView(activeTab.id)?.clearMatches()
                        }
                        !activeTab.isHome -> {
                            val wv = webViewManager.getWebView(activeTab.id)
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                webViewManager.disposeWebView(activeTab.id)
                                viewModel.returnActiveTabToHome()
                            }
                        }
                    }
                }

                BackHandler(
                    enabled = customVideoView != null ||
                        showAddressOverlay ||
                        showAppearanceStudio ||
                        showSettings ||
                        showTabSwitcher ||
                        showFindInPage ||
                        !activeTab.isHome
                ) {
                    handleBack()
                }

                val colors = LocalVelaColors.current
                val context = LocalContext.current

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                ) {
                    AnimatedContent(
                        targetState = activeTab.isHome,
                        transitionSpec = {
                            fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                        },
                        label = "homeWebTransition"
                    ) { isHome ->
                        if (isHome) {
                            HomeScreen(
                                favorites = favorites,
                                isIncognito = activeTab.isIncognito,
                                onOpenUrl = openUrlInActiveTab,
                                onFocusSearch = { showAddressOverlay = true },
                                onAddFavorite = { title, url -> viewModel.addOrToggleFavorite(title, url) },
                                onUpdateFavorite = { id, title, url -> viewModel.updateFavorite(id, title, url) },
                                onRemoveFavorite = { id -> viewModel.removeFavorite(id) },
                                onMoveFavorite = { id, delta -> viewModel.moveFavorite(id, delta) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        FrameLayout(ctx).apply {
                                            val wv = webViewManager.getOrCreateWebView(activeTab.id, activeTab.isIncognito)
                                            (wv.parent as? ViewGroup)?.removeView(wv)
                                            addView(wv)
                                            if (wv.url.isNullOrBlank() && activeTab.url.isNotBlank()) {
                                                wv.loadUrl(activeTab.url)
                                            }
                                        }
                                    },
                                    update = { container ->
                                        val wv = webViewManager.getOrCreateWebView(activeTab.id, activeTab.isIncognito)
                                        if (container.getChildAt(0) !== wv) {
                                            container.removeAllViews()
                                            (wv.parent as? ViewGroup)?.removeView(wv)
                                            container.addView(wv)
                                        }
                                        if (wv.url.isNullOrBlank() && activeTab.url.isNotBlank()) {
                                            wv.loadUrl(activeTab.url)
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showFindInPage && !activeTab.isHome,
                        enter = slideInVertically(
                            initialOffsetY = { -it },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(180)),
                        exit = slideOutVertically(
                            targetOffsetY = { -it },
                            animationSpec = tween(150)
                        ) + fadeOut(tween(140)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        FindInPageBar(
                            query = findQuery,
                            onQueryChange = { next ->
                                findQuery = next
                                val wv = webViewManager.getWebView(activeTab.id)
                                if (next.isEmpty()) wv?.clearMatches() else wv?.findAllAsync(next)
                            },
                            onNext = { webViewManager.getWebView(activeTab.id)?.findNext(true) },
                            onPrevious = { webViewManager.getWebView(activeTab.id)?.findNext(false) },
                            onClose = {
                                showFindInPage = false
                                findQuery = ""
                                webViewManager.getWebView(activeTab.id)?.clearMatches()
                            }
                        )
                    }

                    if (activeTab.errorMessage != null && !activeTab.isHome) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.background)
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "This page could not be loaded",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = activeTab.errorMessage ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = { webViewManager.getWebView(activeTab.id)?.reload() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Try again")
                                }
                            }
                        }
                    }

                    if (showAddressOverlay) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { showAddressOverlay = false }
                                )
                        )
                    }

                    FloatingBottomBar(
                        visible = isToolbarVisible || activeTab.isHome,
                        isEditing = showAddressOverlay,
                        activeTab = activeTab,
                        tabCount = tabs.size,
                        favorites = favorites,
                        history = history,
                        onBack = handleBack,
                        onStartEditing = { showAddressOverlay = true },
                        onStopEditing = { showAddressOverlay = false },
                        onSubmitUrl = { input ->
                            showAddressOverlay = false
                            openUrlInActiveTab(input)
                        },
                        onRefreshOrStop = {
                            val wv = webViewManager.getWebView(activeTab.id) ?: return@FloatingBottomBar
                            if (activeTab.isLoading) wv.stopLoading() else wv.reload()
                        },
                        onTabsClick = { showTabSwitcher = true },
                        onMenuClick = { showMenuSheet = true },
                        onSwipeTab = { delta -> viewModel.switchTabByDelta(delta) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    AnimatedVisibility(
                        visible = showTabSwitcher,
                        enter = scaleIn(
                            initialScale = 0.93f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(200)),
                        exit = scaleOut(
                            targetScale = 0.94f,
                            animationSpec = tween(160)
                        ) + fadeOut(tween(150))
                    ) {
                        TabSwitcherOverlay(
                            tabs = tabs,
                            activeTabId = activeTab.id,
                            recentlyClosedCount = recentlyClosedTabs.size,
                            onSelectTab = { viewModel.selectTab(it) },
                            onCloseTab = { tabId ->
                                viewModel.closeTab(tabId) { webViewManager.disposeWebView(it) }
                            },
                            onPinTab = { viewModel.togglePinTab(it) },
                            onDuplicateTab = { viewModel.duplicateTab(it) },
                            onReopenClosed = { viewModel.reopenLastClosedTab() },
                            onNewTab = { incognito -> viewModel.createTab(isIncognito = incognito) },
                            onCloseAll = {
                                viewModel.closeAllTabs { webViewManager.disposeWebView(it) }
                            },
                            onDismiss = { showTabSwitcher = false }
                        )
                    }

                    FloatingMenuPopover(
                        visible = showMenuSheet,
                        activeTab = activeTab,
                        tabCount = tabs.size,
                        isFavorited = viewModel.isFavorited(activeTab.url),
                        userAgentMode = settings.userAgentMode,
                        onDismiss = { showMenuSheet = false },
                        onForward = {
                            val wv = webViewManager.getWebView(activeTab.id)
                            if (wv != null && wv.canGoForward()) wv.goForward()
                        },
                        onGoHome = {
                            webViewManager.disposeWebView(activeTab.id)
                            viewModel.returnActiveTabToHome()
                        },
                        onToggleFavorite = {
                            if (activeTab.url.isNotBlank()) {
                                viewModel.addOrToggleFavorite(activeTab.title, activeTab.url)
                            }
                        },
                        onShare = {
                            if (activeTab.url.isNotBlank()) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                                    putExtra(Intent.EXTRA_TEXT, activeTab.url)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share link"))
                            }
                        },
                        onFindInPage = { showFindInPage = true },
                        onToggleDesktopSite = {
                            val next = if (settings.userAgentMode == UserAgentMode.DESKTOP) {
                                UserAgentMode.MOBILE
                            } else {
                                UserAgentMode.DESKTOP
                            }
                            viewModel.updateUserAgentMode(next)
                            webViewManager.applySettings(settings.copy(userAgentMode = next), isDark)
                            webViewManager.getWebView(activeTab.id)?.reload()
                        },
                        onNewTab = { incognito -> viewModel.createTab(isIncognito = incognito) },
                        onOpenTabs = { showTabSwitcher = true },
                        onOpenBookmarks = { showBookmarksSheet = true },
                        onOpenHistory = { showHistorySheet = true },
                        onOpenDownloads = { showDownloadsSheet = true },
                        onOpenSettings = { showSettings = true }
                    )

                    if (showBookmarksSheet) {
                        BookmarksSheet(
                            favorites = favorites,
                            onOpenUrl = openUrlInActiveTab,
                            onRemoveFavorite = { viewModel.removeFavorite(it) },
                            onDismiss = { showBookmarksSheet = false }
                        )
                    }

                    if (showHistorySheet) {
                        HistorySheet(
                            history = history,
                            onOpenUrl = openUrlInActiveTab,
                            onDeleteItem = { viewModel.deleteHistoryItem(it) },
                            onClearAll = { viewModel.clearHistory() },
                            onDismiss = { showHistorySheet = false }
                        )
                    }

                    if (showDownloadsSheet) {
                        DownloadsSheet(
                            downloads = downloads,
                            onClearDownloads = { viewModel.clearDownloads() },
                            onDismiss = { showDownloadsSheet = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showSettings,
                        enter = slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(180)),
                        exit = slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(200)
                        ) + fadeOut(tween(150))
                    ) {
                        SettingsScreen(
                            settings = settings,
                            blockedCount = blockedCount,
                            onBack = { showSettings = false },
                            onOpenAppearanceStudio = { showAppearanceStudio = true },
                            onSurfaceStyleChange = viewModel::updateSurfaceStyle,
                            onAppIconChange = viewModel::updateAppIcon,
                            onSearchEngineChange = viewModel::updateSearchEngine,
                            onUserAgentChange = viewModel::updateUserAgentMode,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onRestoreTabsChange = viewModel::updateRestoreTabs,
                            onSaveHistoryChange = viewModel::updateSaveHistory,
                            onAdBlockChange = viewModel::updateAdBlockEnabled,
                            onJavascriptChange = viewModel::updateJavascriptEnabled,
                            onAutoHideToolbarChange = viewModel::updateAutoHideToolbar,
                            onClearBrowsingData = {
                                viewModel.clearHistory()
                                CookieManager.getInstance().removeAllCookies(null)
                                WebStorage.getInstance().deleteAllData()
                                webViewManager.clearCache()
                                Toast.makeText(context, "Browsing data cleared", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = showAppearanceStudio,
                        enter = slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(180)),
                        exit = slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(200)
                        ) + fadeOut(tween(150))
                    ) {
                        AppearanceStudioScreen(
                            settings = settings,
                            onBack = { showAppearanceStudio = false },
                            onApplyPreset = viewModel::applyGlassPreset,
                            onGlassOpacityChange = viewModel::updateGlassOpacity,
                            onBorderOpacityChange = viewModel::updateBorderOpacity,
                            onBorderWidthChange = viewModel::updateBorderWidth,
                            onShadowIntensityChange = viewModel::updateShadowIntensity,
                            onAccentPresetChange = viewModel::updateAccentPreset,
                            onAmoledDarkChange = viewModel::updateAmoledDark,
                            onToolbarFloatingChange = viewModel::updateToolbarFloating,
                            onToolbarCornerRadiusChange = viewModel::updateToolbarCornerRadius,
                            onShowBackButtonChange = viewModel::updateShowBackButton,
                            onShowTabsButtonChange = viewModel::updateShowTabsButton,
                            onHomeColumnsChange = viewModel::updateHomeColumns,
                            onShowFavoritesOnHomeChange = viewModel::updateShowFavoritesOnHome,
                            onAmbientWavesChange = viewModel::updateAmbientWavesEnabled,
                            onReducedMotionChange = viewModel::updateReducedMotion,
                            onSwipePillTabsChange = viewModel::updateSwipePillToSwitchTabs
                        )
                    }

                    customVideoView?.let { videoView ->
                        AndroidView(
                            factory = { ctx ->
                                FrameLayout(ctx).apply {
                                    (videoView.parent as? ViewGroup)?.removeView(videoView)
                                    addView(videoView)
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(androidx.compose.ui.graphics.Color.Black)
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val url = intent.dataString ?: return
            val tab = viewModel.createTab(url = url, select = true)
            webViewManager.getOrCreateWebView(tab.id, tab.isIncognito).loadUrl(tab.url)
        }
    }

    override fun onPause() {
        webViewManager.onHostPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.activeTab?.let { webViewManager.onHostResume(it.id) }
    }

    override fun onDestroy() {
        webViewManager.disposeAll()
        super.onDestroy()
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVelaColors.current
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Find in page",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            IconButton(onClick = onPrevious, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous", tint = colors.textPrimary)
            }
            IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next", tint = colors.textPrimary)
            }
            Spacer(modifier = Modifier.width(2.dp))
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close find", tint = colors.textPrimary)
            }
        }
    }
}
