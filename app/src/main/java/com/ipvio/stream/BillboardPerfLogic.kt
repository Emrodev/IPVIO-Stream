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

    // T-320b: bits that split the billboard backdrop (NO_BB_BACKDROP, 16384, was the only switch that changed anything on the stick).
    // "Off" bits remove one part of it, "candidate" bits change one part but keep the screen usable. Test builds only.
    /** Off: the live preview video of a focused live channel is not started (the still and the logo stay). */
    const val NO_LIVE_PREVIEW = 4194304
    /** Off: the trailer preview behind the billboard is not shown. */
    const val NO_TRAILER = 8388608
    /** Off: the backdrop picture itself (baked picture, live still, logo) is not drawn; the theme background is. */
    const val NO_BB_PIC = 16777216
    /** Off and candidate: the backdrop cross-fade between two titles is a cut. */
    const val NO_BB_FADE = 33554432
    /** Off: the reading shade (gradient from the left behind the info text) is not drawn or baked. */
    const val NO_READ_SHADE = 67108864
    /** Candidate: the live preview starts only after [LivePreviewLogic.LATE_DELAY_MS] of rest on the channel. */
    const val LIVE_LATE = 134217728
    /** Candidate: every key on Home stops the live preview; it starts again after the delay (no video while keys are pressed). */
    const val LIVE_KEYS = 268435456
    /** Candidate: the live preview video is drawn in a SurfaceView instead of a TextureView (no per-video-frame redraw of the window; no shade over the video). */
    const val LIVE_SURFACE = 536870912

    /** T-320b: the backdrop bits that remove one part (diagnosis). NO_BB_FADE is in [BACKDROP_CANDIDATES] too (a cut is usable). */
    const val BACKDROP_DIAGNOSIS = NO_LIVE_PREVIEW or NO_TRAILER or NO_BB_PIC or NO_BB_FADE or NO_READ_SHADE

    /** T-320b: "all backdrop candidates": the candidate fixes that keep the screen usable. */
    const val BACKDROP_CANDIDATES = LIVE_LATE or LIVE_KEYS or LIVE_SURFACE or NO_BB_FADE

    /** The new bits that remove a drawing step (diagnosis). */
    const val DIAGNOSIS = NO_HERO_PIC or NO_HERO_TEXT or NO_CARD_ZOOM or NO_LIST_LAYER or NO_LIST_CLIP or NO_BB_INFO or NO_BB_BACKDROP

    /** The new bits that are candidate fixes (the screen stays usable). */
    const val CANDIDATES = HERO_LOW_RES or HERO_CUT or HERO_CALM_KEYS or NO_WIDE_ZOOM or NO_PARALLAX or NO_HERO_LAYER or SCROLL_CUT

    /** Name of the intent extra (`adb shell am start ... --ei bb_mask <n>`) and of the system property (`debug.ipvio.bb`). */
    const val EXTRA = "bb_mask"
    const val PROP = "debug.ipvio.bb"

    /** Every bit that exists. A larger number is cut to these. */
    const val ALL_BITS = NO_SETTLE or NO_BAKE or NO_CHEAP_FADE or DRAW_HIDDEN or OWN_LAYER or NO_HERO_BAKE or NO_HW_BITMAP or NO_LEAN_CARDS or
        DIAGNOSIS or CANDIDATES or BACKDROP_DIAGNOSIS or BACKDROP_CANDIDATES

    /** The T-320a sweep: mask 0, every new bit alone, then all candidates together (the device script uses the same list). */
    fun sweepMasks(): List<Int> {
        val bits = listOf(
            NO_HERO_PIC, NO_HERO_TEXT, NO_CARD_ZOOM, NO_LIST_LAYER, NO_LIST_CLIP, NO_BB_INFO, NO_BB_BACKDROP,
            HERO_LOW_RES, HERO_CUT, HERO_CALM_KEYS, NO_WIDE_ZOOM, NO_PARALLAX, NO_HERO_LAYER, SCROLL_CUT
        )
        return listOf(0) + bits + CANDIDATES
    }

    /** The T-320b sweep: 0, the whole backdrop off (16384), each backdrop bit alone, the existing own-layer candidate, all backdrop candidates. */
    fun backdropSweepMasks(): List<Int> {
        val bits = listOf(NO_LIVE_PREVIEW, NO_TRAILER, NO_BB_PIC, NO_BB_FADE, NO_READ_SHADE, LIVE_LATE, LIVE_KEYS, LIVE_SURFACE, OWN_LAYER)
        return listOf(0, NO_BB_BACKDROP) + bits + BACKDROP_CANDIDATES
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
            if (has(mask, NO_LIVE_PREVIEW)) add("live preview off")
            if (has(mask, NO_TRAILER)) add("trailer preview off")
            if (has(mask, NO_BB_PIC)) add("backdrop picture off")
            if (has(mask, NO_BB_FADE)) add("backdrop cut")
            if (has(mask, NO_READ_SHADE)) add("reading shade off")
            if (has(mask, LIVE_LATE)) add("live preview late")
            if (has(mask, LIVE_KEYS)) add("live preview stops on keys")
            if (has(mask, LIVE_SURFACE)) add("live preview in SurfaceView")
        }
        return "Billboard mask: $mask (" + (if (names.isEmpty()) "all new on" else names.joinToString(", ")) + ")"
    }
}

/** T-320b: pure rules of the live preview candidates (test builds only, the bits are in [BillboardPerfLogic]). No Android imports. */
object LivePreviewLogic {
    /** Start delay with the bit LIVE_LATE: the focus has to rest this long before the video starts. */
    const val LATE_DELAY_MS = 3_000L

    /** The start delay: [baseMs] normally, at least [LATE_DELAY_MS] with [late]. */
    fun startDelayMs(baseMs: Long, late: Boolean): Long = if (late) maxOf(baseMs, LATE_DELAY_MS) else baseMs

    /** The key part of the preview's state key: with [enabled] every key press ([keyTick]) changes it (the preview stops and waits again), else always 0. */
    fun keyEpoch(keyTick: Int, enabled: Boolean): Int = if (enabled) keyTick else 0
}
