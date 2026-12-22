package com.ipvio.stream

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Connects the phone page of [PhoneImport] to the playlists of the TV. Calls come from the server thread. */
interface PhoneEditBridge {
    /** The playlists of the TV, in list order. */
    fun rows(): List<PhoneEditLogic.Row>
    /** Applies a checked save request. Returns null when it was accepted (the TV applies it on its main thread). */
    fun save(s: PhoneEditLogic.Save): String?
}

/** The bridge used on the TV: applies the phone's changes on the main thread, like the edit dialog does. */
internal fun phoneEditBridge(ctx: Context): PhoneEditBridge = object : PhoneEditBridge {
    override fun rows(): List<PhoneEditLogic.Row> =
        PlaylistStore.lists.mapIndexed { i, pl ->
            PhoneEditLogic.Row(
                i, pl.name, pl.url, PlaylistMode.get(ctx, pl.url), PlaylistStore.backups(ctx, pl.url),
                when {
                    StalkerLogic.isSource(pl.url) -> PhoneEditLogic.KIND_STALKER
                    XtreamLogic.fromUrl(pl.url) != null -> PhoneEditLogic.KIND_XTREAM
                    else -> PhoneEditLogic.KIND_M3U
                }
            )
        }

    override fun save(s: PhoneEditLogic.Save): String? {
        Handler(Looper.getMainLooper()).post {
            if (s.index !in PlaylistStore.lists.indices) return@post
            val old = PlaylistStore.lists[s.index].url
            if (s.name != PlaylistStore.lists[s.index].name) PlaylistStore.rename(ctx, s.index, s.name)
            if (s.backups != PlaylistStore.backups(ctx, old)) PlaylistStore.setBackups(ctx, old, s.backups)
            if (s.mode != PlaylistMode.get(ctx, old)) {
                PlaylistMode.set(ctx, old, s.mode)
                if (s.index == PlaylistStore.active) PlaylistStore.modeChanged(ctx)
            }
            val newUrl = PlaylistLogic.normalizeUrl(s.url)
            if (newUrl != null && newUrl != PlaylistLogic.normalizeUrl(old)) PlaylistStore.replaceAddressAsync(ctx, s.index, newUrl)
        }
        return null
    }
}

/**
 * "Mit Handy bearbeiten": starts the phone page while the dialog is open and shows its address and code.
 * The server stops when the dialog closes.
 */
@Composable
fun PhoneEditDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val receiver = remember { PhoneImport { } }
    var serving by remember { mutableStateOf(false) }
    val ip = remember { PhoneImport.localIp() }
    DisposableEffect(Unit) {
        receiver.playlistEdit = phoneEditBridge(ctx)
        serving = receiver.start()
        onDispose { receiver.stop() }
    }
    AppDialog(onClose) {
        val start = rememberStartFocus()
        WindowCard(640.dp, scroll = true) {
            WindowTitle("Mit Handy bearbeiten")
            if (serving && ip != null) {
                Text("Handy mit demselben WLAN verbinden wie dieses Gerät. Im Browser des Handys diese Adresse öffnen:", color = Tok.TextMid, fontSize = 17.sp, lineHeight = 24.sp)
                Text("http://$ip:${receiver.port}/edit", color = Accent2, fontSize = 22.sp, fontWeight = FontWeight.Bold, raw = true)
                Text("Code", color = Tok.TextMid, fontSize = 17.sp, lineHeight = 24.sp)
                Text(receiver.code, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, raw = true)
                Text("Dann die Playlists auf dem Handy ändern und „Save“ wählen. Die Änderung wird auf dem Fernseher übernommen.", color = Tok.TextMid, fontSize = 17.sp, lineHeight = 24.sp)
            } else {
                IconLabel(AIcon.Warning, "Die Bearbeitung über das Handy ist gerade nicht verfügbar. Prüfe das WLAN.", DS.Error, 17.sp, maxLines = 3)
            }
            PillButton("Schließen", Modifier.focusRequester(start)) { onClose() }
        }
    }
}
