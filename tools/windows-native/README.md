# Native player libraries for Windows

Builds libmpv and FFmpeg for the Windows app (T-486, ADR 0013) from the sources and the build of
[MediaMP](https://github.com/open-ani/mediamp) 0.6.0, with one patch: FFmpeg gets everything it can read, plus libxml2 and zvbi.

MediaMP's published libraries leave out DVB subtitles, teletext, closed captions, DASH, the S/PDIF muxer and nearly all filters.

| File | Use |
|---|---|
| `build.sh` | Builds the jar on a Windows runner. The MediaMP commit is fixed in the script |
| `mediamp-full-ffmpeg.patch` | The only change to MediaMP: the FFmpeg flags for Windows x64 |
| `record-licences.sh` | Writes `SOURCES.txt` (commits, package versions, FFmpeg flags) and collects the licence texts |

The workflow `windows-player-proof.yml` runs it and keeps the result until a file in this folder changes. The result has the same
layout as `mediamp-mpv-runtime-windows-x64`, so it replaces that jar on the class path. Never put both on the class path.

**Licence of the result:** GPL-3.0-or-later. FFmpeg is configured with `--enable-gpl --enable-version3` because of zvbi. That fits
IPVIO Stream (GPL-3.0). Whoever passes the libraries on must also offer the sources named in `SOURCES.txt`.

**Update:** change tag and commit in `build.sh`, together with the MediaMP version and Compose Multiplatform in the Gradle files.
