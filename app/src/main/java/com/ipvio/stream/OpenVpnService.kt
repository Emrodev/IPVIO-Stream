package com.ipvio.stream

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.Build
import android.os.SystemClock
import kotlin.concurrent.thread

internal object OpenVpnNative {
    init { System.loadLibrary("ipvio_openvpn") }
    external fun validate(profile: ByteArray): Int
    external fun runTunnel(service: OpenVpnService, profile: ByteArray, username: ByteArray, password: ByteArray)
}

/** The worker owns Core and transfers ownership of the TUN descriptor to it. */
class OpenVpnService : VpnService() {
    private var builder: Builder? = null
    private var routed = false
    @Volatile private var session: AppVpn.Session? = null
    private var failure: String? = null
    private var established = false
    private var connectedAt = 0L
    private var terminal = false

    private fun runSession(active: AppVpn.Session) {
        var attempts = 0
        established = false
        terminal = false
        while (!active.cancelled) {
            failure = null
            connectedAt = 0L
            OpenVpnNative.runTunnel(this, active.profile, active.user, active.password)
            attempts = VpnAutomationLogic.attemptsAfterTunnel(attempts, connectedAt, SystemClock.elapsedRealtime())
            val wait = VpnAutomationLogic.retryDelay(AppVpn.reconnect, established, active.cancelled, terminal, attempts)
                ?: return
            AppVpn.connected(active, false)
            // Keep the foreground notification and disconnect action alive during backoff.
            repeat((wait / 200).toInt()) {
                if (active.cancelled || !AppVpn.reconnect) return
                Thread.sleep(200)
            }
            // Going offline can outlast all three handshake timeouts. Save the retries for a real network.
            while (!active.cancelled && AppVpn.reconnect && !hasUnderlyingNetwork()) Thread.sleep(500)
            if (active.cancelled || !AppVpn.reconnect || prepare(this) != null) return
            attempts++
        }
    }

    @Suppress("DEPRECATION")
    private fun hasUnderlyingNetwork(): Boolean {
        val manager = getSystemService(ConnectivityManager::class.java)
        return manager.allNetworks.any { network ->
            val caps = manager.getNetworkCapabilities(network)
            caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) {
            session?.cancelled = true
            if (session == null) stopSelf()
            return START_NOT_STICKY
        }
        if (session != null) return START_NOT_STICKY
        val current = AppVpn.current
        if (current == null || intent?.action != START || current.cancelled) {
            if (current != null) AppVpn.finished(current, null)
            stopSelf()
            return START_NOT_STICKY
        }
        session = current
        failure = null
        try {
            val channel = "ipvio_openvpn"
            if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel(channel, "OpenVPN", NotificationManager.IMPORTANCE_LOW))
            val stop = PendingIntent.getService(this, 0, Intent(this, OpenVpnService::class.java).setAction(STOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            @Suppress("DEPRECATION")
            val notification = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channel) else Notification.Builder(this)
            startForeground(7232, notification.setContentTitle("IPVIO · OpenVPN").setOngoing(true)
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .addAction(Notification.Action.Builder(null, Lang.tr("VPN trennen"), stop).build()).build())
            thread(name = "openvpn") {
                try {
                    runSession(current)
                } catch (_: Exception) {
                    // Error details from a VPN profile must never reach the log.
                } catch (_: LinkageError) {
                } finally {
                    current.erase()
                    android.os.Handler(mainLooper).post {
                        session = null
                        stopSelf()
                        AppVpn.finished(current, failure)
                    }
                }
            }
        } catch (_: Exception) {
            current.erase()
            AppVpn.finished(current, null)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onRevoke() {
        session?.cancelled = true
    }

    override fun onDestroy() {
        session?.cancelled = true
        super.onDestroy()
    }

    /** Called synchronously from bridge.cpp on the single connection worker. */
    fun tunnelAction(command: Int, address: String, value: Int): Int {
        val current = session ?: return -1
        if (current.cancelled || AppVpn.current !== current) return -1
        try {
            if (command == 10 || command == 12 || command == 13 || command == 16) terminal = true
            when (command) {
                0 -> return 1
                1 -> return if (protect(value)) 1 else -1
                2 -> { builder = Builder().setSession("IPVIO OpenVPN"); routed = false }
                3 -> checkNotNull(builder).addAddress(address, value)
                4 -> { checkNotNull(builder).addRoute(address, value); routed = true }
                5 -> checkNotNull(builder).addDnsServer(address)
                6 -> checkNotNull(builder).setMtu(value)
                7 -> return if (routed) checkNotNull(builder).establish()?.detachFd() ?: -1 else -1
                8 -> {
                    established = true
                    connectedAt = SystemClock.elapsedRealtime()
                    AppVpn.storeLogin(this, current)
                    AppVpn.connected(current, true)
                }
                9 -> AppVpn.connected(current, false)
                15 -> return if (established || terminal) -1 else 1
                16 -> AppVpn.connected(current, false)
                10 -> {
                    AppVpn.forgetRejectedLogin(this, current)
                    failure = "OpenVPN authentication failed. Check your provider’s VPN credentials."
                }
                12 -> failure = "The VPN server requested unsupported compression. Try a different server or ask for a compression-free connection."
                13 -> failure = "Certificate verification failed. Check the device clock and download a fresh profile."
                14 -> failure = "VPN server unreachable. Try another location or switch between UDP and TCP."
                11 -> if (Build.VERSION.SDK_INT >= 33) checkNotNull(builder).excludeRoute(android.net.IpPrefix(android.net.InetAddresses.parseNumericAddress(address), value)) else return -1
                else -> return -1
            }
        } catch (_: Exception) { return -1 }
        return 1
    }

    companion object {
        const val START = "com.ipvio.stream.OPENVPN_START"
        private const val STOP = "com.ipvio.stream.OPENVPN_STOP"
    }
}
