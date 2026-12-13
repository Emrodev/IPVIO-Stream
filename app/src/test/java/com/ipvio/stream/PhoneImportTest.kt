package com.ipvio.stream

import org.junit.Assert.*
import org.junit.Test
import java.net.Socket

class PhoneImportTest {
    @Test fun formWirdZerlegtUndDekodiert() {
        val f = PhoneImportLogic.parseForm("code=1234&url=http%3A%2F%2Fa.tld%2Fx.m3u%3Fu%3D1%26p%3D2")
        assertEquals("1234", f["code"])
        assertEquals("http://a.tld/x.m3u?u=1&p=2", f["url"])
    }

    @Test fun codeHasSixDigits() {
        repeat(50) { assertEquals(6, PhoneImportLogic.newCode(java.util.Random(it.toLong())).length) }
    }

    @Test fun pairingLocksAfterFiveWrongCodes() {
        val server = PhoneImport().apply { api = { _, _ -> "{}" } }
        assertTrue(server.start())
        try {
            repeat(5) {
                assertTrue(rawRequest(server.port, "GET /api/state?code=x", byteArrayOf()).startsWith("HTTP/1.1 403"))
            }
            assertTrue(rawRequest(server.port, "GET /api/state?code=${server.code}", byteArrayOf()).startsWith("HTTP/1.1 429"))
        } finally { server.stop() }
    }

    @Test fun encryptedSetupServerRejectsPlaintextAndAcceptsAnAuthenticatedFile() {
        val encode = java.util.Base64.getEncoder()::encodeToString
        val decode: (String) -> ByteArray = java.util.Base64.getDecoder()::decode
        val password = "test transfer password"
        val url = "https://example.invalid/list.m3u?password=placeholder"
        val encrypted = EncryptedPlaylistSetup.seal(url, password, encode)!!
        var received: String? = null
        val server = PhoneImport(encryptedPlaylistOnly = true)
        server.onEncryptedSetup = {
            received = EncryptedPlaylistSetup.open(it, password, decode)
            received != null
        }
        assertTrue(server.start())
        try {
            val page = rawRequest(server.port, "GET /", ByteArray(0))
            assertTrue(page.contains("Upload encrypted setup file"))
            assertFalse(page.contains("action=\"/send\""))
            assertTrue(rawRequest(server.port, "POST /send", "code=${server.code}&url=https://example.invalid".toByteArray()).startsWith("HTTP/1.1 403"))
            assertTrue(rawRequest(server.port, "POST /setup?code=${server.code}", url.toByteArray()).startsWith("HTTP/1.1 400"))
            assertNull(received)
            assertTrue(rawRequest(server.port, "POST /setup?code=${server.code}", encrypted.toByteArray()).startsWith("HTTP/1.1 200"))
            assertEquals(url, received)
        } finally { server.stop() }
    }

    @Test fun crossOriginBrowserRequestsCannotUseOrLockThePairingCode() {
        var received = 0
        val server = PhoneImport().apply { onList = { _, _ -> received++ } }
        server.api = { _, _ -> "{}" }
        assertTrue(server.start())
        try {
            val invalid = "POST /listimport?code=wrong"
            val valid = "POST /listimport?code=${server.code}"
            val file = "test".toByteArray()
            repeat(5) {
                val blocked = rawRequest(server.port, invalid, file, headers = "Origin: http://other\r\n")
                assertTrue(blocked.startsWith("HTTP/1.1 403"))
            }
            assertTrue(rawRequest(server.port, valid, file, headers = "Origin: null\r\n").startsWith("HTTP/1.1 403"))
            assertTrue(rawRequest(server.port, "GET /api/state?code=${server.code}", byteArrayOf(),
                headers = "Sec-Fetch-Site: same-site\r\n").startsWith("HTTP/1.1 403"))
            assertEquals(0, received)
            val page = rawRequest(server.port, "GET /", byteArrayOf(), headers = "Sec-Fetch-Site: cross-site\r\n")
            assertTrue(page.startsWith("HTTP/1.1 200"))
            assertTrue(page.contains("Referrer-Policy: same-origin"))
            assertTrue(rawRequest(server.port, valid, file,
                headers = "Origin: http://x\r\nSec-Fetch-Site: same-origin\r\n").startsWith("HTTP/1.1 200"))
            assertEquals(1, received)
        } finally { server.stop() }
    }

