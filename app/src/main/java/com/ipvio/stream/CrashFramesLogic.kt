package com.ipvio.stream

/** The stack lines kept of a crash for Diagnostics (file names and line numbers only, no message texts). */
object CrashFramesLogic {
    const val APP_FRAMES = 4
    const val OTHER_FRAMES = 3

    /**
     * The app's own frames. T-470: a crash inside a library (drawing, layout, focus) has none; then its top frames are kept,
     * otherwise Diagnostics shows only the kind of the error and nothing about the place.
     */
    fun line(trace: Array<StackTraceElement>): String {
        val own = trace.filter { it.className.startsWith("com.ipvio") }.take(APP_FRAMES)
        return own.ifEmpty { trace.take(OTHER_FRAMES) }.joinToString(" < ") { it.fileName + ":" + it.lineNumber }
    }
}
