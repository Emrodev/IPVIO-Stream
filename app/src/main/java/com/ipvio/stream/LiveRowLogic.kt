package com.ipvio.stream

/** T-321a: pure text rules of the Sports Hub Live row (no Android imports, tested in LiveRowLogicTest). */
object LiveRowLogic {
    /** The draft shows "2 : 0"; the shared score line uses an en dash. Hidden scores ("– : –") stay as they are. */
    fun score(line: String): String = line.replace(" – ", " : ")

    /** Field events and tennis sets give a long score text: smaller type and a wider column. */
    fun longScore(homeScore: String?): Boolean = (homeScore?.length ?: 0) > 6

    /** Dictionary key of the channel count ("1 Sender", "3 Sender"), or null when the game has no channel. */
    fun channelsKey(n: Int): String? = when {
        n <= 0 -> null
        n == 1 -> "1 Sender"
        else -> "$n Sender"
    }

    /** Key hints under the list (dictionary keys). Menu has no action on a running game: no reminder, favourites belong to teams. */
    val HINTS: List<String> = listOf("OK: Sender starten", "Lang OK: Match Center")
}
