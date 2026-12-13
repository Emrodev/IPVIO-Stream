package com.ipvio.stream

/** Decisions shared by the launch path and the OpenVPN worker. */
internal object VpnAutomationLogic {
    fun canLaunch(enabled: Boolean, hasProfile: Boolean, needsLogin: Boolean, saved: Boolean) =
        enabled && hasProfile && (!needsLogin || saved)

    // Reset after a healthy connection and keep the budget during short connect/drop loops.
    fun attemptsAfterTunnel(attempts: Int, connectedAt: Long, now: Long): Int =
        if (connectedAt > 0 && now - connectedAt >= 30_000L) 0 else attempts

    fun retryDelay(enabled: Boolean, wasUp: Boolean, stopped: Boolean, terminal: Boolean, attempt: Int): Long? {
        if (!enabled || !wasUp || stopped || terminal) return null
        return when (attempt) {
            0 -> 2_000L
            1 -> 5_000L
            2 -> 15_000L
            else -> null
        }
    }
}
