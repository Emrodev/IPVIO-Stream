package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-108 (F26/F27): forced collections at most every gap (or at once near the limit); the storage estimate of a load. */
class GcGateLogicTest {
    @Test
    fun forcesACollectionAtMostEveryGap() {
        var used = 0.80; var t = 0L; var gcs = 0
        var live = 0.70
        val g = GcGate(15_000L, { used }, { t }, { gcs++; used = live })
        assertFalse(g.tight(0.75))          // collects, live heap 70 %: not tight
        assertEquals(1, gcs)
        used = 0.85; t = 5_000L
        assertFalse(g.tight(0.75))          // within the gap: no collection, the runtime collects on its own
        assertEquals(1, gcs)
        used = 0.96
        live = 0.90
        assertTrue(g.tight(0.75))           // nearly full: collects at once, really tight
        assertEquals(2, gcs)
        used = 0.80; t = 6_000L
        assertFalse(g.tight(0.75))
        g.soon()
        assertTrue(g.tight(0.75))           // after soon(): the next check collects again
        assertEquals(3, gcs)
        used = 0.50
        assertFalse(g.tight(0.75))          // below the limit: never collects
        assertEquals(3, g.forced)
    }

    @Test
    fun storageEstimateFollowsTheMeasuredList() {
        val text = 562_445_277L
        val need = CatalogModeLogic.neededBytes(text)
        // database 121 MB + keys 8 MB + episodes in storage + compressed copy, on a reload twice: well below 1 GB plus the reserve
        assertTrue(need < text + CatalogLogic.MIN_FREE_BYTES)
        assertTrue(need > text / 2 + CatalogLogic.MIN_FREE_BYTES)
        assertEquals(CatalogLogic.MIN_FREE_BYTES, CatalogModeLogic.neededBytes(0))
    }

    /** T-143: the further-playlist check uses a gate without a gap: every tight check collects once, a loose one never. */
    @Test
    fun withoutAGapEveryTightCheckCollectsOnce() {
        var used = 0.50; var gcs = 0; var live = 0.40
        val g = GcGate(0L, { used }, { 1_000L }, { gcs++; used = live })
        assertFalse(g.tight(0.6))           // below the limit: no collection
        assertEquals(0, gcs)
        used = 0.70
        assertFalse(g.tight(0.6))           // garbage only: one collection, live heap 40 %, the playlist loads
        assertEquals(1, gcs)
        used = 0.70; live = 0.65
        assertTrue(g.tight(0.6))            // same clock time, still collects; live heap 65 %: skipped
        assertEquals(2, gcs)
    }
}
