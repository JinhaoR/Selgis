package com.example.selgis

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherTest {
    @Test fun installedAppHasSiteIdentity() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(BuildConfig.APPLICATION_ID, app.packageName)
        assertTrue(app.applicationInfo.loadLabel(app.packageManager).isNotBlank())
        assertNotEquals(0, app.applicationInfo.icon)
        assertNotNull(app.applicationInfo.loadIcon(app.packageManager))
    }
}
