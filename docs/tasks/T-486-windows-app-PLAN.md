# T-486 Windows app: IPVIO Stream on Windows 10/11 (PLAN, version 1)

Status: **approved** by the maintainer on 23 December 2026, decisions D1 to D5 as recommended. The phases run side by side where they can:
`T-486-windows-PARALLEL.md`. That starts W1 to W4 before W0 has its result, a risk the maintainer accepted for speed.

Checked against: IPVIO `dev` at `08458bb9`, VesperTV `main` at `595c8634` (1.0.78-dev.1404), MediaMP `main` of 22 Dec 2026 (0.6.0).
`main` of IPVIO is about 52,000 lines behind `dev`, so the work starts from `dev`.

## 1. Result in short

- **Keep the IPVIO code and add a second module, `:desktop`** (Compose Multiplatform). Not a rewrite, not a VesperTV fork.
- **VesperTV cannot be copied file by file.** It is Flutter/Dart, IPVIO is Kotlin/Compose. What transfers is the expensive part: the
  mpv settings, the recovery rules, the window rules, the known Windows bugs and the test cases. They are ported to Kotlin (section 5).
- **The video part comes from MediaMP** (Apache-2.0): libmpv drawn straight into Compose, so the existing player controls can lie on top.
- **Biggest risk:** MediaMP's bundled FFmpeg lacks parts that IPTV needs (section 6). Phase W0 settles this before anything else is built.
- The Android app stays as it is. Every phase must leave the APK unchanged in behaviour.

## 2. Options

| Option | For | Against | Decision |
|---|---|---|---|
| **A. `:desktop` module, shared Kotlin sources** | One code base, same UI, same backup and Drive sync. Compile test below | Player must be built for mpv | **Recommended** |
| B. Fork VesperTV and rebrand | Windows player exists today | A different app: no IPVIO features, design or data formats; two code bases in two languages for good | No |
| C. New Windows app from scratch | Free choice | Repeats about 125,000 lines | No |

## 3. Evidence: compile test (23 Dec 2026)

Scratch project outside the repository: Kotlin 2.5.0, Compose Multiplatform 1.13.0 (same Compose generation as BOM 2026.12.00), JDK 21.

| Test | Files | Without own errors |
|---|---|---|
| Files without any Android reference | 508 | 473; the other 35 only miss IPVIO classes that were left out (`DS`, `Text`, `Tok`, ...) |
| All files except those using Media3, plus 52 lines of `android.*` stubs | 714 (118,499 lines) | **624** |

What this does **not** show: the stubs do nothing, the build did not finish, nothing was started, and nothing ran on Windows. Fixing
the 90 files can uncover more errors. It shows that the bulk of the code is not tied to Android, not that the app runs.

Split of the 750 main files on `dev`:

| Group | Files | Lines | Treatment |
|---|---|---|---|
| A. No Android | 510 | 65,211 (52 %) | Used as they are |
| B. Small Android use (`Context`, prefs, `Log`, `BackHandler`, Coil) | 157 | 36,617 (29 %) | Used as they are, on the compatibility layer |
| C. Real Android use (SQLite, `MainActivity`, WorkManager, WebView, notifications) | 47 | 16,671 (13 %) | Layer, desktop version, or left out |
| D. Media3 | 36 | 7,247 (6 %) | Not used; desktop player instead |

No test file imports Android, so the existing JVM tests can also run against `:desktop`.

## 4. Structure

```
app/        unchanged Android app
desktop/
  compat/   small android.* / androidx.* replacements with real behaviour
  platform/ window, tray, paths, single instance, secrets, updater
  player/   mpv player, recovery, timeshift, DesktopPlayerScreen
  Main.kt   replaces MainActivity
```

- `:desktop` compiles `app/src/main/java` with an exclude list. No file moves, no package changes. A move into a `:shared` module can
  follow once Windows is stable; it is not part of this plan.
- If a file in B or C fits only partly, the Android-only part moves into its own file, one small pull request each, no behaviour change.
- `PlayerScreen.kt` is not touched (refactoring decision 3). The desktop gets its own `DesktopPlayerScreen`, as VesperTV did, and reuses
  `PlayerControls`, `PlayerGuide`, `PlayerLive`, `PlayerOverlays` and `PlayerLogic`: none of them references Media3.

Compatibility layer:

