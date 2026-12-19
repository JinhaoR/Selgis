package com.example.selgis

import java.net.URI
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteSetupTest {
    @Test fun generatedSettingsAllowOnlyTheLaunchHostAndItsListedSubdomains() {
        val site = WhitelistManager(BuildConfig.ALLOWED_HOSTS)
        val host = URI(BuildConfig.SITE_URL).host.lowercase()
        assertTrue(site.isAllowed(BuildConfig.SITE_URL))
        assertFalse(site.isAllowed("http://$host/"))
        assertFalse(site.isAllowed("https://$host.invalid/"))
        for (allowed in BuildConfig.ALLOWED_HOSTS.split(',')) {
            assertTrue(allowed == host || allowed.endsWith(".$host"))
            assertTrue(site.isAllowed("https://$allowed/"))
        }
    }
}
