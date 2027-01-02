package com.ipvio.stream

/**
 * T-784: "Playback check": why the running channel or film stutters. Pure logic (no Android, no Media3), covered by
 * PlaybackCheckLogicTest. [PlaybackCheckRun] collects, [judge] names the cause and what speaks for it.
 *
 * Too little data looks the same whether the provider or the line is slow. Only playbacks shortly before can tell them
 * apart; without any the result is [Cause.NETWORK] ("provider or internet"). The limits are estimates, not measured.
 */
object PlaybackCheckLogic {
    /** How long the playback is watched. */
    const val RUN_MS = 60_000L

    /** Less playback than this, without any trouble seen, says nothing (paused). */
    const val MIN_WATCH_MS = 20_000L

    /** Dropped frames a minute that count as trouble (as in [PlaybackSummaryLogic.verdict]). */
    const val DROPS_PER_MIN = 60

    /** Waiting after a jump of the viewer is no interruption. */
    const val AFTER_SEEK_MS = 4_000L

    /** Playbacks that ended longer ago than this say nothing about the line now. */
    const val EARLIER_MS = 30 * 60_000L

    enum class Cause { PROVIDER, INTERNET, PLAYER, NETWORK, NONE, TOO_SHORT }

    /** What speaks for the cause; the panel shows one line for each. */
    enum class Reason { OFFLINE, REFUSED, LIMIT, ENDED, BROKEN, WAITING, DROPPED, FROZEN, DECODER, EARLIER_SMOOTH, EARLIER_STUTTER }

    /**
     * What was seen. [http] = last HTTP status of an error (0 = none), [broken] = connection errors without one, [limited] = the
     * provider refused because of its connection limit, [local] = a finished download. [earlier] = the playbacks before.
     */
    data class Seen(
        val playMs: Long = 0L, val waits: Int = 0, val waitMs: Long = 0L, val dropped: Int = 0, val frozen: Int = 0,
        val http: Int = 0, val broken: Int = 0, val decoder: Int = 0, val ends: Int = 0,
        val limited: Boolean = false, val offline: Boolean = false, val local: Boolean = false, val earlier: Earlier = Earlier()
    )

    /** Playbacks of the last [EARLIER_MS]: of the viewer's own provider, and from other servers (public lists). */
    data class Earlier(val smooth: Int = 0, val trouble: Int = 0, val otherTrouble: Int = 0)

    data class Result(val cause: Cause, val reasons: List<Reason>)

    fun droppedPerMin(s: Seen): Int = if (s.playMs <= 0L) 0 else (s.dropped * 60_000L / s.playMs).toInt()

    fun earlier(list: List<PlaybackSummaryLogic.Stat>, now: Long): Earlier {
        val near = list.filter { it.endedAt > 0L && now - it.endedAt in 0..EARLIER_MS }
        // Only waiting and errors: dropped frames come from the device and say nothing about the line
        fun trouble(s: PlaybackSummaryLogic.Stat) = PlaybackSummaryLogic.verdict(s.copy(dropped = 0)) != PlaybackSummaryLogic.Verdict.SMOOTH
        val own = near.filter { it.providerHost == true }
        return Earlier(own.count { !trouble(it) }, own.count { trouble(it) }, near.count { it.providerHost == false && trouble(it) })
    }

    fun judge(s: Seen): Result {
        val reasons = buildList {
            if (s.offline) add(Reason.OFFLINE)
            if (s.limited) add(Reason.LIMIT)
            if (s.http >= 400) add(Reason.REFUSED)
            if (s.ends > 0) add(Reason.ENDED)
            if (s.broken > 0) add(Reason.BROKEN)
            if (s.decoder > 0) add(Reason.DECODER)
            if (s.frozen > 0) add(Reason.FROZEN)
            if (s.waits > 0) add(Reason.WAITING)
            if (s.playMs >= MIN_WATCH_MS / 2 && droppedPerMin(s) >= DROPS_PER_MIN) add(Reason.DROPPED)
        }
        val device = Reason.DECODER in reasons || Reason.FROZEN in reasons || Reason.DROPPED in reasons
        val e = s.earlier
        return when {
            s.local && reasons.any { it != Reason.OFFLINE } -> Result(Cause.PLAYER, reasons - Reason.OFFLINE)
            s.offline && !s.local -> Result(Cause.INTERNET, reasons)
            s.limited || s.http >= 400 || s.ends > 0 -> Result(Cause.PROVIDER, reasons)
            // a short wait can follow from a device that is too slow; an empty buffer again and again cannot
            device && s.broken == 0 && s.waits < 2 -> Result(Cause.PLAYER, reasons)
            s.waits > 0 || s.broken > 0 -> when {
                e.trouble > 0 && e.otherTrouble > 0 -> Result(Cause.INTERNET, reasons + Reason.EARLIER_STUTTER)
                e.smooth > 0 && e.trouble == 0 && e.otherTrouble == 0 -> Result(Cause.PROVIDER, reasons + Reason.EARLIER_SMOOTH)
                e.trouble > 0 || e.otherTrouble > 0 -> Result(Cause.NETWORK, reasons + Reason.EARLIER_STUTTER)
                else -> Result(Cause.NETWORK, reasons)
            }
            s.playMs < MIN_WATCH_MS -> Result(Cause.TOO_SHORT, emptyList())
            else -> Result(Cause.NONE, emptyList())
        }
    }

