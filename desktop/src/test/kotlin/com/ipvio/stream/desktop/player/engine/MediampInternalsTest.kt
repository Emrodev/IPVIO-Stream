package com.ipvio.stream.desktop.player.engine

import org.junit.Assert.assertNotNull
import org.junit.Test

class MediampInternalsTest {
    /** Loading the object looks up every method. It fails when a new MediaMP version renames one of them. */
    @Test
    fun theMethodsOfMediampExist() {
        assertNotNull(Class.forName("com.ipvio.stream.desktop.player.engine.MediampInternals"))
    }
}
