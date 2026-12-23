package com.ipvio.stream.desktop.player

import com.ipvio.stream.RemoteNowLogic
import com.ipvio.stream.RemotePlayer
import java.io.File

/** The running player as the phone remote and the volume keys see it. */
internal class PlayerForPhone(private val c: PlayerController) : RemotePlayer {
    override val duration: Long get() = c.playback.duration
    override val currentPosition: Long get() = c.playback.position
    override var playWhenReady: Boolean
        get() = !c.playback.paused
        set(value) = c.setPlaying(value)

    override fun seekTo(positionMs: Long) = c.seekTo(positionMs)

    private fun tracks(type: String) = c.playback.tracks().filter { it.type == type }

    private fun list(type: String) =
        tracks(type).mapIndexed { i, t -> RemoteNowLogic.Track(MpvTracks.label(t, i + 1), t.language.orEmpty(), t.channels, t.selected, true) }

    override fun audioTracks(): List<RemoteNowLogic.Track> = list(MpvTracks.AUDIO)
    override fun subtitleTracks(): List<RemoteNowLogic.Track> = list(MpvTracks.SUB)
    override val subtitlesOff: Boolean get() = tracks(MpvTracks.SUB).none { it.selected }

    override fun selectTrack(audio: Boolean, index: Int): Boolean {
        val type = if (audio) MpvTracks.AUDIO else MpvTracks.SUB
        if (!audio && index == -1) {
            c.chooseTrack(type, null)
            return true
        }
        val track = tracks(type).getOrNull(index) ?: return false
        c.chooseTrack(type, track)
        return true
    }

    override fun addSubtitle(file: File, language: String, label: String): Boolean = c.addSubtitle(file, language, label)

    override fun volumeStep(direction: Int) {
        c.playback.volumeStep(direction)
    }

    override fun toggleMute() {
        c.playback.toggleMute()
    }
}
