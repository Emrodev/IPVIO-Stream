package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    // T-276h: after a restore the consent is missing on this device: the switch shows off and asks again
    val on = s.mayLoad(keyWorks)
    var ask by remember { mutableStateOf(false) }
    var askAnime by remember { mutableStateOf(false) }
    var askKids by remember { mutableStateOf(false) }
    // T-276g: a change that opens the Kids hub for more titles waits for the PIN of the profile
    var pinFor by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinErr by remember { mutableStateOf<String?>(null) }
    fun guarded(after: SmartCatPrefsLogic.Settings, change: () -> Unit) {
        if (SmartCatPrefsLogic.loosensKids(s, after) && Parental.hasPinFor(ctx, Profiles.active)) { pinErr = null; pinFor = change } else change()
    }

    ToggleRow(T.MAIN, T.MAIN_DESC, on) { v ->
        if (!keyWorks) return@ToggleRow
        if (v && !s.consent) ask = true
        else { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_ON, v); SmartCatFetch.restart(ctx) }
    }
    if (!keyWorks) Hint(T.NO_KEY)
    if (on) {
        // T-276f: the Anime hub asks again, because its lists raise the number of requests
        ToggleRow(T.ANIME_HUB, T.ANIME_HUB_DESC, s.animeHub(keyWorks)) { v ->
            if (v && !s.consentAnime) askAnime = true
            else { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_ANIME, v); SmartCatFetch.restart(ctx) }
        }
        if (s.animeHub(keyWorks)) ToggleRow(T.HIDE_ANIME, T.HIDE_DESC, s.hideAnime) { v ->
            SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_HIDE_ANIME, v)
        }
        // T-276g: the Kids hub has its own consent: its lists and one request per title for the age rating
        ToggleRow(T.KIDS_HUB, T.KIDS_HUB_DESC, s.kidsHub(keyWorks)) { v ->
            if (v && !s.consentKids) askKids = true
            else { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_KIDS, v); SmartCatFetch.restart(ctx) }
        }
        if (s.kidsHub(keyWorks)) {
            val country = SmartCatFetch.country()
            val steps = SmartCatLogic.AGE_STEPS
            val names = steps.map { Lang.tr(T.ageName(it, country)) }
            val selected = steps.indexOf(s.kidsAge).coerceAtLeast(0)
            SelectRow(T.AGE_LABEL, names[selected], names, selected) { i ->
                val age = steps[i]
                guarded(s.copy(kidsAge = age)) { SmartCatSettings.setKidsAge(ctx, age) }
            }
            ToggleRow(T.UNRATED, T.UNRATED_DESC, s.kidsUnrated) { v ->
                guarded(s.copy(kidsUnrated = v)) { SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_KIDS_UNRATED, v) }
            }
            if (SmartCatFetch.agesAll > 0) Hint(T.ages(SmartCatFetch.agesDone, SmartCatFetch.agesAll))
            ToggleRow(T.HIDE_KIDS, T.HIDE_DESC, s.hideKids) { v -> SmartCatSettings.setFlag(ctx, SmartCatPrefsLogic.K_HIDE_KIDS, v) }
        }
        if (s.kids) {
            Hint(T.NOT_A_LOCK)
            PillRow { PillButton(T.OPEN_PROFILES) { SettingsNav.openPage = SettingsNav.PROFILES } }
        }
        val lists = remember(s) { s.lists() }
        val progress by produceState<Pair<Int, Int>?>(null, s, SmartCatFetch.running, SmartCatFetch.pages / 5) {
            if (s.consent) value = withContext(BgWork.io) { runCatching { SmartCatLogic.progress(SmartCatStore.get(ctx).states(), lists) }.getOrNull() } ?: value
        }
        progress?.let { (ready, all) -> Hint(if (SmartCatFetch.running) T.loading(ready, all) else T.loaded(ready, all)) }
        SmartCatTitles.coverage?.let { (withId, all) -> Hint(T.coverage(withId, all)) }
        PillRow { PillButton(T.UPDATE) { SmartCatFetch.restart(ctx, refresh = true) } }
        Hint(T.minHint(SmartCatLogic.MIN_TITLES))
        T.GROUPS.forEach { (heading, colls) ->
            SectionTitle(heading)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                colls.forEach { (key, name) ->
                    ChoiceChip(name, s.collOn(key)) { SmartCatSettings.setCollection(ctx, key, !s.collOn(key)); SmartCatFetch.restart(ctx) }
                }
            }
        }
    }
    if (ask) ConsentDialog(T.askText(SmartCatLogic.maxRequests(s.lists())), onCancel = { ask = false }) {
        ask = false
        SmartCatSettings.agree(ctx)
        SmartCatFetch.restart(ctx)
    }
    if (askAnime) ConsentDialog(T.askText(SmartCatLogic.maxRequests(s.copy(anime = true).lists(animeLists = true))), onCancel = { askAnime = false }) {
        askAnime = false
        SmartCatSettings.agreeAnime(ctx)
        SmartCatFetch.restart(ctx)
    }
    if (askKids) {
        // The number depends on the titles of the playlist, so it is counted first
        val requests by produceState<Int?>(null) {
            value = withContext(BgWork.io) { runCatching { SmartCatFetch.kidsRequests(ctx, s) }.getOrNull() }
        }
        val n = requests
        if (n == null) Hint(T.COUNTING)
        else ConsentDialog(T.askKidsText(n), onCancel = { askKids = false }) {
            askKids = false
            SmartCatSettings.agreeKids(ctx)
            SmartCatFetch.restart(ctx)
        }
    }
    pinFor?.let { change ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { pinFor = null }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val shape = RoundedCornerShape(DS.RadiusPanel)
            Column(Modifier.width(420.dp).clip(shape).background(Surf).border(DS.Line, DS.Hairline, shape).padding(24.dp)) {
                PinPad(T.PIN_TITLE, T.PIN_HINT, pinErr, {
                    if (Parental.verify(ctx, it)) { pinFor = null; change() } else pinErr = Parental.pinError()
                }, { pinFor = null })
            }
        }
    }
}

/** The question before the first request. Focus starts on "Cancel", so a stray OK press agrees to nothing. */
@Composable
private fun ConsentDialog(text: String, onCancel: () -> Unit, onAgree: () -> Unit) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(100)) { runCatching { cancelFocus.requestFocus() }.getOrDefault(false) } }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onCancel, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(DS.RadiusPanel)
        Column(
            Modifier.width(560.dp).clip(shape).background(Surf).border(DS.Line, DS.Hairline, shape).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(T.ASK_TITLE, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(text, color = Muted, fontSize = DS.TextHint, lineHeight = 22.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(T.CANCEL, Modifier.focusRequester(cancelFocus), light = true) { onCancel() }
                PillButton(T.AGREE) { onAgree() }
            }
        }
    }
}
