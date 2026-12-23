package com.ipvio.stream.desktop.player.engine

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ipvio.stream.desktop.player.MpvEngine
import org.openani.mediamp.mpv.compose.MpvMediampPlayerSurface

/**
 * The picture of [engine] as a normal Compose element: other elements can lie on top of it. mpv draws it in the size of the
 * element and keeps the aspect ratio by itself; `panscan`, `video-zoom` and `video-aspect-override` work as usual. Where mpv
 * draws nothing the element is black bars or empty, so put a black background below it.
 *
 * With another [MpvEngine], for example a fake in a test, the element stays empty. One engine has one picture at a time.
 */
@Composable
fun MpvPicture(engine: MpvEngine, modifier: Modifier = Modifier) {
    if (engine is MediampEngine) MpvMediampPlayerSurface(engine.player, modifier) else Box(modifier)
}
