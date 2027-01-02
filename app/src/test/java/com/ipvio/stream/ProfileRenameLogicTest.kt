package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-783: what "Rename" of a profile stores. */
class ProfileRenameLogicTest {
    @Test fun aDefaultNameLeftAsShownStaysTheDefault() {
        assertEquals(Profiles.defaultName(0), Profiles.typedName(0, "Main profile", "Main profile"))
        assertEquals(Profiles.defaultName(1), Profiles.typedName(1, " Profile 2 ", "Profile 2"))
    }

    @Test fun aTypedNameIsKept() {
        assertEquals("Sam", Profiles.typedName(0, "Sam", "Main profile"))
        assertEquals("", Profiles.typedName(1, "", "Profile 2"))
    }
}
