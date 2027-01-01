package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class GuideStartLogicTest {
    private class Cat(val key: String?, val group: Boolean, val ids: List<String>)

    private val cats = listOf(
        Cat(null, false, listOf("1")), Cat(LIVE_ALL, false, listOf("1", "2")), Cat(FAV_CAT, false, listOf("2")),
        Cat("News", true, listOf("1")), Cat("Sport", true, listOf("2"))
    )
    private fun start(wanted: String?, id: String) =
        GuideStartLogic.start(cats, wanted, { it.key }, { it.group }, { id in it.ids })

    @Test fun opensOnTheCategoryOfThePlayingChannel() = assertEquals(4, start("Sport", "2"))
    @Test fun opensOnFavoritesWhenStartedThere() = assertEquals(2, start(FAV_CAT, "2"))
    @Test fun aCategoryWithoutTheChannelGivesWayToItsGroup() = assertEquals(3, start("Sport", "1"))
    @Test fun noCategoryForTheChannelKeepsTheFirst() = assertEquals(0, start("Gone", "9"))
}
