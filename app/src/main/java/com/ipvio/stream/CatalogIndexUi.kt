package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** T-385: progress of the slow title index under the active Stalker playlist in Settings > Playlists, with a thin bar. */
@Composable
fun CatalogIndexLine() {
    val st = CatalogIndex.state ?: return
    Column {
        Text(CatalogIndexLogic.line(st.read, st.all, st.titles, st.leftMs, st.paused, st.complete, Lang::tr),
            color = if (st.paused) Muted else Accent2, fontSize = 15.sp, maxLines = 1, raw = true)
        if (!st.complete && st.all > 0 && st.read < st.all) {
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(DS.ProgressHeight)) {
                Box(Modifier.fillMaxSize().background(DS.KeyTrack))
                Box(Modifier.fillMaxWidth(StalkerFindLogic.progressFraction(st.read, st.all)).fillMaxHeight().background(if (st.paused) Muted else Accent2))
            }
        }
    }
}
