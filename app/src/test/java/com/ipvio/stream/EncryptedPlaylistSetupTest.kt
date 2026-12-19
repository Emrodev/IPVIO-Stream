package com.ipvio.stream

import java.util.Base64
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class EncryptedPlaylistSetupTest {
    private val encode = Base64.getEncoder()::encodeToString
    private val decode: (String) -> ByteArray = Base64.getDecoder()::decode
    private val password = "local transfer phrase for test"
    private val address = "https://provider.invalid/get.php?username=test&password=hidden-value"

    @Test fun roundTripHidesThePlaylistAndAuthenticatesItsType() {
        val payload = EncryptedPlaylistSetup.seal(address, password, encode)!!
        assertFalse(payload.contains("provider.invalid"))
        assertFalse(payload.contains("hidden-value"))
        assertEquals(address, EncryptedPlaylistSetup.open(payload, password, decode))
        assertNull(EncryptedPlaylistSetup.open(payload, "different transfer phrase", decode))
        val objectWithChangedType = JSONObject(payload).put("ipvioEncrypted", "vpn-v1").toString()
        assertNull(EncryptedPlaylistSetup.open(objectWithChangedType, password, decode))
        val tampered = JSONObject(payload)
        val bytes = decode(tampered.getString("data"))
        bytes[0] = (bytes[0].toInt() xor 1).toByte()
        tampered.put("data", encode(bytes))
        assertNull(EncryptedPlaylistSetup.open(tampered.toString(), password, decode))
    }

    @Test fun rejectsShortPasswordsAndLocalFileReferences() {
        assertNull(EncryptedPlaylistSetup.seal(address, "123456", encode))
        assertNull(EncryptedPlaylistSetup.seal("file:///data/files/imports/local.m3u", password, encode))
        assertNull(EncryptedPlaylistSetup.open(address, password, decode))
    }
}
