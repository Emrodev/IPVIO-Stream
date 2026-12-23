# Player proof for Windows

A small test program for T-486, W0. It answers one question before the Windows app is built: does mpv, drawn by MediaMP into
Compose, play IPTV well on a real PC? It is not the app, and nothing here goes into the app. Only the engine is shared: the build
takes `desktop/src/main/kotlin/com/ipvio/stream/desktop/player/engine/` as it is.

**Get it:** GitHub, Actions, "Windows player proof", newest run, artifact `IPVIO-Player-Proof`. Unpack the zip completely, then start
`IPVIO-Player-Proof.exe`. Java is inside; nothing is installed. The program is not signed, so Windows asks once.

| Control | What it does |
|---|---|
| Address field, Play, Open file | Plays an address or a file |
| Samples | Clips made with ffmpeg: MPEG-TS, HLS, DASH, 1080i, DVB subtitles, teletext subtitles, 4K HEVC. They play over HTTP from the PC itself, in a loop |
| Hardware decoding, Deinterlace, Sound | Switch each one off and on |
| Load channel list | Takes the addresses of an M3U file for the change test |
| 50 channel changes | Changes the channel 50 times and logs the memory. Compare the two lines "At rest" |
| Copy report | Copies figures and messages. Addresses, host names and file paths are removed |

Click on the picture: hide or show the controls. Double click or F11: full screen.

**Automatic check:** `IPVIO-Player-Proof.exe --check <folder>` plays every sample, reads mpv's properties, takes screenshots, changes the
channel 200 times and ends. The workflow runs it on a Windows runner through `check.ps1`. The runner has no graphics card, so it
shows nothing about hardware decoding or a smooth picture.

**Build:** `./gradlew -p tools/windows-player-proof createDistributable -PsamplesDir=<folder> [-PnativeJar=<jar>]` on Windows;
`run` works on Linux too. `samples/make-samples.sh` makes the clips.
