package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-749: texts of the choice "Sports Hub view". */
class DictT749Test {
    private val rows = DictT749.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(SPORT_LOOK, SPORT_LOOK_HINT), rows.map { it[0] }.take(2))

    @Test fun oneNamePerView() = assertEquals(SportHubLogic.Look.entries.size, SPORT_LOOKS.size)
}
