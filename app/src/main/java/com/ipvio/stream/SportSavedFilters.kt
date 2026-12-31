package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipvio.stream.SportSavedFilterLogic.Choice
import com.ipvio.stream.SportSavedFilterLogic.Saved
import com.ipvio.stream.SportSavedFilterLogic.State

// T-754: the saved filters in the list of the sport filter, in both views of the hub. Rules: [SportSavedFilterLogic], store: [SportHubPrefs].

/** What the filter button of the hub shows: its list ([at] = saved filter the cursor starts on) or one step further. One at a time. */
internal sealed interface FilterStep {
    data class Choices(val at: Int? = null) : FilterStep
    /** Menu of the saved filter [i], in the place of the list. */
    data class Menu(val i: Int) : FilterStep
    /** Window that saves the choice as a new filter, or in the place of [i]. */
    data class Save(val i: Int? = null) : FilterStep
    data class Rename(val i: Int) : FilterStep
    data class Delete(val i: Int) : FilterStep
}

/** The saved filters of the profile, as the hub uses them. [tab] = the open tab, [open] opens one. */
internal class HubSavedFilters(private val ctx: Context, private val filter: HubFilter, private val tab: () -> SportHubLogic.Tab, private val open: (SportHubLogic.Tab) -> Unit) {
    val list: List<Saved> get() = SportHubPrefs.savedFilters
    /** Index of the filter that is on, or -1. */
    val active: Int get() = SportSavedFilterLogic.active(list, filter.choice, tab(), SportHubPrefs.hidden())
    val activeName: String? get() = list.getOrNull(active)?.name
    val state: State get() = SportSavedFilterLogic.state(list, filter.choice, active)
    val openTab: SportHubLogic.Tab get() = tab()

    /** Puts the filter on, or off again when it is on. The list closes; a filter with a tab leads the cursor to that tab. */
    fun press(i: Int) {
        val s = list.getOrNull(i) ?: return
        val off = i == active
        filter.step = null
        if (off) { filter.reset(); return }
        filter.choose(s.choice)
        SportSavedFilterLogic.opens(s, SportHubPrefs.hidden())?.let { if (it != tab()) open(it) }
    }

    fun store(next: List<Saved>) = SportHubPrefs.setSavedFilters(ctx, next)
}

/** The choice in words, as on the filter button: "Soccer · In my languages". */
internal fun choiceText(c: Choice, sports: List<String> = c.sports.map { Lang.tr(sportName(it)) }): String = SportFilterLogic.filterLabel(
    sports, c.favOnly, Lang.tr("Alle Sportarten"), Lang.tr("Sportarten"), Lang.tr("Nur Favoriten"), Lang.tr("Favoriten"),
    c.onMine, Lang.tr(ONLY_MINE), Lang.tr(ONLY_MINE_SHORT), c.lang, Lang.tr(MINE_LANG))

/** The same with up to three sports by name: "Soccer, Tennis" says more than "Sports · 2" where a filter is saved. */
internal fun choiceDetail(c: Choice): String {
    val names = SportHubPrefs.SPORT_KEYS.filter { it in c.sports }.map { Lang.tr(sportName(it)) }
    return choiceText(c, SportSavedFilterLogic.sportNames(names))
}

/** Suggested name of a filter, so nobody has to type: the tab it opens and the choice in words. */
internal fun suggestedName(c: Choice, tab: SportHubLogic.Tab?): String =
    SportSavedFilterLogic.cleanName(listOfNotNull(tab?.let { Lang.tr(tabName(it)) }, choiceDetail(c)).joinToString(" · "))

/** The saved filters and "Save this filter", on top of the list; a line parts them from the choices below. [start] = attached to row [at]. */
internal fun LazyListScope.savedFilterRows(filter: HubFilter, saved: HubSavedFilters, at: Int, start: Modifier) {
    itemsIndexed(saved.list, key = { _, s -> "saved:" + s.name }) { i, s ->
        val on = i == saved.active
        OptionRow(s.name, on, (if (i == at) start else Modifier).ticked(on), icon = AIcon.Tag, onHold = { filter.step = FilterStep.Menu(i) }, own = true) { saved.press(i) }
    }
    item(key = "save") {
        val state = saved.state
        // The second line is always there, so the list does not move when a choice below changes what this row can do
        val note = when (state) {
            State.CAN -> choiceDetail(filter.choice)
            State.EMPTY -> Lang.tr(SAVE_EMPTY)
            State.SAVED -> Lang.tr("Gespeichert")
            State.FULL -> Lang.tr(SAVE_FULL).replace("{0}", SportSavedFilterLogic.MAX.toString())
        }
        OptionRow(Lang.tr(SAVE_THIS), false, if (state == State.CAN) Modifier else Modifier.semantics { disabled() }, icon = AIcon.Plus, note = note) {
            if (state == State.CAN) filter.step = FilterStep.Save()
        }
    }
    item(key = "line") { Box(Modifier.padding(horizontal = 14.dp, vertical = 6.dp).fillMaxWidth().height(DS.Line).background(DS.Hairline)) }
}

