package com.ipvio.stream

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

private const val VPN_DENIED = "Die VPN-Berechtigung wurde nicht erteilt."

/**
 * T-736: the window for a dropped or silent VPN, above every screen. Playback goes on behind it. Not shown in the small picture
 * window; there and while the app is away [VpnNotice] tells it. T-737 adds a form of this window for the blocked app.
 */
@Composable
internal fun VpnWarningHost() {
    val ctx = LocalContext.current
    fun denied() = AppToast.show(ctx, Lang.tr(VPN_DENIED), long = true)
    // Kept while no window is open: the answer of the system's permission window arrives after the warning closed
    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK) AppVpn.reconnect(ctx) else denied()
    }
    val warning = AppVpn.warning ?: return
    if (!AppVpn.inFront || Pip.active) return
    LaunchedEffect(warning) { VpnNotice.cancel(ctx) }
    AskDialog(
        title = VpnNotice.title(warning), text = VpnNotice.text(warning), yes = VPN_RECONNECT,
        onNo = { AppVpn.dismissWarning() }, no = "Schließen", danger = false
    ) {
        AppVpn.dismissWarning()
        // After another VPN app took over, Android asks again; a device without that window must not close the app
        try {
            val i = AppVpn.consentIntent(ctx)
            if (i == null) AppVpn.reconnect(ctx) else consent.launch(i)
        } catch (e: Exception) { denied() }
    }
}

/** T-736: the same as a system notification, only when the permission is already there. */
internal object VpnNotice {
    private const val CHANNEL = "ipvio_vpn"
    private val ID = "vpn:warning".hashCode()

    fun title(w: VpnLogic.Warning): String = if (w == VpnLogic.Warning.GONE) VPN_GONE_TITLE else VPN_SILENT_TITLE

    fun text(w: VpnLogic.Warning): String = if (w == VpnLogic.Warning.GONE) VPN_GONE_TEXT else VPN_SILENT_TEXT

    fun show(c: Context, w: VpnLogic.Warning) {
        runCatching {
            val nm = c.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "VPN", NotificationManager.IMPORTANCE_DEFAULT)
            )
            val open = Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val pi = PendingIntent.getActivity(c, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            @Suppress("DEPRECATION")
            val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(c, CHANNEL) else Notification.Builder(c)
            nm.notify(
                ID,
                b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(Lang.tr(title(w))).setContentText(Lang.tr(text(w)))
                    .setContentIntent(pi).setAutoCancel(true).build()
            )
        }
    }

    fun cancel(c: Context) {
        runCatching { c.getSystemService(NotificationManager::class.java)?.cancel(ID) }
    }
}
