package com.ipvio.stream

import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/*
 * T-381: help on the phone. The TV shows a QR code that opens the matching page of the help website; on a phone or tablet
 * a button opens the page in the browser. Links come from [HelpLinkLogic] and never carry a playlist address or a login.
 * Texts are German source texts, translated through DictT381.
 */

private fun helpUrl(ctx: Context, target: HelpLinkLogic.Target): String =
    HelpLinkLogic.url(target, Lang.code(), appVersion(ctx), Build.MODEL.orEmpty())

/** QR code with its label, next to an error message. Not focusable, so it changes nothing for the remote. TV only. */
@Composable
internal fun HelpQr(target: HelpLinkLogic.Target, size: Dp = 190.dp) {
    val ctx = LocalContext.current
    val url = remember(target, Lang.code()) { helpUrl(ctx, target) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        QrImage(url, size)
        Text("Hilfe am Handy", color = Color.White, fontSize = DS.TextLead, fontWeight = FontWeight.SemiBold)
        Text("Mit der Handy-Kamera scannen", color = Muted, fontSize = DS.TextHint)
    }
}

/** Opens the help page in the browser (phone and tablet). */
internal fun openHelp(ctx: Context, target: HelpLinkLogic.Target) = openWebLink(ctx, helpUrl(ctx, target))

/** "Help" button for the error of the "Add playlist" screen: big QR code on TV, browser on touch. Nothing without an error. */
@Composable
internal fun PlaylistHelpButton(compact: Boolean) {
    val target = HelpLinkLogic.forPlaylist(PlaylistStore.error) ?: return
    val ctx = LocalContext.current
    val touch = isTouch()
    var open by remember { mutableStateOf(false) }
    val click = { if (touch) openHelp(ctx, target) else open = true }
    if (compact) FocusButton("Hilfe", compact = true) { click() }
    else ListButton("Hilfe", Modifier.fillMaxWidth(), center = true) { click() }
    if (open) HelpDialog(target) { open = false }
}

/** The QR code at full size; Back or OK closes it. */
@Composable
private fun HelpDialog(target: HelpLinkLogic.Target, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val url = remember(target, Lang.code()) { helpUrl(ctx, target) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val close = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(100)) { runCatching { close.requestFocus() }.getOrDefault(false) } }
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.9f)).clickable { onClose() }.focusRequester(close).focusable(),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp), verticalAlignment = Alignment.CenterVertically) {
                QrImage(url, 400.dp)
                Column(Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Hilfe am Handy", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(HELP_SCAN, color = Muted, fontSize = 18.sp, lineHeight = 26.sp)
                    Text("Zurück oder OK schließt das Bild.", color = Muted, fontSize = 15.sp)
                }
            }
        }
    }
}

internal const val HELP_SCAN = "Scanne den Code mit der Handy-Kamera. Am Handy öffnet sich die passende Lösung. Das geht auch über mobile Daten."
internal const val HELP_ALL = "Alle Anleitungen und Lösungen, Schritt für Schritt. Scanne den Code mit der Handy-Kamera."
internal const val HELP_PRIVACY = "Im Code stehen nur Thema, Fehlercode, Sprache, App-Version und Gerätemodell. Playlist-Adressen, Zugangsdaten und Sendernamen sind nie enthalten."

/** Settings > Help: the way to all guides. */
@Composable
internal fun HelpPage(ctx: Context) {
    val touch = isTouch()
    if (touch) PillButton("Hilfe im Browser öffnen", light = true) { openHelp(ctx, HelpLinkLogic.ALL) }
    else {
        Hint(HELP_ALL)
        QrImage(remember(Lang.code()) { helpUrl(ctx, HelpLinkLogic.ALL) }, 260.dp)
        Text(HelpLinkLogic.SITE_SHORT, color = Accent2, fontSize = 20.sp, fontWeight = FontWeight.Bold, raw = true)
    }
    Hint(HELP_PRIVACY)
}