    // Texts (keys of DictT784)

    fun title(c: Cause): String = when (c) {
        Cause.PROVIDER -> "Wahrscheinlich liegt es am Anbieter"
        Cause.INTERNET -> "Wahrscheinlich liegt es am Internet"
        Cause.PLAYER -> "Wahrscheinlich liegt es an diesem Gerät"
        Cause.NETWORK -> "Anbieter oder Internet: nicht zu unterscheiden"
        Cause.NONE -> "Kein Problem gefunden"
        Cause.TOO_SHORT -> "Zu wenig Wiedergabe für ein Ergebnis"
    }

    fun tip(c: Cause): String = when (c) {
        Cause.PROVIDER -> "Probiere einen anderen Sender oder eine andere Quelle unter „Videoqualität“."
        Cause.INTERNET -> "Prüfe WLAN oder Kabel und starte den Router neu."
        Cause.PLAYER -> "Wähle unter „Videoqualität“ eine kleinere Auflösung, wenn es eine gibt."
        Cause.NETWORK -> "Spiele etwas von einem anderen Anbieter. Ruckelt das auch, liegt es eher am Internet."
        Cause.NONE -> "Prüfe noch einmal, während es ruckelt."
        Cause.TOO_SHORT -> "Lass die Wiedergabe laufen und prüfe noch einmal."
    }

    /** One line for [r]: the text and its number, null = none. */
    fun line(r: Reason, s: Seen): Pair<String, String?> = when (r) {
        Reason.OFFLINE -> "Gerät ohne Internet" to null
        Reason.REFUSED -> "Antwort des Servers" to "HTTP " + s.http
        Reason.LIMIT -> "Zu viele Verbindungen beim Anbieter" to null
        Reason.ENDED -> "Vom Server beendet" to s.ends.toString()
        Reason.BROKEN -> "Verbindung abgebrochen" to s.broken.toString()
        Reason.WAITING -> "Unterbrechungen" to s.waits.toString() + " · " + (s.waitMs + 500L) / 1000L + " s"
        Reason.DROPPED -> "Verworfene Bilder pro Minute" to droppedPerMin(s).toString()
        Reason.FROZEN -> "Bild stand still" to s.frozen.toString()
        Reason.DECODER -> "Gerät kann das Format nicht abspielen" to null
        Reason.EARLIER_SMOOTH -> "Kurz davor lief die Wiedergabe gut" to null
        Reason.EARLIER_STUTTER -> "Auch kurz davor gab es Störungen" to null
    }
}

/** Collects for one check. Main thread only; every call carries the time, so it can be tested without a player. */
class PlaybackCheckRun(private val startedAt: Long) {
    private var seen = PlaybackCheckLogic.Seen()
    private var at = startedAt
    private var playing = false
    private var waiting = false
    private var wasReady = false
    private var seekAt = -PlaybackCheckLogic.AFTER_SEEK_MS

    private fun count(now: Long) {
        val d = (now - at).coerceAtLeast(0L)
        at = now
        if (playing) seen = seen.copy(playMs = seen.playMs + d)
        if (waiting) seen = seen.copy(waitMs = seen.waitMs + d)
    }

    /** The player's state now. [wants] = it should play (not paused). */
    fun state(ready: Boolean, buffering: Boolean, wants: Boolean, now: Long) {
        count(now)
        playing = ready && wants
        // A check opened during a stall counts it as well: nothing was ready since the start then
        val stall = buffering && wants && now - seekAt >= PlaybackCheckLogic.AFTER_SEEK_MS && (waiting || wasReady || at == startedAt)
        if (stall && !waiting) seen = seen.copy(waits = seen.waits + 1)
        waiting = stall
        if (ready) wasReady = true
    }

    fun seek(now: Long) { count(now); seekAt = now; waiting = false; wasReady = false }
    fun dropped(n: Int) { seen = seen.copy(dropped = seen.dropped + n) }
    fun frozen() { seen = seen.copy(frozen = seen.frozen + 1) }
    fun ended() { seen = seen.copy(ends = seen.ends + 1) }

    fun error(http: Int, decoder: Boolean) {
        seen = when {
            decoder -> seen.copy(decoder = seen.decoder + 1)
            http >= 400 -> seen.copy(http = http)
            else -> seen.copy(broken = seen.broken + 1)
        }
    }

    /** Once a second. Offline or refused once is enough. */
    fun look(offline: Boolean, limited: Boolean, now: Long) {
        count(now)
        seen = seen.copy(offline = seen.offline || offline, limited = seen.limited || limited)
    }

    fun result(local: Boolean, earlier: PlaybackCheckLogic.Earlier, now: Long): PlaybackCheckLogic.Seen {
        count(now)
        return seen.copy(local = local, earlier = earlier)
    }
}
