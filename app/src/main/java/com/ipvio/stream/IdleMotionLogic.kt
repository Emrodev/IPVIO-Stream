package com.ipvio.stream

/**
 * T-298: rules for the endless loading animations (spinner, placeholder pulse, progress sweep, turning emblem).
 *
 * An endless Compose animation asks for a frame on every vsync while it is in the composition. With "Animations: off"
 * these animations stood still but still asked for frames; and the screens read the animated value while composing,
 * so the whole loading screen was composed again on every frame. The callers now start no animation when
 * [animates] is false and read the value only while drawing.
 */
object IdleMotionLogic {
    /** Alpha of a placeholder when it does not pulse (the middle of the pulse, as before). */
    const val SHIMMER_STILL = 0.08f

    /** Layer alpha of the Home loading skeleton when it does not pulse (inside its pulse range 0.05 to 0.14). */
    const val SKELETON_HOME_STILL = 0.09f

    /** True when an endless loading animation may run at the motion level [motion] (`Look.motion`: 0 off, 1 subtle, 2 normal). */
    fun animates(motion: Int): Boolean = motion > 0

    /**
     * Left edge of the light segment in a progress line of width [width] when the size of the download is unknown.
     * Moving: it glides from left outside ([t] = -0.3) to right outside ([t] = 1.05). Still: it stays in the middle.
     * Same formula as before T-298, only in pixels for the draw phase.
     */
    fun sweepX(width: Float, segment: Float, t: Float, moving: Boolean): Float =
        if (moving) (width + segment) * t - segment else (width - segment) / 2f
}
