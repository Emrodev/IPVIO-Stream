package com.ipvio.stream

import org.json.JSONObject

internal object EncryptedPlaylistSetup {
    const val KIND = "playlist-setup-v1"
    const val FILE_NAME = "ipvio-playlist-setup.json"
    const val LIMIT = 32 * 1024
    const val MIN_PASSWORD = 16

    fun validPassword(password: String): Boolean = password.length in MIN_PASSWORD..128

    private fun address(raw: String): String? =
        PlaylistLogic.normalizeUrl(raw)?.takeIf {
            it.startsWith("http://", true) || it.startsWith("https://", true) || StalkerLogic.isSource(it)
        }

    fun seal(raw: String, password: String, encode: (ByteArray) -> String): String? {
        val url = address(raw) ?: return null
        if (!validPassword(password)) return null
        return PortableLogic.seal(KIND, url, password, encode)
    }

    fun open(text: String, password: String, decode: (String) -> ByteArray): String? = runCatching {
        if (!validPassword(password) || text.length > LIMIT || text.toByteArray().size > LIMIT) return null
        val raw = PortableLogic.open(KIND, JSONObject(text), password, decode) ?: return null
        address(raw)
    }.getOrNull()
}
