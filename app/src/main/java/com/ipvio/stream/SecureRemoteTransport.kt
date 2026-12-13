package com.ipvio.stream

import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager
import kotlin.concurrent.thread

/** The QR is shown on the TV. Its certificate pin authenticates the TV and its random token authorizes the phone. */
internal class RemotePairing private constructor(
    val address: InetAddress,
    val port: Int,
    internal val pin: ByteArray,
    internal val token: ByteArray,
) {
    fun qr(): String = "ipvio-remote:1:${address.hostAddress}:$port:${pin.hex()}:${token.hex()}"

    companion object {
        const val SECRET_BYTES = 32
        private val hex = Regex("[0-9a-f]{64}")

        fun create(address: String, port: Int, pin: ByteArray): RemotePairing? {
            val token = ByteArray(SECRET_BYTES).also(SecureRandom()::nextBytes)
            return parse("ipvio-remote:1:$address:$port:${pin.hex()}:${token.hex()}")
        }

        fun parse(qr: String): RemotePairing? {
            if (qr.length > 200) return null
            val parts = qr.trim().split(':')
            if (parts.size != 6 || parts[0] != "ipvio-remote" || parts[1] != "1") return null
            val octets = parts[2].split('.').map { it.toIntOrNull()?.takeIf { n -> n in 0..255 } ?: return null }
            if (octets.size != 4 || octets.joinToString(".") != parts[2]) return null
            val address = InetAddress.getByAddress(octets.map(Int::toByte).toByteArray())
            if (!address.isSiteLocalAddress) return null
            val port = parts[3].toIntOrNull()?.takeIf { it in 1024..65535 } ?: return null
            if (!hex.matches(parts[4]) || !hex.matches(parts[5])) return null
            return RemotePairing(address, port, parts[4].unhex(), parts[5].unhex())
        }

        private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
        private fun String.unhex() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}

internal fun remoteCertificatePin(certificate: X509Certificate): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(certificate.encoded)

private const val TIMEOUT_MS = 4_000

/** TLS owns confidentiality, integrity and record replay protection. We never send a command before pin validation. */
internal class SecureRemoteClient(
    private val pairing: RemotePairing,
    private val socketFactory: () -> Socket = { Socket() },
) {
    private val tls = SSLContext.getInstance("TLS").apply {
        init(null, arrayOf<X509TrustManager>(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()

            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
                throw CertificateException("Client certificates are not used")
            }

            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
                val cert = chain.firstOrNull() ?: throw CertificateException("Missing TV certificate")
                cert.checkValidity()
                if (!MessageDigest.isEqual(pairing.pin, remoteCertificatePin(cert))) {
                    throw CertificateException("TV certificate differs from QR")
                }
            }
        }), null)
    }

    private var sessionToken: ByteArray? = null

    fun pair(): Boolean = exchange(pairing.token, "") { input ->
        if (input.readUnsignedByte() != 1) return@exchange false
        sessionToken = ByteArray(RemotePairing.SECRET_BYTES).also(input::readFully)
        true
    }

    fun send(key: RemoteKeyLogic.Key): Boolean {
        val token = sessionToken ?: return false
        return exchange(token, key.wire) { it.readUnsignedByte() == 1 }
    }

    private fun <T> exchange(token: ByteArray, command: String, read: (DataInputStream) -> T): T = socketFactory().use { socket ->
        socket.connect(InetSocketAddress(pairing.address, pairing.port), TIMEOUT_MS)
        (tls.socketFactory.createSocket(socket, pairing.address.hostAddress!!, pairing.port, true) as SSLSocket).use { tlsSocket ->
            tlsSocket.soTimeout = TIMEOUT_MS
            tlsSocket.remoteProtocols()
            tlsSocket.startHandshake()
            val out = DataOutputStream(tlsSocket.outputStream)
            out.write(token)
            out.writeUTF(command)
            out.flush()
            read(DataInputStream(tlsSocket.inputStream))
        }
    }
}

internal class SecureRemoteServer(
    private val server: SSLServerSocket,
    val pairing: RemotePairing,
    private val onKey: (RemoteKeyLogic.Key) -> Boolean,
    private val onPaired: () -> Unit = {},
) : AutoCloseable {
    private val connections = mutableSetOf<Socket>()
    private val expires = System.nanoTime() + java.util.concurrent.TimeUnit.MINUTES.toNanos(5)
    @Volatile private var sessionToken: ByteArray? = null
    val isPaired get() = sessionToken != null
    val canPair get() = !isPaired && System.nanoTime() - expires < 0

    init {
        thread(name = "encrypted-remote", isDaemon = true) { accept() }
    }

    private fun accept() {
        while (!server.isClosed) {
            val socket = runCatching { server.accept() as SSLSocket }.getOrNull() ?: break
            synchronized(connections) {
                if (server.isClosed || connections.size >= 4) {
                    socket.close()
                } else {
                    connections += socket
                    thread(name = "encrypted-remote-command", isDaemon = true) {
                        try {
                            runCatching { socket.use(::handle) }
                        } finally {
                            synchronized(connections) { connections -= socket }
                        }
                    }
                }
            }
        }
    }

    private fun handle(socket: SSLSocket) {
        socket.soTimeout = TIMEOUT_MS
        socket.startHandshake()
        val input = DataInputStream(socket.inputStream)
        val token = ByteArray(RemotePairing.SECRET_BYTES).also(input::readFully)
        val command = input.readUTF()
        val out = DataOutputStream(socket.outputStream)
        if (command.isEmpty()) {
            val issued = synchronized(connections) {
                if (!server.isClosed && canPair && MessageDigest.isEqual(pairing.token, token)) {
                    ByteArray(RemotePairing.SECRET_BYTES).also(SecureRandom()::nextBytes).also { sessionToken = it }
                } else null
            }
            if (issued != null) {
                out.writeByte(1)
                out.write(issued)
                out.flush()
                onPaired()
            }
            return
        }
        val authorized = sessionToken?.let { MessageDigest.isEqual(it, token) } == true
        val key = RemoteKeyLogic.parse(command)
        out.writeByte(if (!server.isClosed && authorized && key != null && onKey(key)) 1 else 0)
        out.flush()
    }

    override fun close() {
        synchronized(connections) {
            runCatching { server.close() }
            connections.forEach { runCatching { it.close() } }
        }
    }
}

internal fun SSLSocket.remoteProtocols() {
    enabledProtocols = supportedProtocols.filter { it == "TLSv1.3" || it == "TLSv1.2" }.toTypedArray()
}
