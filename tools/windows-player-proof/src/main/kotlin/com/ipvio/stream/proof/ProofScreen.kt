package com.ipvio.stream.proof

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ipvio.stream.desktop.player.engine.MpvPicture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

// A tool, not a screen of the app: it does not follow docs/DESIGN.md and nothing here moves into the app
private val Panel = Color(0xCC10141C)
private val Line = Color(0x55FFFFFF)
private val Accent = Color(0xFF4FC3F7)

@Composable
private fun Label(text: String, color: Color = Color.White) = BasicText(text, style = TextStyle(color = color, fontSize = 13.sp))

@Composable
private fun Action(text: String, active: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier
            .background(if (active) Accent else Color(0xFF2A3342), RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) { Label(text, if (!enabled) Color.Gray else if (active) Color.Black else Color.White) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProofScreen(state: ProofState, window: ComposeWindow, onFullScreen: () -> Unit) {
    val player = state.player
    val info by player.info.collectAsState()
    val tracks by player.tracks.collectAsState()
    val message by player.message.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        state.renderApi = window.renderApi.toString()
        var second = withFrameNanos { it }
        var last = second
        var frames = 0
        var gap = 0L
        while (true) {
            val now = withFrameNanos { it }
            frames++
            gap = maxOf(gap, now - last)
            last = now
            if (now - second >= 1_000_000_000L) {
                state.windowFps = frames
                state.longestGapMs = gap / 1e6
                second = now
                frames = 0
                gap = 0
            }
        }
    }

    fun pickFile(title: String): File? = FileDialog(window, title, FileDialog.LOAD).run {
        isVisible = true
        files.firstOrNull()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        MpvPicture(
            player.engine,
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onFullScreen() }, onTap = { state.panelVisible = !state.panelVisible })
            },
        )

        if (state.panelVisible) {
            Column(
                Modifier.align(Alignment.TopCenter).padding(16.dp).background(Panel, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        state.address, { state.address = it },
                        Modifier.weight(1f).border(1.dp, Line, RoundedCornerShape(6.dp)).padding(8.dp),
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(Accent),
                        decorationBox = { field ->
                            if (state.address.isEmpty()) Label("Address of a channel or film, or a file", Color.Gray)
                            field()
                        },
                    )
                    Action("Play") { state.address.trim().takeIf { it.isNotEmpty() }?.let(state::play) }
                    Action("Open file") { pickFile("Open a video file")?.let { state.address = it.path; state.play(it.path) } }
                    Action("Stop") { player.stop() }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (Samples.available.isEmpty()) Label("No sample clips in this build", Color.Gray)
                    Samples.available.forEach { sample -> Action(sample.label, enabled = !state.changing) { state.play(sample) } }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Action("Full screen (F11)") { onFullScreen() }
                    Action("Hardware decoding", active = state.hardware) {
                        state.hardware = !state.hardware
                        player.engine.setProperty("hwdec", if (state.hardware) "auto" else "no")
                    }
                    Action("Deinterlace", active = state.deinterlace) {
                        state.deinterlace = !state.deinterlace
                        player.engine.setProperty("deinterlace", if (state.deinterlace) "auto" else "no")
                    }
                    Action("Sound", active = state.sound) {
                        state.sound = !state.sound
                        player.engine.setProperty("mute", if (state.sound) "no" else "yes")
                    }
                    Action("Load channel list (M3U)", enabled = !state.changing) {
                        pickFile("Open a channel list")?.let { state.channels = readChannelList(it) }
                    }
                    if (state.channels.isNotEmpty()) Label("${state.channels.size} channels", Color.LightGray)
                    Action(if (state.changing) "Stop the changes" else "50 channel changes", active = state.changing) {
                        if (state.changing) {
                            state.changing = false
                        } else {
                            state.changing = true
                            state.memoryLog.clear()
                            val channels = state.changeList()
                            scope.launch {
                                if (channels.isNotEmpty()) withContext(Dispatchers.Default) {
                                    ChannelChanges(player) { line -> scope.launch { state.memoryLog += line } }
                                        .run(channels, 50, 2_000) { state.changing }
                                }
                                state.changing = false
                            }
                        }
                    }
                    Action("Copy report") {
                        scope.launch {
                            val text = withContext(Dispatchers.IO) { state.report(info) }
                            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
                            state.memoryLog += "Report copied"
                        }
                    }
                }
                Label(message, Accent)
            }

            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Panel).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for ((type, title) in listOf("audio" to "Audio", "sub" to "Subtitles")) {
                    val some = tracks.filter { it.type == type }
                    if (some.isNotEmpty()) FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Label(title, Color.LightGray)
                        some.forEach { track -> Action(track.label.ifEmpty { track.id }, active = track.selected) { player.select(track) } }
                    }
                }
                Label(info.line())
                Label("Window ${state.windowFps} fps, longest gap ${state.longestGapMs.toInt()} ms | click on the picture: hide or show this", Color.LightGray)
            }

            if (state.memoryLog.isNotEmpty()) {
                val scroll = rememberScrollState()
                LaunchedEffect(state.memoryLog.size) { scroll.animateScrollTo(scroll.maxValue) }
                Column(
                    Modifier.align(Alignment.CenterEnd).padding(16.dp).widthIn(max = 620.dp).heightIn(max = 260.dp)
                        .background(Panel, RoundedCornerShape(10.dp)).padding(10.dp).verticalScroll(scroll),
                ) { state.memoryLog.forEach { Label(it) } }
            }
        }
    }
}
