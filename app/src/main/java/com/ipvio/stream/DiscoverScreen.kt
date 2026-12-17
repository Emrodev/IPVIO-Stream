package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ipvio.stream.DiscoverMenuLogic as L

/**
 * T-275e: tells the sidebar and the Discover screen that a Discover switch changed, so they read `ipvio_discover` again.
 * Nothing else: the switches themselves live in [DiscoverStore].
 */
object DiscoverGate {
    var version by mutableIntStateOf(0)
        private set

    fun changed() { version++ }
}

/** Menu entry of Discover for the active profile ([L.entry]). Reads one small preferences file; nothing is computed. */
fun discoverEntry(ctx: android.content.Context): L.Entry {
    val s = DiscoverStore.settings(ctx)
    return L.entry(DiscoverSettingsLogic.effectiveOn(s.on, MetaRepo.enabled()), s.menuOff)
}

/**
 * T-275e: the Discover screen (menu area [MenuLogic.DISCOVER]), shell only. Header with the name, the subtitle and a
 * "Settings" pill that opens Settings > Discover. States ([L.screen]): no TMDB key (button to Settings > API keys), Discover
 * off ("Turn on"), ready. The picker and the results follow in T-275f and replace the ready state. Nothing runs here: no
 * TMDB request, no candidate pool (T-275f builds it when the picker needs it and calls `DiscoverPool.release()` on leaving).
 */
@Composable
fun DiscoverScreen(tab: Int, onTab: (Int) -> Unit) {
    val ctx = LocalContext.current
    val sideFocus = remember { FocusRequester() }
    SideEffect { ContentFocus.tab = MenuLogic.DISCOVER }
    val keyWorks = remember { MetaRepo.enabled() }
    val version = DiscoverGate.version
    val on = remember(version, Profiles.active) { DiscoverSettingsLogic.effectiveOn(DiscoverStore.settings(ctx).on, keyWorks) }
    val state = L.screen(keyWorks, on)
    val openSettings: (Int) -> Unit = { page -> SettingsNav.openPage = page; onTab(MenuLogic.SETTINGS) }

    // The sidebar padding goes on the content only (as on the Downloads tab)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().sidebarPad().padding(start = 48.dp, end = DS.PageX, top = 28.dp).returnLevel(),
            verticalArrangement = Arrangement.spacedBy(dpx(14))
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    // "Discover" is a name and is not translated (as the settings tile)
                    Text("Discover", color = Tok.TextHi, fontSize = spx(36), fontWeight = FontWeight.ExtraBold)
                    Text(DiscoverSettingsLogic.TILE_SUB, color = Tok.TextLow, fontSize = spx(19))
                }
                // Ready: the only button of the shell, so it takes the focus from the sidebar
                SmallPill(L.SETTINGS, if (state == L.Screen.READY) Modifier.focusRequester(ContentFocus.req) else Modifier, icon = AIcon.Gear) {
                    openSettings(SettingsNav.DISCOVER)
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                when (state) {
                    L.Screen.NO_KEY -> EmptyState(
                        AIcon.Star, L.NO_KEY_TITLE, L.NO_KEY_TEXT,
                        action = L.NO_KEY_ACTION, actionModifier = Modifier.focusRequester(ContentFocus.req)
                    ) { openSettings(SettingsNav.API_KEYS) }
                    L.Screen.OFF -> EmptyState(
                        AIcon.Sparkle, L.OFF_TITLE, L.OFF_TEXT,
                        action = L.TURN_ON, actionModifier = Modifier.focusRequester(ContentFocus.req)
                    ) {
                        DiscoverStore.setFlag(ctx, DiscoverPrefsLogic.K_ON, true)
                        DiscoverGate.changed()
                    }
                    // T-275f: picker and results
                    L.Screen.READY -> EmptyState(AIcon.Sparkle, "Discover", DiscoverSettingsLogic.TILE_SUB)
                }
            }
        }
        Sidebar(tab, onTab, Modifier.align(SidebarPrefs.align()), sideFocus) { }
    }
}
