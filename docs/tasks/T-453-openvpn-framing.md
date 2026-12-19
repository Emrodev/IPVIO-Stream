# T-453 – OpenVPN packet framing

The Berlin connection reached tunnel creation and then reported a compression error. The local profile had already been adjusted. The provider can also send packet framing options when the tunnel starts.

The pinned Core integration in app/src/main/cpp/CMakeLists.txt applies licenses/OpenVPN3-framing.cmake. It accepts uncompressed stub framing, normalizes an empty server compress option to stub and rejects real compression before tunnel creation. It disables the optional unsolicited LZO decoder. Certificate checks and the configured ciphers stay in effect.

OpenVpnLogic allows uncompressed framing directives. VpnSettings uses warning colours for failures and OpenVpnService distinguishes a server request from an unsupported local file. A provider requiring actual compression needs a different configuration.

The host regression suite under tools/openvpn-smoke checks UDP, TCP, certificate rejection, four uncompressed framing requests and two rejected compression requests. See B-456 for the device checks. Physical TV and other provider testing remain open.

Android TV emulator verification (2026-12-12): Installed fasttest in place. The saved Berlin profile connected automatically, Android validated the tunnel and IPVIO displayed VPN connected. No password prompt appeared.
