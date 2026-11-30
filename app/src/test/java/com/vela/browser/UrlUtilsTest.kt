package com.vela.browser

import com.vela.browser.browser.AdBlockEngine
import com.vela.browser.browser.UrlUtils
import com.vela.browser.model.SearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlUtilsTest {
    @Test
    fun `isLikelyUrl recognizes domains IPs and schemes`() {
        assertTrue(UrlUtils.isLikelyUrl("https://example.com"))
        assertTrue(UrlUtils.isLikelyUrl("wikipedia.org"))
        assertTrue(UrlUtils.isLikelyUrl("localhost:8080"))
        assertTrue(UrlUtils.isLikelyUrl("192.168.1.1"))
        assertFalse(UrlUtils.isLikelyUrl("weather today"))
        assertFalse(UrlUtils.isLikelyUrl("compose"))
    }

    @Test
    fun `buildNavigationUrl formats search queries and normalizes URLs`() {
        assertEquals(
            "https://example.com",
            UrlUtils.buildNavigationUrl("example.com", SearchEngine.DUCKDUCKGO)
        )
        assertEquals(
            "https://duckduckgo.com/?q=kotlin+compose",
            UrlUtils.buildNavigationUrl("kotlin compose", SearchEngine.DUCKDUCKGO)
        )
    }

    @Test
    fun `displayHost strips scheme and www prefix`() {
        assertEquals("bing.com", UrlUtils.displayHost("https://www.bing.com/search?q=weather"))
        assertEquals("github.com", UrlUtils.displayHost("https://github.com/Kairo-xy"))
    }

    @Test
    fun `adBlockEngine matches blocked hosts and subdomains`() {
        assertTrue(AdBlockEngine.isBlockedHost("doubleclick.net"))
        assertTrue(AdBlockEngine.isBlockedHost("ad.doubleclick.net"))
        assertTrue(AdBlockEngine.isBlockedHost("www.google-analytics.com"))
        assertFalse(AdBlockEngine.isBlockedHost("wikipedia.org"))
    }
}
