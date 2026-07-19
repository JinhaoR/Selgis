package com.example.selgis

import org.junit.Test
import org.junit.Assert.*

class BlocklistManagerTest {

    @Test fun blocksExactDomain() {
        assertTrue(BlocklistManager.isBlocked("doubleclick.net"))
    }

    @Test fun blocksSubdomain() {
        assertTrue(BlocklistManager.isBlocked("ads.doubleclick.net"))
    }

    @Test fun blocksDeepSubdomain() {
        assertTrue(BlocklistManager.isBlocked("a.b.c.doubleclick.net"))
    }

    @Test fun allowsCleanDomain() {
        assertFalse(BlocklistManager.isBlocked("example.com"))
    }

    @Test fun caseInsensitive() {
        assertTrue(BlocklistManager.isBlocked("ADS.DOUBLECLICK.NET"))
    }

    @Test fun doesNotOverblockLookalike() {
        // "notdoubleclick.net" should NOT be blocked —
        // it's a different domain that merely ends in the same text
        assertFalse(BlocklistManager.isBlocked("notdoubleclick.net"))
    }
}