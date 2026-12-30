package com.ipvio.stream

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream

/**
 * T-049e: VPN with WireGuard (official `com.wireguard.android:tunnel` library). The user imports the `.conf` file of their VPN provider
 * (Settings > General > VPN); it is stored encrypted with the device's key store and never shown. While the VPN is on, all traffic of
 * the device that goes through the app's VPN service (this includes the video stream) leaves through the tunnel.
 * T-735: optionally connects at every app start ([autoConnect]).
 * Not built here: no kill switch, no start with the device, no per-app routing. Device support (Fire OS) is **unverified**.
 */
object AppVpn {
    enum class St { OFF, CONNECTING, ON, ERROR }

    var state by mutableStateOf(St.OFF)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    /** Counts every stored configuration, so the settings page refreshes after an import from the phone. */
    var configVersion by mutableStateOf(0)
        private set

    /** T-735: the user wants the VPN: true after a connect, false after "Disconnect" and after removing the configuration. */
    @Volatile var wanted = false
        private set

    private var backend: GoBackend? = null
    /** Connect and disconnect run here, so leaving the settings page or a recreated activity does not cut them off. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    /** Every call into the tunnel library runs under this lock: the library itself is not safe against two calls at once. */
    private val backendLock = Mutex()
    private val gate = Any()
    /** Newest connect or disconnect (guarded by [gate]); an older one that runs late changes nothing. */
    private var newest = 0
    private var stoppedByHand = false
    private var triedAtStart = false
    /** T-735: true while the automatic connect of the start runs. */
    @Volatile var connectingAtStart = false
        private set
    @Volatile private var startedAt = 0L

    private val tunnel = object : Tunnel {
        override fun getName(): String = "ipvio"
        override fun onStateChange(newState: Tunnel.State) {
            // Reports during an own connect or disconnect are ignored: that call sets the state itself
            if (backendLock.isLocked) return
            state = if (newState == Tunnel.State.UP) St.ON else if (state != St.ERROR) St.OFF else state
        }
    }

    /** Device-level file, not part of the backup (it holds a private key). */
    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences("ipvio_vpn", Context.MODE_PRIVATE)

    fun hasConfig(c: Context): Boolean = prefs(c).getString("cfg", null) != null

    /** T-735: "Connect when the app starts" (a setting of this device). */
    fun autoOn(c: Context): Boolean = prefs(c).getBoolean("auto", false)

    fun setAuto(c: Context, on: Boolean) = prefs(c).edit().putBoolean("auto", on).apply()

    private fun text(c: Context): String? = prefs(c).getString("cfg", null)?.let { Secrets.decrypt(it) }

    /** The server of the stored configuration, for the settings page. */
    fun server(c: Context): String? = text(c)?.let { VpnLogic.serverName(it) }

    /** Stores a configuration after checking it. null = stored, otherwise the reason (German settings text). */
    fun save(c: Context, conf: String): String? {
        VpnLogic.check(conf)?.let { return it }
        try { Config.parse(ByteArrayInputStream(conf.toByteArray(Charsets.UTF_8))) } catch (e: Exception) { return "Die WireGuard-Konfiguration ist ungültig." }
        // The private key is never stored in plain text: without a secure key store the file is refused
        val enc = Secrets.encrypt(conf) ?: return "Dieses Gerät hat keinen sicheren Schlüsselspeicher. Die Konfiguration wird nicht gespeichert."
        prefs(c).edit().putString("cfg", enc).apply()
        message = null
        configVersion++
        return null
    }

    /** Removes the configuration, ends the tunnel and switches "Connect when the app starts" off. */
    fun remove(c: Context) {
        disconnect(c)
        prefs(c).edit().remove("cfg").remove("auto").apply()
        configVersion++
    }

    /** null = the app may connect; otherwise the system asks the user once (start it with startActivityForResult). */
    fun consentIntent(c: Context): Intent? = VpnService.prepare(c.applicationContext)

    @Synchronized
    private fun backend(c: Context): GoBackend = backend ?: GoBackend(c.applicationContext).also { backend = it }

    private val busy: Boolean get() = state == St.ON || state == St.CONNECTING

