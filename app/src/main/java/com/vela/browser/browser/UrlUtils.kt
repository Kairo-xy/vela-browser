package com.vela.browser.browser

import com.vela.browser.model.SearchEngine
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

object UrlUtils {
    private val IP_REGEX = Regex("^(\\d{1,3}\\.){3}\\d{1,3}(:\\d+)?(/.*)?$")
    private val HOST_WITH_TLD_REGEX = Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+(:\\d+)?(/.*)?$")

    fun isLikelyUrl(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.contains(' ')) return false
        val lower = trimmed.lowercase(Locale.ROOT)
        if (lower.startsWith("http://") || lower.startsWith("https://") ||
            lower.startsWith("about:") || lower.startsWith("file://")
        ) {
            return true
        }
        if (lower.startsWith("localhost") && (lower == "localhost" || lower.startsWith("localhost:") || lower.startsWith("localhost/"))) {
            return true
        }
        return IP_REGEX.matches(trimmed) || HOST_WITH_TLD_REGEX.matches(trimmed)
    }

    fun buildNavigationUrl(input: String, searchEngine: SearchEngine): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        return if (isLikelyUrl(trimmed)) {
            normalizeUrl(trimmed)
        } else {
            val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
            String.format(Locale.ROOT, searchEngine.searchUrlTemplate, encoded)
        }
    }

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        val lower = trimmed.lowercase(Locale.ROOT)
        return when {
            lower.startsWith("http://") || lower.startsWith("https://") ||
                lower.startsWith("about:") || lower.startsWith("file://") -> trimmed
            else -> "https://$trimmed"
        }
    }

    fun displayHost(url: String): String {
        if (url.isBlank()) return ""
        return try {
            val uri = URI(url)
            val host = uri.host ?: return url
            host.removePrefix("www.")
        } catch (_: Exception) {
            url.removePrefix("https://").removePrefix("http://").substringBefore("/")
        }
    }

    fun isSecureUrl(url: String): Boolean = url.startsWith("https://", ignoreCase = true)
}

object AdBlockEngine {
    private val blockedDomains: Set<String> = hashSetOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "googletagmanager.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "adnxs.com",
        "adsrvr.org",
        "advertising.com",
        "amazon-adsystem.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "scorecardresearch.com",
        "quantserve.com",
        "moatads.com",
        "mixpanel.com",
        "hotjar.com",
        "clarity.ms",
        "facebook.net",
        "connect.facebook.net",
        "pixel.facebook.com",
        "analytics.twitter.com",
        "ads-twitter.com",
        "ads.yahoo.com",
        "yandex.ru",
        "mc.yandex.ru",
        "appsflyer.com",
        "adjust.com",
        "branch.io",
        "amplitude.com",
        "segment.io",
        "segment.com",
        "sentry.io",
        "bugsnag.com",
        "newrelic.com"
    )

    fun isBlockedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        var current = host.lowercase(Locale.ROOT)
        while (current.isNotEmpty()) {
            if (blockedDomains.contains(current)) return true
            val dotIndex = current.indexOf('.')
            if (dotIndex < 0) break
            current = current.substring(dotIndex + 1)
        }
        return false
    }
}
