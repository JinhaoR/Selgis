package com.example.selgis

object BlocklistManager {
    // Small starter list to prove the mechanism.
    // We'll swap this for a real hosts-format list later.
    private val blocklist = hashSetOf(
        "doubleclick.net",
        "googlesyndication.com",
        "google-analytics.com"
    )

    fun isBlocked(host: String): Boolean {
        var h = host.lowercase()
        // Walk up the domain: ads.doubleclick.net → doubleclick.net → net
        while (true) {
            if (blocklist.contains(h)) return true
            val dot = h.indexOf('.')
            if (dot == -1) return false
            h = h.substring(dot + 1)
        }
    }
}