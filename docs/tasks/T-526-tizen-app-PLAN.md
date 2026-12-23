# T-526 Samsung TV app: IPVIO Stream on Tizen (PLAN, version 1)

Status: **ordered** by the maintainer on 23 December 2026: analysis, plan, split into sessions, built overnight, as with Windows (T-486).
The maintainer has not yet read this version. Everything stays on `claude/t-526-*` branches until they have.

Checked against: IPVIO `dev` at `232e44e1`, VesperTV `main` at `595c8634`. Statements marked **unverified** come from a web search or from experience and
are settled by package Z0.

## 1. Result in short

- **VesperTV has no Tizen version.** Its folders are Android, iOS, tvOS, Windows, Linux, macOS and an untouched Flutter web template. Nothing to port for this platform;
  only its playback rules stay useful as ideas.
- **The Android app cannot run on a Samsung TV.** Apps there are web apps (HTML, JavaScript); there is no Java and no Android. The Windows way, compiling nearly the
  whole app, is not possible.
- **What can be shared:** the rules and all translations. They are plain Kotlin and are compiled to JavaScript (section 3). **New:** the screens, network, storage, player.
- So this is a second, smaller app with the same rules, texts and look. It will not have every feature of the Android app (section 6).

## 2. Options

| Option | For | Against | Decision |
|---|---|---|---|
| **A. Web app in Kotlin/JS**, shared rules from `app/`, own light HTML screens, Samsung's AVPlay | Rules and nine languages stay in one place, runs on older TVs | New screens | **Chosen** |
| B. Compose Multiplatform for the web | Same UI code | Draws everything into a canvas through WebAssembly; the fast variant needs Chromium 119, only TVs from 2025 have that. The app's screens also use Android and Java classes | No |
| C. VesperTV through flutter-tizen | A finished app as the base | A different app without IPVIO's features, design and data formats; its players do not exist on Tizen | No |
| D. Web app in TypeScript, no shared code | Common tools | Rules and translations twice | No |

## 3. Evidence: text scan of `app/src/main/java` (23 December 2026)

| Group | Files | Lines | On Tizen |
|---|---|---|---|
| Rules without any Android or Java class | 248 | about 16,500 | compile target, used as they are |
| Dictionaries `Dict*.kt` | 167 | about 30,500 | same |
| Rules with a few Java classes (`Locale`, `URLEncoder`, `org.json`, time) | 88 | about 15,200 | case by case: small stand-in or own version |
| Android, Compose, Media3, coroutines | 279 | about 66,600 | not usable |

Not shown by this: that they really compile and behave the same. `Regex` works differently in JavaScript in places, so the app's own tests must run in JavaScript too.

## 4. Platform facts

- Web engine by model year, fixed for the life of the TV (Samsung's table): 2020 Chromium 69, 2021 76, 2022 85, 2023 94, 2024 108, 2025 120, 2026 130.
  **Target: 2021 and newer (Tizen 6.0, Chromium 76)**, older code level (ES5 or ES2015) so that 2020 may work too.
- Video goes through Samsung's AVPlay, in a layer below the page. It offers a user agent and a cookie per stream. Raw MPEG-TS over HTTP, MKV and AC-3 on the network: **unverified**.
  DTS is not played by recent Samsung TVs.
- A page cannot set `User-Agent` or `Cookie` on its own requests, but Stalker portals need them. Possible ways: a small service inside the app (Node.js on the TV) or a Tizen setting: **unverified**, Z0.
- Installing outside the store: developer mode on the TV and a package signed for exactly this TV with a Samsung account. There is a free helper for Windows that signs and installs any `.wgt`
  (Apps2Samsung, MIT). The workflow of this repository builds the package without keys.
- No Samsung TV exists on GitHub. The tests run in Chromium with a stand-in for AVPlay. **Whether video plays is only known after a test on a real TV.**

## 5. Structure

```
app/      unchanged Android app
tizen/    own Gradle build (settings.gradle.kts inside), not part of the root build
  shared list   files of app/src/main/java that are compiled to JavaScript
  core/         storage, network, app state
  source/       M3U, Xtream, Stalker, XMLTV, catalogue
  player/       TvPlayer interface, AVPlay, browser video for tests, player screen
  ui/           remote-control focus, long lists, components with the tokens of docs/DESIGN.md, screens
  package/      config.xml, icons, .wgt build
```

`app/` is not changed. Playlist data, favourites and backups use the same names and formats as Android where they are shared through a backup.

## 6. Scope

| Part | First version |
|---|---|
| Playlists: Xtream, M3U, Stalker; several playlists; XMLTV and provider guide | Yes |
| Home, Live TV with guide, Movies, Series, detail page, search, favourites, continue watching, history | Yes |
| Player: live, films, series, zapping, sound and subtitle tracks, picture format, resume, next episode, reconnect, catch-up | Yes |
| Settings, languages, themes, parental PIN, backup file import from the Android app | Yes |
| TMDB details, Sports Hub, phone as keyboard for the login | After that (Z5) |
| Recording, downloads, VPN, WireGuard, phone remote server, reminders while the app is closed | No: Samsung gives apps no room or no way for it |
| Multi view, second picture | Later: most models decode one or two pictures (**unverified**) |

## 7. Packages

See `T-526-tizen-PARALLEL.md`. Z0 player and package proof, Z1 base and shell, Z2 sources, Z3 player screen, Z4 screens, Z5 extras.

## 8. Risks

| Risk | Answer |
|---|---|
| Streams do not play through AVPlay | Z0 builds a small test app first; other engine: HTML5 video with HLS |
| Stalker cannot log in | Service in the app; if that fails, Stalker is hidden on Tizen and said so |
| Large playlists (100,000 titles) on a slow TV | IndexedDB, parsing in a worker, only visible rows in the page |
| Rules behave differently in JavaScript | The app's tests run in JavaScript as well |
| Two user interfaces drift apart | Texts, rules and tokens come from one place |

## 9. Decisions for the maintainer

| | Question | Working assumption |
|---|---|---|
| Z-D1 | Web app with shared rules (option A)? | Yes |
| Z-D2 | Oldest TV: 2021? | Yes, 2020 if it works by itself |
| Z-D3 | Samsung store later? | Open. Needs a seller account and Samsung's review; nothing is prepared |
| Z-D4 | Test TV: which model and year? | Unknown |

Sources: [Web engine by year](https://developer.samsung.com/smarttv/develop/specifications/web-engine-specifications.html),
[AVPlay](https://developer.samsung.com/smarttv/develop/api-references/samsung-product-api-references/avplay-api.html),
[Certificates](https://developer.samsung.com/smarttv/develop/getting-started/setting-up-sdk/creating-certificates.html),
[Web service on Tizen](https://docs.tizen.org/application/web/guides/applications/service-app),
[Installer helper](https://github.com/Jellyfin2Samsung/Samsung-Jellyfin-Installer).
