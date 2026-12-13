package com.ipvio.stream

import org.json.JSONObject
import java.net.URLDecoder

/**
 * T-241 (#347): reads the DRM lines of an M3U entry that follow the Kodi InputStream Adaptive guidelines
 * (https://github.com/xbmc/inputstream.adaptive/wiki/Integration-DRM): `#KODIPROP:inputstream.adaptive.drm_legacy=…`
 * and `#KODIPROP:inputstream.adaptive.drm={…}`, plus the request header lines `#EXTVLCOPT:http-user-agent=…`,
 * `http-origin=…` and `http-referrer=…`.
 *
 * Pure logic, no Android imports. NOT wired into the playlist parser or the player yet (protected areas, see
 * `docs/tasks/T-241-drm-kodiprop.md`). Values are never logged: the keys are secrets of the playlist owner.
 */
object DrmPropLogic {

    const val CLEARKEY = "org.w3.clearkey"
    const val WIDEVINE = "com.widevine.alpha"
    private const val KEY_LEGACY = "inputstream.adaptive.drm_legacy"
    private const val KEY_DRM = "inputstream.adaptive.drm"

    /** Longest line that is read (a license JSON with a few keys is far below this). */
    const val MAX_LINE = 8192
    /** Most KID/key pairs taken from one entry. */
    const val MAX_KEYS = 16

    /**
     * One DRM configuration of an entry. [licenseUrl] is a license server address, or a `data:` URI for ClearKey
     * (kept as written). [keyIds] = hex KID to hex key (ClearKey only). [headers] = HTTP headers of the license request.
     */
    data class Spec(
        val keySystem: String,
        val licenseUrl: String? = null,
        val keyIds: Map<String, String> = emptyMap(),
        val headers: Map<String, String> = emptyMap()
    ) {
        /** ClearKey with inline keys needs no license server (a ClearKey license JSON can be built, see [clearKeyLicense]). */
        val hasInlineKeys: Boolean get() = keySystem == CLEARKEY && keyIds.isNotEmpty()
    }

    /** Key systems the app can hand to Media3 (ClearKey and Widevine). PlayReady, Wiseplay and others: not supported. */
    fun isSupported(keySystem: String): Boolean = keySystem == CLEARKEY || keySystem == WIDEVINE

    /** `#KODIPROP:key=value` to (key, value); null for any other line. The value keeps everything after the first `=`. */
    fun kodiProp(line: String): Pair<String, String>? {
        val t = line.trim()
        if (t.length > MAX_LINE || !t.startsWith("#KODIPROP:", ignoreCase = true)) return null
        val body = t.substring("#KODIPROP:".length)
        val eq = body.indexOf('=')
        if (eq <= 0) return null
        return body.substring(0, eq).trim().lowercase() to body.substring(eq + 1).trim()
    }

    /** `#EXTVLCOPT:http-user-agent=…`, `http-origin`, `http-referrer` (also `http-referer`) to HTTP header name and value; null otherwise. */
    fun vlcHeader(line: String): Pair<String, String>? {
        val t = line.trim()
        if (t.length > MAX_LINE || !t.startsWith("#EXTVLCOPT:", ignoreCase = true)) return null
        val body = t.substring("#EXTVLCOPT:".length)
        val eq = body.indexOf('=')
        if (eq <= 0) return null
        val name = when (body.substring(0, eq).trim().lowercase()) {
            "http-user-agent" -> "User-Agent"
            "http-origin" -> "Origin"
            "http-referrer", "http-referer" -> "Referer"
            else -> return null
        }
        val value = body.substring(eq + 1).trim().trim('"')
        return if (value.isEmpty() || value.any { it == '\r' || it == '\n' }) null else name to value
    }

    /**
     * The DRM configuration of an entry from its tag lines. The new `drm` JSON wins over `drm_legacy`; if the JSON gives
     * nothing usable the legacy line is tried. null = no DRM line, or none the app supports.
     */
    fun fromLines(lines: List<String>): Spec? {
        var legacy: String? = null
        var json: String? = null
        for (l in lines) {
            val (k, v) = kodiProp(l) ?: continue
            if (k == KEY_LEGACY) legacy = v else if (k == KEY_DRM) json = v
        }
        return json?.let { parseJson(it) } ?: legacy?.let { parseLegacy(it) }
    }

    /** `drm_legacy` value: `[key system]|[license URL or KID:key pairs]|[headers a=b&c=d]`, the last two optional. */
    fun parseLegacy(value: String): Spec? {
        if (value.isBlank() || value.length > MAX_LINE) return null
        val parts = value.split('|', limit = 3)
        val ks = parts[0].trim()
        if (!isSupported(ks)) return null
        val second = parts.getOrNull(1)?.trim().orEmpty()
        val keys = if (ks == CLEARKEY) parseKeyPairs(second) else emptyMap()
        val url = if (second.isNotEmpty() && keys.isEmpty() && isLicenseAddress(second)) second else null
        if (ks == WIDEVINE && url == null) return null   // Widevine needs a license server (guideline: mandatory)
        return Spec(ks, url, keys, parseHeaders(parts.getOrNull(2).orEmpty()))
    }

