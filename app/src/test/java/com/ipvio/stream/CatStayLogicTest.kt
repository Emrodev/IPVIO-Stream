package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatStayLogicTest {
    private val keys = listOf("#ALL", "A", "B", "C", "#HIDDEN")
    private val group: (String) -> Boolean = { !it.startsWith("#") }

    @Test fun theNextCategoryTakesTheCursor() = assertEquals("C", CatStayLogic.neighbour(keys, "B", group))
    @Test fun fromTheLastCategoryItIsTheOneBefore() = assertEquals("B", CatStayLogic.neighbour(keys, "C", group))
    @Test fun noNeighbourNoMove() {
        assertNull(CatStayLogic.neighbour(listOf("#ALL", "A"), "A", group))
        assertNull(CatStayLogic.neighbour(keys, "Z", group))
    }
}
