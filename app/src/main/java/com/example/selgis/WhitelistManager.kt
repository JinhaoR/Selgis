package com.example.selgis

import java.net.URI
import java.net.URISyntaxException

class WhitelistManager(allowedHosts: String) {
    private val hosts = allowedHosts.split(',').toSet()

    fun isAllowed(url: String): Boolean {
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return false
        }
        val host = uri.host ?: return false
        // Match the entire authority so credentials and other ports are rejected.
        return uri.scheme.equals("https", ignoreCase = true) &&
            (uri.rawAuthority == host || uri.rawAuthority == "$host:443") &&
            host.lowercase() in hosts
    }
}
