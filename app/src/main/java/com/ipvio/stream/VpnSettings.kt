package com.ipvio.stream

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One local, encrypted profile per protocol. Never send provider files over HTTP. */
@Composable
internal fun VpnSection(ctx: Context) {
    val scope = rememberCoroutineScope()
    val p = AppVpn.protocol
    val version = AppVpn.configVersion
    val has = remember(p, version) { AppVpn.hasConfig(ctx, p) }
    val idle = AppVpn.idle
    val st = AppVpn.state
    var info by remember(p) { mutableStateOf<String?>(null) }
    var user by remember(p, version) { mutableStateOf("") }
    var password by remember(p, version) { mutableStateOf("") }
    var transfer by remember(p) { mutableStateOf("") }
    var transferring by remember(p) { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pair<AppVpn.Protocol, Int>?>(null) }
    var serving by remember(p) { mutableStateOf(false) }
    var noPicker by remember { mutableStateOf(false) }
    val lanStart = rememberLanStart()
    val ip = remember { PhoneImport.localIp() }
    val server = remember(p) { PhoneImport() }
    DisposableEffect(server, idle) {
        if (!idle) { server.stop(); serving = false }
        onDispose { serving = false; server.stop(); server.onVpn = null }
    }
    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val requested = pending
        pending = null
        if (r.resultCode != Activity.RESULT_OK) info = "Die VPN-Berechtigung wurde nicht erteilt."
        else if (requested == (p to version)) {
            AppVpn.connect(ctx, p, version, user, password)
            password = ""
        }
    }
    val importFile: (Uri?) -> Unit = { uri ->
        if (uri != null && uri.scheme == "content") scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching { ctx.contentResolver.openInputStream(uri)?.use { PortableLogic.read(it, OpenVpnLogic.LIMIT + 1) } }.getOrNull()
            }
            info = if (text == null) "Fehler" else AppVpn.save(ctx, p, text.removePrefix("\uFEFF")) ?: "Konfiguration gespeichert."
        } else if (uri != null) {
            info = "Fehler"
        }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) importFile(result.data?.data)
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val data = AppVpn.export(ctx, p, transfer) ?: return@runCatching false
                    ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(data.toByteArray()) } != null
                }.getOrDefault(false)
            }
            info = if (ok) "Sicherung gespeichert." else "Sicherung fehlgeschlagen."
        }
    }
    SectionTitle("VPN")
    val names = AppVpn.Protocol.values().map { it.name }
    if (idle && !serving) SelectRow("VPN", p.name, names, p.ordinal) { AppVpn.choose(ctx, AppVpn.Protocol.values()[it]) }
    else Text(p.name, color = Accent2, fontSize = 18.sp, raw = true)
    if (p == AppVpn.Protocol.OpenVPN) {
        Hint("Choose your provider’s Android OpenVPN profile. Try UDP first or TCP if UDP is blocked.")
        Hint("Use one .ovpn file (up to 256 KiB) with TUN, built-in certificates and no compression. Prefer AES-GCM when offered.")
        if (has && AppVpn.adjusted(ctx)) Hint("IPVIO removed an empty compress option from its saved copy. Your original file is unchanged.")
    } else Hint("WireGuard · .conf")
    if (VpnTraffic.enabled) {
        StatusLine("IPVIO-Killswitch aktiv")
        Hint("IPVIO benötigt einen vollständigen VPN-Tunnel mit DNS. Andere Apps sind nicht geschützt.")
    } else {
        Hint("No kill switch. Traffic may continue outside the VPN if it disconnects. Routes depend on the profile.")
    }
    if (has) {
        val host by androidx.compose.runtime.produceState<String?>(null, p, version) { value = AppVpn.server(ctx, p) }
        host?.let { Text("Server: $it", color = Muted, fontSize = 15.sp, raw = true) }
        StatusLine(when (st) {
            AppVpn.St.ON -> "VPN verbunden"
            AppVpn.St.CONNECTING -> "Verbinde …"
            AppVpn.St.DISCONNECTING -> "VPN trennen …"
            AppVpn.St.UNKNOWN -> "VPN status unknown. Retry disconnect."
            AppVpn.St.ERROR -> AppVpn.message ?: "Fehler"
            AppVpn.St.OFF -> "VPN aus"
        }, color = if (st == AppVpn.St.ERROR || st == AppVpn.St.UNKNOWN) DS.Warning else Accent2)
        val auth = p == AppVpn.Protocol.OpenVPN && AppVpn.needsCredentials(ctx)
        val saved = auth && AppVpn.savedLogin
        AppVpn.warning?.let { Hint(it) }
        if (!idle) {
            if (st != AppVpn.St.DISCONNECTING) PillButton("VPN trennen") { AppVpn.disconnect(ctx) }
        } else if (!serving) {
            if (auth && !saved) {
                Field(user, { user = it }, "Benutzername")
                Field(password, { password = it }, "Passwort", password = true)
            }
            PillButton("VPN verbinden", light = true) {
                if (auth && !saved && (user.isBlank() || password.isEmpty())) { info = "OpenVPN · Username and password required."; return@PillButton }
                info = null
                runCatching {
                    val intent = android.net.VpnService.prepare(ctx)
                    if (intent == null) {
                        AppVpn.connect(ctx, p, version, user, password)
                        password = ""
                    } else { pending = p to version; consent.launch(intent) }
                }.onFailure { pending = null; info = "Die VPN-Berechtigung wurde nicht erteilt." }
            }
        }
        if (!serving) {
            if (auth && idle) {
                ToggleRow("Remember credentials", if (saved) "Saved on this device. Turn off to forget and change login."
                    else "Save after a successful connection. Anyone using IPVIO on this device can use this VPN.", AppVpn.rememberLogin) {
                    AppVpn.setRemember(ctx, it)
                    if (!it && saved) { user = ""; password = "" }
                }
            }
            ToggleRow("Auto-connect", "Connect $p when IPVIO launches. Only one VPN can start automatically.",
                AppVpn.launchProtocol == p) { AppVpn.setLaunch(ctx, it) }
            if (AppVpn.launchProtocol == p && auth && !saved)
                Hint("Auto-connect needs saved credentials. Enable Remember credentials and connect once.")
            if (p == AppVpn.Protocol.OpenVPN)
                ToggleRow("Auto-reconnect", "Warte auf das Netzwerk und versuche dann bis zu dreimal, die Verbindung wiederherzustellen.",
                    AppVpn.reconnect) { AppVpn.setRetry(ctx, it) }
        }
    }
    if (idle && !serving) {
        PillButton(if (has) "Andere Datei auswählen" else "Datei vom Gerät wählen", light = !has) {
            noPicker = false
            info = null
            val launched = sequenceOf(Intent.ACTION_OPEN_DOCUMENT, Intent.ACTION_GET_CONTENT).any { action ->
                val intent = vpnPickerIntent(ctx, action) ?: return@any false
                try {
                    pick.launch(intent)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            }
            if (!launched) {
                noPicker = true
                transferring = true
            }
        }
        if (has) {
            val fm = androidx.compose.ui.platform.LocalFocusManager.current
            ConfirmPill("VPN-Konfiguration löschen") {
                fm.moveAway(androidx.compose.ui.focus.FocusDirection.Down)
                scope.launch { AppVpn.remove(ctx, p); info = null }
            }
        }
        if (noPicker) Text("Auf diesem Gerät gibt es keine Dateiauswahl. Nutze den Import im WLAN.", color = DS.Warning, fontSize = 15.sp)
        PillButton("Encrypted phone transfer", icon = AIcon.Phone) { transferring = !transferring }
    }
    StatusLine(info)
    if (idle && transferring) {
        Hint("On your phone, export an encrypted VPN file from IPVIO. Enter the same transfer password here. Never upload a raw profile.")
        if (!serving) {
            Field(transfer, { transfer = it.take(128) }, "Sync-Passwort (mindestens 8 Zeichen)", password = true)
            if (has) PillButton("Export encrypted VPN file") {
                if (!SyncLogic.validPassphrase(transfer)) info = "Das Sync-Passwort braucht mindestens 8 Zeichen."
                else runCatching { export.launch("ipvio-vpn.json") }.onFailure { noPicker = true }
            }
            PillButton("Import im WLAN starten", icon = AIcon.Phone) {
                if (!SyncLogic.validPassphrase(transfer)) { info = "Das Sync-Passwort braucht mindestens 8 Zeichen."; return@PillButton }
                lanStart {
                    server.onVpn = { encrypted ->
                        val conf = runCatching {
                            PortableLogic.open("vpn-v1", org.json.JSONObject(encrypted), transfer) {
                                android.util.Base64.decode(it, android.util.Base64.NO_WRAP)
                            }
                        }.getOrNull()
                        kotlinx.coroutines.runBlocking(Dispatchers.Main) {
                            if (!serving || conf == null) {
                                info = "Falsches Sync-Passwort. Es wurde nichts geändert."
                                false
                            } else {
                                val error = AppVpn.save(ctx, p, conf)
                                info = error ?: "Konfiguration gespeichert."
                                if (error == null) { server.stop(); serving = false; transfer = "" }
                                error == null
                            }
                        }
                    }
                    serving = server.start()
                    if (!serving) info = "Fehler"
                }
            }
        } else {
            Column(
                Modifier.clip(RoundedCornerShape(DS.RadiusCard)).background(DS.Overlay1).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (ip == null) Text("Das Gerät ist nicht mit einem WLAN verbunden.", color = DS.Warning, fontSize = 16.sp)
                else {
                    Text("Am Handy (im selben WLAN) öffnen:", color = Muted, fontSize = 15.sp)
                    val addr = "http://$ip:${server.port}/"
                    Text(addr, color = Accent2, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                    QrWithLabel(addr)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Code", color = Muted, fontSize = 16.sp)
                        Text(server.code, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                    }
                    Text("IPVIO · ipvio-vpn.json", color = Muted, fontSize = 15.sp)
                }
                PillButton("Import beenden") { server.stop(); serving = false }
            }
        }
    }
    if (!serving) {
        if (VpnTraffic.supported || VpnTraffic.enabled) {
            Hint("Der IPVIO-Killswitch schützt nur IPVIO. Beim Umschalten wird IPVIO neu gestartet.")
            ConfirmPill(
                if (VpnTraffic.enabled) "IPVIO-Killswitch ausschalten und neu starten"
                else "IPVIO-Killswitch einschalten und neu starten",
                danger = VpnTraffic.enabled
            ) {
                if (VpnTraffic.saveForRestart(ctx, !VpnTraffic.enabled)) Profiles.restart(ctx, retireOldProcessFirst = true)
                else info = "Fehler"
            }
        } else {
            Hint("Der IPVIO-Killswitch benötigt Android 13 oder neuer.")
        }
    }
}

private fun vpnPickerIntent(context: Context, action: String): Intent? {
    val intent = Intent(action).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
    val handlers = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
    // The TV stub opens no files, and Android's wildcard GET_CONTENT handler may be a photo-only picker.
    val (excludedHandlers, pickers) = handlers.partition {
        it.activityInfo.packageName == "com.android.tv.frameworkpackagestubs" ||
            it.activityInfo.name.endsWith(".photopicker.PhotoPickerGetContentActivity")
    }
    if (pickers.isEmpty()) return null
    if (excludedHandlers.isEmpty()) return intent
    val excluded = excludedHandlers.map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
    return Intent.createChooser(intent, null).putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, excluded.toTypedArray())
}
