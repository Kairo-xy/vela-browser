package com.vela.browser.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.vela.browser.R
import java.util.UUID

enum class AppIcon(
    val label: String,
    val aliasClassName: String,
    @DrawableRes val previewRes: Int
) {
    SHARK_CAT("Shark Cat", "com.vela.browser.LauncherSharkCat", R.drawable.icon_shark_cat),
    VELA("Vela", "com.vela.browser.LauncherVela", R.mipmap.ic_launcher),
    BLUE_CAT("Cozy Cat", "com.vela.browser.LauncherBlueCat", R.drawable.icon_blue_cat),
    PIXEL_NIGHT("Pixel Night", "com.vela.browser.LauncherPixelNight", R.drawable.icon_pixel_night),
    PIXEL_WALK("Pixel Walk", "com.vela.browser.LauncherPixelWalk", R.drawable.icon_pixel_walk),
    PIXEL_DAY("Pixel Day", "com.vela.browser.LauncherPixelDay", R.drawable.icon_pixel_day),
    BIG_EYES_CAT("Big Eyes", "com.vela.browser.LauncherBigEyesCat", R.drawable.icon_big_eyes_cat)
}

enum class SurfaceStyle(val label: String) {
    LIQUID_GLASS("Liquid glass"),
    FROSTED("Frosted"),
    SOLID("Solid")
}

enum class GlassPreset(
    val label: String,
    val surfaceStyle: SurfaceStyle,
    val glassOpacity: Float,
    val borderOpacity: Float,
    val borderWidthDp: Float,
    val shadowIntensity: Float,
    val amoledDark: Boolean
) {
    CLEAR_GLASS("Clear Glass", SurfaceStyle.LIQUID_GLASS, 0.72f, 0.42f, 1.0f, 0.55f, false),
    FROSTED_GLASS("Frosted Glass", SurfaceStyle.FROSTED, 0.88f, 0.25f, 1.0f, 0.45f, false),
    DARK_GLASS("Dark Glass", SurfaceStyle.LIQUID_GLASS, 0.76f, 0.28f, 1.0f, 0.65f, false),
    AMOLED("AMOLED", SurfaceStyle.SOLID, 0.96f, 0.16f, 0.8f, 0.20f, true),
    SOFT_MINIMAL("Soft Minimal", SurfaceStyle.SOLID, 1.0f, 0.12f, 0.8f, 0.35f, false),
    CUSTOM("Custom", SurfaceStyle.LIQUID_GLASS, 0.78f, 0.35f, 1.0f, 0.50f, false)
}

enum class AccentPreset(
    val label: String,
    val lightColorHex: Long,
    val darkColorHex: Long
) {
    OCEAN_BLUE("Ocean", 0xFF2563EB, 0xFF60A5FA),
    INDIGO("Indigo", 0xFF4F46E5, 0xFF818CF8),
    EMERALD("Emerald", 0xFF059669, 0xFF34D399),
    ROSE("Rose", 0xFFE11D48, 0xFFFB7185),
    AMBER("Amber", 0xFFD97706, 0xFFFBBF24),
    MONOCHROME("Mono", 0xFF0F172A, 0xFFE2E8F0)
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

enum class ReaderTheme(val label: String) {
    LIGHT("Light"),
    SEPIA("Sepia"),
    DARK("Dark")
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
    val isPinned: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isHome: Boolean = true,
    val errorMessage: String? = null,
    val favicon: Bitmap? = null
)

data class BrowserSettings(
    val surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    val glassPreset: GlassPreset = GlassPreset.CLEAR_GLASS,
    val glassOpacity: Float = 0.78f,
    val borderOpacity: Float = 0.35f,
    val borderWidthDp: Float = 1.0f,
    val shadowIntensity: Float = 0.55f,
    val accentPreset: AccentPreset = AccentPreset.OCEAN_BLUE,
    val amoledDark: Boolean = false,
    val toolbarFloating: Boolean = true,
    val toolbarCornerRadiusDp: Float = 24f,
    val showBackButton: Boolean = true,
    val showTabsButton: Boolean = false,
    val homeColumns: Int = 2,
    val showFavoritesOnHome: Boolean = true,
    val ambientWavesEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val swipePillToSwitchTabs: Boolean = true,
    val appIcon: AppIcon = AppIcon.SHARK_CAT,
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val userAgentMode: UserAgentMode = UserAgentMode.MOBILE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val restoreTabs: Boolean = true,
    val saveHistory: Boolean = true,
    val adBlockEnabled: Boolean = true,
    val javascriptEnabled: Boolean = true,
    val autoHideToolbar: Boolean = true
)
