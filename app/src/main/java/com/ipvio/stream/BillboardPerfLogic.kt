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

    // T-320a: bits for the GPU cost at the top of Home. "Off" bits remove a drawing step (diagnosis only, the screen may look wrong).
    // "Candidate" bits change a step but keep the screen usable. Every bit only counts in a test build ([allowed]).
    /** Off: the Hero draws no picture (only the background). */
    const val NO_HERO_PIC = 256
    /** Off: the Hero draws no title, meta line or description (the buttons stay, the focus requests need them). */
    const val NO_HERO_TEXT = 512
    /** Off: no focus scale on any card or button. */
    const val NO_CARD_ZOOM = 1024
    /** Off: the Home list has no `graphicsLayer` (the calm trailer fade of the list is gone). */
    const val NO_LIST_LAYER = 2048
    /** Off: the Home list is not clipped below the billboard info edge. */
    const val NO_LIST_CLIP = 4096
    /** Off: the billboard info text (title, meta, description) of a focused row is not drawn. */
    const val NO_BB_INFO = 8192
    /** Off: the billboard background picture of a focused row is not drawn. */
    const val NO_BB_BACKDROP = 16384
    /** Candidate: the Hero picture is baked at half the width and height and scaled up when drawn. */
    const val HERO_LOW_RES = 32768
    /** Candidate: the Hero picture is cut (no cross-fade) at a slide change. */
    const val HERO_CUT = 65536
    /** Candidate: the slideshow does not change the picture within [HeroSlideLogic.KEY_PAUSE_MS] of a key. */
    const val HERO_CALM_KEYS = 131072
    /** Candidate: wide cards (backdrop cards of the continue-watching row) have no focus scale. */
    const val NO_WIDE_ZOOM = 262144
    /** Candidate: no parallax of the Hero picture while the page scrolls. */
    const val NO_PARALLAX = 524288
    /** Candidate: the Hero has no `graphicsLayer` unless a trailer hole needs the alpha. */
    const val NO_HERO_LAYER = 1048576
    /** Candidate: the scroll of the focus steps is a cut (no scroll animation). */
    const val SCROLL_CUT = 2097152

    /** The new bits that remove a drawing step (diagnosis). */
    const val DIAGNOSIS = NO_HERO_PIC or NO_HERO_TEXT or NO_CARD_ZOOM or NO_LIST_LAYER or NO_LIST_CLIP or NO_BB_INFO or NO_BB_BACKDROP

    /** The new bits that are candidate fixes (the screen stays usable). */
    const val CANDIDATES = HERO_LOW_RES or HERO_CUT or HERO_CALM_KEYS or NO_WIDE_ZOOM or NO_PARALLAX or NO_HERO_LAYER or SCROLL_CUT

    /** Name of the intent extra (`adb shell am start ... --ei bb_mask <n>`) and of the system property (`debug.ipvio.bb`). */
    const val EXTRA = "bb_mask"
    const val PROP = "debug.ipvio.bb"

    /** Every bit that exists. A larger number is cut to these. */
    const val ALL_BITS = NO_SETTLE or NO_BAKE or NO_CHEAP_FADE or DRAW_HIDDEN or OWN_LAYER or NO_HERO_BAKE or NO_HW_BITMAP or NO_LEAN_CARDS or
        DIAGNOSIS or CANDIDATES

    /** The T-320a sweep: mask 0, every new bit alone, then all candidates together (the device script uses the same list). */
    fun sweepMasks(): List<Int> {
        val bits = listOf(
            NO_HERO_PIC, NO_HERO_TEXT, NO_CARD_ZOOM, NO_LIST_LAYER, NO_LIST_CLIP, NO_BB_INFO, NO_BB_BACKDROP,
            HERO_LOW_RES, HERO_CUT, HERO_CALM_KEYS, NO_WIDE_ZOOM, NO_PARALLAX, NO_HERO_LAYER, SCROLL_CUT
        )
        return listOf(0) + bits + CANDIDATES
    }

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
            if (has(mask, NO_HERO_PIC)) add("Hero picture off")
            if (has(mask, NO_HERO_TEXT)) add("Hero text off")
            if (has(mask, NO_CARD_ZOOM)) add("focus zoom off")
            if (has(mask, NO_LIST_LAYER)) add("list layer off")
            if (has(mask, NO_LIST_CLIP)) add("list clip off")
            if (has(mask, NO_BB_INFO)) add("billboard info off")
            if (has(mask, NO_BB_BACKDROP)) add("billboard picture off")
            if (has(mask, HERO_LOW_RES)) add("Hero half resolution")
            if (has(mask, HERO_CUT)) add("Hero cut")
            if (has(mask, HERO_CALM_KEYS)) add("slideshow waits for keys")
            if (has(mask, NO_WIDE_ZOOM)) add("wide card zoom off")
            if (has(mask, NO_PARALLAX)) add("parallax off")
            if (has(mask, NO_HERO_LAYER)) add("Hero layer off")
            if (has(mask, SCROLL_CUT)) add("scroll cut")
        }
        return "Billboard mask: $mask (" + (if (names.isEmpty()) "all new on" else names.joinToString(", ")) + ")"
    }
}
