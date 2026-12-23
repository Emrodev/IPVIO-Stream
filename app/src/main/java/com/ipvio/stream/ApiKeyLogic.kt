package com.ipvio.stream

/** The services of the API keys page and which of them show the delete button (T-492). Without Android imports, so it can be tested. */
internal object ApiKeyLogic {
    const val TMDB = "tmdb"
    const val OMDB = "omdb"
    const val OS = "os"
    const val SD = "sd"
    const val MDB = "mdb"
    val SERVICES = listOf(TMDB, OMDB, OS, SD, MDB)

    /** The name shown in the question; names of services are not translated. */
    fun name(service: String): String = when (service) {
        TMDB -> "TMDB"
        OMDB -> "OMDb"
        OS -> "OpenSubtitles"
        SD -> "SubDL"
        else -> "MDBList"
    }

    /**
     * The services whose key the user stored. [own] holds only entered keys: a key built into the app is never in it,
     * so it gets no delete button.
     */
    fun withKey(own: Map<String, String>): Set<String> = own.filterValues { it.isNotBlank() }.keys
}
