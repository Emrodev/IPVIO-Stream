package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Portuguese in online subtitle search: Portugal and Brazil are separate codes at both services. Synthetic data, no network. */
class SubSearchPortugueseTest {
    private val movie = SubSearchLogic.Query("The King's Speech", 2010, 0, 0, 0, listOf("pt", "en"))

    @Test
    fun subDlPortugueseAlsoAsksForBrazilian() {
        assertEquals("PT,BR_PT,EN", SubSearchLogic.sdLanguages(listOf("pt", "en")))
        assertTrue(SubSearchLogic.sdSearchUrl(movie, "subdl_key").endsWith("&languages=PT%2CBR_PT%2CEN&subs_per_page=30"))
    }

    @Test
    fun subDlOtherLanguagesUnchanged() {
        assertEquals("DE,EN", SubSearchLogic.sdLanguages(listOf("de", "en")))
        assertEquals("ES", SubSearchLogic.sdLanguages(listOf("es")))
    }

    @Test
    fun openSubtitlesPortugueseAsksForPortugalAndBrazil() {
        assertEquals("pt-pt,pt-br,en", SubSearchLogic.osLanguages(listOf("pt", "en")))
        assertTrue(SubSearchLogic.osSearchUrl(movie).contains("languages=pt-pt%2Cpt-br%2Cen"))
    }

    @Test
    fun openSubtitlesOtherLanguagesUnchanged() {
        assertEquals("de,en", SubSearchLogic.osLanguages(listOf("de", "en")))
    }

    @Test
    fun brazilianSubDlCodeStillReadsAsPortuguese() {
        val s = org.json.JSONObject("""{"language":"BR_PT","lang":"brazillian portuguese"}""")
        assertEquals("pt", SubSearchLogic.sdLang(s))
    }
}
