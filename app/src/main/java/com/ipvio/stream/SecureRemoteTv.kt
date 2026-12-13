package com.ipvio.stream

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Principal
import java.security.PrivateKey
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.X509ExtendedKeyManager
import javax.security.auth.x500.X500Principal

internal object SecureRemoteTv {
    private const val ALIAS = "ipvio_remote_tls_v1"
    private const val KEYSTORE = "AndroidKeyStore"
    @Volatile private var session: SecureRemoteServer? = null

    @Synchronized fun start(ip: String): SecureRemoteServer {
        session?.takeIf { it.pairing.address.hostAddress == ip && (it.canPair || it.isPaired) }?.let { return it }
        stop()
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        val existing = store.getCertificate(ALIAS) as? X509Certificate
        if (existing == null || runCatching { existing.checkValidity() }.isFailure) {
            KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE).apply {
                initialize(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
                    .setAlgorithmParameterSpec(java.security.spec.ECGenParameterSpec("secp256r1"))
                    .setDigests(KeyProperties.DIGEST_NONE, KeyProperties.DIGEST_SHA256,
                        KeyProperties.DIGEST_SHA384, KeyProperties.DIGEST_SHA512)
                    .setCertificateSubject(X500Principal("CN=IPVIO TV Remote"))
                    .build())
                generateKeyPair()
            }
        }
        val cert = store.getCertificate(ALIAS) as X509Certificate
        val key = store.getKey(ALIAS, null) as PrivateKey
        val tls = SSLContext.getInstance("TLS").apply { init(arrayOf(TvKey(cert, key)), null, null) }
        val socket = tls.serverSocketFactory.createServerSocket() as SSLServerSocket
        try {
            socket.enabledProtocols = socket.supportedProtocols.filter { it == "TLSv1.3" || it == "TLSv1.2" }.toTypedArray()
            socket.bind(InetSocketAddress(InetAddress.getByName(ip), 0), 8)
            val pairing = requireNotNull(RemotePairing.create(ip, socket.localPort, remoteCertificatePin(cert)))
            return SecureRemoteServer(socket, pairing, RemoteHub::encryptedKey) { RemoteHub.encryptedPaired() }
                .also { session = it }
        } catch (e: Exception) {
            runCatching { socket.close() }
            throw e
        }
    }

    @Synchronized fun stop() {
        session?.close()
        session = null
    }

    private class TvKey(private val cert: X509Certificate, private val key: PrivateKey) : X509ExtendedKeyManager() {
        override fun getServerAliases(type: String?, issuers: Array<out Principal>?): Array<String>? =
            if (type == "EC") arrayOf(ALIAS) else null
        override fun chooseServerAlias(type: String?, issuers: Array<out Principal>?, socket: Socket?): String? =
            getServerAliases(type, issuers)?.firstOrNull()
        override fun getCertificateChain(alias: String?): Array<X509Certificate>? =
            if (alias == ALIAS) arrayOf(cert) else null
        override fun getPrivateKey(alias: String?): PrivateKey? = if (alias == ALIAS) key else null
        override fun getClientAliases(type: String?, issuers: Array<out Principal>?): Array<String>? = null
        override fun chooseClientAlias(types: Array<out String>?, issuers: Array<out Principal>?, socket: Socket?): String? = null
    }
}
