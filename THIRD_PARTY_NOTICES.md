# Third-party notices

IPVIO Stream itself is licensed under the GNU General Public License v3 (see `LICENSE`). It uses the following third-party components.

## Libraries

| Component | License |
|---|---|
| AndroidX (Activity, Compose UI/Foundation, Work) | Apache License 2.0 |
| AndroidX Media3 (ExoPlayer, HLS, DASH, UI) | Apache License 2.0 |
| Jellyfin Media3 FFmpeg decoder (`org.jellyfin.media3:media3-ffmpeg-decoder`) | GNU GPL v3 (contains FFmpeg) |
| OkHttp (Square) | Apache License 2.0 |
| Coil (`io.coil-kt:coil-compose`) | Apache License 2.0 |
| Kotlin standard library and coroutines (JetBrains) | Apache License 2.0 |
| JUnit 4 (tests only) | Eclipse Public License 1.0 |

The libraries are downloaded by Gradle at build time and are not stored in this repository. Their licence texts are available from the respective projects.

## Fonts

| Font | License | File |
|---|---|---|
| Outfit (The Outfit Project Authors) | SIL Open Font License 1.1 | `licenses/OFL_Outfit.txt` |
| Inter (The Inter Project Authors) | SIL Open Font License 1.1 | `licenses/OFL_Inter.txt` |

The font files in `app/src/main/res/font/` are subsets/copies of the original fonts and remain under the OFL.

## Code ported from other projects (Windows app, playback)

| Source | Copyright and licence | Used in |
|---|---|---|
| VesperTV (https://github.com/NoXqc/VesperTV), at commit `595c8634` | Copyright (C) 2026 VesperTV contributors, GNU GPL v3 only | Playback rules and their test cases under `desktop/src/*/kotlin/com/ipvio/stream/desktop/player/`, ported from Dart to Kotlin and changed. Each file names its source file. |

The VesperTV name, logo, icons and servers are not used.

## Windows app: module and compatibility layer

| Component | License |
|---|---|
| Compose Multiplatform, Skiko, Lifecycle, `kotlinx-coroutines-swing` (JetBrains) | Apache License 2.0 (Skia inside Skiko: BSD 3-Clause) |
| Coil 3 (`io.coil-kt.coil3`) | Apache License 2.0 |
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | Apache License 2.0, SQLite itself is in the public domain |
| JNA (`net.java.dev.jna:jna-platform`) | Apache License 2.0 or LGPL 2.1 or later; used under the Apache License 2.0 |
| ASM (`org.ow2.asm:asm`), only while building | BSD 3-Clause |
| `org.json` of Android 15, Copyright (C) 2010 The Android Open Source Project, stored in `desktop/src/main/java/org/json/` with its annotations removed | Apache License 2.0 |

## Online services (optional, user-supplied keys)

| Service | Purpose | Notes |
|---|---|---|
| The Movie Database (TMDB) | film and series information, images | *This product uses the TMDB API but is not endorsed or certified by TMDB.* Users must provide their own API key and follow the TMDB terms of use. |
| OMDb API | IMDb and Rotten Tomatoes ratings | Users must provide their own API key. |
| TheIntroDB | intro, recap and credits times | Read access without a key. |

IMDb, Rotten Tomatoes, TMDB, Android TV, Google TV and Fire TV are trademarks of their respective owners. IPVIO Stream is not affiliated with or endorsed by them.
