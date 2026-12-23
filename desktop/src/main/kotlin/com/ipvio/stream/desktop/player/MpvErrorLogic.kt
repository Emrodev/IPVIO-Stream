package com.ipvio.stream.desktop.player

/**
 * mpv reports no HTTP status for a failed open; ffmpeg writes it into the log. Only the number is taken from the line,
 * the line itself (it can hold an address with a login) is never kept.
 */
object MpvErrorLogic {
    private val HTTP_ERROR = Regex("""HTTP error (\d{3})\b""")

    /** The status of a log line, 0 = the line holds none. */
    fun httpStatus(log: MpvEvent.Log): Int {
        if (!log.text.contains("HTTP error")) return 0
        val status = HTTP_ERROR.find(log.text)?.groupValues?.get(1)?.toIntOrNull() ?: return 0
        return if (status in 400..599) status else 0
    }

    /** The server's certificate does not fit its address. */
    fun isCertificateProblem(log: MpvEvent.Log): Boolean {
        val t = log.text.lowercase()
        return "certificate" in t && ("verif" in t || "mismatch" in t || "does not match" in t)
    }
}
