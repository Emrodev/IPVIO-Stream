package com.ipvio.stream

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.RouteInfo
import android.os.Build
import android.os.Process
import androidx.annotation.RequiresApi
import coil.ImageLoader
import coil.ImageLoaderFactory
import java.io.IOException
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory

/** Initialise the policy before Android starts content providers, workers or activities. */
class IpvioApplication : Application(), ImageLoaderFactory {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        VpnTraffic.initialize(this)
    }

    override fun newImageLoader(): ImageLoader = DevicePerf.imageLoader(this)
}

internal class VpnTrafficBlockedException : IOException("IPVIO VPN protection requires a connected full-tunnel VPN with DNS")

/** A process keeps its startup policy. A setting change takes effect after a process restart. */
internal object VpnTraffic {
    private const val PREFS = "ipvio_vpn_traffic"
    private const val KEY = "require_vpn"
    private lateinit var connectivity: ConnectivityManager
    @Volatile var enabled = false
        private set
    val supported get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun initialize(context: Context) {
        connectivity = context.getSystemService(ConnectivityManager::class.java)
        enabled = prefs(context).getBoolean(KEY, false)
    }

    fun saveForRestart(context: Context, enable: Boolean): Boolean =
        (!enable || supported) && prefs(context).edit().putBoolean(KEY, enable).commit()

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun ownFullTunnel(): Network? {
        val network = connectivity.activeNetwork ?: return null
        val caps = connectivity.getNetworkCapabilities(network) ?: return null
        if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) || caps.ownerUid != Process.myUid()) return null
        val link = connectivity.getLinkProperties(network) ?: return null
        if (link.dnsServers.isEmpty() || link.routes.any { it.type == RouteInfo.RTN_THROW }) return null
        val defaultRoutes = link.routes.filter { it.destination.prefixLength == 0 }
        val ipv4 = defaultRoutes.filter { it.destination.address is Inet4Address }
        val ipv6 = defaultRoutes.filter { it.destination.address is Inet6Address }
        if (ipv4.isEmpty() || ipv6.isEmpty() || defaultRoutes.none { it.type == RouteInfo.RTN_UNICAST }) return null
        return network
    }

    fun requireNetwork(): Network {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ownFullTunnel()?.let { return it }
        throw VpnTrafficBlockedException()
    }

    // A socket belongs to the network chosen at creation. Closing that network invalidates the socket.
    val socketFactory: SocketFactory = object : SocketFactory() {
        override fun createSocket(): Socket = requireNetwork().socketFactory.createSocket()
        override fun createSocket(host: String, port: Int): Socket = requireNetwork().socketFactory.createSocket(host, port)
        override fun createSocket(host: InetAddress, port: Int): Socket = requireNetwork().socketFactory.createSocket(host, port)
        override fun createSocket(host: String, port: Int, local: InetAddress, localPort: Int): Socket =
            requireNetwork().socketFactory.createSocket(host, port, local, localPort)
        override fun createSocket(host: InetAddress, port: Int, local: InetAddress, localPort: Int): Socket =
            requireNetwork().socketFactory.createSocket(host, port, local, localPort)
    }
}
