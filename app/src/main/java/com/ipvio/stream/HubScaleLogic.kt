package com.ipvio.stream

/**
 * T-321k: scale of the Sports Hub. The draft is measured on a 960 dp wide screen; [Design.k] is the real width in dp over the
 * 1658 px design width. [factor] is how many real dp one draft dp is. Pure, no Android imports.
 */
object HubScaleLogic {
    const val DRAFT_DP = 960f
    const val DESIGN_WIDTH = 1658f

    /** Real dp per draft dp for a design scale [k] (width in dp = k x 1658). 960 dp wide screen: 1.0; 1440 dp wide (Fire TV 1080p): 1.5. */
    fun factor(k: Float): Float = k * DESIGN_WIDTH / DRAFT_DP
}
