package com.vela.browser.model

import android.graphics.Bitmap
import java.util.UUID

enum class SurfaceStyle(val label: String) {
    LIQUID_GLASS("Liquid glass"),
    FROSTED("Frosted"),
    SOLID("Solid")
}

enum class SearchEngine(val label: String, val searchUrlTemplate: String) {
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    BING("Bing", "https://www.bing.com/search?q=%s"),
    BRAVE("Brave", "https://search.brave.com/search?q=%s"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=%s")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class UserAgentMode(val label: String) {
    MOBILE("Mobile"),
    DESKTOP("Desktop")
}

data class FavoriteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val order: Int = 0
)

data class HistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DownloadEntry(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val url: String,
    val mimeType: String,
    val timestamp: Long = System.currentTimeMillis(),
    val systemDownloadId: Long = -1L
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "New Tab",
    val isIncognito: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isHome: Boolean = true,
    val favicon: Bitmap? = null
)

data class BrowserSettings(
    val surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val userAgentMode: UserAgentMode = UserAgentMode.MOBILE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val restoreTabs: Boolean = true,
    val saveHistory: Boolean = true,
    val adBlockEnabled: Boolean = true,
    val javascriptEnabled: Boolean = true,
    val autoHideToolbar: Boolean = true
)
