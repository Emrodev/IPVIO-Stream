package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-765: the search inside a Movies or Series list. */
class BrowseSearchLogicTest {
    private fun found(query: String, title: String) = BrowseSearchLogic.matcher(query)!!.invoke(title)

    @Test fun blankAndSignsOnlyKeepEveryTitle() {
        assertNull(BrowseSearchLogic.matcher(""))
        assertNull(BrowseSearchLogic.matcher("   "))
        assertNull(BrowseSearchLogic.matcher("!?"))
    }

    @Test fun caseAccentsAndPunctuationDoNotMatter() {
        assertTrue(found("amelie", "Amélie (2001)"))
        assertTrue(found("spider man", "Spider-Man: Homecoming"))
        assertTrue(found("spiderman", "Spider-Man: Homecoming"))
        assertTrue(found("tom & jerry", "Tom and Jerry"))
    }

    @Test fun everyWordMustBeInTheTitle() {
        assertTrue(found("rings lord", "The Lord of the Rings"))
        assertFalse(found("lord flies", "The Lord of the Rings"))
    }

    @Test fun aSearchNeedsTheDatabasePass() {
        fun want(search: Boolean) = BrowseDbLogic.Want(0, false, false, false, false, false, false, false, false, false, false, false, false, false, search = search)
        assertFalse(BrowseDbLogic.needsPass(want(false)))
        assertTrue(BrowseDbLogic.needsPass(want(true)))
        assertTrue(BrowseDbLogic.oldPathReason(want(true)) == "search")
        assertNull(BrowseDbLogic.dbModeReason(want(true)))
    }
}