    /**
     * `drm` value: a JSON dictionary, key = key system, value = {priority, license{server_url, keyids, req_headers}}.
     * Of the supported key systems the one with the lowest positive `priority` is taken, else the first in the text.
     * "none" and unsupported key systems are skipped.
     */
    fun parseJson(value: String): Spec? {
        if (value.isBlank() || value.length > MAX_LINE) return null
        val root = try { JSONObject(value) } catch (e: Exception) { return null }
        var best: Spec? = null
        var bestPriority = Int.MAX_VALUE
        val names = root.keys()
        while (names.hasNext()) {
            val ks = names.next()
            if (!isSupported(ks)) continue
            val cfg = root.optJSONObject(ks) ?: continue
            val lic = cfg.optJSONObject("license")
            val url = lic?.optString("server_url", "")?.trim()?.takeIf { it.isNotEmpty() && isLicenseAddress(it) }
            val keys = if (ks == CLEARKEY) lic?.optJSONObject("keyids")?.let { keyMap(it) }.orEmpty() else emptyMap()
            if (ks == WIDEVINE && url == null) continue
            val spec = Spec(ks, url, keys, parseHeaders(lic?.optString("req_headers", "").orEmpty()))
            val p = cfg.optInt("priority", 0).let { if (it > 0) it else Int.MAX_VALUE - 1 }
            if (best == null || p < bestPriority) { best = spec; bestPriority = p }
        }
        return best
    }

    /** `kid1:key1,kid2:key2` (hex) to a map; entries that are not 32 hex digits each are dropped. */
    fun parseKeyPairs(text: String): Map<String, String> {
        if (text.isBlank() || ':' !in text || text.startsWith("http", ignoreCase = true) || text.startsWith("data:", ignoreCase = true)) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (pair in text.split(',')) {
            val kv = pair.split(':')
            if (kv.size != 2) continue
            val kid = kv[0].trim().lowercase()
            val key = kv[1].trim().lowercase()
            if (isHex16(kid) && isHex16(key) && out.size < MAX_KEYS) out[kid] = key
        }
        return out
    }

    private fun keyMap(o: JSONObject): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        val it = o.keys()
        while (it.hasNext()) {
            val kid = it.next().trim().lowercase()
            val key = o.optString(kid, o.optString(kid.uppercase(), "")).trim().lowercase()
            if (isHex16(kid) && isHex16(key) && out.size < MAX_KEYS) out[kid] = key
        }
        return out
    }

    /** `a=b&c=d`, values URL encoded (guideline) to a header map. Names with anything but token characters are dropped. */
    fun parseHeaders(text: String): Map<String, String> {
        if (text.isBlank()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (p in text.split('&')) {
            val eq = p.indexOf('=')
            if (eq <= 0) continue
            val name = p.substring(0, eq).trim()
            val v = try { URLDecoder.decode(p.substring(eq + 1), "UTF-8") } catch (e: Exception) { continue }
            if (name.all { it.isLetterOrDigit() || it == '-' } && v.none { it == '\r' || it == '\n' }) out[name] = v
        }
        return out
    }

    private fun isLicenseAddress(s: String): Boolean =
        s.startsWith("https://", ignoreCase = true) || s.startsWith("http://", ignoreCase = true) ||
            s.startsWith("data:application/json;base64,", ignoreCase = true)

    private fun isHex16(s: String): Boolean = s.length == 32 && s.all { it in '0'..'9' || it in 'a'..'f' }

    /**
     * W3C ClearKey license JSON for inline keys: `{"keys":[{"kty":"oct","k":…,"kid":…}],"type":"temporary"}`, with KID and key
     * as base64url without padding. This is the response a ClearKey license server would send; the guideline's
     * `data:application/json;base64,` form carries the same JSON. null when there are no keys.
     */
    fun clearKeyLicense(keyIds: Map<String, String>): String? {
        if (keyIds.isEmpty()) return null
        return keyIds.entries.joinToString(",", "{\"keys\":[", "],\"type\":\"temporary\"}") { (kid, key) ->
            "{\"kty\":\"oct\",\"k\":\"${base64Url(hex(key))}\",\"kid\":\"${base64Url(hex(kid))}\"}"
        }
    }

    private fun hex(s: String): ByteArray = ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }

    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    /** base64url without padding (no `java.util.Base64`, so the logic stays free of API level questions). */
    internal fun base64Url(b: ByteArray): String {
        val sb = StringBuilder()
        var i = 0
        while (i < b.size) {
            val n = (b[i].toInt() and 0xFF shl 16) or ((if (i + 1 < b.size) b[i + 1].toInt() and 0xFF else 0) shl 8) or
                (if (i + 2 < b.size) b[i + 2].toInt() and 0xFF else 0)
            sb.append(ALPHABET[n shr 18 and 63]).append(ALPHABET[n shr 12 and 63])
            if (i + 1 < b.size) sb.append(ALPHABET[n shr 6 and 63])
            if (i + 2 < b.size) sb.append(ALPHABET[n and 63])
            i += 3
        }
        return sb.toString()
    }
}