| Android | Desktop |
|---|---|
| `SharedPreferences` | One file per store, same names and keys, atomic write (temp file, then rename) |
| `filesDir`, `cacheDir` | `%APPDATA%\IPVIO Stream`, `%LOCALAPPDATA%\IPVIO Stream` |
| `SQLiteDatabase` (few files: `Catalog*`, `EpisodeSpillDb`, `SmartCatStore`) | JDBC SQLite behind the same calls |
| Keystore (`Secrets.kt`) | Windows DPAPI, per Windows user |
| WorkManager | Timer while the app runs |
| `Handler`, `Looper` | Compose UI thread |
| Coil 2 | Coil 3 behind the same `coil.*` names; Android keeps Coil 2 |
| Notifications, `Toast` | Existing in-app toast first |

## 5. What comes from VesperTV

Order = value for IPVIO. "Tests" = existing VesperTV test cases to port together with the rule.

| VesperTV source | Lines | Tests | Becomes | What we take |
|---|---|---|---|---|
| `desktop_stream_setup.dart` | 1,018 | - | `MpvSetup.kt` | Cache sizes (256 MB ahead, 32 MB back), 30 s network timeout, Dalvik-style User-Agent (many panels block "libmpv": black picture), captions off by default, closing all players before the window |
| `desktop_live_recovery.dart` | 625 | 8 | `MpvLiveRecovery.kt` | Waits 2, 4, 8, 15, 30 s; same address twice, then other servers, then other copies. Server choice stays IPVIO's own rules |
| `mpv_freeze_guard.dart` | 553 | 17 | `MpvFreezeGuard.kt` | Frozen picture without an error, detected by `time-pos`; at most 2 reloads in 5 minutes |
| `desktop_timeshift.dart` | 1,089 | 35 | `MpvTimeshift.kt` | Pause and rewind live TV with mpv's own disk cache, size budget |
| `mpv_live_cushion.dart` | 145 | 4 | `MpvLiveCushion.kt` | 96 % speed while the reserve is low |
| `desktop_catchup.dart` | 366 | 5 | with `Catchup.kt` | Seek, end of programme, no live recovery on archive streams |
| `desktop_audio.dart`, `desktop_subtitles.dart` | 775 | 3 | player panels | Passthrough, audio delay, track choice |
| `desktop_vod_progress`, `desktop_back_key`, `desktop_controls_auto_hide` | 226 | 17 | small logic files | Resume position, Back/Esc, hiding controls and mouse pointer |
| `desktop_window.dart` | 189 | - | `DesktopWindow.kt` | Full screen or window, remembered bounds, restore after minimize |
| `desktop_multiview_screen.dart` | 3,078 | - | with `MultiView.kt` | Only the rules: move players instead of reconnecting, one audio source |
| `desktop_recorder.dart` | 834 | 8 | later | Downloads: resume, page instead of file, waiting for a free connection |
| `dev-notes/windows-parity.md`, `bugs-and-fixes.md` | - | - | test list | Owner checklists and known Windows faults |

Not taken: Flutter widgets, the C++ runner (Compose has window, tray and packaging), Apple/Linux parts, `extra_root_certs` (Java brings
its own root certificates), Media Hub, V-Musik, Vesper AI. `mpv_tls_fallback` works around mbedTLS; MediaMP uses OpenSSL, so it is ported
only if W0 shows a need.

VesperTV measured these rules on **mpv 0.36**. MediaMP ships **0.41**: each rule is measured again before it counts as correct.

**Licence:** both projects are GPL-3.0, so porting is allowed. A Kotlin port is a derived work: each ported file names VesperTV, its
copyright and the source file, and `THIRD_PARTY_NOTICES.md` gets an entry. The VesperTV name, logo and icons, and its pairing server, must
not be used (`TRADEMARKS.md`). `REVIEW-vesper-refactor.md` treated VesperTV as reference only; this plan changes that (decision D3).

## 6. Player: MediaMP and its gap

MediaMP 0.6.0 is built for Compose Multiplatform 1.13.0 and Kotlin 2.5.0, the versions IPVIO uses. On Windows mpv draws with Direct3D 11
into a texture that Compose shows, with hardware decoding. VesperTV's mpv options can be set: the
player hands out its mpv handle (`option`, `command`, properties). The usual alternative, a native window inside Compose, always lies above the controls.

Its FFmpeg is built with `--disable-everything` and a list of allowed parts. Read from its build files, **not in the list**:

| Missing | Effect in IPVIO |
|---|---|
| DVB subtitles, teletext, closed captions | No subtitles on many live channels |
| DASH demuxer | `.mpd` streams do not open |
| S/PDIF muxer | No AC3/DTS passthrough to a receiver (decoding to PCM works) |
| Deinterlace filters | Interlaced 1080i/576i depends on the graphics card's own deinterlacer: check in W0 |
| Loudness filters | Sound levelling needs another way |

