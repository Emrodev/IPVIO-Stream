package com.ipvio.stream.desktop.player.multi

/** Rules of one extra picture (dual view and multi view) on Windows. The values follow Android's `SecondStream`. */
object TileRules {
    const val RETRY_DELAY_MS = 1_500L

    /** A picture that ran this long gets its one automatic second try again. */
    const val GOOD_MS = 30_000L

    /** Extra pictures that run at once: a PC with few processor cores or little memory gets two. 0 MB = unknown. */
    fun maxPictures(cores: Int, totalMb: Long): Int = if (cores < 4 || totalMb in 1 until 6_000) 2 else 4

    /** Android's `setMaxVideoBitrate` values; mpv picks the HLS variant with it. */
    fun hlsBitrate(small: Boolean, grid: Boolean, audioOn: Boolean): String = when {
        grid -> if (audioOn) "2000000" else "800000"
        small -> if (audioOn) "3500000" else "1200000"
        else -> "max"
    }

    /** mpv options of a picture's engine: a small cache, because several run at once. */
    fun engineOptions(small: Boolean): List<Pair<String, String>> = listOf(
        "demuxer-max-bytes" to ((if (small) 32L else 64L) * 1024 * 1024).toString(),
        "demuxer-max-back-bytes" to "0",
    )

    /**
     * Android's hint under a failed picture (German translation key). [status] is the answer of the provider when the
     * address is asked once more, 0 = no answer.
     */
    fun tip(status: Int): String = when {
        status == 404 || status == 410 -> "Dieser Sender ist beim Anbieter gerade nicht erreichbar. Probiere einen anderen."
        status in 400..599 -> "Dein Anbieter erlaubt vermutlich nur eine Verbindung gleichzeitig. Frage nach einem Zugang mit mehr Verbindungen."
        status == 0 -> "Die Verbindung ist zu langsam oder wurde abgelehnt. Ein Sender in niedrigerer Qualität hilft oft."
        else -> "Probiere einen anderen Sender oder eine niedrigere Qualität."
    }
}

/** One automatic second try, as on Android: a provider often needs a moment before it accepts the extra connection. */
class TileRetry(private val goodMs: Long = TileRules.GOOD_MS) {
    private var used = false
    private var since: Long? = null

    fun playing(nowMs: Long) {
        if (since == null) since = nowMs
    }

    /** The picture ended or failed. True = open it again, false = give up and say so. */
    fun again(nowMs: Long): Boolean {
        since?.let { if (nowMs - it >= goodMs) used = false }
        since = null
        if (used) return false
        used = true
        return true
    }

    /** Another channel: it gets its own second try. */
    fun reset() {
        used = false
        since = null
    }
}
