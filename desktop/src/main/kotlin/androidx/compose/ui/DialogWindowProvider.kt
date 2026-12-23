package androidx.compose.ui.window

/** Android puts dialogs into windows of their own; here they are layers of the app window, so nothing is one of these. */
interface DialogWindowProvider : android.view.ViewParent { val window: android.view.Window }

/** Android's properties; [decorFitsSystemWindows] speaks of status and navigation bars, which do not exist here. */
@Suppress("UNUSED_PARAMETER")
fun DialogProperties(dismissOnBackPress: Boolean = true, dismissOnClickOutside: Boolean = true, usePlatformDefaultWidth: Boolean = true, decorFitsSystemWindows: Boolean): DialogProperties =
    DialogProperties(dismissOnBackPress, dismissOnClickOutside, usePlatformDefaultWidth)
