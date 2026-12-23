package com.ipvio.stream.desktop.player.multi

import com.ipvio.stream.desktop.player.MpvEngine
import com.ipvio.stream.desktop.player.MpvPlayers
import com.ipvio.stream.desktop.player.MpvSetup

/** The mpv instances of the extra pictures: one each, never more than the limit, all closed with the app. */
internal class TilePlayers(private val create: () -> MpvEngine?) {
    private val players = MpvPlayers()

    val count: Int get() = players.count

    /** A new player for one picture, or null when [max] run already or mpv does not start. */
    fun open(max: Int, small: Boolean): MpvEngine? {
        if (players.count >= max) return null
        val mpv = create() ?: return null
        MpvSetup.configure(mpv)
        TileRules.engineOptions(small).forEach { mpv.option(it.first, it.second) }
        players.add(mpv)
        return mpv
    }

    fun close(mpv: MpvEngine) = players.close(mpv)

    fun closeAll() = players.closeAll()
}
