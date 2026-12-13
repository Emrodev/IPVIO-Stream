# T-247 – Encrypted Android phone remote

Open the phone remote from the TV sidebar. On an Android phone running IPVIO, open Settings → General → TV remote and scan the TV’s QR. TV remote is also available on the phone’s first-run screen. The phone can read a QR from a picture. The native remote provides the D-pad, OK, Back, play/pause, channel keys, Mute, Guide and Live TV.

The QR contains the TV’s private LAN address, a SHA-256 pin for its TLS certificate and a random one-time pairing token. IPVIO keeps the TV certificate’s private key in Android Keystore. The phone checks the certificate before sending the token. Pairing expires after five minutes and produces a separate session credential kept in memory. Commands use TLS 1.2 or 1.3. Reopen the remote panel on the TV to disconnect the paired phone and revoke its session.

The existing browser remote is available through the explicitly labelled unencrypted option. Its search and browser settings are available there. Enable it only on a trusted network and use Turn off browser remote to stop it.

Verified on the Android TV emulator with the production Kotlin client running over an emulator-only TCP bridge. A valid QR paired and sent a D-pad command, a different certificate pin failed, and the same QR could not pair a second client. The TV could stop the browser fallback and revoke pairing. The phone emulator encountered Android System UI hangs during testing, so the complete camera and phone UI flow still needs a device test. The JVM suite passed 1,684 tests with two skipped.
