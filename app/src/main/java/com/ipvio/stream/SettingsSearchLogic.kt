package com.ipvio.stream

/** Search of the settings overview (T-475, B-597): what Back does, and what is kept while a studio page is open. */
internal object SettingsSearchLogic {
    enum class Back {
        /** A sub page is open: back to the overview, which still shows the hits. */
        TO_OVERVIEW,
        /** The overview shows hits: empty the search, the cursor goes to the search field. */
        CLEAR_SEARCH,
        /** Nothing to do here: the app handles Back. */
        NOT_HANDLED
    }

    fun back(page: Int, query: String): Back = when {
        page >= 0 -> Back.TO_OVERVIEW
        query.isNotEmpty() -> Back.CLEAR_SEARCH
        else -> Back.NOT_HANDLED
    }

    /** [hit] = index of the opened single setting, -1 = none (a tile was opened). */
    data class Search(val query: String = "", val hit: Int = -1)

    /**
     * Back from a studio page the hub is new: the search is restored only if the app came back to it from the studio
     * ([fromStudio]). After leaving the settings in any other way the search is empty.
     */
    fun restore(kept: Search?, fromStudio: Boolean): Search = kept?.takeIf { fromStudio } ?: Search()
}
