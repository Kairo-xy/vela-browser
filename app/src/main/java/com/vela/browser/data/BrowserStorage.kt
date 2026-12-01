package com.vela.browser.data

import android.content.Context
import android.content.SharedPreferences
import com.vela.browser.model.AccentPreset
import com.vela.browser.model.AppIcon
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.DownloadEntry
import com.vela.browser.model.FavoriteItem
import com.vela.browser.model.GlassPreset
import com.vela.browser.model.HistoryItem
import com.vela.browser.model.SearchEngine
import com.vela.browser.model.SurfaceStyle
import com.vela.browser.model.ThemeMode
import com.vela.browser.model.UserAgentMode
import org.json.JSONArray
import org.json.JSONObject

class BrowserStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("vela_browser_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): BrowserSettings {
        val surface = enumOrDefault(prefs.getString(KEY_SURFACE_STYLE, null), SurfaceStyle.LIQUID_GLASS)
        val glassPreset = enumOrDefault(prefs.getString(KEY_GLASS_PRESET, null), GlassPreset.CLEAR_GLASS)
        val accentPreset = enumOrDefault(prefs.getString(KEY_ACCENT_PRESET, null), AccentPreset.OCEAN_BLUE)
        val appIcon = enumOrDefault(prefs.getString(KEY_APP_ICON, null), AppIcon.SHARK_CAT)
        val engine = enumOrDefault(prefs.getString(KEY_SEARCH_ENGINE, null), SearchEngine.DUCKDUCKGO)
        val ua = enumOrDefault(prefs.getString(KEY_USER_AGENT, null), UserAgentMode.MOBILE)
        val theme = enumOrDefault(prefs.getString(KEY_THEME_MODE, null), ThemeMode.SYSTEM)
        return BrowserSettings(
            surfaceStyle = surface,
            glassPreset = glassPreset,
            glassOpacity = prefs.getFloat(KEY_GLASS_OPACITY, 0.78f).coerceIn(0.35f, 1.0f),
            borderOpacity = prefs.getFloat(KEY_BORDER_OPACITY, 0.35f).coerceIn(0.0f, 1.0f),
            borderWidthDp = prefs.getFloat(KEY_BORDER_WIDTH, 1.0f).coerceIn(0.5f, 2.0f),
            shadowIntensity = prefs.getFloat(KEY_SHADOW_INTENSITY, 0.55f).coerceIn(0.0f, 1.0f),
            accentPreset = accentPreset,
            amoledDark = prefs.getBoolean(KEY_AMOLED_DARK, false),
            toolbarFloating = prefs.getBoolean(KEY_TOOLBAR_FLOATING, true),
            toolbarCornerRadiusDp = prefs.getFloat(KEY_TOOLBAR_CORNER_RADIUS, 24f).coerceIn(10f, 28f),
            showBackButton = prefs.getBoolean(KEY_SHOW_BACK_BTN, true),
            showTabsButton = prefs.getBoolean(KEY_SHOW_TABS_BTN, false),
            homeColumns = prefs.getInt(KEY_HOME_COLUMNS, 2).coerceIn(2, 3),
            showFavoritesOnHome = prefs.getBoolean(KEY_SHOW_FAVORITES_HOME, true),
            ambientWavesEnabled = prefs.getBoolean(KEY_AMBIENT_WAVES, true),
            reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false),
            swipePillToSwitchTabs = prefs.getBoolean(KEY_SWIPE_PILL_TABS, true),
            appIcon = appIcon,
            searchEngine = engine,
            userAgentMode = ua,
            themeMode = theme,
            restoreTabs = prefs.getBoolean(KEY_RESTORE_TABS, true),
            saveHistory = prefs.getBoolean(KEY_SAVE_HISTORY, true),
            adBlockEnabled = prefs.getBoolean(KEY_AD_BLOCK, true),
            javascriptEnabled = prefs.getBoolean(KEY_JS_ENABLED, true),
            autoHideToolbar = prefs.getBoolean(KEY_AUTO_HIDE_TOOLBAR, true)
        )
    }

    fun saveSettings(settings: BrowserSettings) {
        prefs.edit()
            .putString(KEY_SURFACE_STYLE, settings.surfaceStyle.name)
            .putString(KEY_GLASS_PRESET, settings.glassPreset.name)
            .putFloat(KEY_GLASS_OPACITY, settings.glassOpacity)
            .putFloat(KEY_BORDER_OPACITY, settings.borderOpacity)
            .putFloat(KEY_BORDER_WIDTH, settings.borderWidthDp)
            .putFloat(KEY_SHADOW_INTENSITY, settings.shadowIntensity)
            .putString(KEY_ACCENT_PRESET, settings.accentPreset.name)
            .putBoolean(KEY_AMOLED_DARK, settings.amoledDark)
            .putBoolean(KEY_TOOLBAR_FLOATING, settings.toolbarFloating)
            .putFloat(KEY_TOOLBAR_CORNER_RADIUS, settings.toolbarCornerRadiusDp)
            .putBoolean(KEY_SHOW_BACK_BTN, settings.showBackButton)
            .putBoolean(KEY_SHOW_TABS_BTN, settings.showTabsButton)
            .putInt(KEY_HOME_COLUMNS, settings.homeColumns)
            .putBoolean(KEY_SHOW_FAVORITES_HOME, settings.showFavoritesOnHome)
            .putBoolean(KEY_AMBIENT_WAVES, settings.ambientWavesEnabled)
            .putBoolean(KEY_REDUCED_MOTION, settings.reducedMotion)
            .putBoolean(KEY_SWIPE_PILL_TABS, settings.swipePillToSwitchTabs)
            .putString(KEY_APP_ICON, settings.appIcon.name)
            .putString(KEY_SEARCH_ENGINE, settings.searchEngine.name)
            .putString(KEY_USER_AGENT, settings.userAgentMode.name)
            .putString(KEY_THEME_MODE, settings.themeMode.name)
            .putBoolean(KEY_RESTORE_TABS, settings.restoreTabs)
            .putBoolean(KEY_SAVE_HISTORY, settings.saveHistory)
            .putBoolean(KEY_AD_BLOCK, settings.adBlockEnabled)
            .putBoolean(KEY_JS_ENABLED, settings.javascriptEnabled)
            .putBoolean(KEY_AUTO_HIDE_TOOLBAR, settings.autoHideToolbar)
            .apply()
    }

    fun loadFavorites(): List<FavoriteItem> {
        val raw = prefs.getString(KEY_FAVORITES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        FavoriteItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            order = obj.optInt("order", i)
                        )
                    )
                }
            }.sortedBy { it.order }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveFavorites(favorites: List<FavoriteItem>) {
        val arr = JSONArray()
        favorites.forEachIndexed { index, item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("order", index)
                }
            )
        }
        prefs.edit().putString(KEY_FAVORITES, arr.toString()).apply()
    }

    fun loadHistory(): List<HistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            timestamp = obj.getLong("timestamp")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(history: List<HistoryItem>) {
        val arr = JSONArray()
        history.take(MAX_HISTORY_ITEMS).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("timestamp", item.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadDownloads(): List<DownloadEntry> {
        val raw = prefs.getString(KEY_DOWNLOADS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DownloadEntry(
                            id = obj.getString("id"),
                            fileName = obj.getString("fileName"),
                            url = obj.getString("url"),
                            mimeType = obj.optString("mimeType", "*/*"),
                            timestamp = obj.getLong("timestamp"),
                            systemDownloadId = obj.optLong("systemDownloadId", -1L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveDownloads(downloads: List<DownloadEntry>) {
        val arr = JSONArray()
        downloads.take(MAX_DOWNLOAD_ITEMS).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("fileName", item.fileName)
                    put("url", item.url)
                    put("mimeType", item.mimeType)
                    put("timestamp", item.timestamp)
                    put("systemDownloadId", item.systemDownloadId)
                }
            )
        }
        prefs.edit().putString(KEY_DOWNLOADS, arr.toString()).apply()
    }

    fun loadSavedTabUrls(): List<String> {
        val raw = prefs.getString(KEY_SAVED_TABS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTabUrls(urls: List<String>) {
        val arr = JSONArray()
        urls.forEach { arr.put(it) }
        prefs.edit().putString(KEY_SAVED_TABS, arr.toString()).apply()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value == null) return default
        return try {
            enumValueOf<T>(value)
        } catch (_: Exception) {
            default
        }
    }

    companion object {
        private const val KEY_SURFACE_STYLE = "surface_style"
        private const val KEY_GLASS_PRESET = "glass_preset"
        private const val KEY_GLASS_OPACITY = "glass_opacity"
        private const val KEY_BORDER_OPACITY = "border_opacity"
        private const val KEY_BORDER_WIDTH = "border_width"
        private const val KEY_SHADOW_INTENSITY = "shadow_intensity"
        private const val KEY_ACCENT_PRESET = "accent_preset"
        private const val KEY_AMOLED_DARK = "amoled_dark"
        private const val KEY_TOOLBAR_FLOATING = "toolbar_floating"
        private const val KEY_TOOLBAR_CORNER_RADIUS = "toolbar_corner_radius"
        private const val KEY_SHOW_BACK_BTN = "show_back_btn"
        private const val KEY_SHOW_TABS_BTN = "show_tabs_btn"
        private const val KEY_HOME_COLUMNS = "home_columns"
        private const val KEY_SHOW_FAVORITES_HOME = "show_favorites_home"
        private const val KEY_AMBIENT_WAVES = "ambient_waves"
        private const val KEY_REDUCED_MOTION = "reduced_motion"
        private const val KEY_SWIPE_PILL_TABS = "swipe_pill_tabs"
        private const val KEY_APP_ICON = "app_icon"
        private const val KEY_SEARCH_ENGINE = "search_engine"
        private const val KEY_USER_AGENT = "user_agent"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_RESTORE_TABS = "restore_tabs"
        private const val KEY_SAVE_HISTORY = "save_history"
        private const val KEY_AD_BLOCK = "ad_block"
        private const val KEY_JS_ENABLED = "js_enabled"
        private const val KEY_AUTO_HIDE_TOOLBAR = "auto_hide_toolbar"
        private const val KEY_FAVORITES = "favorites_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_DOWNLOADS = "downloads_json"
        private const val KEY_SAVED_TABS = "saved_tabs_json"
        private const val MAX_HISTORY_ITEMS = 500
        private const val MAX_DOWNLOAD_ITEMS = 200
    }
}
