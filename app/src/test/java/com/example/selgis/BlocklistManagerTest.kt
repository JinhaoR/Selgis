package com.example.selgis

import org.junit.Test
import org.junit.Assert.*

class BlocklistManagerTest {

    private val sampleHosts = """
        # Title: sample hosts
        # a comment line
        
        127.0.0.1 localhost
        0.0.0.0 0.0.0.0
        0.0.0.0 ads.example.com
        0.0.0.0 tracker.example.net
        0.0.0.0 DOUBLECLICK.NET
    """.trimIndent()

    private fun loadSample() {
        BlocklistManager.load(BlocklistManager.parseHosts(sampleHosts.lineSequence()))
    }

    @Test fun parsesRealDomains() {
        val set = BlocklistManager.parseHosts(sampleHosts.lineSequence())
        assertTrue(set.contains("ads.example.com"))
        assertTrue(set.contains("tracker.example.net"))
    }

    @Test fun skipsCommentsAndLocalhost() {
        val set = BlocklistManager.parseHosts(sampleHosts.lineSequence())
        assertFalse(set.contains("localhost"))
        assertFalse(set.contains("0.0.0.0"))
    }

    @Test fun lowercasesDomains() {
        val set = BlocklistManager.parseHosts(sampleHosts.lineSequence())
        assertTrue(set.contains("doubleclick.net"))  // was DOUBLECLICK.NET
    }

    @Test fun blocksParsedSubdomain() {
        loadSample()
        assertTrue(BlocklistManager.isBlocked("sub.ads.example.com"))
    }

    @Test fun allowsCleanDomain() {
        loadSample()
        assertFalse(BlocklistManager.isBlocked("example.org"))
    }
}