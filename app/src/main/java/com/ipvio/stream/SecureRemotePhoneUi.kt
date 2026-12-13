package com.ipvio.stream

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.ipvio.stream.RemoteKeyLogic.Key as RemoteKey
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.net.Socket

@Composable
internal fun SecureRemotePhoneDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lanStart = rememberLanStart()
    var client by remember { mutableStateOf<SecureRemoteClient?>(null) }
    var capture by remember { mutableStateOf<File?>(null) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    fun connect(open: () -> InputStream?) {
        scope.launch {
            val pairing = withContext(Dispatchers.IO) { readRemoteQr(open) }
            capture = null
            if (pairing == null) {
                status = "No IPVIO remote QR was found. Fill the camera frame with the TV’s QR code and try again."
                busy = false
                return@launch
            }
            busy = false
            lanStart {
                busy = true
                scope.launch {
                    client = withContext(Dispatchers.IO) {
                        runCatching {
                            SecureRemoteClient(pairing) {
                                if (VpnTraffic.enabled) VpnTraffic.socketFactory.createSocket() else Socket()
                            }.takeIf { it.pair() }
                        }.getOrNull()
                    }
                    status = if (client == null) "Could not pair. Open the encrypted remote QR on the TV and check your connection." else ""
                    busy = false
                }
            }
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = capture
        if (success && file != null) connect { file.inputStream() }
        else { capture = null; busy = false }
    }
    val pickPicture = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) connect { context.contentResolver.openInputStream(uri) }
        else busy = false
    }
    DisposableEffect(capture) {
        val file = capture
        onDispose { file?.delete() }
    }

    fun send(key: RemoteKeyLogic.Key) {
        val peer = client ?: return
        if (busy) return
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { peer.send(key) }.getOrNull() }
            status = when (result) {
                true -> ""
                false -> "Open IPVIO on the TV, then try again."
                null -> "The TV stopped responding. Open its remote screen and pair again."
            }
            if (result == null) client = null
            busy = false
        }
    }

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.background(Tok.GlassStrong, RoundedCornerShape(DS.RadiusPanel)).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Encrypted TV remote", color = Color.White, fontSize = 23.sp)
            if (client == null) {
                Text("Open the phone remote on your TV. Both devices must be on the same local network.", color = Muted)
                PillButton("Scan TV QR", icon = AIcon.Phone) {
                    if (!busy) {
                        runCatching {
                            val dir = File(context.cacheDir, "remote-qr").apply { mkdirs() }
                            val file = File.createTempFile("pairing-", ".jpg", dir)
                            capture = file
                            busy = true
                            takePicture.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file))
                        }.onFailure {
                            busy = false
                            status = "Could not open the camera. Choose a picture of the QR instead."
                        }
                    }
                }
                PillButton("Choose QR picture") {
                    if (!busy) {
                        busy = true
                        runCatching { pickPicture.launch("image/*") }.onFailure { busy = false }
                    }
                }
            } else {
                RemoteButtons(listOf("↑" to RemoteKey.UP), ::send)
                RemoteButtons(listOf("←" to RemoteKey.LEFT, "OK" to RemoteKey.OK, "→" to RemoteKey.RIGHT), ::send)
                RemoteButtons(listOf("↓" to RemoteKey.DOWN), ::send)
                RemoteButtons(listOf("Back" to RemoteKey.BACK, "Play / Pause" to RemoteKey.PLAY_PAUSE), ::send)
                RemoteButtons(listOf("CH −" to RemoteKey.CH_DOWN, "CH +" to RemoteKey.CH_UP, "Mute" to RemoteKey.MUTE), ::send)
                RemoteButtons(listOf("Guide" to RemoteKey.GUIDE, "Live TV" to RemoteKey.LIVE), ::send)
            }
            if (status.isNotEmpty()) Text(status, color = DS.Warning)
            PillButton(if (client == null) "Schließen" else "Disconnect", light = true, onClick = onClose)
        }
    }
}

@Composable
private fun RemoteButtons(buttons: List<Pair<String, RemoteKeyLogic.Key>>, send: (RemoteKeyLogic.Key) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        buttons.forEach { (label, key) -> SmallPill(label) { send(key) } }
    }
}

private fun readRemoteQr(open: () -> InputStream?): RemotePairing? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
    val bitmap = open()?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return null
    try {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val image = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(bitmap.width, bitmap.height, pixels)))
        RemotePairing.parse(QRCodeReader().decode(image).text)
    } finally {
        bitmap.recycle()
    }
}.getOrNull()
