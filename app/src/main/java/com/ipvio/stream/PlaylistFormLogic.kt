package com.ipvio.stream

/** T-597: decisions of the add form and the edit window of a playlist. Pure Kotlin, no Android imports. */
object PlaylistFormLogic {
    /**
     * S16-13: "Add" may name a playlist that is saved already ([isNew] false). The form does not show what is stored for it,
     * so its backup servers are written only when the user changed the fields.
     */
    fun writesBackups(isNew: Boolean, typed: List<String>, start: List<String>): Boolean =
        isNew || typed.filter { it.isNotBlank() } != start.filter { it.isNotBlank() }

    /** S16-13: the same rule for the identifier choice ("Identifier: VLC / IPVIO"). */
    fun writesIdentifier(isNew: Boolean, chosen: Boolean, start: Boolean): Boolean = isNew || chosen != start

    /**
     * S16-14: is the new address [to] certainly the same playlist as [from]? An Xtream login with the same user on the same
     * server, or the same user and password on another one; a portal with the same address and MAC; with a login file
     * ([loginFile]) any Xtream login it names. Everything else may be another provider: not certain.
     */
    fun samePlaylist(from: String, to: String, loginFile: Boolean): Boolean {
        val a = XtreamLogic.fromUrl(from)
        val b = XtreamLogic.fromUrl(to)
        if (a != null && b != null)
            return loginFile || (a.user == b.user && (a.base.equals(b.base, ignoreCase = true) || a.pass == b.pass))
        val p = StalkerLogic.parse(from) ?: return false
        val q = StalkerLogic.parse(to) ?: return false
        return p.portal == q.portal && p.mac == q.mac
    }
}
