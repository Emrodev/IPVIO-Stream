package com.ipvio.stream

import androidx.compose.foundation.border
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** State of the "Phone search" display (button at the bottom of the sidebar, card with QR code above everything). */
object RemoteUi {
    var show by mutableStateOf(false)
    var phone by mutableStateOf(false)
}

/**
 * Card with a large QR code. The server keeps running when the card is closed (the phone stays connected).
 */
@Composable
fun RemoteOverlay(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val focus = remember { FocusRequester() }
    val ip = remember { PhoneImport.localIp() }
    val lanStart = rememberLanStart()
    val scope = rememberCoroutineScope()
    var secure by remember { mutableStateOf<SecureRemoteServer?>(null) }
    var qrExpired by remember(secure) { mutableStateOf(false) }
    LaunchedEffect(secure) {
        val session = secure ?: return@LaunchedEffect
        while (session.canPair) delay(1000)
        qrExpired = true
    }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var browser by remember { mutableStateOf(RemoteHub.browserSession()) }
    fun startEncrypted(replace: Boolean = false) {
        if (ip == null || busy) return
        lanStart {
            busy = true
            scope.launch {
                secure = withContext(Dispatchers.IO) {
                    if (replace) SecureRemoteTv.stop()
                    runCatching { SecureRemoteTv.start(ip) }.getOrNull()
                }
                failed = secure == null
                busy = false
            }
        }
    }
    LaunchedEffect(Unit) { startEncrypted() }
    fun close() { RemoteUi.show = false }
    BackHandler { close() }
    LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(150)) { runCatching { focus.requestFocus() }.getOrDefault(false) } }   // T-230 (C2): as soon as it can take the focus
    androidx.compose.foundation.layout.Box(
        modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f))
            // Back closes the card with ONE press, whatever has the focus (the BackHandler alone needed two presses on the Fire TV)
            .onPreviewKeyEvent { ev ->
                if (ev.key == Key.Back) { if (ev.type == KeyEventType.KeyDown) close(); true } else false
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.widthIn(max = 640.dp).clip(RoundedCornerShape(DS.RadiusPanel)).background(Tok.GlassStrong).border(DS.Line, DS.Hairline, RoundedCornerShape(DS.RadiusPanel))
                .then(if (SettingsTouchLogic.cardScrolls(isTouch())) Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()) else Modifier)   // T-224j (P2)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Phone remote", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            val session = secure
            val fallback = browser
            when {
                ip == null -> Text("Connect this TV to your local network.", color = DS.Warning)
                busy -> Text("Starting encrypted remote…", color = Muted)
                failed -> PillButton("Retry encrypted remote") { startEncrypted() }
                session?.isPaired == true -> Text("Android phone paired", color = Accent2)
                session?.canPair == true && !qrExpired && fallback == null -> {
                    QrImage(session.pairing.qr(), 255.dp)
                    Text("Open TV remote in IPVIO on your Android phone and scan this QR.", color = Muted)
                }
                session != null && fallback == null -> PillButton("Refresh pairing QR") { startEncrypted(replace = true) }
                session == null -> PillButton("Start encrypted remote") { startEncrypted() }
            }
            if (session?.isPaired == true && !busy) {
                PillButton("Disconnect paired phone") { SecureRemoteTv.stop(); secure = null }
            }
            if (fallback == null && ip != null) {
                PillButton("Enable browser remote (unencrypted)") {
                    lanStart { browser = RemoteHub.start(ctx) }
                }
            } else if (fallback != null && ip != null) {
                val addr = "http://$ip:${fallback.port}/r"
                Text("Browser remote uses HTTP. Use it only on a trusted network.", color = DS.Warning)
                QrImage("$addr#code=${fallback.code}", 200.dp)
                Text(addr, color = Accent2, fontSize = 19.sp, raw = true)
                Text(fallback.code, color = Color.White, fontSize = 24.sp, raw = true)
                PillButton("Turn off browser remote") { RemoteHub.stop(); browser = null }
            }
            PillButton("Schließen", Modifier.focusRequester(focus), light = true) { close() }
        }
    }
}
