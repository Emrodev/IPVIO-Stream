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
}
