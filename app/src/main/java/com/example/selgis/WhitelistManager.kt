package com.example.selgis

object WhitelistManager {
    private val whitelist = listOf("example.com", "iana.org", "youtube.com")

    fun isAllowed(host: String): Boolean {
        val h = host.lowercase()
        return whitelist.any { h == it || h.endsWith(".$it") }
    }
}