package com.ipvio.stream

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DonateSection() {
    SectionTitle("Spende")
    Hint("NexoTV is free, ad-free and open source (GPL-3.0). Donations are voluntary and do not unlock any features.")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Image(
            painter = painterResource(R.drawable.buycoffee_qr),
            contentDescription = "BuyCoffee.to QR",
            modifier = Modifier.size(160.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.buycoffee_profile_url).removePrefix("https://"),
                color = Accent2,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                raw = true
            )
            Text("Mit der Handy-Kamera scannen", color = Muted, fontSize = 15.sp)
        }
    }
}
