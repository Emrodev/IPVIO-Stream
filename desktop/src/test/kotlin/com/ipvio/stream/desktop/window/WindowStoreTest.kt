package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class WindowStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun savesAndLoads() {
        val file = File(tmp.root, "new/window.properties")
        val memory = WindowMemory(fullScreen = false, maximized = true, bounds = WindowBounds(-5, 7, 900, 600))
        assertTrue(WindowStore(file).save(memory))
        assertEquals(memory, WindowStore(file).load())
        assertFalse(File(file.path + ".tmp").exists())
    }

    @Test fun aMissingOrDamagedFileGivesTheDefaults() {
        val file = tmp.newFile("window.properties")
        assertEquals(WindowMemory(), WindowStore(File(tmp.root, "none")).load())
        file.writeText("bounds=1,2,x,4\nfull_screen=false\n")
        assertEquals(WindowMemory(fullScreen = false), WindowStore(file).load())
        file.writeText("bounds=\\uZZZZ")
        assertEquals(WindowMemory(), WindowStore(file).load())
    }
}
