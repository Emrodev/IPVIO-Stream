package com.ipvio.stream.desktop.player

import java.io.File
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.util.Base64
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * The certificates mpv trusts, as one PEM file. FFmpeg's OpenSSL reads neither Java's trust store nor Windows' certificate
 * store, and mpv does not check certificates unless told to; the Android app always checks them.
 */
object TlsTrust {
    /** Java's trusted certificates, and on Windows the system's too: it also holds what a company or a virus scanner adds. */
    fun certificates(): List<X509Certificate> {
        val found = LinkedHashSet<X509Certificate>()
        val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        factory.init(null as KeyStore?)
        factory.trustManagers.filterIsInstance<X509TrustManager>().forEach { found.addAll(it.acceptedIssuers) }
        // Only there on Windows, and only with the Java module jdk.crypto.mscapi
        runCatching {
            val system = KeyStore.getInstance("Windows-ROOT").apply { load(null, null) }
            for (alias in system.aliases()) (system.getCertificate(alias) as? X509Certificate)?.let(found::add)
        }
        return found.toList()
    }

    /** Writes [certificates] to [file]; null when there is none or the file cannot be written. */
    fun write(file: File, certificates: List<X509Certificate> = certificates()): File? = runCatching {
        if (certificates.isEmpty()) return null
        file.absoluteFile.parentFile?.mkdirs()
        val lines = Base64.getMimeEncoder(64, "\n".toByteArray())
        file.writeText(certificates.joinToString("") { "-----BEGIN CERTIFICATE-----\n" + lines.encodeToString(it.encoded) + "\n-----END CERTIFICATE-----\n" })
        file
    }.getOrNull()
}
