package com.ipvio.stream

/**
 * T-156 (#112, option B): the host names of the saved playlists, kept next to the encrypted list in the preference
 * `lists_hint`. When the Keystore key is lost the login cannot be read any more, but the empty home screen can still say
 * which playlists were saved, so the user only has to type the login again. Only the host is stored, never the user name,
 * the password, a path or a query (pure, no Android).
 */
object SavedListHintLogic {
    const val MAX_HOSTS = 10
    private const val MAX_LEN = 100

    /** Hosts as a stored text: one host per line, blanks and duplicates dropped, at most [MAX_HOSTS]. */
    fun encode(hosts: List<String>): String = clean(hosts).joinToString("\n")

    fun decode(stored: String?): List<String> = clean((stored ?: "").split('\n'))

    /** The line shown under the "could not be read" text, null when nothing was saved. */
    fun line(hosts: List<String>): String? = hosts.takeIf { it.isNotEmpty() }?.joinToString(", ")

    private fun clean(hosts: List<String>): List<String> = hosts
        .map { it.trim().filter { c -> !c.isISOControl() }.take(MAX_LEN) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(MAX_HOSTS)
}
