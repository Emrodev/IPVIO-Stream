# T-095 Live channel order, programme preview and Polsat Box

- Use the same live stream ranking in the channel bundle and the player source menu. Recognize RAW from the channel title, quality metadata or a dedicated RAW group. A mixed HD/RAW group alone does not classify a stream as RAW.
- Keep the selected channel for playback. If its upcoming EPG is missing, look for a schedule on the other variants in the bundle. Reuse loaded XMLTV before requesting an alternative from a provider.
- Reserve space for Read more, the programme row progress indicators and the preview text. A late programme lookup keeps the guide text separate from the list's geometry.
- Build the Polsat Box lineup from the [satellite list published by tvpolsat.info](https://tvpolsat.info/polsat-box/uklad-kanalow/) dated 2026-08-18. Use the first position for channels listed more than once. The category contains only matching, visible playlist channels and retains the app's quality bundling setting.
- Acceptance checks are in B-035 through B-037 of the [behaviour register](../BEHAVIOUR-REGISTER.md). The emulator showed the requested quality order, the FHD schedule on the UHD row, the same focused row position before and after the description loaded and the Polsat Box order in the guide and player.
- On the 1920×1080 emulator, the highlighted channel moved down one row from TVN24 to Zoom TV. The new row stayed at pixel rows 885–996 while the description and Read more appeared. The debug APK built, 858 JVM tests passed, Android Lint reported zero errors and all 67 behaviour markers were present.
