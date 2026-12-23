package com.ipvio.stream.desktop.remote

import com.ipvio.stream.PhoneImport
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface

/**
 * The address of this PC that goes into the QR code of the phone remote and of "add playlist by phone".
 *
 * The app takes the first private address of any network card. A PC often has virtual cards (Hyper-V, WSL, VirtualBox, VPN)
 * whose address no phone can reach, so the card that carries the default route is preferred. The build sends the calls of
 * `PhoneImport.localIp()` here (class RedirectCalls).
 */
object LanAddress {
    class Card(val name: String, val address: String)

    private val virtual = Regex("virtual|hyper-v|vethernet|vmware|virtualbox|vbox|wsl|docker|vpn|wireguard|wintun|tap-|tunnel|bluetooth|^br-|^tun\\d|^wg\\d", RegexOption.IGNORE_CASE)

    /** [routed] is the address the PC would use for the internet, [cards] all private IPv4 addresses of the cards that are up. */
    fun choose(routed: String?, cards: List<Card>): String? {
        val real = cards.filterNot { virtual.containsMatchIn(it.name) }
        return (real.firstOrNull { it.address == routed } ?: real.firstOrNull() ?: cards.firstOrNull { it.address == routed } ?: cards.firstOrNull())?.address
    }

    @JvmStatic
    @Suppress("UNUSED_PARAMETER")
    fun localIp(app: PhoneImport.Companion): String? = runCatching {
        val cards = NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { n -> n.inetAddresses.toList().filter { it is Inet4Address && it.isSiteLocalAddress }.map { Card(n.name + " " + n.displayName, it.hostAddress) } }
        // Connecting a UDP socket only asks the system for a route; nothing is sent
        val routed = runCatching { DatagramSocket().use { it.connect(InetSocketAddress("192.0.2.1", 9)); it.localAddress.hostAddress } }.getOrNull()
        choose(routed, cards)
    }.getOrNull()
}