    /** Connects; does nothing when already connected or connecting. */
    suspend fun connect(c: Context) { beginConnect(c.applicationContext)?.join() }

    private fun beginConnect(app: Context, atStart: Boolean = false): Job? {
        val id = synchronized(gate) {
            // The automatic connect never overrides a "Disconnect" pressed meanwhile
            if (busy || (atStart && stoppedByHand)) return null
            state = St.CONNECTING; message = null; stoppedByHand = false
            ++newest
        }
        return scope.launch { backendLock.withLock { bringUp(app, id) } }
    }

    private fun bringUp(app: Context, id: Int) {
        if (synchronized(gate) { id != newest }) return
        // T-602: the key store is read off the main thread
        val conf = text(app)
        var ok = false
        if (conf != null) {
            try {
                val cfg = Config.parse(ByteArrayInputStream(conf.toByteArray(Charsets.UTF_8)))
                backend(app).setState(tunnel, Tunnel.State.UP, cfg)
                ok = true
            } catch (e: Exception) { }
        }
        synchronized(gate) {
            // Disconnected meanwhile: the queued disconnect takes the tunnel down again
            if (id != newest) return
            if (ok) { state = St.ON; wanted = true }
            else { state = St.ERROR; message = if (conf == null) "Keine Konfiguration gespeichert." else "Verbindung fehlgeschlagen" }
        }
    }

    /** Disconnects, also while a connect is still running. */
    fun disconnect(c: Context) {
        val app = c.applicationContext
        val id = synchronized(gate) {
            wanted = false; stoppedByHand = true; state = St.OFF; message = null
            ++newest
        }
        scope.launch {
            backendLock.withLock {
                if (synchronized(gate) { id == newest }) {
                    try { backend(app).setState(tunnel, Tunnel.State.DOWN, null) } catch (e: Exception) { }
                }
            }
        }
    }

    /**
     * T-735: called at the start of the app; acts once per process and only with the switch on. No system window: without the
     * permission, or while another VPN app is active, a message says that the VPN could not connect.
     */
    fun autoConnect(c: Context) {
        val app = c.applicationContext
        synchronized(gate) {
            val d = VpnLogic.atStart(autoOn(app), hasConfig(app), true, busy, triedAtStart, stoppedByHand)
            triedAtStart = true
            if (d == VpnLogic.AtStart.SKIP) return
            startedAt = SystemClock.elapsedRealtime()
            connectingAtStart = true
        }
        scope.launch {
            try {
                var other = otherVpnActive(app)
                // The tunnel of a process that just ended (profile change) can still be listed for a moment
                if (other) { delay(1000); other = otherVpnActive(app) }
                // Android's prepare() takes the VPN away from another app without asking when this app was allowed before
                val permitted = !other && runCatching { consentIntent(app) == null }.getOrDefault(false)
                when (VpnLogic.atStart(autoOn(app), hasConfig(app), permitted, busy, false, stoppedByHand)) {
                    VpnLogic.AtStart.SKIP -> Unit
                    VpnLogic.AtStart.NOT_POSSIBLE -> tellFailed(app)
                    VpnLogic.AtStart.CONNECT -> {
                        beginConnect(app, atStart = true)?.join()
                        if (state == St.ERROR) tellFailed(app)
                    }
                }
            } finally { connectingAtStart = false }
        }
    }

    /** T-735: waits while the automatic connect of the start runs, at most [VpnLogic.START_WAIT_MS] after it began. */
    suspend fun awaitStart() {
        while (VpnLogic.keepWaiting(connectingAtStart && !synchronized(gate) { stoppedByHand }, SystemClock.elapsedRealtime() - startedAt)) delay(100)
    }

    private suspend fun tellFailed(app: Context) = withContext(Dispatchers.Main) {
        AppToast.show(app, Lang.tr(VPN_START_FAILED), long = true)
    }

    private fun otherVpnActive(c: Context): Boolean = runCatching {
        val cm = c.getSystemService(ConnectivityManager::class.java)
        @Suppress("DEPRECATION")
        cm.allNetworks.any { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true }
    }.getOrDefault(false)
}
