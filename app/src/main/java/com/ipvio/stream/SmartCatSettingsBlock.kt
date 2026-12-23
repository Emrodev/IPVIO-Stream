package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.ipvio.stream.SmartCatTexts as T
import kotlinx.coroutines.withContext

/**
 * T-276d: Settings > Genres & categories > Smart categories. Main switch, state of the loading, "Update now" and one chip per
 * collection. The first time the switch goes on a dialog shows the number of TMDB requests; without a yes it stays off.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SmartCatSettingsBlock(ctx: Context) {
    val keyWorks = remember { MetaRepo.enabled() }
    val s = remember(SmartCatSettings.version, Profiles.active) { SmartCatSettings.settings(ctx) }
    val on = s.active(keyWorks)
    var ask by remember { mutableStateOf(false) }
    var askAnime by remember { mutableStateOf(false) }

    ToggleRow(T.MAIN, T.MAIN_DESC, on) { v ->
        if (!keyWorks) return@ToggleRow
        if (v && !s.consent) ask = true
        else { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_ON, v); SmartCatFetch.restart(ctx) }
    }
    if (!keyWorks) SettingBox { Hint(T.NO_KEY) }
    if (on) {
        // T-276f: the Anime hub asks again, because its lists raise the number of requests
        ToggleRow(T.ANIME_HUB, T.ANIME_HUB_DESC, s.animeHub(keyWorks)) { v ->
            if (v && !s.consentAnime) askAnime = true
            else { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_ANIME, v); SmartCatFetch.restart(ctx) }
        }
        val lists = remember(s) { s.lists() }
        val progress by produceState<Pair<Int, Int>?>(null, s, SmartCatFetch.running, SmartCatFetch.pages / 5) {
            if (s.consent) value = withContext(BgWork.io) { runCatching { SmartCatLogic.progress(SmartCatStore.get(ctx).states(), lists) }.getOrNull() } ?: value
        }
        // T-479: state and collections each in one box, as on the other settings pages (B-595)
        SettingBox {
            progress?.let { (ready, all) -> Hint(if (SmartCatFetch.running) T.loading(ready, all) else T.loaded(ready, all)) }
            SmartCatTitles.coverage?.let { (withId, all) -> Hint(T.coverage(withId, all)) }
            PillRow { PillButton(T.UPDATE) { SmartCatFetch.restart(ctx, refresh = true) } }
            Hint(T.minHint(SmartCatLogic.MIN_TITLES))
        }
        T.GROUPS.forEach { (heading, colls) ->
            SectionTitle(heading)
            SettingBox {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    colls.forEach { (key, name) ->
                        ChoiceChip(name, s.collOn(key)) { SmartCatSettings.setCollection(ctx, key, !s.collOn(key)); SmartCatFetch.restart(ctx) }
                    }
                }
            }
        }
    }
    if (ask) ConsentDialog(SmartCatLogic.maxRequests(s.lists()), onCancel = { ask = false }) {
        ask = false
        SmartCatSettings.agree(ctx)
        SmartCatFetch.restart(ctx)
    }
    if (askAnime) ConsentDialog(SmartCatLogic.maxRequests(s.copy(anime = true).lists(animeLists = true)), onCancel = { askAnime = false }) {
        askAnime = false
        SmartCatSettings.agreeAnime(ctx)
        SmartCatFetch.restart(ctx)
    }
}

/** The question before the first request. The shared question window puts the focus on "Cancel", so a stray OK agrees to nothing. */
@Composable
private fun ConsentDialog(requests: Int, onCancel: () -> Unit, onAgree: () -> Unit) =
    AskDialog(T.ASK_TITLE, T.askText(requests), yes = T.AGREE, onNo = onCancel, no = T.CANCEL, danger = false, onYes = onAgree)
