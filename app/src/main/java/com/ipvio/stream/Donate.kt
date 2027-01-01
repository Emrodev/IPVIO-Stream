package com.ipvio.stream

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Donation links of the developer (PayPal, Ko-Fi). The app stays free – these are only voluntary thank-you links. */
object Donate {
    const val URL = "https://www.paypal.com/ncp/payment/EUSU4WAGRJNXY"
    /** Short form for display (without https://). */
    val SHORT: String get() = URL.removePrefix("https://www.")
    const val KOFI_URL = "https://ko-fi.com/ipviodev"
    /** Short form of the Ko-Fi link for display (without https://). */
    val KOFI_SHORT: String get() = KOFI_URL.removePrefix("https://")
}

/**
 * Settings > Donate: the text of the maintainer (T-772), QR code and links (no button: TVs often have no browser). The links stand beside
 * the QR code (not on a phone held upright), so the page fits a TV screen: a remote cannot scroll a page with nothing to focus.
 */
@Composable
internal fun DonateSection(ctx: Context) {
    SectionTitle(SUPPORT_HEADING)
    Hint(SUPPORT_INTRO)
    Hint(SUPPORT_HELPS)
    val touch = isTouch()
    val link: @Composable (String, String) -> Unit = { text, url ->
        // T-224l (P11, D8): on touch a tap opens the existing link in the browser; TV keeps plain text (TVs often have no browser)
        Text(text, color = Accent2, fontSize = 18.sp, fontWeight = FontWeight.Bold, raw = true, modifier = donateLinkModifier(ctx, url, touch))
    }
    val texts: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // T-224l (P11): on touch the text does not ask to scan with the camera of the same phone
            Text(RestTouchLogic.donateQrKey(touch), color = Muted, fontSize = 15.sp)
            link("Ko-fi: " + Donate.KOFI_SHORT, Donate.KOFI_URL)
            link("PayPal: " + Donate.SHORT, Donate.URL)
        }
    }
    // T-772: a phone held upright has no room beside the QR code
    if (Design.narrow) {
        QrImage(Donate.URL, 160.dp)
        texts()
    } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        QrImage(Donate.URL, 160.dp)
        texts()
    }
    DonateClosing(touch)
}

/**
 * The closing lines. Only where they do not fit a TV screen (large display and text size) they are a focus stop, so that Down from the
 * Back arrow scrolls to them. A finger scrolls by itself.
 */
@Composable
private fun DonateClosing(touch: Boolean) {
    val screen = LocalView.current
    var stop by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .onGloballyPositioned { if (RestTouchLogic.donateClosingFocus(touch, it.positionInRoot().y + it.size.height, screen.height)) stop = true }
            .then(
                if (!stop) Modifier
                else Modifier.border(DS.PictureFocusBorder, if (focused) DS.FocusFill else Color.Transparent, RoundedCornerShape(DS.RadiusCard))
                    .onFocusChanged { focused = it.isFocused }.focusable().padding(6.dp)
            ),
        verticalArrangement = Arrangement.spacedBy(SettingsDensityLogic.DENSE.pageGap.dp)
    ) {
        Hint(SUPPORT_FREE)
        Hint(SUPPORT_THANKS)
    }
}

/** Tap target of a donation link: only on touch and only for the fixed links of [Donate] (see [RestTouchLogic.donateTapOpens]). */
@Composable
private fun donateLinkModifier(ctx: Context, url: String, touch: Boolean): Modifier =
    if (RestTouchLogic.donateTapOpens(touch, url)) Modifier.touchTarget().clickable { openWebLink(ctx, url) } else Modifier

/** Opens a fixed https link of the app (donation, help website) in the browser. */
internal fun openWebLink(ctx: Context, url: String) {
    val i = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (ctx !is android.app.Activity) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        ctx.startActivity(i)
    } catch (e: Exception) {
        AppToast.show(ctx, Lang.tr("Keine App zum Öffnen des Links gefunden"), true)
    }
}
