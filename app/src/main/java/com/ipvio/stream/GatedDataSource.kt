@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.ipvio.stream

import android.net.Uri
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener

/**
 * T-737: the kill switch for everything Media3 loads. Opening a network address while blocked fails, and a stream that was
 * opened before the block stops at the next read. Files and other local sources are not touched.
 */
class GatedDataSource(private val inner: DataSource) : DataSource {
    private var scheme: String? = null
    private var host: String? = null
    private var epoch = 0

    override fun addTransferListener(transferListener: TransferListener) = inner.addTransferListener(transferListener)

    override fun open(dataSpec: DataSpec): Long {
        scheme = dataSpec.uri.scheme
        host = dataSpec.uri.host
        epoch = NetGate.epoch
        if (NetGate.blocksAddress(scheme, host)) throw NetBlockedException()
        return inner.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (NetGate.blocksAddress(scheme, host) || (epoch != NetGate.epoch && VpnLogic.networkScheme(scheme) && !VpnLogic.localHost(host))) {
            throw NetBlockedException()
        }
        return inner.read(buffer, offset, length)
    }

    override fun getUri(): Uri? = inner.uri
    override fun getResponseHeaders(): Map<String, List<String>> = inner.responseHeaders
    override fun close() = inner.close()

    class Factory(private val inner: DataSource.Factory) : DataSource.Factory {
        override fun createDataSource(): DataSource = GatedDataSource(inner.createDataSource())
    }
}
