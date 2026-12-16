package com.ipvio.stream

/**
 * T-292: bit mask that switches the new billboard drawing steps (T-293 to T-296) off one by one, for GPU measurements on a
 * device. Pure logic, no Android imports, covered by JVM tests. `0` = everything new is on. The mask only works in debug
 * builds and in the local bench build ([allowed]); a release build always uses 0, nothing is stored.
 */
object BillboardPerfLogic {
    /** Focus rest off: the billboard follows every focus change at once (T-293). */
    const val NO_SETTLE = 1
    /** Baking off: the old drawing way with several layers (T-294). */
    const val NO_BAKE = 2
    /** Cheap cross-fade off: the old `Crossfade` with layers (T-295). */
    const val NO_CHEAP_FADE = 4
    /** Covered backgrounds are drawn again (T-296). */
    const val DRAW_HIDDEN = 8
    /** Own layer for the baked picture (T-297, only prepared). */
    const val OWN_LAYER = 16
    /** T-318e: the Hero at the top of Home is drawn live again (several layers) instead of one baked picture. */
    const val NO_HERO_BAKE = 32
    /** T-318e: baked pictures stay software bitmaps (the render thread uploads them) instead of a hardware copy. */
    const val NO_HW_BITMAP = 64
    /** T-318e: posters keep the gradient and placeholder under the loaded picture (the old way). */
    const val NO_LEAN_CARDS = 128

    /** Name of the intent extra (`adb shell am start ... --ei bb_mask <n>`) and of the system property (`debug.ipvio.bb`). */
    const val EXTRA = "bb_mask"
    const val PROP = "debug.ipvio.bb"

    /** Every bit that exists. A larger number is cut to these. */
    const val ALL_BITS = NO_SETTLE or NO_BAKE or NO_CHEAP_FADE or DRAW_HIDDEN or OWN_LAYER or NO_HERO_BAKE or NO_HW_BITMAP or NO_LEAN_CARDS

    /** The mask counts only in a debug build or in the local bench build; [buildType] is `BuildConfig.BUILD_TYPE`. */
    fun allowed(debug: Boolean, buildType: String): Boolean = TestBuildLogic.allowed(debug, buildType)

    /** Reads a decimal number from an extra or a property; empty, negative or unreadable text gives 0. Only the known bits stay. */
    fun parse(text: String?): Int {
        val n = text?.trim()?.toIntOrNull() ?: return 0
        return if (n < 0) 0 else n and ALL_BITS
    }

    fun has(mask: Int, bit: Int): Boolean = mask and bit != 0

    /** The mask for the Diagnostics log, e.g. `Billboard mask: 5 (focus rest off, cheap fade off)` or `Billboard mask: 0 (all new on)`. */
    fun describe(mask: Int): String {
        val names = buildList {
            if (has(mask, NO_SETTLE)) add("focus rest off")
            if (has(mask, NO_BAKE)) add("baking off")
            if (has(mask, NO_CHEAP_FADE)) add("cheap fade off")
            if (has(mask, DRAW_HIDDEN)) add("covered backgrounds drawn")
            if (has(mask, OWN_LAYER)) add("own layer on")
            if (has(mask, NO_HERO_BAKE)) add("Hero baking off")
            if (has(mask, NO_HW_BITMAP)) add("hardware bitmaps off")
            if (has(mask, NO_LEAN_CARDS)) add("card underlay kept")
        }
        return "Billboard mask: $mask (" + (if (names.isEmpty()) "all new on" else names.joinToString(", ")) + ")"
    }
}
