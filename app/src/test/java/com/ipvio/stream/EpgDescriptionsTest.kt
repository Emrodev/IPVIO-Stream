package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EpgDescriptionsTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun longUnicodeDescriptionsAreReadWithoutThePreviewLimit() {
        val description = "Pełny opis audycji zawiera również polskie znaki. ".repeat(24) + "Koniec opisu."
        val other = "Drugi opis."
        EpgDescriptions.create(temp.root)!!.use { cache ->
            val first = cache.write(description)!!
            val second = cache.write(other)!!
            assertNull(first.read())
            cache.publish()
            assertEquals(description, first.read())
            assertEquals(other, second.read())
        }
    }

    @Test fun aLargeEntryDoesNotPreventLaterDescriptionsFromBeingSaved() {
        EpgDescriptions.create(temp.root)!!.use { cache ->
            assertNull(cache.write("ą".repeat(40_000)))
            val entry = cache.write("Opis po pominiętym wpisie.")!!
            cache.publish()
            assertEquals("Opis po pominiętym wpisie.", entry.read())
        }
    }
}
