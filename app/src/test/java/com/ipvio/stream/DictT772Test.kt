package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-772: donation text. */
class DictT772Test {
    private val rows = DictT772.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(SUPPORT_HEADING, SUPPORT_INTRO, SUPPORT_HELPS, SUPPORT_FREE, SUPPORT_THANKS), rows.map { it[0] })

    /** The English column is the wording the maintainer asked for, without Markdown. */
    @Test fun theEnglishTextIsTheWordingOfTheMaintainer() = assertEquals(
        listOf(
            "Support the project",
            "Hey! I'm building IPVIO Stream as an independent \"developer/vibe coder\", and if you enjoy using the app and would like to support its development, I'd really appreciate it.",
            "Every contribution helps me spend more time improving the app, fixing bugs and adding new features.",
            "IPVIO Stream will always remain free, ad-free and open source. Donations are completely voluntary and will never unlock extra features or affect how you use the app.",
            "Thanks for being part of the project! ❤️"
        ),
        rows.map { it[1] }
    )

    @Test fun theLinksAreUnchanged() {
        assertEquals("https://ko-fi.com/ipviodev", Donate.KOFI_URL)
        assertEquals("https://www.paypal.com/ncp/payment/EUSU4WAGRJNXY", Donate.URL)
    }
}
