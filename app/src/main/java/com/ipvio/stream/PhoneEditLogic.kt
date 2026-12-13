package com.ipvio.stream

// T-082: pure logic of editing playlists on the phone (no Android imports, see CLAUDE.md section 17).

/** Paired browser editing of playlist names and content modes. */
object PhoneEditLogic {
    /** Shown when the address of the edit dialog is not valid (German key, see DictT082). */
    const val ADDRESS_INVALID = "Adresse ist ungültig. Beginnt mit http:// oder https://."

    /** Content modes on the phone page (English, the phone pages are English); same order as PlaylistMode 0..2. */
    val MODE_LABELS = listOf("Live TV + movies & series", "Live TV only", "Movies & series only")

    /** Kinds of playlist as the phone page knows them. */
    const val KIND_M3U = "m3u"
    const val KIND_XTREAM = "xtream"
    const val KIND_STALKER = "stalker"

    data class Row(val index: Int, val name: String, val mode: Int, val kind: String)
    data class Save(val index: Int, val name: String, val mode: Int)

    fun parseSave(fields: Map<String, String>, existing: List<Row>): Save? {
        if (fields.keys.any { it !in setOf("code", "i", "name", "mode") }) return null
        val index = fields["i"]?.trim()?.toIntOrNull() ?: return null
        val name = fields["name"].orEmpty().trim()
        val mode = fields["mode"]?.trim()?.toIntOrNull() ?: return null
        if (name.isEmpty() || mode !in MODE_LABELS.indices || existing.none { it.index == index }) return null
        return Save(index, name, mode)
    }

    private fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private const val STYLE = """body{font-family:system-ui,sans-serif;background:#0B0F19;color:#fff;margin:0;padding:16px;max-width:620px}
h1{font-size:22px}h2{font-size:17px;color:#9aa;margin:0 0 6px}
form{border:1px solid #2a2f40;border-radius:12px;padding:14px;margin:14px 0;background:#121624}
input,select{width:100%;box-sizing:border-box;padding:12px;margin:5px 0;border-radius:10px;border:1px solid #333;background:#171a26;color:#fff;font-size:16px}
button{padding:12px 18px;border-radius:999px;border:0;background:#86EFAC;color:#0B0F19;font-size:16px;font-weight:600;margin-top:6px}
p{color:#c8ccd8}
/* C18: follow the phone's system theme (dark stays the default) */
@media (prefers-color-scheme: light){body{background:#f4f6fb;color:#0b1220}h2{color:#5a6a8a}p{color:#3a4a6b}form{background:#fff;border-color:#c5cee0}input,select{background:#fff;color:#0b1220;border-color:#c5cee0}}"""

    private fun page(title: String, body: String): String =
        """<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>$STYLE</style></head>
<body><h1>${esc(title)}</h1>$body</body></html>"""

    /** First page: the code. */
    fun loginPage(): String = page("Edit playlists",
        """<form method="post" action="/edit"><p>Enter the six-digit code shown on the TV.</p>
<input name="code" inputmode="numeric" maxlength="6" placeholder="Code" required><button type="submit">Open</button></form>""")

    /** The playlists with an edit form each. [code] is repeated in every form (checked again on save). */
    fun editPage(rows: List<Row>, code: String, modes: List<String>): String {
        if (rows.isEmpty()) return page("Edit playlists", "<p>No playlist is saved on the TV.</p>")
        val forms = rows.joinToString("") { r ->
            val modeOptions = modes.withIndex().joinToString("") { (i, label) ->
                "<option value=\"$i\"${if (i == r.mode) " selected" else ""}>${esc(label)}</option>"
            }
            val hidden = "<input type=\"hidden\" name=\"code\" value=\"${esc(code)}\">" +
                "<input type=\"hidden\" name=\"i\" value=\"${r.index}\">"
            val title = "${esc(r.name)} <small>(${r.kind})</small>"
            "<form method=\"post\" action=\"/edit/save\"><h2>$title</h2>$hidden" +
                "<label>Name</label><input name=\"name\" value=\"${esc(r.name)}\" required>" +
                "<label>Content</label><select name=\"mode\">$modeOptions</select>" +
                "<button type=\"submit\">Save</button></form>"
        }
        return page("Edit playlists", "<p>Rename a playlist or change its content mode here. Open IPVIO on the TV to edit connection details.</p>" + forms)
    }

    fun savedPage(): String = page("Saved", "<p>Saved. The TV applies the change now.</p>")

    fun failedPage(text: String): String = page("Not saved", "<p>${esc(text)}</p>")
}
