package com.ipvio.stream.desktop.platform

import com.ipvio.stream.Secrets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test

class SecretsTest {
    /** Runs on Windows only: DPAPI belongs to the system. */
    @Test fun dpapiGivesTheTextBackAndHidesIt() {
        assumeTrue(DesktopPaths.isWindows)
        val token = Secrets.encrypt("user:pässword")!!
        assertFalse(token.contains("ssword"))
        assertEquals("user:pässword", Secrets.decrypt(token))
        assertNotEquals("user:pässword", Secrets.decrypt(token.dropLast(6) + "AAAAA="))
    }

    @Test fun withoutWindowsNothingIsCalledEncrypted() {
        assumeFalse(DesktopPaths.isWindows)
        assertNull(Secrets.encrypt("x")); assertTrue(Secrets.plainFallback)
    }

    @Test fun aForeignTokenIsRefused() { assertNull(Secrets.decrypt("v1:abc")); assertNull(Secrets.decrypt("")) }
}