    /** Sends one request and returns the raw response; [declaredLength] overrides Content-Length (to test limits without sending the data). */
    private fun rawRequest(port: Int, requestLine: String, body: ByteArray, declaredLength: Long = body.size.toLong(), headers: String = ""): String {
        Socket("127.0.0.1", port).use { s ->
            s.getOutputStream().write(("$requestLine HTTP/1.1\r\nHost: x\r\nContent-Length: $declaredLength\r\n$headers\r\n").toByteArray() + body)
            s.getOutputStream().flush()
            return s.getInputStream().readBytes().toString(Charsets.UTF_8)
        }
    }

    /** Server like the phone search: [PhoneImport.api] is set, which must not bypass the code any more. */
    private fun listServer(received: MutableList<Pair<String, ByteArray>>): PhoneImport {
        val pi = PhoneImport()
        pi.onList = { name, bytes -> received.add(name to bytes) }
        pi.api = { _, _ -> null }
        return pi
    }

    @Test fun listImportWithoutCodeIsRejectedEvenWhenPhoneSearchIsActive() {
        val received = mutableListOf<Pair<String, ByteArray>>()
        val pi = listServer(received)
        assertTrue(pi.start())
        try {
            assertTrue(rawRequest(pi.port, "POST /listimport?name=a.csv", "Name,Year\nX,2000".toByteArray()).startsWith("HTTP/1.1 403"))
            assertTrue(rawRequest(pi.port, "POST /listimport?name=a.csv&code=0000x", "Name,Year\nX,2000".toByteArray()).startsWith("HTTP/1.1 403"))
            assertTrue(received.isEmpty())
        } finally { pi.stop() }
    }

    @Test fun listImportWithCodeDeliversExactlyTheSentBytes() {
        val received = mutableListOf<Pair<String, ByteArray>>()
        val pi = listServer(received)
        assertTrue(pi.start())
        try {
            // larger than one read chunk (64 KiB) so that the chunked reading is covered
            val data = ByteArray(200_000) { (it % 251).toByte() }
            assertTrue(rawRequest(pi.port, "POST /listimport?name=w.csv&code=${pi.code}", data).startsWith("HTTP/1.1 200"))
            assertEquals(1, received.size)
            assertEquals("w.csv", received[0].first)
            assertArrayEquals(data, received[0].second)
        } finally { pi.stop() }
    }

    @Test fun listImportRejectsTooLargeUploadWithoutReadingIt() {
        val received = mutableListOf<Pair<String, ByteArray>>()
        val pi = listServer(received)
        assertTrue(pi.start())
        try {
            val r = rawRequest(pi.port, "POST /listimport?name=big.json&code=${pi.code}", ByteArray(0), PhoneImport.MAX_LIST_UPLOAD + 1)
            assertTrue(r.startsWith("HTTP/1.1 413"))
            assertTrue(received.isEmpty())
        } finally { pi.stop() }
    }

    @Test fun listImportRejectsEmptyBody() {
        val received = mutableListOf<Pair<String, ByteArray>>()
        val pi = listServer(received)
        assertTrue(pi.start())
        try {
            assertTrue(rawRequest(pi.port, "POST /listimport?name=e.csv&code=${pi.code}", ByteArray(0)).startsWith("HTTP/1.1 400"))
            assertTrue(received.isEmpty())
        } finally { pi.stop() }
    }

    @Test fun handySeiteInDerSpracheDesHandys() {
        assertEquals(0, PhoneImportLogic.langIndex("de-AT,de;q=0.9,en;q=0.8"))
        assertEquals(2, PhoneImportLogic.langIndex("tr-TR,tr;q=0.9"))
        assertEquals(5, PhoneImportLogic.langIndex("sr-Latn-RS"))
        assertEquals(9, PhoneImportLogic.langIndex("ja-JP,nl;q=0.5"))
        assertEquals(1, PhoneImportLogic.langIndex(""))
        I18nCore.load(DictA, DictB, DictC, DictD, DictE, DictF, DictG, DictH, DictI)
        assertTrue(PhoneImportLogic.message(7, "ok").contains("Envoyé"))
    }

