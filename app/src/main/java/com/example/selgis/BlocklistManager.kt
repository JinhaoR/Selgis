package com.example.selgis

object BlocklistManager {

    // Now populated from the hosts file at startup instead of hardcoded.
    private var blocklist: HashSet<String> = hashSetOf()

    /**
     * Parses hosts-file text into a set of blocked domains.
     * Pure function — no Android dependencies — so it's unit-testable.
     */
    fun parseHosts(lines: Sequence<String>): HashSet<String> {
        val result = HashSet<String>()
        val skip = setOf("localhost", "localhost.localdomain", "local",
            "broadcasthost", "0.0.0.0")
        for (raw in lines) {
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) continue

            // Split on whitespace: "0.0.0.0 ads.example.com" → ["0.0.0.0", "ads.example.com"]
            val parts = line.split(Regex("\\s+"))
            if (parts.size < 2) continue

            val domain = parts[1].lowercase()
            if (domain in skip) continue
            if (domain.startsWith("::")) continue  // IPv6 junk lines

            result.add(domain)
        }
        return result
    }

    /** Load the parsed set into the active blocklist. */
    fun load(domains: HashSet<String>) {
        blocklist = domains
    }

    fun isBlocked(host: String): Boolean {
        var h = host.lowercase()
        while (true) {
            if (blocklist.contains(h)) return true
            val dot = h.indexOf('.')
            if (dot == -1) return false
            h = h.substring(dot + 1)
        }
    }
}