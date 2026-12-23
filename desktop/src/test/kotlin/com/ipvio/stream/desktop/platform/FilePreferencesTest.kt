package com.ipvio.stream.desktop.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The settings stores behave like Android's: types, order of clear and put, apply and commit, broken files. */
class FilePreferencesTest {
    @get:Rule val dir = TemporaryFolder()
    private val file get() = File(dir.root, "ipvio_test.json")

    @Test fun everyTypeSurvivesARestart() {
        FilePreferences(file).edit().putString("s", "ä \"x\"\n").putInt("i", 7).putLong("l", 7L).putFloat("f", 1.5f).putBoolean("b", true)
            .putStringSet("t", setOf("a", "b")).commit()
        val p = FilePreferences(file)
        assertEquals("ä \"x\"\n", p.getString("s", null))
        assertEquals(7, p.getInt("i", 0)); assertEquals(7L, p.getLong("l", 0)); assertEquals(1.5f, p.getFloat("f", 0f)); assertTrue(p.getBoolean("b", false))
        assertEquals(setOf("a", "b"), p.getStringSet("t", null))
        assertEquals(setOf("s", "i", "l", "f", "b", "t"), p.all.keys)
    }

    @Test fun aWrongTypeFailsAsOnAndroid() {
        val p = FilePreferences(file); p.edit().putInt("i", 1).commit()
        assertTrue(runCatching { p.getString("i", null) }.exceptionOrNull() is ClassCastException)
    }

    @Test fun clearRunsBeforeThePutsOfTheSameEdit() {
        val p = FilePreferences(file); p.edit().putInt("old", 1).commit()
        p.edit().putInt("new", 2).clear().commit()
        assertFalse(p.contains("old")); assertEquals(2, p.getInt("new", 0))
    }

    @Test fun nullRemoves() {
        val p = FilePreferences(file); p.edit().putString("a", "x").commit(); p.edit().putString("a", null).commit()
        assertNull(p.getString("a", null)); assertFalse(FilePreferences(file).contains("a"))
    }

    @Test fun applyIsVisibleAtOnceAndWrittenSoon() {
        val p = FilePreferences(file)
        repeat(200) { p.edit().putInt("n", it).apply() }
        assertEquals(199, p.getInt("n", 0))
        assertTrue(FilePreferences.flush())
        assertEquals(199, FilePreferences(file).getInt("n", 0))
    }

    @Test fun aSetHandedOutIsACopy() {
        val p = FilePreferences(file); p.edit().putStringSet("t", setOf("a")).commit()
        p.getStringSet("t", null)!!.add("b")
        assertEquals(setOf("a"), p.getStringSet("t", null))
    }

    @Test fun aDamagedFileIsKeptAndTheStoreStartsEmpty() {
        file.writeText("{\"broken")
        val p = FilePreferences(file)
        assertTrue(p.all.isEmpty())
        assertEquals("{\"broken", File(file.path + ".damaged").readText())
        p.edit().putInt("a", 1).commit()
        assertEquals(1, FilePreferences(file).getInt("a", 0))
    }

    @Test fun aLeftOverTempFileDoesNotMatter() {
        FilePreferences(file).edit().putInt("a", 1).commit()
        File(file.path + ".tmp").writeText("{half")   // the app was ended while it wrote
        assertEquals(1, FilePreferences(file).getInt("a", 0))
        assertTrue(FilePreferences(file).edit().putInt("a", 2).commit())
        assertEquals(2, FilePreferences(file).getInt("a", 0))
    }
}
