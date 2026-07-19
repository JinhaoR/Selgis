package com.example.selgis

object WhitelistManager {
    private val whitelist = listOf("example.com", "example.org")

    fun isAllowed(host: String): Boolean =
        whitelist.any { host == it || host.endsWith(".$it") }
}