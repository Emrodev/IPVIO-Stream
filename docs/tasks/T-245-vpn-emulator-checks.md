# T-245 – VPN reconnection, menu status and Android TV import

The Android TV emulator dropped the Berlin OpenVPN tunnel with Wi-Fi and Ethernet disabled and reconnected using the saved login after network restoration. The OpenVPN worker now waits offline before spending its retry budget and resets that budget after 30 seconds of continuous connection.

With the updated worker, the tunnel dropped about 39 seconds after network loss. The worker stayed active for another 50 seconds offline and Android validated the new tunnel about five seconds after network restoration.

The sidebar uses the app's status colours and existing icons. The indicator has an accessibility description and adds no focus target. If the Android document picker is missing, VPN import tries a compatible file manager. If no picker is installed, IPVIO opens the encrypted phone transfer controls.

On the TV emulator, `Choose another file` opened encrypted phone transfer with its password field and Wi-Fi import action. A temporary file-provider fixture then exercised the file-manager path. IPVIO rejected the invalid file and the saved Berlin profile reconnected after the fixture was removed.

With the Berlin profile active, the emulator configured an IPv4 default through the VPN and marked the IPv6 default unreachable. Apple's public HLS sample started H.264 and AAC decoders in IPVIO and the tunnel received 10.7 MB in 12 seconds. The temporary test playlist was removed.

The app's Android always-on support is currently disabled. The tested Android TV image also has no activity for Android's VPN settings. A device-wide kill switch remains open. It needs platform lifecycle support and separate tests for process death, restart and both VPN protocols.

See B-266 and T86. The final build passed 1,703 unit tests with two skipped. The fasttest build, APK signature, alignment and UI token check passed. One cold launch took 1.76 seconds on the emulator. This is a startup measurement for the test build. Large playlists, EPG performance and physical TV checks remain open.
