package com.ipvio.stream

import com.ipvio.stream.desktop.platform.KeyTracker

/**
 * On Android `nativeKeyEvent` is Android's key event; in Compose for the desktop it has no such type. The shared code reads
 * these four values from it, and here they come from the event that is being handled.
 */
internal val Any.repeatCount: Int get() = KeyTracker.current.repeatCount
internal val Any.keyCode: Int get() = KeyTracker.current.keyCode
internal val Any.isLongPress: Boolean get() = KeyTracker.current.isLongPress
internal val Any.action: Int get() = KeyTracker.current.action
