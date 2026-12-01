package com.vela.browser.browser

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.vela.browser.model.BrowserSettings
import com.vela.browser.model.UserAgentMode
import java.io.ByteArrayInputStream

class WebViewManager(
    private val context: Context,
    private val onTabUpdated: (
        tabId: String,
        url: String?,
        title: String?,
        isLoading: Boolean?,
        progress: Int?,
        canGoBack: Boolean?,
        canGoForward: Boolean?,
        errorMessage: String?,
        clearError: Boolean,
        favicon: Bitmap?
    ) -> Unit,
    private val onRecordHistory: (tabId: String, title: String, url: String) -> Unit,
    private val onAdBlocked: () -> Unit,
    private val onDownloadStarted: (fileName: String, url: String, mimeType: String, downloadId: Long) -> Unit,
    private val onShowFileChooser: (ValueCallback<Array<Uri>>?) -> Boolean,
    private val onGeolocationPrompt: (origin: String, callback: GeolocationPermissions.Callback) -> Unit,
    private val onCustomViewToggle: (view: View?, callback: WebChromeClient.CustomViewCallback?) -> Unit,
    private val onScrollDirection: (scrollingDown: Boolean) -> Unit
) {
    private val webViews = LinkedHashMap<String, WebView>(8, 0.75f, true)
    private val lastProgressMap = mutableMapOf<String, Int>()
    @Volatile
    private var currentSettings = BrowserSettings()
    @Volatile
    private var currentIsDark = false
    private var settingsInitialized = false

    fun getOrCreateWebView(tabId: String, isIncognito: Boolean): WebView {
        webViews[tabId]?.let { existing ->
            existing.onResume()
            return existing
        }
        if (webViews.size >= MAX_LIVE_WEBVIEWS) {
            val oldestKey = webViews.keys.firstOrNull { it != tabId }
            if (oldestKey != null) {
                disposeWebView(oldestKey)
            }
        }
        val wv = createWebView(tabId, isIncognito)
        webViews[tabId] = wv
        return wv
    }

    fun getWebView(tabId: String): WebView? = webViews[tabId]

    fun onActiveTabChanged(activeTabId: String) {
        webViews.forEach { (id, wv) ->
            if (id == activeTabId) wv.onResume() else wv.onPause()
        }
    }

    fun onHostPause() {
        webViews.values.forEach { it.onPause() }
    }

    fun onHostResume(activeTabId: String) {
        webViews[activeTabId]?.onResume()
    }

    fun applySettings(settings: BrowserSettings, isDark: Boolean) {
        if (settingsInitialized && settings == currentSettings && isDark == currentIsDark) {
            return
        }
        settingsInitialized = true
        currentSettings = settings
        currentIsDark = isDark
        webViews.values.forEach { configureWebSettings(it, settings, isDark) }
    }

    fun clearCache() {
        webViews.values.firstOrNull()?.clearCache(true)
    }

    fun disposeWebView(tabId: String) {
        lastProgressMap.remove(tabId)
        val wv = webViews.remove(tabId) ?: return
        (wv.parent as? ViewGroup)?.removeView(wv)
        wv.stopLoading()
        wv.destroy()
    }

    fun disposeAll() {
        webViews.keys.toList().forEach { disposeWebView(it) }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(tabId: String, isIncognito: Boolean): WebView {
        return WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            configureWebSettings(this, currentSettings, currentIsDark)

            if (isIncognito) {
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
            } else {
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            }

            setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                val dy = scrollY - oldScrollY
                if (dy > 18) {
                    onScrollDirection(true)
                } else if (dy < -18 || scrollY <= 0) {
                    onScrollDirection(false)
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase() ?: return false
                    if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "file") {
                        return false
                    }
                    return try {
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        true
                    }
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    if (currentSettings.adBlockEnabled && request != null && !request.isForMainFrame) {
                        val host = request.url?.host
                        if (AdBlockEngine.isBlockedHost(host)) {
                            onAdBlocked()
                            return WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(EMPTY_BYTES)
                            )
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    onTabUpdated(
                        tabId,
                        url,
                        null,
                        true,
                        12,
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false,
                        null,
                        true,
                        favicon
                    )
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        val desc = error?.description?.toString()?.takeIf { it.isNotBlank() }
                            ?: "ERR_CONNECTION_FAILED"
                        onTabUpdated(
                            tabId,
                            request.url?.toString(),
                            null,
                            false,
                            100,
                            view?.canGoBack() ?: false,
                            view?.canGoForward() ?: false,
                            desc,
                            false,
                            null
                        )
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val title = view?.title
                    onTabUpdated(
                        tabId,
                        url,
                        title,
                        false,
                        100,
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false,
                        null,
                        false,
                        null
                    )
                    if (!url.isNullOrBlank()) {
                        onRecordHistory(tabId, title.orEmpty(), url)
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    val prev = lastProgressMap[tabId] ?: -1
                    if (newProgress == 100 || prev == -1 || kotlin.math.abs(newProgress - prev) >= 5) {
                        lastProgressMap[tabId] = newProgress
                        onTabUpdated(
                            tabId,
                            null,
                            null,
                            newProgress < 100,
                            newProgress,
                            view?.canGoBack() ?: false,
                            view?.canGoForward() ?: false,
                            null,
                            false,
                            null
                        )
                    }
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    super.onReceivedTitle(view, title)
                    onTabUpdated(tabId, null, title, null, null, null, null, null, false, null)
                }

                override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                    super.onReceivedIcon(view, icon)
                    if (icon != null) {
                        onTabUpdated(tabId, null, null, null, null, null, null, null, false, icon)
                    }
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    return onShowFileChooser(filePathCallback)
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String?,
                    callback: GeolocationPermissions.Callback?
                ) {
                    if (origin != null && callback != null) {
                        onGeolocationPrompt(origin, callback)
                    }
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    onCustomViewToggle(view, callback)
                }

                override fun onHideCustomView() {
                    onCustomViewToggle(null, null)
                }
            }

            setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
                try {
                    val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                    val request = DownloadManager.Request(Uri.parse(url)).apply {
                        setMimeType(mimetype)
                        addRequestHeader("User-Agent", userAgent)
                        setTitle(fileName)
                        setDescription("Downloading via Vela")
                        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                    }
                    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    val id = dm.enqueue(request)
                    onDownloadStarted(fileName, url, mimetype ?: "*/*", id)
                } catch (_: Exception) {
                    // Fallback to system browser/handler if DownloadManager rejects URI (e.g. blob:)
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebSettings(webView: WebView, settings: BrowserSettings, isDark: Boolean) {
        val ws = webView.settings
        ws.javaScriptEnabled = settings.javascriptEnabled
        ws.domStorageEnabled = true
        ws.databaseEnabled = true
        ws.loadWithOverviewMode = true
        ws.useWideViewPort = true
        ws.builtInZoomControls = true
        ws.displayZoomControls = false
        ws.setSupportZoom(true)
        ws.mediaPlaybackRequiresUserGesture = false
        ws.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        ws.allowFileAccess = true

        ws.userAgentString = when (settings.userAgentMode) {
            UserAgentMode.MOBILE -> null // Default Android WebView UA
            UserAgentMode.DESKTOP -> DESKTOP_USER_AGENT
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)
        ) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(ws, isDark)
        }
    }

    companion object {
        private const val MAX_LIVE_WEBVIEWS = 6
        private val EMPTY_BYTES = ByteArray(0)
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
    }
}