So the plan is to **build the native libraries ourselves** from MediaMP's build with the parts added, in our own CI. If W0 shows that this is
not practical: a complete libmpv in a native child window with the controls in a transparent window above it.

Known limit: HDR is shown converted to SDR in this drawing path. VesperTV does not claim HDR output on Windows either.

## 7. Phases

One branch and one pull request into `dev` per step. Size: S, M, L (relative). W0 decides whether the rest is started.

### W0. Player proof (M)
Small test program, not the app: live MPEG-TS, HLS, a 4K HEVC file, 1080i, DVB subtitles, a Compose panel on top, full screen, 50 channel changes.
- Build the native libraries with the missing parts.
- **Go when**, on your PC: the picture is smooth, controls lie above it, 1080i is deinterlaced, DVB subtitles show, memory does not grow over the 50 changes, closing leaves no process behind.
- **No go:** try the child-window way, then decide again.

### W1. The app starts (L)
Module `:desktop`, compatibility layer, SQLite, `Main.kt`, exclude list. CI job on `windows-latest`: compile and run the JVM tests.
- **Done when:** the app opens on Windows, a playlist (M3U, Xtream, Stalker) loads and is still there after a restart, Home, Live TV, Movies, Series and Settings can be browsed with arrow keys, Enter and Esc. Android tests still green.

### W2. Playback (L)
`DesktopPlayerScreen`, `MpvSetup`, recovery, freeze guard, resume, next episode, audio and subtitle tracks.
- **Done when:** live, movies and series play; pulling the network cable for 20 s recovers without a key press; ported tests are green.

### W3. Mouse, keyboard, window (M)
The UI is built for a remote, but 47 files already handle touch or click. Needed: wheel scrolling in rows, hover, right click = long OK, shortcuts
(space, F, M, page up/down, digits), window and full-screen rules, single instance, text fields with a real keyboard.
- **Done when:** every main screen can be used with the mouse alone and with the keyboard alone. New rules go into `DESIGN.md`.

### W4. First public beta (M)
Installer (`.msi`) with bundled Java, icon, update check, workflow, notes. Backup from the TV restores on Windows; Google Drive sync tested TV to PC.
- `update.json` gets **extra** fields for Windows; the existing ones stay, because installed Android apps read them. `UpdateLogic.pickApk` only takes `.apk`, so an extra `.msi` does not disturb them.
- Without a paid code-signing certificate Windows shows a SmartScreen warning. The FAQ explains it.
- **Done when:** install, update over it and uninstall work on a clean Windows 10 and 11, and data survives the update.

### W5. IPTV parity (L)
Timeshift, catch-up, multi view and dual view, sports hub alerts, phone remote (Windows firewall prompt), subtitle search, recording, downloads.

### W6. Later, each with its own decision
Trailers inside the app, VPN, tray and start with Windows, shared module.

**Not in the Windows app:** Android TV home rows, start after boot, display frame-rate switching, voice search, WireGuard VPN (v1), APK installer.
Trailers open in the browser until W6.

## 8. Risks

| Risk | Countermeasure |
|---|---|
| MediaMP is pre-1.0 and reads Compose internals by reflection | Pin the version; all access through one own class, `MpvEngine`; update Compose and MediaMP only together |
| Own native build is hard to maintain | W0 proves it in CI; libraries are built rarely and stored as a release file |
| Windows breaks when Android code changes | The Windows compile job runs on every pull request; report only until W2, blocking after that |
| Compatibility layer behaves differently from Android | Contract tests for preferences, SQLite and secrets |
| Android app gets slower or changes | No dependency change in `:app`; behaviour register and existing CI as today |
| Double maintenance of two player screens | Rules live in `*Logic.kt`, both screens call them |

## 9. Decisions needed

| ID | Question | Recommendation |
|---|---|---|
| D1 | Option A, new module `:desktop` in this repository | Yes |
| D2 | New dependencies, desktop only: Compose Multiplatform, MediaMP, Coil 3, JDBC SQLite, JNA | Yes |
| D3 | Port VesperTV code with attribution instead of "reference only" | Yes |
| D4 | Beta without code signing | Yes, sign later if wanted |
| D5 | Beta after W4, before recording and multi view exist | Yes |

After approval: ADR 0013 (desktop module and mpv player), then W0.

## 10. Checks

Ran: the compile test in section 3; reading of the sources named above. Did not run: anything on Windows, MediaMP itself, Gradle of this repository, device tests.
