# T-269 – Review OpenVPN native dependencies

Split the native build and licence material from draft #366 so the maintainer can decide on it separately. The CMake build fetches pinned, SHA-256 verified source archives for OpenVPN 3 Core, Asio, Mbed TLS, and the Mbed TLS framework. It applies the bundled TLS identity and framing adjustments to OpenVPN 3 Core at build time. Licence texts and source adjustment files are included in app assets.

This change builds the native library but does not register a VPN service or show OpenVPN in settings. The downstream app integration is held until the dependency and licence decision. The source-available adjustment needs maintainer/legal review before a release.

Checks: `assembleDebug` succeeded on the local Android SDK for arm64-v8a, armeabi-v7a, x86, and x86_64. The host smoke test was not run because host CMake and OpenVPN executables are unavailable. A live tunnel was not tested.
