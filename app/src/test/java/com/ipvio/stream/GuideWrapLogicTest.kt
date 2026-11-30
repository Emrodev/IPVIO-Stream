package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuideWrapLogicTest {

    @Test fun preloadVisitsOnlyTheNearbyRowsInDistanceOrder() {
        assertEquals(listOf(500, 499, 501, 498, 502), guideNearbyIndices(100_000, 500, 5).toList())
        assertEquals(listOf(7, 6, 5, 4), guideNearbyIndices(8, 7, 4).toList())
        assertEquals(emptyList<Int>(), guideNearbyIndices(0, 0, 80).toList())
    }

    @Test
    fun guideRestoresGroupAndChannelByKeyAfterReordering() {
        val position = GuidePosition("provider:Sports", "ch:final")
        val groups = listOf(GuidePosition.ALL, "favorites", "provider:Sports")
        val channels = listOf("ch:other", "ch:final", "ch:third")
        assertEquals(2, guideIndex(groups, position.categoryKey) { it })
        assertEquals(1, guideIndex(channels, position.channelId) { it })
        assertEquals(0, guideIndex(groups.dropLast(1), position.categoryKey) { it })
        assertEquals(0, guideIndex(channels.filterNot { it == position.channelId }, position.channelId) { it })
    }

    @Test
    fun upOnFirstRowWrapsToLast() {
        assertEquals(9, GuideWrapLogic.wrapTarget(focused = 0, size = 10, down = false))
    }

    @Test
    fun downOnLastRowWrapsToFirst() {
        assertEquals(0, GuideWrapLogic.wrapTarget(focused = 9, size = 10, down = true))
    }

    @Test
    fun middleRowsKeepNormalMovement() {
        assertNull(GuideWrapLogic.wrapTarget(focused = 4, size = 10, down = true))
        assertNull(GuideWrapLogic.wrapTarget(focused = 4, size = 10, down = false))
    }

    @Test
    fun upOnLastAndDownOnFirstDoNotWrap() {
        assertNull(GuideWrapLogic.wrapTarget(focused = 9, size = 10, down = false))
        assertNull(GuideWrapLogic.wrapTarget(focused = 0, size = 10, down = true))
    }

    @Test
    fun singleOrEmptyListDoesNotWrap() {
        assertNull(GuideWrapLogic.wrapTarget(focused = 0, size = 1, down = false))
        assertNull(GuideWrapLogic.wrapTarget(focused = 0, size = 1, down = true))
        assertNull(GuideWrapLogic.wrapTarget(focused = 0, size = 0, down = true))
    }

    @Test
    fun unknownFocusDoesNotWrap() {
        assertNull(GuideWrapLogic.wrapTarget(focused = -1, size = 10, down = true))
        assertNull(GuideWrapLogic.wrapTarget(focused = 10, size = 10, down = true))
    }
}
