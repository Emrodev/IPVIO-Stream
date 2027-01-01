package com.ipvio.stream

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay

/**
 * T-765: the window of the search inside a Movies or Series list. The input is the one of "Search channels" in Live TV (the
 * app's keyboard, or the device's with that setting and on touch). The list behind follows the text once the typing rests;
 * [hits] is its number of titles, null while it is computed.
 */
@Composable
internal fun BrowseSearchWindow(query: String, hits: Int?, onApply: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(query) }
    fun type(new: String) { text = new.take(BrowseSearchLogic.MAX) }
    LaunchedEffect(text) { if (text.trim() != query) { delay(300); onApply(text.trim()) } }
    FilterWindow(BROWSE_SEARCH, if (text.trim() == query) hits else null, onReset = { text = "" }, onDismiss = { onApply(text.trim()); onDismiss() }) {
        // Inside the window, so the request starts when its content exists
        val start = rememberStartFocus()
        if (LiveTouchLogic.deviceKeyboard(AppSettings.systemKeyboard, isTouch())) {
            LiveSearchField(text, ::type, BROWSE_SEARCH, Modifier.fillMaxWidth(), Modifier.focusRequester(start))
        } else {
            LiveSearchField(text, ::type, BROWSE_SEARCH, Modifier.fillMaxWidth(), Modifier)
            SearchKeyboard(
                Modifier.fillMaxWidth(),
                onKey = { type(text + it) },
                onSpace = { if (text.isNotEmpty() && !text.endsWith(" ")) type("$text ") },
                onDelete = { text = text.dropLast(1) },
                onClear = { text = "" },
                onPhone = null, onVoice = null,
                firstKey = start, onFocusChange = {}, onRight = { true }
            )
        }
    }
}