/** Menu of the saved filter [i], on the filter button in the place of the list. Back leads to the list again. */
@Composable
internal fun SavedFilterMenu(filter: HubFilter, saved: HubSavedFilters, i: Int) {
    val s = saved.list.getOrNull(i) ?: return
    val steps = buildList {
        add("Umbenennen" to FilterStep.Rename(i))
        // Only while something else is chosen
        if (!filter.choice.empty && i != saved.active) add(REPLACE_FILTER to FilterStep.Save(i))
        add("Löschen" to FilterStep.Delete(i))
    }
    OptionPopup(steps.map { it.first }, -1, { filter.step = FilterStep.Choices(i) }, hint = s.name) { filter.step = steps[it].second }
}

/** The windows of the saved filters. Drawn by the hub, not by the filter button: on touch a window takes the page it stands in. */
@Composable
internal fun SavedFilterWindows(filter: HubFilter) {
    val saved = filter.saved ?: return
    val list = saved.list
    when (val step = filter.step) {
        is FilterStep.Save -> SaveWindow(filter.choice, saved.openTab, step.i?.let { list.getOrNull(it) }, { filter.step = FilterStep.Choices(step.i) }) { s ->
            saved.store(SportSavedFilterLogic.put(list, s, step.i))
            filter.step = FilterStep.Choices(step.i ?: saved.list.lastIndex)
        }
        is FilterStep.Rename -> NameDialog(RENAME_FILTER, list.getOrNull(step.i)?.name.orEmpty(), { filter.step = FilterStep.Choices(step.i) }, SportSavedFilterLogic.MAX_NAME) {
            saved.store(SportSavedFilterLogic.rename(list, step.i, it))
            filter.step = FilterStep.Choices(step.i)
        }
        is FilterStep.Delete -> AskDialog(DELETE_FILTER, list.getOrNull(step.i)?.name, yes = "Löschen", rawText = true, onNo = { filter.step = FilterStep.Choices(step.i) }) {
            saved.store(SportSavedFilterLogic.remove(list, step.i))
            filter.step = FilterStep.Choices(step.i)
        }
        else -> {}
    }
}

/**
 * Saves [choice] under a name. The name is suggested and follows the switch of the tab until the user types one; the cursor starts on "Save".
 * [old] = the filter that is replaced: a name the user gave it stays.
 */
@Composable
private fun SaveWindow(choice: Choice, tab: SportHubLogic.Tab, old: Saved?, onDismiss: () -> Unit, onSave: (Saved) -> Unit) {
    // "Live" is a choice of games of its own; every other tab is only a place
    var withTab by remember { mutableStateOf(if (old != null) old.tab != null else tab == SportHubLogic.Tab.LIVE) }
    var typed by remember { mutableStateOf(old?.name?.takeIf { it != suggestedName(old.choice, old.tab) }) }
    val suggested = suggestedName(choice, tab.takeIf { withTab })
    val save = { onSave(Saved(typed?.takeIf { SportSavedFilterLogic.cleanName(it).isNotEmpty() } ?: suggested, choice, tab.takeIf { withTab })) }
    PageWindow(onDismiss) { CompositionLocalProvider(LocalInWindow provides true) {
        val start = rememberStartFocus()
        Box(Modifier.fillMaxSize().background(DS.Scrim).touchScrim(onDismiss).aboveKeyboard(), contentAlignment = Alignment.Center) {
            WindowCard(520.dp, Modifier.touchCard(), scroll = true, gap = 16.dp) {
                WindowTitle(if (old == null) SAVE_THIS else REPLACE_FILTER)
                WindowText(choiceDetail(choice), raw = true)
                Field(typed ?: suggested, { typed = it.take(SportSavedFilterLogic.MAX_NAME) }, "Name", onDone = save, phone = PhoneKeyboardLogic.Mode.SHARED)
                ToggleRow(Lang.tr(OPENS_TAB).replace("{0}", Lang.tr(tabName(tab))), null, withTab) { withTab = it }
                WindowButtons {
                    PillButton("Speichern", Modifier.focusRequester(start), light = true) { save() }
                    PillButton("Abbrechen") { onDismiss() }
                }
            }
        }
    } }
}
