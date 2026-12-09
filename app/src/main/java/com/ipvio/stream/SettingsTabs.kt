package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tabs at the top of a long settings page: one tab per section, only the chosen section is shown below.
 * [names] are the tab labels (German dictionary keys, translated like every other text). [key] keeps the chosen tab
 * per page while the page is open. The content is placed in the parent column of the page, below the tab bar.
 */
@Composable
internal fun SettingsTabs(names: List<String>, key: String, content: @Composable (Int) -> Unit) {
    var tab by remember(key) { mutableIntStateOf(0) }
    val shown = tab.coerceIn(0, names.lastIndex)
    SettingsTabBar(names, shown) { tab = it }
    content(shown)
}

/**
 * The tab bar of the settings pages (T-163): text tabs on a hairline, the chosen one bold with an underline, the focused one
 * a white pill (DESIGN.md 3). With [selectOnFocus] the page switches as soon as a tab is highlighted (View page).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsTabBar(names: List<String>, selected: Int, selectOnFocus: Boolean = false, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            names.forEachIndexed { i, n -> SettingsTab(n, i == selected, selectOnFocus) { onSelect(i) } }
        }
        Box(Modifier.fillMaxWidth().height(DS.Line).background(DS.Hairline))
    }
}

@Composable
private fun SettingsTab(label: String, selected: Boolean, selectOnFocus: Boolean, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    Column(
        Modifier.clip(RoundedCornerShape(DS.RadiusField)).background(if (f) DS.FocusFill else Color.Transparent)
            .onFocusChanged { f = it.isFocused; if (f && selectOnFocus) onClick() }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = if (f) DS.FocusInk else if (selected) Color.White else Muted, fontSize = 18.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
        Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(3.dp).background(if (selected && !f) Color.White else Color.Transparent))
    }
}
