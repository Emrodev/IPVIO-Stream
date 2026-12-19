package com.ipvio.stream

import android.content.Context
import android.content.Intent
import android.net.VpnService
import org.json.JSONArray
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** One device VPN at a time. Profile replacement and connection changes share a lock. */
internal object AppVpn {
    enum class Protocol(val key: String) { WireGuard("cfg"), OpenVPN("ovpn") }
    enum class St { OFF, CONNECTING, ON, DISCONNECTING, ERROR, UNKNOWN }
    class Session(val profile: ByteArray, val user: ByteArray, val password: ByteArray, var saveLogin: Boolean) {
        @Volatile var cancelled = false
        fun erase() { profile.fill(0); user.fill(0); password.fill(0) }
    }

    var state by mutableStateOf(St.OFF)
        private set
    var protocol by mutableStateOf(Protocol.WireGuard)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var configVersion by androidx.compose.runtime.mutableIntStateOf(0)
        private set
    @Volatile var current: Session? = null
        private set
    val idle get() = state == St.OFF || state == St.ERROR
    private val lock = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var backend: GoBackend? = null
    private fun backend(c: Context) = backend ?: GoBackend(c.applicationContext).also { backend = it }
    private val tunnel = object : Tunnel {
        override fun getName() = "ipvio"
        override fun onStateChange(newState: Tunnel.State) {
            scope.launch {
                lock.withLock {
                    if (protocol == Protocol.WireGuard && newState == Tunnel.State.DOWN && state == St.ON) state = St.OFF
                }
            }
        }
    }

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences("ipvio_vpn", Context.MODE_PRIVATE)
    private fun text(c: Context, p: Protocol) = prefs(c).getString(p.key, null)?.let { Secrets.decrypt(it) }
    fun hasConfig(c: Context, p: Protocol) = prefs(c).contains(p.key)
    fun adjusted(c: Context) = prefs(c).getBoolean("ovpn_adjusted", false)
    fun needsCredentials(c: Context) = prefs(c).getBoolean("ovpn_auth", false)

    private const val LOGIN = "ovpn_login"
    private const val REMEMBER = "ovpn_remember"
    private const val LAUNCH = "launch_protocol"
    private const val RETRY = "ovpn_retry"
    private const val SELECTED = "selected_protocol"
    var rememberLogin by mutableStateOf(false)
        private set
    var savedLogin by mutableStateOf(false)
        private set
    var launchProtocol by mutableStateOf<Protocol?>(null)
        private set
    var reconnect by mutableStateOf(false)
        private set
    var warning by mutableStateOf<String?>(null)
        private set

    private fun loadOptions(c: Context) {
        val store = prefs(c)
        rememberLogin = store.getBoolean(REMEMBER, false)
        savedLogin = rememberLogin && store.contains(LOGIN)
        reconnect = store.getBoolean(RETRY, false)
        launchProtocol = Protocol.values().find { it.key == store.getString(LAUNCH, null) }
    }

