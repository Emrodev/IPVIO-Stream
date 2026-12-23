package com.ipvio.stream.desktop.player.multi

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.use
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.SecondStream
import com.ipvio.stream.desktop.player.DesktopPlayer
import com.ipvio.stream.desktop.player.RealMpv
import com.ipvio.stream.desktop.player.live.ArchiveServer
import com.ipvio.stream.desktop.player.live.testTs
import javax.swing.SwingUtilities
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

class SecondStreamSceneTest {
    @Test
    fun theRealPictureComposesPlaysAndLeaves() {
        assumeTrue("mpv cannot be loaded here", RealMpv.engine.isSuccess)
        val server = ArchiveServer(testTs(60))
        val shown = mutableStateOf(true)
        val item = Item("c1", Kind.LIVE, "One", null, "${server.address}/file/1.ts", null, "")
        try {
            var scene: ImageComposeScene? = null
            SwingUtilities.invokeAndWait {
                scene = ImageComposeScene(640, 360) {
                    if (shown.value) SecondStream(item, split = false, audioOn = false, modifier = Modifier.fillMaxSize(), small = true)
                }
            }
            repeat(40) { i ->
                SwingUtilities.invokeAndWait { scene!!.render(i * 100_000_000L) }
                Thread.sleep(100)
            }
            assertEquals(1, DesktopPlayer.pictureCount)
            SwingUtilities.invokeAndWait {
                shown.value = false
                scene!!.render(5_000_000_000L)
                scene!!.render(5_100_000_000L)
                scene!!.close()
            }
            assertEquals(0, DesktopPlayer.pictureCount)
        } finally {
            server.stop()
        }
    }
}
