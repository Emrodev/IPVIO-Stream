package com.ipvio.stream

/** T-384: how Boomer mode ends after the exit gesture (Back held, or a long press on the title). Pure logic. */
object BoomerExitLogic {
    enum class Exit { ASK_PIN, LEAVE }

    /**
     * The PIN never travels in a backup or sync, but "Boomer mode on" does. On a device without a PIN no entry could ever be
     * right, so the mode ends without asking.
     */
    fun onExitGesture(pinSet: Boolean): Exit = if (pinSet) Exit.ASK_PIN else Exit.LEAVE
}
