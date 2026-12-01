package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private val xtreamEditClient by lazy {
    Net.base.newBuilder().callTimeout(8, TimeUnit.SECONDS)
        .apply { interceptors().remove(HostFailover.Interceptor) }
        .followRedirects(false).followSslRedirects(false).build()
}

internal suspend fun verifyEditedXtream(url: String): Boolean = withContext(Dispatchers.IO) {
    val account = XtreamLogic.fromUrl(url) ?: return@withContext false
    val host = account.base.toHttpUrlOrNull() ?: return@withContext false
    if (host.username.isNotEmpty() || host.password.isNotEmpty() || host.query != null || host.fragment != null) {
        return@withContext false
    }
    runCatching { XtreamApi(xtreamEditClient, "NexoTV").verify(account, requireAuth = true) }.isSuccess
}

@Composable
internal fun PhoneXtreamEditDialog(ctx: Context, originalUrl: String, onApplied: () -> Unit, onClose: () -> Unit) {
    val applied by rememberUpdatedState(onApplied)
    val open = remember { AtomicBoolean(false) }
    val checking = remember { AtomicBoolean(false) }
    val localIp = remember { PhoneImport.localIp() }
    val server = remember(originalUrl) {
        PhoneImport {}.apply {
            onXtreamEdit = edit@{ input ->
                if (!open.get() || !checking.compareAndSet(false, true)) return@edit false
                try {
                    val candidate = PlaylistStore.xtreamUrl(input.host, input.user, input.pass) ?: return@edit false
                    runBlocking {
                        if (!verifyEditedXtream(candidate)) return@runBlocking false
                        withContext(Dispatchers.Main.immediate) {
                            val index = PlaylistStore.lists.indexOfFirst { it.url == originalUrl }
                            if (!open.get() || index < 0) return@withContext false
                            val changed = XtreamLogic.fromUrl(candidate) != XtreamLogic.fromUrl(originalUrl)
                            if (changed && !PlaylistStore.changeUrl(ctx, index, candidate)) return@withContext false
                            open.set(false)
                            if (changed && PlaylistStore.isShown(index)) {
                                if (index == PlaylistStore.active) PlaylistStore.reloadAsync(ctx, index)
                                else PlaylistStore.reloadOtherAsync(ctx, index)
                            }
                            applied()
                            true
                        }
                    }
                } finally {
                    checking.set(false)
                }
            }
        }
    }
    var ready by remember(server) { mutableStateOf(false) }
    val closeFocus = remember { FocusRequester() }
    DisposableEffect(server) {
        ready = localIp != null && server.start()
        open.set(ready)
        onDispose {
            open.set(false)
            server.stop()
        }
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(Unit) { focusSoon(500) { runCatching { closeFocus.requestFocus() }.getOrDefault(false) } }
        Column(
            Modifier.widthIn(max = 540.dp).clip(RoundedCornerShape(DS.RadiusL)).background(Tok.GlassStrong).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Xtream am Handy bearbeiten")
            if (ready && localIp != null) {
                val address = "http://$localIp:${server.port}/xtream-edit"
                Hint("Am Handy (im selben WLAN) öffnen:")
                QrWithLabel(address)
                Text(address, raw = true)
                Text("${Lang.tr("Code")}: ${server.code}", raw = true)
            } else Hint("Xtream-Handyseite nicht verfügbar. Netzwerk prüfen.")
            PillButton("Schließen", Modifier.focusRequester(closeFocus), onClick = onClose)
        }
    }
}
