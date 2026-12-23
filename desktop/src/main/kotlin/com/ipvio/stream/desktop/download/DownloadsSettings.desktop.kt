package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Settings > Downloads of the Windows app: the rows of the Android page without the storage place (one folder) and without
 * "Wi-Fi only" (a PC does not tell whether a connection costs money).
 */
@Composable
fun DownloadsSettings(ctx: Context) {
    val dayChoices = listOf(0, 14, 30, 90)
    var autoIdx by remember { mutableStateOf(dayChoices.indexOf(DownloadStore.autoDeleteDays(ctx)).coerceAtLeast(0)) }
    SelectRow("Automatisch löschen", if (autoIdx == 0) "Aus" else Lang.tr("{0} Tage").replace("{0}", dayChoices[autoIdx].toString()),
        listOf("Aus", "14 Tage", "30 Tage", "90 Tage"), autoIdx, active = autoIdx > 0,
        help = listOf("Nicht genutzte Downloads werden nach der gewählten Zeit gelöscht. Als genutzt gilt der Tag, an dem du den Download zuletzt abgespielt hast.")) { i ->
        autoIdx = i
        DownloadStore.setAutoDeleteDays(ctx, dayChoices[i])
    }
    DownloadList(ctx)
}
