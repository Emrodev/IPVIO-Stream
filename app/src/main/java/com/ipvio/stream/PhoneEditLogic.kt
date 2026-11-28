package com.ipvio.stream

import java.net.URLDecoder

// T-082: pure logic of editing playlists on the phone (no Android imports, see CLAUDE.md section 17).

/**
 * T-082: playlists edited on the phone. The phone page is opened from the TV ("Mit Handy bearbeiten") and lists all
 * playlists; each one can be renamed, given another main server or backup servers, and get another content mode.
 * Access uses the four-digit code of [PhoneImport], checked on every step.
 */
object PhoneEditLogic {
    /** Shown when the address of the edit dialog is not valid (German key, see DictT082). */
    const val ADDRESS_INVALID = "Adresse ist ungültig. Beginnt mit http:// oder https://."

    /** One playlist as shown on the phone page. */
    data class Row(val index: Int, val name: String, val url: String, val mode: Int, val backups: List<String>, val xtream: Boolean)

    /** A save request from the phone page, checked. */
    data class Save(val index: Int, val name: String, val url: String, val mode: Int, val backups: List<String>)

    /** Form pairs in order (backup servers are sent several times under the same key). */
    fun pairs(body: String): List<Pair<String, String>> =
        body.split('&').filter { it.contains('=') }.map {
            URLDecoder.decode(it.substringBefore('='), "UTF-8") to URLDecoder.decode(it.substringAfter('='), "UTF-8")
        }

    /** The value of one field (first occurrence), empty if missing. */
    fun field(body: String, key: String): String = pairs(body).firstOrNull { it.first == key }?.second.orEmpty()

    /** Same rule as [HostFailoverLogic] for backup servers: http(s) address with a host, no spaces. */
    private val backupRule = Regex("""^https?://[^\s/?#]+(?:/[^\s?#]*)?$""", RegexOption.IGNORE_CASE)

    /**
     * Checks a save request. Null = invalid: no index, empty name, address that is not http(s) (or a stalker/file address
     * as the app accepts them), content mode outside 0..2, or an invalid backup server.
     */
    fun parseSave(body: String): Save? {
        val index = field(body, "i").trim().toIntOrNull() ?: return null
        val name = field(body, "name").trim()
        val url = field(body, "url").trim()
        val mode = field(body, "mode").trim().toIntOrNull() ?: return null
        if (name.isEmpty() || mode !in 0..2) return null
        if (PlaylistLogic.normalizeUrl(url) == null) return null
        val backups = pairs(body).filter { it.first == "b" }.map { it.second.trim() }.filter { it.isNotEmpty() }
        if (backups.any { !backupRule.matches(it) }) return null
        return Save(index, name, url, mode, backups)
    }

    private fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private const val STYLE = """body{font-family:system-ui,sans-serif;background:#0B0F19;color:#fff;margin:0;padding:16px;max-width:620px}
h1{font-size:22px}h2{font-size:17px;color:#9aa;margin:0 0 6px}
form{border:1px solid #2a2f40;border-radius:12px;padding:14px;margin:14px 0;background:#121624}
input,select{width:100%;box-sizing:border-box;padding:12px;margin:5px 0;border-radius:10px;border:1px solid #333;background:#171a26;color:#fff;font-size:16px}
button{padding:12px 18px;border-radius:999px;border:0;background:#86EFAC;color:#0B0F19;font-size:16px;font-weight:600;margin-top:6px}
p{color:#c8ccd8}"""

    private fun page(title: String, body: String): String =
        """<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>$STYLE</style></head>
<body><h1>${esc(title)}</h1>$body</body></html>"""

    /** First page: the code. */
    fun loginPage(): String = page("Edit playlists",
        """<form method="post" action="/edit"><p>Enter the four-digit code shown on the TV.</p>
<input name="code" inputmode="numeric" maxlength="4" placeholder="Code" required><button type="submit">Open</button></form>""")

    /** The playlists with an edit form each. [code] is repeated in every form (checked again on save). */
    fun editPage(rows: List<Row>, code: String, modes: List<String>): String {
        if (rows.isEmpty()) return page("Edit playlists", "<p>No playlist is saved on the TV.</p>")
        val forms = rows.joinToString("") { r ->
            val modeOptions = modes.withIndex().joinToString("") { (i, label) ->
                "<option value=\"$i\"${if (i == r.mode) " selected" else ""}>${esc(label)}</option>"
            }
            // Backup servers belong to Xtream playlists only (the app ignores them for M3U); one empty field for a new one
            val backupFields = if (!r.xtream) "" else
                r.backups.joinToString("") { b -> "<input name=\"b\" value=\"${esc(b)}\" placeholder=\"Backup server\">" } +
                    "<input name=\"b\" value=\"\" placeholder=\"Another backup server (optional)\">"
            val backupLabel = if (r.xtream) "<label>Backup servers</label>" else ""
            val hidden = "<input type=\"hidden\" name=\"code\" value=\"${esc(code)}\"><input type=\"hidden\" name=\"i\" value=\"${r.index}\">"
            "<form method=\"post\" action=\"/edit/save\"><h2>${esc(r.name)}</h2>$hidden" +
                "<label>Name</label><input name=\"name\" value=\"${esc(r.name)}\" required>" +
                "<label>Address (main server)</label><input name=\"url\" value=\"${esc(r.url)}\" required>" +
                "<label>Content</label><select name=\"mode\">$modeOptions</select>$backupLabel$backupFields" +
                "<button type=\"submit\">Save</button></form>"
        }
        return page("Edit playlists", forms)
    }

    fun savedPage(): String = page("Saved", "<p>Saved. The TV applies the change now; a new address is checked and loaded there.</p>")

    fun failedPage(text: String): String = page("Not saved", "<p>${esc(text)}</p>")
}

