package com.ipvio.stream

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Focus follows a favorite that was just moved: after the move the entry sits in another slot, and the focus would
 * stay on the old slot (now another entry). Only valid for a short time so a stale request can never steal the focus later.
 */
object FavFocus {
    var id: String? by mutableStateOf(null)
        private set
    private var at = 0L

    fun follow(itemId: String) { at = System.currentTimeMillis(); id = itemId }

    fun isFresh() = System.currentTimeMillis() - at < FRESH_MS

    fun consume(itemId: String) { if (id == itemId) id = null }

    /** T-227: focus requesters of the favorite cards composed right now, by item id (main thread only, composition effects). */
    private val cards = HashMap<String, FocusRequester>()
    fun register(itemId: String, fr: FocusRequester) { cards[itemId] = fr }
    fun unregister(itemId: String, fr: FocusRequester) { if (cards[itemId] === fr) cards.remove(itemId) }

    /** T-227: focuses the card of [itemId] at once; false when it is not composed or cannot take the focus. */
    fun request(itemId: String): Boolean = cards[itemId].takeFocus()

    private const val FRESH_MS = 2000L
}

/**
 * The favorite that is "held" for moving with Up/Down (like a category in Live TV, see "Move with Up/Down").
 * Only one favorite at a time; set from the favorite's menu, cleared by OK or Back.
 */
object FavFloat {
    var id: String? by mutableStateOf(null)
        private set

    fun lift(itemId: String) { id = itemId }

    fun put() { id = null }
}

/**
 * While [item] is held (see [FavFloat]): Up/Down move it within [shown], OK puts it down, Back puts it down (and does
 * not leave the tab), Left/Right do nothing. Reads no state while composing except [FavFloat.id].
 */
@Composable
fun Modifier.floatingFav(item: Item, shown: List<Item>): Modifier {
    val ctx = LocalContext.current
    val floating = FavFloat.id == item.id
    BackHandler(enabled = floating) { FavFloat.put() }
    if (!floating) return this
    return this.onPreviewKeyEvent { k ->
        // Key-up is swallowed too, so the release of OK does not open the channel
        if (k.type != KeyEventType.KeyDown) return@onPreviewKeyEvent k.key != Key.Back
        when (k.key) {
            Key.DirectionUp, Key.DirectionDown -> {
                val delta = if (k.key == Key.DirectionUp) -1 else 1
                FavFocus.follow(item.id)
                Library.moveFav(ctx, shown.map { it.id }, item.id, delta)
                true
            }
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> { FavFloat.put(); true }
            Key.Back -> false
            else -> true
        }
    }
}

/** Gives the focus to the favorite that was just moved (see [FavFocus]). Reads no state while composing. */
@Composable
fun Modifier.followFav(itemId: String): Modifier {
    val fr = remember { FocusRequester() }
    DisposableEffect(itemId, fr) { FavFocus.register(itemId, fr); onDispose { FavFocus.unregister(itemId, fr) } }
    LaunchedEffect(itemId) {
        snapshotFlow { FavFocus.id }.collect { target ->
            if (target == itemId && FavFocus.isFresh()) {
                // wait until the menu is closed and the new order is laid out
                delay(200)
                runCatching { fr.requestFocus() }
                FavFocus.consume(itemId)
            }
        }
    }
    return this.focusRequester(fr)
}

/** T-766: the entry that opens the list of places ([FavPlaceMenu]). */
internal const val FAV_PLACE = "An eine Stelle verschieben …"
internal const val FAV_PLACE_HINT = "Neue Stelle wählen"

/**
 * Move entries of [item] inside [shown] (the favorites currently on screen, in display order). Only the moves that are
 * possible are offered. Labels reuse the existing category-sorting texts. [onPlace] = the caller shows [FavPlaceMenu];
 * it must not close its menu for the entry [FAV_PLACE].
 */
