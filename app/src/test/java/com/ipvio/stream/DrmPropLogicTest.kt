package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-241 (#347): KODIPROP DRM lines and EXTVLCOPT header lines. Pure, no Android. */
class DrmPropLogicTest {

    private val kid = "e4cce7421f2843fe94915343372ba185"
    private val key = "a55effc1eb5ccf1af1c4f09abbb1cd39"

    @Test
    fun issueExample_newDrmProperty() {
        val line = "#KODIPROP:inputstream.adaptive.drm={\"org.w3.clearkey\":{\"license\":{\"keyids\":{\"$kid\":\"$key\"}}}}"
        val s = DrmPropLogic.fromLines(listOf(line))!!
        assertEquals(DrmPropLogic.CLEARKEY, s.keySystem)
        assertEquals(mapOf(kid to key), s.keyIds)
        assertNull(s.licenseUrl)
        assertTrue(s.hasInlineKeys)
    }

    @Test
    fun issueExample_legacyProperty() {
        val s = DrmPropLogic.fromLines(listOf("#KODIPROP:inputstream.adaptive.drm_legacy=org.w3.clearkey|$kid:$key"))!!
        assertEquals(DrmPropLogic.CLEARKEY, s.keySystem)
        assertEquals(mapOf(kid to key), s.keyIds)
    }

    @Test
    fun newPropertyWinsOverLegacy() {
        val s = DrmPropLogic.fromLines(listOf(
            "#KODIPROP:inputstream.adaptive.drm_legacy=com.widevine.alpha|https://old.example/lic",
            "#KODIPROP:inputstream.adaptive.drm={\"com.widevine.alpha\":{\"license\":{\"server_url\":\"https://new.example/lic\"}}}"
        ))!!
        assertEquals("https://new.example/lic", s.licenseUrl)
    }

    @Test
    fun legacyWidevineWithUrlAndHeaders() {
        val s = DrmPropLogic.parseLegacy("com.widevine.alpha|https://lic.example/req|User-Agent=Mozilla%2F5.0+Test&X-Id=7")!!
        assertEquals("https://lic.example/req", s.licenseUrl)
        assertEquals(mapOf("User-Agent" to "Mozilla/5.0 Test", "X-Id" to "7"), s.headers)
    }

    @Test
    fun legacyWidevineWithoutLicenseUrlIsRejected() {
        assertNull(DrmPropLogic.parseLegacy("com.widevine.alpha"))
    }

    @Test
    fun legacyClearKeyWithoutKeysIsAllowed() {
        val s = DrmPropLogic.parseLegacy("org.w3.clearkey")!!
        assertFalse(s.hasInlineKeys)
        assertNull(s.licenseUrl)
    }

    @Test
    fun legacyClearKeyLicenseUrlAndDataUri() {
        assertEquals("https://k.example/l", DrmPropLogic.parseLegacy("org.w3.clearkey|https://k.example/l")!!.licenseUrl)
        val d = "data:application/json;base64,e30="
        assertEquals(d, DrmPropLogic.parseLegacy("org.w3.clearkey|$d")!!.licenseUrl)
    }

    @Test
    fun unsupportedKeySystemsAreSkipped() {
        assertNull(DrmPropLogic.parseLegacy("com.microsoft.playready|https://x.example/l"))
        assertNull(DrmPropLogic.parseJson("{\"com.microsoft.playready\":{\"license\":{\"server_url\":\"https://x.example/l\"}}}"))
    }

    @Test
    fun jsonPriorityPicksLowestNumber() {
        val s = DrmPropLogic.parseJson(
            "{\"org.w3.clearkey\":{\"priority\":2,\"license\":{\"keyids\":{\"$kid\":\"$key\"}}}," +
                "\"com.widevine.alpha\":{\"priority\":1,\"license\":{\"server_url\":\"https://w.example/l\"}}}"
        )!!
        assertEquals(DrmPropLogic.WIDEVINE, s.keySystem)
    }

    @Test
    fun jsonReadsRequestHeaders() {
        val s = DrmPropLogic.parseJson("{\"com.widevine.alpha\":{\"license\":{\"server_url\":\"https://w.example/l\",\"req_headers\":\"Origin=https%3A%2F%2Fo.example\"}}}")!!
        assertEquals(mapOf("Origin" to "https://o.example"), s.headers)
    }

    @Test
    fun invalidInputGivesNull() {
        assertNull(DrmPropLogic.parseJson("not json"))
        assertNull(DrmPropLogic.parseJson(""))
        assertNull(DrmPropLogic.fromLines(listOf("#EXTINF:-1,Name", "http://x/y.mpd")))
    }

    @Test
    fun badKeyPairsAreDropped() {
        assertEquals(emptyMap<String, String>(), DrmPropLogic.parseKeyPairs("zz:yy,1234:5678"))
        assertEquals(mapOf(kid to key), DrmPropLogic.parseKeyPairs("$kid:$key, short:bad"))
    }

    @Test
    fun keyCountIsLimited() {
        val many = (0 until 40).joinToString(",") { "%032x:%032x".format(it, it) }
        assertEquals(DrmPropLogic.MAX_KEYS, DrmPropLogic.parseKeyPairs(many).size)
    }

    @Test
    fun headerNamesAndValuesAreChecked() {
        assertEquals(mapOf("X-A" to "b"), DrmPropLogic.parseHeaders("X-A=b&bad name=c&=d&X-B=1%0D%0A2"))
    }

    @Test
    fun vlcHeaderLines() {
        assertEquals("User-Agent" to "Mozilla/5.0 (X11)", DrmPropLogic.vlcHeader("#EXTVLCOPT:http-user-agent=\"Mozilla/5.0 (X11)\""))
        assertEquals("Origin" to "https://opto.sic.pt/", DrmPropLogic.vlcHeader("#EXTVLCOPT:http-origin=https://opto.sic.pt/"))
        assertEquals("Referer" to "https://opto.sic.pt/", DrmPropLogic.vlcHeader("#EXTVLCOPT:http-referrer=https://opto.sic.pt/"))
        assertNull(DrmPropLogic.vlcHeader("#EXTVLCOPT:network-caching=1000"))
        assertNull(DrmPropLogic.vlcHeader("#EXTINF:-1,x"))
    }

    @Test
    fun oversizedLineIsIgnored() {
        assertNull(DrmPropLogic.kodiProp("#KODIPROP:inputstream.adaptive.drm=" + "x".repeat(DrmPropLogic.MAX_LINE)))
    }

    @Test
    fun clearKeyLicenseJson() {
        // KID 00..0f and key 00 11 22 .. ff from the guideline's example
        val json = DrmPropLogic.clearKeyLicense(mapOf("000102030405060708090a0b0c0d0e0f" to "00112233445566778899aabbccddeeff"))
        assertEquals(
            "{\"keys\":[{\"kty\":\"oct\",\"k\":\"ABEiM0RVZneImaq7zN3u_w\",\"kid\":\"AAECAwQFBgcICQoLDA0ODw\"}],\"type\":\"temporary\"}", json
        )
        assertNull(DrmPropLogic.clearKeyLicense(emptyMap()))
    }

    @Test
    fun base64UrlHandlesAllRemainders() {
        assertEquals("", DrmPropLogic.base64Url(byteArrayOf()))
        assertEquals("Zg", DrmPropLogic.base64Url("f".toByteArray()))
        assertEquals("Zm8", DrmPropLogic.base64Url("fo".toByteArray()))
        assertEquals("Zm9v", DrmPropLogic.base64Url("foo".toByteArray()))
        assertEquals("_-8", DrmPropLogic.base64Url(byteArrayOf(0xFF.toByte(), 0xEF.toByte())))
    }
}
