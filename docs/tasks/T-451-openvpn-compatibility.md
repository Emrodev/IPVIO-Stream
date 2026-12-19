# T-451 – OpenVPN profile guidance

## Which file should I download?

In your provider’s download area, choose **OpenVPN for Android** and download one **.ovpn** file. Try **UDP** first. If your network blocks UDP, download the **TCP client** version. Use **TUN** (routed), **no compression** and **AES-GCM** if offered. The file must contain the CA certificate and any required client certificates and key. The maximum size is 256 KiB. Enter VPN credentials issued by the provider when prompted.

In IPVIO open Settings → General → VPN → OpenVPN. Choose the file. On a TV without a working file picker, follow [encrypted phone transfer](T-450-portable-data-and-openvpn.md#tv-without-a-file-picker).

## What happens during import?

- IPVIO checks the profile before replacing the saved one. A bare `compress` flag is removed from the saved copy. The original file stays unchanged. Existing profiles get the same adjustment in memory when connecting.
- Explicit compression, TAP, external certificate files, fingerprint-only trust, scripts, PKCS#12, locked private keys and interactive challenge flows need a different provider profile. Uncompressed framing modes `stub`, `stub-v2`, `lzo-stub` and `comp-lzo no` are supported.
- IPVIO keeps the provider’s cipher and certificate policy. If the server requires incompatible packet framing, ask for a compression-free profile. A successful import alone cannot establish that the server accepts the settings.

## Implementation and verification

OpenVpnLogic checks directives outside certificate blocks. AppVpn uses the checked configuration for Core validation and encrypted storage. VpnSettings gives guidance and displays adjustments. OpenVpnService and bridge.cpp report fixed errors without forwarding provider messages. See B-454 for manual checks.

The original Berlin file passed parser and native validation after the bare flag was removed. Local UDP and TCP handshakes and invalid CA and name rejection passed. A local AES-128-CBC fixture showed an immediate compression failure with the bare flag and none after removal. Live provider interoperability remains unverified. New guidance is in English.
