# T-253 – Encrypted playlist setup from an Android phone

In IPVIO on the phone, open Add playlist, choose manual entry, fill in one M3U address, Xtream login, or Stalker portal, and export the encrypted setup file. The export accepts a separate transfer password of at least 16 characters. It does not load the source on the phone.

On the TV, open Add playlist and enter the same transfer password. Open the TV's QR address in the phone browser and upload only the encrypted file with the TV's pairing code. The receiver authenticates the file before loading the playlist. A file opened with the wrong password, altered data, or a local Android file reference cannot replace playlist settings.

The credential payload uses the existing password-based AES-GCM envelope. The browser upload and TV pairing code still use HTTP. The transfer password is entered locally in IPVIO on each device. The dedicated setup page does not accept a plaintext M3U or credential form. Local file import and local legacy backup restore remain available. This does not change the separate phone remote, playlist editor or API key pages.

The unit suite passed 1,708 tests with two skipped. The Android TV emulator rejected both plaintext routes, accepted a sealed setup file, and loaded its synthetic M3U playlist. The test playlist was removed after verification.
