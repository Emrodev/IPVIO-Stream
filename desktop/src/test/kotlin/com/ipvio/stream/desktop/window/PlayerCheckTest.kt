package com.ipvio.stream.desktop.window

import com.ipvio.stream.desktop.player.EndReason
import com.ipvio.stream.desktop.player.MpvEvent
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerCheckTest {

    private fun folder(content: String): File {
        val folder = Files.createTempDirectory("libs").toFile().apply { deleteOnExit() }
        File(folder, "avcodec-62.dll").apply { writeText(content, Charsets.ISO_8859_1); deleteOnExit() }
        return folder
    }

    @Test
    fun reportsThePartsOfTheOwnBuild() {
        assertEquals(
            listOf("mpv v0.41", "dvb-subtitles true", "teletext true", "dash true"),
            PlayerCheck.found("v0.41", """["dash","hls"]""", folder("x\u0001dvbsub\u0000libzvbi_teletextdec\u0000y"))
        )
    }

    @Test
    fun reportsWhatIsMissing() {
        assertEquals(
            listOf("mpv unknown", "dvb-subtitles false", "teletext false", "dash false"),
            PlayerCheck.found(null, """["hls"]""", folder("x\u0000dvbsubtitle\u0000ff_dvbsub\u0000y"))
        )
        assertEquals("teletext false", PlayerCheck.found(null, "", null)[2])
    }

    @Test
    fun onlyALoadedFileOrAnErrorIsAnAnswer() {
        assertEquals("loaded", PlayerCheck.result(MpvEvent.FileLoaded))
        assertEquals("refused", PlayerCheck.result(MpvEvent.EndFile(EndReason.ERROR)))
        assertEquals(null, PlayerCheck.result(MpvEvent.EndFile(EndReason.STOP)))
        assertEquals(null, PlayerCheck.result(MpvEvent.PlaybackRestart))
    }
}
