package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerCheckTest {

    @Test
    fun reportsThePartsOfTheOwnBuild() {
        assertEquals(
            listOf("mpv v0.41", "dvb-subtitles true", "teletext true", "dash true"),
            PlayerCheck.found("v0.41", """[{"codec":"dvbsub"},{"driver":"libzvbi_teletextdec"}]""", """["dash","hls"]""")
        )
    }

    @Test
    fun reportsWhatIsMissing() {
        assertEquals(
            listOf("mpv unknown", "dvb-subtitles false", "teletext false", "dash false"),
            PlayerCheck.found(null, "", """["hls"]""")
        )
    }
}
