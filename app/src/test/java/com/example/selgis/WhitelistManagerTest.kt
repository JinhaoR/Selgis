package com.example.selgis

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WhitelistManagerTest {
    private val site = WhitelistManager("example.org,m.example.org")

    @Test fun allowsTheExactHostsWithPathsAndQueries() {
        assertTrue(site.isAllowed("https://example.org"))
        assertTrue(site.isAllowed("HTTPS://M.EXAMPLE.ORG:443/watch?v=42#t=1"))
    }

    @Test fun changingTheSiteReplacesTheOldHosts() {
        val otherSite = WhitelistManager("other.test")
        assertTrue(otherSite.isAllowed("https://other.test/"))
        assertFalse(otherSite.isAllowed("https://example.org/"))
        assertFalse(otherSite.isAllowed("https://m.example.org/"))
    }

    @Test fun rejectsUnlistedHostsAndLookalikes() {
        reject(
            "https://www.example.org",
            "https://anotherexample.org",
            "https://example.org.other.test",
            "https://other.test/?url=https://example.org",
            "https://example.org@other.test",
            "https://other.test@example.org",
            "https://example.org:8443"
        )
    }

    @Test fun rejectsNonHttpsAndExternalAppLinks() {
        reject(
            "http://example.org",
            "file://example.org",
            "content://example.org",
            "intent://example.org",
            "javascript:alert(1)",
            "data:text/html,test",
            "about:blank"
        )
    }

    @Test fun rejectsMalformedAndHostlessUrls() {
        reject("", "//example.org", "https:///example.org", "https://example.org:%", "https://")
    }

    private fun reject(vararg urls: String) {
        urls.forEach { assertFalse(it, site.isAllowed(it)) }
    }
}
