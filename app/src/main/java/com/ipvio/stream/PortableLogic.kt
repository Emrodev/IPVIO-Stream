package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream

internal object PortableLogic {
    const val LIMIT = 4 * 1024 * 1024

    fun read(input: InputStream, limit: Int = LIMIT): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (true) {
            val n = input.read(buf, 0, minOf(buf.size, limit - out.size() + 1))
            if (n < 0) break
            require(n > 0 && n <= limit - out.size())
            out.write(buf, 0, n)
        }
        return out.toString("UTF-8")
    }

    fun bounded(text: String): String {
        require(text.length <= LIMIT && text.toByteArray().size <= LIMIT)
        return text
    }

    /** Old readers require the URL key, but resolve the actual stream from the current playlist. */
    fun resume(o: JSONObject): String = o.put("u", "").toString()

    fun portable(file: String, key: String, value: String): String {
        if (SyncLogic.baseName(file) != "ipvio_watch" || key != "e" || value.isBlank()) return value
        val array = JSONArray(value)
        for (i in 0 until array.length()) array.getJSONObject(i).put("u", "")
        return array.toString()
    }

    fun sanitizeLog(log: LiveSyncLogic.Log): LiveSyncLogic.Log {
        val clean = log.items.mapNotNull { (id, record) ->
            val value = runCatching { resume(JSONObject(record.value)) }.getOrNull() ?: return@mapNotNull null
            id to LiveSyncLogic.Rec(record.ts, value)
        }.toMap()
        return LiveSyncLogic.Log(clean, log.gone)
    }

    /** Authenticate the payload type inside the ciphertext as well as identifying it outside. */
    fun seal(kind: String, plain: String, password: String, encode: (ByteArray) -> String): String {
        val s = SyncLogic.seal(("$kind\n" + plain).toByteArray(), password)
        return bounded(JSONObject().put("ipvioEncrypted", kind).put("salt", encode(s.salt))
            .put("iv", encode(s.iv)).put("data", encode(s.data)).toString())
    }

    fun open(kind: String, o: JSONObject, password: String, decode: (String) -> ByteArray): String? = runCatching {
        require(o.getString("ipvioEncrypted") == kind && SyncLogic.validPassphrase(password))
        val s = SyncLogic.Sealed(decode(o.getString("salt")), decode(o.getString("iv")),
            decode(o.getString("data")), SyncLogic.ITERATIONS)
        require(s.salt.size == 16)
        val text = SyncLogic.open(s, password)?.decodeToString() ?: return null
        require(text.startsWith("$kind\n"))
        text.substringAfter('\n')
    }.getOrNull()
}