fun favMoveActions(ctx: Context, item: Item, shown: List<Item>, onPlace: () -> Unit): List<Triple<String, AIcon?, () -> Unit>> {
    val ids = shown.map { it.id }
    val i = ids.indexOf(item.id)
    if (i < 0) return emptyList()
    val out = ArrayList<Triple<String, AIcon?, () -> Unit>>()
    if (i > 0) out.add(Triple("Nach oben verschieben", AIcon.Up) { FavFocus.follow(item.id); Library.moveFav(ctx, ids, item.id, -1) })
    if (i < ids.lastIndex) out.add(Triple("Nach unten verschieben", AIcon.Down) { FavFocus.follow(item.id); Library.moveFav(ctx, ids, item.id, 1) })
    if (i > 1) out.add(Triple("An den Anfang verschieben", AIcon.Up) { FavFocus.follow(item.id); Library.favToTop(ctx, ids, item.id) })
    // T-766: with two entries, up and down already reach every place
    if (ids.size > 2) out.add(Triple(FAV_PLACE, AIcon.Lists, onPlace))
    return out
}

/** T-766: every place of [shown] in one list; the cursor starts on the place of [item], a pick moves it there. */
@Composable
fun FavPlaceMenu(item: Item, shown: List<Item>, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val ids = shown.map { it.id }
    val rows = remember(ids) { FavOrderLogic.placeRows(shown.map { it.shownTitle }) }
    OptionPopup(rows, ids.indexOf(item.id), onClose, hint = FAV_PLACE_HINT, own = true) { place ->
        onClose()
        val delta = FavOrderLogic.deltaTo(ids, item.id, place)
        if (delta != 0) { FavFocus.follow(item.id); Library.moveFav(ctx, ids, item.id, delta) }
    }
}

/**
 * T-766: the favorites channel list of the Live tab builds only the rows near the screen. A channel moved far away is
 * scrolled to first, so its row exists and takes the cursor ([followFav]).
 */
@Composable
fun FollowMovedRow(list: List<Item>, state: LazyListState) {
    val shown by rememberUpdatedState(list)
    LaunchedEffect(state) {
        snapshotFlow { FavFocus.id }.collect { id ->
            if (id == null || !FavFocus.isFresh()) return@collect
            withFrameNanos { }   // the list has the new order
            val at = shown.indexOfFirst { it.id == id }
            if (at >= 0 && state.layoutInfo.visibleItemsInfo.none { it.index == at }) state.scrollToItem(maxOf(at - 2, 0))
        }
    }
}

/**
 * Menu of a favorite in the Favorites tab (menu key or long OK): move it, or remove it from the favorites.
 * [shown] = the list this entry is part of (live channels, movies or series).
 */
@Composable
fun FavReorderMenu(item: Item, shown: List<Item>, onClose: () -> Unit) {
    val ctx = LocalContext.current
    var placing by remember { mutableStateOf(false) }
    if (placing) { FavPlaceMenu(item, shown, onClose); return }
    val acts = ArrayList<Triple<String, AIcon?, () -> Unit>>()
    // Held like a category in Live TV: Up/Down move it, the menu closes. Not on touch (no D-pad there), as for categories.
    if (!isTouch() && shown.size > 1) acts.add(Triple("Mit Hoch/Runter verschieben", AIcon.Up) { FavFloat.lift(item.id); FavFocus.follow(item.id) })
    acts.addAll(favMoveActions(ctx, item, shown) { placing = true })
    acts.add(Triple("Aus Favoriten entfernen", AIcon.Star) {
        // T-227 (audit B4): the lists have no keys, so the next card moves into the freed slot and keeps the cursor; only the
        // last card loses it: move the cursor to the card before it first (at once, and once more after the menu is closed)
        FocusRemoveLogic.targetKeys(shown.map { it.id }, item.id, slotKeeps = true)?.firstOrNull()?.let { prev ->
            FavFocus.request(prev)
            FavFocus.follow(prev)
        }
        Library.toggleFav(ctx, item.id)
    })
    OptionPopup(acts.map { it.first }, -1, onClose, acts.map { it.second }) { i -> if (acts[i].first != FAV_PLACE) onClose(); acts[i].third() }
}
