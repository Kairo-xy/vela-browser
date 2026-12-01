package com.vela.browser.ui

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.webkit.CookieManager
import androidx.lifecycle.AndroidViewModel
import com.vela.browser.VelaApp
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.AccentPreset
import com.vela.browser.model.AppIcon
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.BrowserTab
import com.vela.browser.model.DownloadEntry
import com.vela.browser.model.FavoriteItem
import com.vela.browser.model.GlassPreset
import com.vela.browser.model.HistoryItem
import com.vela.browser.model.SearchEngine
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.model.ThemeMode
import com.vela.browser.model.UserAgentMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = (application as VelaApp).storage

    private val _settings = MutableStateFlow(storage.loadSettings())
    val settings: StateFlow<BrowserSettings> = _settings.asStateFlow()

    private val _favorites = MutableStateFlow(storage.loadFavorites())
    val favorites: StateFlow<List<FavoriteItem>> = _favorites.asStateFlow()

    private val _history = MutableStateFlow(storage.loadHistory())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private val _downloads = MutableStateFlow(storage.loadDownloads())
    val downloads: StateFlow<List<DownloadEntry>> = _downloads.asStateFlow()

    private val _tabs = MutableStateFlow<List<BrowserTab>>(emptyList())
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _recentlyClosedTabs = MutableStateFlow<List<BrowserTab>>(emptyList())
    val recentlyClosedTabs: StateFlow<List<BrowserTab>> = _recentlyClosedTabs.asStateFlow()

    private val _activeTabId = MutableStateFlow("")
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _isToolbarVisible = MutableStateFlow(true)
    val isToolbarVisible: StateFlow<Boolean> = _isToolbarVisible.asStateFlow()

    private val _blockedCount = MutableStateFlow(0)
    val blockedCount: StateFlow<Int> = _blockedCount.asStateFlow()

    init {
        val initialSettings = _settings.value
        val restored = if (initialSettings.restoreTabs) {
            storage.loadSavedTabUrls()
                .filter { it.isNotBlank() }
                .map { url ->
                    BrowserTab(
                        url = url,
                        title = UrlUtils.displayHost(url).ifBlank { url },
                        isHome = false
                    )
                }
        } else {
            emptyList()
        }

        val initialTabs = restored.ifEmpty { listOf(BrowserTab()) }
        _tabs.value = initialTabs
        _activeTabId.value = initialTabs.first().id
    }

    val activeTab: BrowserTab?
        get() = _tabs.value.firstOrNull { it.id == _activeTabId.value }

    fun createTab(url: String = "", isIncognito: Boolean = false, select: Boolean = true): BrowserTab {
        val resolvedUrl = if (url.isBlank()) "" else UrlUtils.buildNavigationUrl(url, _settings.value.searchEngine)
        val newTab = BrowserTab(
            url = resolvedUrl,
            title = if (resolvedUrl.isBlank()) (if (isIncognito) "Private Tab" else "New Tab") else UrlUtils.displayHost(resolvedUrl),
            isIncognito = isIncognito,
            isHome = resolvedUrl.isBlank()
        )
        _tabs.update { it + newTab }
        if (select) {
            _activeTabId.value = newTab.id
            _isToolbarVisible.value = true
        }
        persistTabs()
        return newTab
    }

    fun selectTab(tabId: String) {
        if (_tabs.value.any { it.id == tabId }) {
            _activeTabId.value = tabId
            _isToolbarVisible.value = true
        }
    }

    fun closeTab(tabId: String, onWebViewDispose: (String) -> Unit) {
        val current = _tabs.value
        val index = current.indexOfFirst { it.id == tabId }
        if (index == -1) return

        val closing = current[index]
        if (!closing.isIncognito && !closing.isHome && closing.url.isNotBlank()) {
            _recentlyClosedTabs.update { (listOf(closing) + it).take(10) }
        }

        onWebViewDispose(tabId)
        val remaining = current.filterNot { it.id == tabId }
        if (closing.isIncognito && remaining.none { it.isIncognito }) {
            CookieManager.getInstance().flush()
        }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab()
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = remaining
            if (_activeTabId.value == tabId) {
                val nextIndex = index.coerceAtMost(remaining.lastIndex)
                _activeTabId.value = remaining[nextIndex].id
            }
        }
        _isToolbarVisible.value = true
        persistTabs()
    }

    fun closeOtherTabs(keepTabId: String, onWebViewDispose: (String) -> Unit) {
        val current = _tabs.value
        val toClose = current.filter { it.id != keepTabId && !it.isPinned }
        toClose.forEach { tab ->
            if (!tab.isIncognito && !tab.isHome && tab.url.isNotBlank()) {
                _recentlyClosedTabs.update { (listOf(tab) + it).take(10) }
            }
            onWebViewDispose(tab.id)
        }
        _tabs.value = current.filter { it.id == keepTabId || it.isPinned }
        _activeTabId.value = keepTabId
        persistTabs()
    }

    fun togglePinTab(tabId: String) {
        _tabs.update { list ->
            val updated = list.map { if (it.id == tabId) it.copy(isPinned = !it.isPinned) else it }
            updated.sortedByDescending { it.isPinned }
        }
    }

    fun duplicateTab(tabId: String) {
        val source = _tabs.value.firstOrNull { it.id == tabId } ?: return
        val copy = source.copy(
            id = UUID.randomUUID().toString(),
            isPinned = false,
            isLoading = false,
            progress = 0,
            canGoBack = false,
            canGoForward = false
        )
        _tabs.update { it + copy }
        _activeTabId.value = copy.id
        persistTabs()
    }

    fun reopenLastClosedTab() {
        val closed = _recentlyClosedTabs.value.firstOrNull() ?: return
        _recentlyClosedTabs.update { it.drop(1) }
        val restored = closed.copy(
            id = UUID.randomUUID().toString(),
            isLoading = false,
            progress = 0
        )
        _tabs.update { it + restored }
        _activeTabId.value = restored.id
        persistTabs()
    }

    fun switchTabByDelta(delta: Int) {
        val current = _tabs.value
        if (current.size <= 1) return
        val idx = current.indexOfFirst { it.id == _activeTabId.value }
        if (idx == -1) return
        val targetIdx = (idx + delta).mod(current.size)
        _activeTabId.value = current[targetIdx].id
        _isToolbarVisible.value = true
    }

    fun closeAllTabs(onWebViewDispose: (String) -> Unit) {
        _tabs.value.forEach { onWebViewDispose(it.id) }
        val fresh = BrowserTab()
        _tabs.value = listOf(fresh)
        _activeTabId.value = fresh.id
        _isToolbarVisible.value = true
        persistTabs()
    }

    fun navigateActiveTab(input: String): String? {
        val targetUrl = UrlUtils.buildNavigationUrl(input, _settings.value.searchEngine)
        if (targetUrl.isBlank()) return null
        val tabId = _activeTabId.value
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = targetUrl,
                        title = UrlUtils.displayHost(targetUrl).ifBlank { targetUrl },
                        isHome = false,
                        isLoading = true,
                        progress = 10,
                        errorMessage = null
                    )
                } else {
                    tab
                }
            }
        }
        _isToolbarVisible.value = true
        persistTabs()
        return targetUrl
    }

    fun returnActiveTabToHome() {
        val tabId = _activeTabId.value
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = "",
                        title = if (tab.isIncognito) "Private Tab" else "New Tab",
                        isHome = true,
                        isLoading = false,
                        progress = 0,
                        canGoBack = false,
                        canGoForward = false,
                        errorMessage = null,
                        favicon = null
                    )
                } else {
                    tab
                }
            }
        }
        _isToolbarVisible.value = true
        persistTabs()
    }

    fun updateTabState(
        tabId: String,
        url: String? = null,
        title: String? = null,
        isLoading: Boolean? = null,
        progress: Int? = null,
        canGoBack: Boolean? = null,
        canGoForward: Boolean? = null,
        errorMessage: String? = null,
        clearError: Boolean = false,
        favicon: Bitmap? = null
    ) {
        var urlChanged = false
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    val newUrl = url ?: tab.url
                    if (newUrl != tab.url) urlChanged = true
                    tab.copy(
                        url = newUrl,
                        title = title?.takeIf { it.isNotBlank() } ?: tab.title,
                        isLoading = isLoading ?: tab.isLoading,
                        progress = progress ?: tab.progress,
                        canGoBack = canGoBack ?: tab.canGoBack,
                        canGoForward = canGoForward ?: tab.canGoForward,
                        errorMessage = if (clearError) null else (errorMessage ?: tab.errorMessage),
                        favicon = favicon ?: tab.favicon
                    )
                } else {
                    tab
                }
            }
        }
        if (urlChanged) persistTabs()
    }

    fun recordHistory(tabId: String, title: String, url: String) {
        val tab = _tabs.value.firstOrNull { it.id == tabId } ?: return
        if (tab.isIncognito || !_settings.value.saveHistory) return
        if (url.isBlank() || url.startsWith("about:")) return

        _history.update { current ->
            val top = current.firstOrNull()
            if (top != null && top.url == url && (System.currentTimeMillis() - top.timestamp) < 5_000L) {
                current
            } else {
                val entry = HistoryItem(
                    title = title.ifBlank { UrlUtils.displayHost(url) },
                    url = url
                )
                val updated = listOf(entry) + current.filterNot { it.url == url && (System.currentTimeMillis() - it.timestamp) < 60_000L }
                storage.saveHistory(updated)
                updated
            }
        }
    }

    fun deleteHistoryItem(id: String) {
        _history.update { current ->
            val updated = current.filterNot { it.id == id }
            storage.saveHistory(updated)
            updated
        }
    }

    fun clearHistory() {
        _history.value = emptyList()
        storage.saveHistory(emptyList())
    }

    fun addOrToggleFavorite(title: String, url: String) {
        val normalized = UrlUtils.normalizeUrl(url)
        val existing = _favorites.value.firstOrNull { it.url.equals(normalized, ignoreCase = true) }
        if (existing != null) {
            removeFavorite(existing.id)
        } else {
            val cleanTitle = title.ifBlank { UrlUtils.displayHost(normalized) }
            val updated = _favorites.value + FavoriteItem(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                url = normalized,
                order = _favorites.value.size
            )
            _favorites.value = updated
            storage.saveFavorites(updated)
        }
    }

    fun updateFavorite(id: String, title: String, url: String) {
        val normalized = UrlUtils.normalizeUrl(url)
        val updated = _favorites.value.map { item ->
            if (item.id == id) {
                item.copy(title = title.ifBlank { UrlUtils.displayHost(normalized) }, url = normalized)
            } else {
                item
            }
        }
        _favorites.value = updated
        storage.saveFavorites(updated)
    }

    fun removeFavorite(id: String) {
        val updated = _favorites.value.filterNot { it.id == id }
        _favorites.value = updated
        storage.saveFavorites(updated)
    }

    fun moveFavorite(id: String, delta: Int) {
        val list = _favorites.value.toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return
        val target = (index + delta).coerceIn(0, list.lastIndex)
        if (target == index) return
        val item = list.removeAt(index)
        list.add(target, item)
        val reindexed = list.mapIndexed { idx, fav -> fav.copy(order = idx) }
        _favorites.value = reindexed
        storage.saveFavorites(reindexed)
    }

    fun isFavorited(url: String): Boolean {
        if (url.isBlank()) return false
        val normalized = UrlUtils.normalizeUrl(url)
        return _favorites.value.any { it.url.equals(normalized, ignoreCase = true) }
    }

    fun recordDownload(fileName: String, url: String, mimeType: String, systemDownloadId: Long) {
        val entry = DownloadEntry(
            fileName = fileName,
            url = url,
            mimeType = mimeType,
            systemDownloadId = systemDownloadId
        )
        val updated = listOf(entry) + _downloads.value
        _downloads.value = updated
        storage.saveDownloads(updated)
    }

    fun clearDownloads() {
        _downloads.value = emptyList()
        storage.saveDownloads(emptyList())
    }

    fun incrementBlockedCount() {
        _blockedCount.update { it + 1 }
    }

    fun setToolbarVisible(visible: Boolean) {
        _isToolbarVisible.value = visible
    }

    fun updateSurfaceStyle(style: SurfaceStyle) = updateSettings {
        it.copy(surfaceStyle = style, glassPreset = GlassPreset.CUSTOM)
    }

    fun applyGlassPreset(preset: GlassPreset) = updateSettings {
        it.copy(
            glassPreset = preset,
            surfaceStyle = preset.surfaceStyle,
            glassOpacity = preset.glassOpacity,
            borderOpacity = preset.borderOpacity,
            borderWidthDp = preset.borderWidthDp,
            shadowIntensity = preset.shadowIntensity,
            amoledDark = preset.amoledDark
        )
    }

    fun updateGlassOpacity(value: Float) = updateSettings {
        it.copy(glassOpacity = value.coerceIn(0.35f, 1.0f), glassPreset = GlassPreset.CUSTOM)
    }

    fun updateBorderOpacity(value: Float) = updateSettings {
        it.copy(borderOpacity = value.coerceIn(0.0f, 1.0f), glassPreset = GlassPreset.CUSTOM)
    }

    fun updateBorderWidth(value: Float) = updateSettings {
        it.copy(borderWidthDp = value.coerceIn(0.5f, 2.0f), glassPreset = GlassPreset.CUSTOM)
    }

    fun updateShadowIntensity(value: Float) = updateSettings {
        it.copy(shadowIntensity = value.coerceIn(0.0f, 1.0f), glassPreset = GlassPreset.CUSTOM)
    }

    fun updateAccentPreset(preset: AccentPreset) = updateSettings { it.copy(accentPreset = preset) }
    fun updateAmoledDark(enabled: Boolean) = updateSettings { it.copy(amoledDark = enabled) }
    fun updateToolbarFloating(floating: Boolean) = updateSettings { it.copy(toolbarFloating = floating) }
    fun updateToolbarCornerRadius(radius: Float) = updateSettings {
        it.copy(toolbarCornerRadiusDp = radius.coerceIn(10f, 28f))
    }
    fun updateShowBackButton(show: Boolean) = updateSettings { it.copy(showBackButton = show) }
    fun updateShowTabsButton(show: Boolean) = updateSettings { it.copy(showTabsButton = show) }
    fun updateHomeColumns(columns: Int) = updateSettings { it.copy(homeColumns = columns.coerceIn(2, 3)) }
    fun updateShowFavoritesOnHome(show: Boolean) = updateSettings { it.copy(showFavoritesOnHome = show) }
    fun updateAmbientWavesEnabled(enabled: Boolean) = updateSettings { it.copy(ambientWavesEnabled = enabled) }
    fun updateReducedMotion(enabled: Boolean) = updateSettings { it.copy(reducedMotion = enabled) }
    fun updateSwipePillToSwitchTabs(enabled: Boolean) = updateSettings { it.copy(swipePillToSwitchTabs = enabled) }
    fun updateAppIcon(icon: AppIcon) {
        val app = getApplication<VelaApp>()
        val pm = app.packageManager
        AppIcon.entries.forEach { entry ->
            val state = if (entry == icon) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                ComponentName(app, entry.aliasClassName),
                state,
                PackageManager.DONT_KILL_APP
            )
        }
        updateSettings { it.copy(appIcon = icon) }
    }
    fun updateSearchEngine(engine: SearchEngine) = updateSettings { it.copy(searchEngine = engine) }
    fun updateUserAgentMode(mode: UserAgentMode) = updateSettings { it.copy(userAgentMode = mode) }
    fun updateThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun updateRestoreTabs(enabled: Boolean) = updateSettings {
        val next = it.copy(restoreTabs = enabled)
        if (!enabled) storage.saveTabUrls(emptyList()) else persistTabs()
        next
    }
    fun updateSaveHistory(enabled: Boolean) = updateSettings { it.copy(saveHistory = enabled) }
    fun updateAdBlockEnabled(enabled: Boolean) = updateSettings { it.copy(adBlockEnabled = enabled) }
    fun updateJavascriptEnabled(enabled: Boolean) = updateSettings { it.copy(javascriptEnabled = enabled) }
    fun updateAutoHideToolbar(enabled: Boolean) = updateSettings {
        if (!enabled) _isToolbarVisible.value = true
        it.copy(autoHideToolbar = enabled)
    }

    private fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        storage.saveSettings(updated)
    }

    private fun persistTabs() {
        if (!_settings.value.restoreTabs) return
        val urls = _tabs.value
            .filter { !it.isIncognito && !it.isHome && it.url.isNotBlank() }
            .map { it.url }
        storage.saveTabUrls(urls)
    }
}
