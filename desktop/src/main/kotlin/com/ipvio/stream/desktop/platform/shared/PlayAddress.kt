package com.ipvio.stream

/**
 * T-486: what the Windows player really opens for a stream address: the buffer of a running recording of this channel, the
 * file of a finished download, otherwise the address itself. The player calls this each time it loads an address; titles,
 * progress and error handling keep the address of the provider.
 */
object PlayAddress {
    fun of(url: String): String = DesktopRecording.relayFor(url) ?: DownloadStore.playAddress(url)
}
