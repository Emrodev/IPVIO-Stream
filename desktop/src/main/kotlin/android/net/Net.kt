package android.net

import java.io.File
import java.net.NetworkInterface
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

/** Text address with the parts the app reads. Like Android's, it never throws for odd addresses. */
class Uri private constructor(private val s: String) {
    val scheme: String? get() = Regex("^([A-Za-z][A-Za-z0-9+.-]*):").find(s)?.groupValues?.get(1)

    private val authority: String? get() = Regex("^[^:/?#]+://([^/?#]*)").find(s)?.groupValues?.get(1)
    val host: String? get() = authority?.substringAfterLast('@')?.let { if (it.startsWith("[")) it.substringBefore(']') + "]" else it.substringBefore(':') }

    val path: String? get() {
        val rest = s.substringBefore('#').substringBefore('?')
        val p = if (authority != null) rest.substringAfter("://").let { val i = it.indexOf('/'); if (i < 0) "" else it.substring(i) } else rest.substringAfter(':')
        return decode(p)
    }
    val lastPathSegment: String? get() = path?.trimEnd('/')?.substringAfterLast('/')?.ifEmpty { null }

    internal fun toFile(): File = File(URI(s))
    override fun toString(): String = s
    override fun equals(other: Any?): Boolean = other is Uri && other.s == s
    override fun hashCode(): Int = s.hashCode()

    companion object {
        @JvmField val EMPTY = Uri("")
        @JvmStatic fun parse(s: String): Uri = Uri(s)
        /** `file:///C:/...` on Windows. */
        @JvmStatic fun fromFile(f: File): Uri = Uri("file://" + f.absoluteFile.toURI().rawPath)
        @JvmStatic fun decode(s: String?): String? = s?.let { runCatching { URLDecoder.decode(it.replace("+", "%2B"), "UTF-8") }.getOrDefault(it) }
        @JvmStatic fun encode(s: String?): String? = s?.let { URLEncoder.encode(it, "UTF-8").replace("+", "%20").replace("%7E", "~") }
    }
}

class Network internal constructor()

object ConnectivityManager {
    /** Not null while a network card other than the loopback is up with an address. */
    val activeNetwork: Network?
        get() = runCatching {
            NetworkInterface.getNetworkInterfaces().asSequence().any { it.isUp && !it.isLoopback && it.inetAddresses.hasMoreElements() }
        }.getOrDefault(true).let { if (it) Network() else null }
}