    fun onLaunch(c: Context) {
        if (!idle || lock.isLocked) return
        val store = prefs(c)
        loadOptions(c)
        val selected = Protocol.values().find { it.key == store.getString(SELECTED, null) }
        protocol = launchProtocol ?: selected ?: Protocol.WireGuard
        val p = protocol
        val needs = p == Protocol.OpenVPN && needsCredentials(c)
        if (!VpnAutomationLogic.canLaunch(launchProtocol == p, hasConfig(c, p), needs, savedLogin)) return
        // Never initiate consent or replace another active VPN during launch.
        val manager = c.getSystemService(android.net.ConnectivityManager::class.java)
        @Suppress("DEPRECATION")
        if (manager.allNetworks.any { manager.getNetworkCapabilities(it)?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN) == true }) return
        if (runCatching { VpnService.prepare(c) == null }.getOrDefault(false)) {
            connect(c, p, configVersion, "", "")
        } else {
            warning = "Connect manually once to grant Android VPN permission."
        }
    }

    fun choose(c: Context, p: Protocol) {
        if (idle && !lock.isLocked) {
            prefs(c).edit().putString(SELECTED, p.key).apply()
            protocol = p
            state = St.OFF
            message = null
            warning = null
        }
    }

    fun setRemember(c: Context, enabled: Boolean) {
        if (!idle || lock.isLocked) return
        val edit = prefs(c).edit().putBoolean(REMEMBER, enabled)
        if (!enabled) edit.remove(LOGIN)
        edit.apply()
        loadOptions(c)
        warning = null
    }

    fun setLaunch(c: Context, enabled: Boolean) {
        if (lock.isLocked) return
        prefs(c).edit().putString(LAUNCH, if (enabled) protocol.key else null).apply()
        loadOptions(c)
    }

    fun setRetry(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean(RETRY, enabled).apply()
        reconnect = enabled
    }

    // Only the foreground worker writes a login, after the provider accepts it.
    fun storeLogin(c: Context, session: Session) {
        if (!session.saveLogin || session.cancelled || current !== session) return
        session.saveLogin = false
        val store = prefs(c)
        if (!store.getBoolean(REMEMBER, false)) return
        val data = JSONArray().put(session.user.decodeToString()).put(session.password.decodeToString())
        val encrypted = Secrets.encrypt(data.toString())
        val ok = encrypted != null && store.edit().putString(LOGIN, encrypted).commit()
        if (!ok) store.edit().remove(LOGIN).apply()
        scope.launch {
            if (session === current) {
                loadOptions(c)
                if (!ok) warning = "Could not save credentials securely. Enter them again next time."
            }
        }
    }

    fun forgetRejectedLogin(c: Context, session: Session) {
        if (current !== session) return
        prefs(c).edit().remove(LOGIN).apply()
        scope.launch { loadOptions(c) }
    }

    private fun clearOptions(c: Context, p: Protocol, edit: android.content.SharedPreferences.Editor) {
        if (p == Protocol.OpenVPN) edit.remove(LOGIN).remove(REMEMBER).remove(RETRY)
        if (prefs(c).getString(LAUNCH, null) == p.key) edit.remove(LAUNCH)
    }

    suspend fun server(c: Context, p: Protocol) = withContext(Dispatchers.IO) {
        text(c, p)?.let { if (p == Protocol.WireGuard) VpnLogic.serverName(it) else OpenVpnLogic.server(it) }
    }

    suspend fun export(c: Context, p: Protocol, password: String): String? = withContext(Dispatchers.IO) {
        text(c, p)?.let { conf ->
            PortableLogic.seal("vpn-v1", conf, password) { android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP) }
        }
    }

    suspend fun save(c: Context, p: Protocol, conf: String): String? = lock.withLock {
        if (!idle || protocol != p) return "VPN trennen"
        val error = withContext(Dispatchers.IO) {
            var validated = conf
            val edit = prefs(c).edit()
            if (p == Protocol.WireGuard) {
                VpnLogic.check(conf)?.let { return@withContext it }
                try { Config.parse(conf.byteInputStream()) }
                catch (_: Exception) { return@withContext "Die WireGuard-Konfiguration ist ungültig." }
            } else {
                val profile = when (val result = OpenVpnLogic.inspect(conf)) {
                    is OpenVpnLogic.Rejected -> return@withContext result.reason
                    is OpenVpnLogic.Ready -> result.profile
                }
                validated = profile.config
                val auth = try { OpenVpnNative.validate(validated.toByteArray()) }
                catch (_: LinkageError) { return@withContext "OpenVPN is unavailable on this device." }
                if (auth == -2) return@withContext OpenVpnLogic.AUTH
                if (auth < 0) return@withContext OpenVpnLogic.INVALID
                edit.putBoolean("ovpn_adjusted", profile.adjusted)
                edit.putBoolean("ovpn_auth", auth == 1)
            }
            val enc = Secrets.encrypt(validated) ?: return@withContext "Dieses Gerät hat keinen sicheren Schlüsselspeicher. Die Konfiguration wird nicht gespeichert."
            clearOptions(c, p, edit)
            if (edit.putString(p.key, enc).commit()) null else "Fehler"
        }
        if (error == null) { loadOptions(c); warning = null; configVersion++; message = null; state = St.OFF }
        error
    }

    suspend fun remove(c: Context, p: Protocol) = lock.withLock {
        if (!idle || p != protocol) return@withLock
        val ok = withContext(Dispatchers.IO) {
            val e = prefs(c).edit().remove(p.key)
            if (p == Protocol.OpenVPN) e.remove("ovpn_auth").remove("ovpn_adjusted")
            clearOptions(c, p, e)
            e.commit()
        }
        loadOptions(c)
        warning = null
        state = if (ok) St.OFF else St.ERROR
        message = if (ok) null else "Fehler"
        configVersion++
    }

    fun connect(c: Context, p: Protocol, version: Int, user: String, pass: String) {
        val app = c.applicationContext
        scope.launch {
            lock.withLock {
                if (!idle || protocol != p || version != configVersion) return@withLock
                state = St.CONNECTING
                warning = null
                message = null
                try {
                    check(VpnService.prepare(app) == null)
                    val conf = withContext(Dispatchers.IO) { text(app, p) } ?: error("No profile")
                    if (p == Protocol.WireGuard) {
                        val up = withContext(Dispatchers.IO) {
                            backend(app).setState(tunnel, Tunnel.State.UP, Config.parse(conf.byteInputStream()))
                        }
                        check(up == Tunnel.State.UP)
                        state = St.ON
                    } else {
                        // Apply compatibility handling to profiles saved before T-242 as well.
                        val result = OpenVpnLogic.inspect(conf)
                        if (result is OpenVpnLogic.Rejected) {
                            message = result.reason
                            state = St.ERROR
                            return@withLock
                        }
                        val loginRequired = needsCredentials(app)
                        val useSaved = loginRequired && savedLogin
                        val saved = if (useSaved) withContext(Dispatchers.IO) {
                            runCatching {
                                val token = prefs(app).getString(LOGIN, null) ?: error("Missing login")
                                val data = JSONArray(Secrets.decrypt(token) ?: error("Locked"))
                                data.getString(0) to data.getString(1)
                            }.getOrNull()
                        } else null
                        val username = saved?.first ?: user
                        val password = saved?.second ?: pass
                        if (loginRequired && (username.isBlank() || password.isEmpty())) {
                            prefs(app).edit().remove(LOGIN).apply()
                            loadOptions(app)
                            message = "Enter your OpenVPN username and password again."
                            state = St.ERROR
                            return@withLock
                        }
                        val session = Session((result as OpenVpnLogic.Ready).profile.config.toByteArray(),
                            username.toByteArray(), password.toByteArray(), loginRequired && rememberLogin && !useSaved)
                        current = session
                        val i = Intent(app, OpenVpnService::class.java).setAction(OpenVpnService.START)
                        checkNotNull(if (Build.VERSION.SDK_INT >= 26) app.startForegroundService(i) else app.startService(i))
                    }
                } catch (_: Exception) { failed() }
                catch (_: LinkageError) { failed() }
            }
        }
    }

    private fun failed() {
        current?.erase()
        current = null
        state = St.ERROR
        message = "Verbindung fehlgeschlagen"
    }

    fun connected(session: Session, up: Boolean) {
        Handler(Looper.getMainLooper()).post {
            if (session === current && !session.cancelled) state = if (up) St.ON else St.CONNECTING
        }
    }

    fun finished(session: Session, failure: String?) {
        if (session !== current) return
        session.erase()
        current = null
        if (session.cancelled) state = St.OFF else {
            state = St.ERROR
            message = failure ?: "Verbindung fehlgeschlagen"
        }
    }

    fun disconnect(c: Context) {
        val app = c.applicationContext
        scope.launch {
            lock.withLock {
                if (idle || state == St.DISCONNECTING) return@withLock
                state = St.DISCONNECTING
                current?.let { it.cancelled = true; return@withLock }
                val down = withContext(Dispatchers.IO) {
                    runCatching { backend(app).setState(tunnel, Tunnel.State.DOWN, null) == Tunnel.State.DOWN }.getOrDefault(false)
                }
                state = if (down) St.OFF else St.UNKNOWN
                message = null
            }
        }
    }
}