    @Test fun vpnSectionOnlyWhenTheTvOffersIt() {
        assertFalse(PhoneImportLogic.page(1).contains("id=\"vf\""))
        val withVpn = PhoneImportLogic.page(1, PhoneImportLogic.Features(vpn = true))
        assertTrue(withVpn.contains("id=\"vf\""))
        assertTrue(withVpn.contains("fetch('/vpn?code="))
        assertTrue(withVpn.contains("ipvio-vpn.json"))
        assertTrue(withVpn.contains("JSON.parse(await f.text())"))
        assertFalse(withVpn.contains("name=\"pass\""))
        assertFalse(withVpn.contains("accept=\".conf"))
    }

    @Test fun uploadScriptsAreClosed() {
        // A missing closing brace left the upload functions undefined: tapping "Upload" did nothing (playlist file, list, VPN)
        val page = PhoneImportLogic.page(1, PhoneImportLogic.Features(list = true)) +
            PhoneImportLogic.page(1, PhoneImportLogic.Features(vpn = true))
        val scripts = Regex("<script>(.*?)</script>", RegexOption.DOT_MATCHES_ALL).findAll(page).map { it.groupValues[1] }.toList()
        assertTrue(scripts.isNotEmpty())
        for (js in scripts) assertEquals(js.count { it == '{' }, js.count { it == '}' })
    }

    /** T-134: the Diagnostics server (only the report set) opens the report page at the address the TV shows. */
    @Test fun diagnosticsAddressOpensTheReportPage() {
        val pi = PhoneImport()
        pi.crash = { "report line" }
        assertTrue(pi.start())
        try {
            val form = rawRequest(pi.port, "GET " + PhoneImportLogic.DIAG_PATH, ByteArray(0))
            assertTrue(form, form.startsWith("HTTP/1.1 200"))
            assertTrue(form.contains("name=\"code\""))
            val report = rawRequest(pi.port, "GET " + PhoneImportLogic.DIAG_PATH + "?code=" + pi.code, ByteArray(0))
            assertTrue(report.startsWith("HTTP/1.1 200"))
            assertTrue(report.contains("report line"))
            // the old address: this server has no transfer page
            assertTrue(rawRequest(pi.port, "GET /transfer", ByteArray(0)).startsWith("HTTP/1.1 404"))
        } finally { pi.stop() }
    }

    @Test fun restoreOnlyPage_linkedOnlyWithoutTransfer() {
        // T-140: the Add playlist screen can restore a backup but not offer one for download
        val onlyRestore = PhoneImportLogic.page(1, PhoneImportLogic.Features(restore = true))
        assertTrue(onlyRestore.contains("href=\"/restore\""))
        assertFalse(PhoneImportLogic.page(1).contains("href=\"/restore\""))
        // with the full transfer page the link to it is enough
        assertFalse(PhoneImportLogic.page(1, PhoneImportLogic.Features(transfer = true, restore = true)).contains("href=\"/restore\""))
        val p = PhoneImportLogic.restorePage(1)
        assertTrue(p.contains("/restore?code="))
        assertFalse(p.contains("action=\"/backup\""))   // no download of the backup (it holds the logins)
    }

    @Test fun legacyCredentialRoutesStayClosedWithValidPairing() {
        val server = PhoneImport()
        assertTrue(server.start())
        try {
            val payload = "code=${server.code}&tmdb=synthetic-secret".toByteArray()
            assertTrue(rawRequest(server.port, "GET /keys", byteArrayOf()).startsWith("HTTP/1.1 404"))
            assertTrue(rawRequest(server.port, "POST /keys", payload).startsWith("HTTP/1.1 404"))
            assertTrue(rawRequest(server.port, "POST /send", payload).startsWith("HTTP/1.1 403"))
        } finally { server.stop() }
    }
}
