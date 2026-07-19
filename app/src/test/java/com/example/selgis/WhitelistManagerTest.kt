package com.example.selgis

import org.junit.Test

import org.junit.Assert.*

// app/src/test/java/com/example/selgis/WhitelistManagerTest.kt
class WhitelistManagerTest {
    @Test fun allowsSubdomains() {
        assertTrue(WhitelistManager.isAllowed("cdn.example.com"))
    }
    @Test fun blocksLookalikes() {
        assertFalse(WhitelistManager.isAllowed("example.com.evil.net"))
    }
    @Test fun blocksUnrelated() {
        assertFalse(WhitelistManager.isAllowed("google.com"))
    }
    @Test fun blocksEmptyHost() {
        assertFalse(WhitelistManager.isAllowed(""))
    }
    @Test fun caseSensitivity() {
        assertTrue(WhitelistManager.isAllowed("EXAMPLE.COM"))
    }
}