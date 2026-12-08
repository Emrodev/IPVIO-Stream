# T-160 – Phone remote: three tabs, D-pad and colour key shortcuts (issue #245)

Status: **PLAN, waiting for the maintainer's approval.** Nothing is implemented. CLAUDE.md sections 5 and 6 apply: phone-remote
routes are protected, phone-to-TV control is security-relevant, and a new stored setting (step c) changes the storage format.

Issue: #245 "Phone remote: three-tab page with D-pad and colour key shortcuts" (maintainer).
Branch: `claude/issue-245-phone-remote-tabs` (from `dev`).

## Task ID

The issue names T-151, T-152 and T-153 (drafts on `claude/festive-hamilton-ivuu3j`). Those IDs are taken by other work:
T-151 by PR #244 (guide) and PR #251 (score alerts), T-152 on `dev` (HLS keyframes), T-153 by PR #253 (series) and PR #247
(custom EPG). T-159 is claimed by PR #256. This plan therefore uses **T-160** with three subtasks:

| Subtask | Content | Draft it replaces |
|---|---|---|
| T-160a | Three-tab page: Remote, Search, Setup | T-152 draft |
| T-160b | `key` api name and key injection on the TV | T-151 draft |
| T-160c | Colour keys as configurable shortcuts | T-153 draft |

Order: a, then b, then c. Each subtask is its own commit with its own register entry and CHANGELOG line. The drafts on
`claude/festive-hamilton-ivuu3j` are superseded by this file.

## Analysis (verified in the code on `dev`, 8 Dec 2026)

### Where the phone remote lives

| File | Role |
|---|---|
| `PhoneImport.kt` | The HTTP server (plain `ServerSocket`, first free port 8765 to 8775, one thread per connection, 15 s socket timeout). Route table in `handle()`. `GET /r` serves `RemoteLogic.page(li)`; every `GET /api/<name>` is checked with `codeOk(query["code"])` and passed to `api`. |
| `RemoteHub.kt` | Starts the server (`start()`), answers the api names in `handle()` (`search`, `prog`, `resume`, `cats`, `channels`, `groups`, `hide`, `favs`, `fav`, `lists`, `list`, `eps`, `play`, `ctl`, `state`, plus the settings names forwarded to `RemoteMore`). `ctl` knows `stop`, `pause`, `skip`, `vol`. `onMain()` runs a block on the main thread and waits up to 2 s. |
| `RemoteLogic.kt` | Pure logic (no Android imports): JSON helpers and `page(li)`, the whole phone page as one HTML/CSS/JS string. German text is the key (`tr(li, de, en)`, other languages through `I18nCore.translate`). |
| `RemoteMore.kt` | Settings and Sports Hub api names (`pls`, `plmain`, `plren`, `pldel`, `vcats`, …, `swatch`). |
| `RemoteUi.kt` | TV card with QR code. The QR link is `http://<ip>:<port>/r?code=<code>`. Opened from the sidebar and from Search. |
| `MainActivity.kt` | `dispatchKeyEvent` override (Calm, sports-alert jump). `goTab(id)` switches area; `openEpg()` starts the last watched channel and opens the guide in the player. Collects `RemoteHub.playReq` and `closeTick`. |

### The page today (`/r`)

Header: search field and a gear button. Below it a row with five buttons (`#tabs`: Movies, Series, Live TV, Sport, TV guide).
A fixed player strip at the bottom (`#ctl`: -30 s, -10 s, Pause / Play, +10 s, +30 s, Stop, Vol -, Vol +) and a "now playing"
line polled every 3 s through `state`. The gear opens `settings()`: Playlists (make main, rename, delete, add M3U or Xtream),
Live TV / Movie / Series categories, Import list, Favorite teams, Parental control, App language. Light theme through
`@media (prefers-color-scheme: light)` (B-115).

### Routes and parameters (protected, CLAUDE.md section 5)

- `/r` exists (`"GET /r"` in `PhoneImport.handle`).
- **`/b/CODE` does not exist in the code.** Searched all Kotlin and docs on `dev`: it is named only in `CLAUDE.md`,
  `docs/FEATURES.md`, `docs/BEHAVIOUR-REGISTER.md` B-115, the protected-check command and older task files. T-037 already
  recorded this as unverified. Nothing in this plan adds or touches a `/b/` route. Recommendation: the maintainer decides
  whether `/b/CODE` should be removed from the protected list or refers to something outside this repository.
- The access code travels as the `code` query parameter on every `/api/` call. The page reads it from the URL or
  `sessionStorage` (`ipvio_code`).
- This plan adds **one new api name, `key`**, under the existing `/api/` prefix. No existing route, api name or parameter is
  renamed or changes meaning. `ctl` and `state` are reused unchanged.

### Access protection (4-digit code) and HTTP behaviour

- Code: `PhoneImportLogic.newCode(SecureRandom())`, 1000 to 9999, new each time the server object is created. The server
  of `RemoteHub` is created once and then runs until the app process ends (`RemoteHub.stop()` has no caller); closing the QR
  card does not stop it.
- Lock: `codeOk()` counts wrong codes in an `AtomicInteger`; at 5 it returns 429 for **all** callers for 60 s. The check
  and the increment are separate steps (`get()` then `incrementAndGet()`), so two parallel wrong requests can pass the
  limit by one or two; the counter itself is atomic now (the "not atomic" note in CLAUDE.md section 10 is partly outdated).
- Brute force: 5 tries per minute gives all 9000 codes in about 30 hours (half that on average). Today a found code allows
  search, play, stop, delete and rename playlists, hide categories, change the app language. With `key` it also allows
  **free navigation of the whole app** (including Settings), so the impact of a found code grows.
- Lock as denial of service: any device on the LAN can send 5 wrong codes per minute and keep the real phone locked out.
- Plain HTTP on the LAN (known open item, CLAUDE.md section 10): the code is visible in every request to anyone who can
  read the Wi-Fi traffic. It also ends up in the phone's browser history through the QR link.
- Cross-site requests: a web page open on the phone could send `GET` requests to `http://<tv-ip>:<port>/api/...` without
  reading the answer. It still needs the code, and each wrong try counts toward the lock. Today's api has the same exposure.
- Response headers: `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`, a strict CSP (`default-src 'none'`,
  inline script and style only, `connect-src 'self'`, `frame-ancestors 'none'`). Unknown api names answer 404.
- No request rate limit exists apart from the code lock. One thread per connection, no thread limit.

### Key handling on the TV

- `MainActivity.dispatchKeyEvent` is the single entry for remote keys before Compose. The player
  (`PlayerScreen.kt`, protected) reacts to `ChannelUp` / `ChannelDown` (zap, live only), `MediaPlayPause`, digits
  (0 = last channel), arrows and Back.
- No code handles the colour keys (`KEYCODE_PROG_RED` and the other three, Compose `Key.ProgramRed` …): searched, nothing
  found. Step c replaces no behaviour.
- "Last channel" exists only inside the player (`lastChannel()`, private state `lastChId`). Outside the player the app has
  `History.ids` (last watched first), used by `openEpg()`.
- `targetSdk = 37`, no `enableOnBackInvokedCallback` in the manifest. On Android 16 and newer the system handles Back
  through the predictive back callbacks, so a Back key event injected into the activity may not reach Compose
  `BackHandler`s (**unverified**, see risks).

## Goal

The phone page `/r` gets three tabs: **Remote**, **Search**, **Setup**. Search is today's page. Setup is today's gear
view. Remote is new: round D-pad with OK, Back, Play/Pause, four colour keys, VOL and CH columns with Mute, quick-nav pills
Live, Guide, Movies, Series. Layout from `lennylxx/webos-iptv-player` (Apache-2.0), look from `docs/DESIGN.md` (navy,
white focus, green only for small signals), no emoji, line icons as inline SVG. The colour keys get shortcuts that the
user sets in Settings, the same on the phone and on a TV remote with colour keys.

## Plan per subtask

### T-160a – three tabs (page only, no TV change)

| File | Change | Reason |
|---|---|---|
| `RemoteLogic.kt` (`page()`) | New bottom tab bar (`#nav`, new id; the existing `#tabs` row and its JS stay as they are). Search tab = today's header, list and player strip. Setup tab = calls the existing `settings()` view; its "Back" goes to Search as today. Remote tab = new block with the keys from the mock, inactive until T-160b (greyed, no requests). Last tab kept in `sessionStorage` (try/catch, page works without it). New CSS in the existing `<style>` block including the light theme. | The page is one generated string; all page work happens here. |
| `RemoteLogic.kt` | Small pure helper for the tab list and default tab (`remoteTabs()`), so the JVM test can cover it. | Testable logic (CLAUDE.md section 17). |
| Dictionaries (`DictPhone.kt` or a new block registered like `DictUi.kt`) | New source keys with English labels "Remote", "Search", "Setup", plus the quick-nav and key labels. Other languages: see open question 4. | New visible texts. |
| `app/src/test/java/com/ipvio/stream/RemoteLogicTest.kt` | Tests: page contains the three tabs, still contains `#tabs`, `#ctl`, `settings()`, and the `prefers-color-scheme` block; tab helper defaults to Search. | Guard against losing today's page parts. |

Not changed: `PhoneImport.kt`, `RemoteHub.kt`, every api name, the gear view itself.

### T-160b – `key` api name and key injection

| File | Change | Reason |
|---|---|---|
| New `RemoteKeyLogic.kt` (pure) | Whitelist of key names (`up`, `down`, `left`, `right`, `ok`, `back`, `playpause`, `chup`, `chdown`, `mute`, `red`, `green`, `yellow`, `blue`, `live`, `guide`, `movies`, `series`) to an enum; anything else is rejected. Optional repeat count `r` (0 to 50, clamped). Rate limiter (token bucket, about 12 keys per second, burst 20) as pure code with an injected clock. | Input validation and rate limit testable on the JVM. |
| `RemoteHub.kt` | New branch `"key"` in `handle()`: parse with `RemoteKeyLogic`, check the rate limit, then on the main thread (`onMain`) build `KeyEvent` down and up with the mapped `KEYCODE_*` and pass it to the current activity's `dispatchKeyEvent`. `back`: if the event is not consumed, call `onBackPressedDispatcher.onBackPressed()` (predictive-back fallback). `mute`: `AudioManager.adjustStreamVolume(STREAM_MUSIC, ADJUST_TOGGLE_MUTE, FLAG_SHOW_UI)`. `live`, `movies`, `series`, `guide`: set a new `AppNav` signal that `MainActivity` turns into `goTab(3)`, `goTab(1)`, `goTab(2)`, `openEpg()`. Replies `{"ok":true}`, `{"idle":true}` when no activity is in front, `{"ok":false,"rate":true}` when throttled. VOL buttons keep using `ctl` `vol` (unchanged). | The TV decides what a key does; injection reaches only the app's own window. |
| `RemoteHub.kt` + `MainActivity.kt` | `MainActivity` sets a weak reference to itself in `onResume` and clears it in `onPause`; `RemoteHub` reads it. New `AppNav.remoteNav` signal (counter plus target), collected in `App` next to `RemoteHub.playReq`. | `RemoteHub` has only the application context today (verified). |
| `PhoneImport.kt` | `readHead` also reads one request header, `X-IPVIO-Remote`. The `key` api name answers 403 without it. Other api names unchanged. | Blocks cross-site requests from other web pages: a custom header forces a CORS preflight the server never answers. Needs approval (option, see open question 6). |
| `RemoteLogic.kt` (`page()`) | Remote tab keys become active: one request per press, arrows and CH repeat while held (450 ms, then every 160 ms, as in the reference), `fetch` sends the `X-IPVIO-Remote` header. Short vibration on press where the browser supports it. | Phone side of the feature. |
| `app/src/test/java/com/ipvio/stream/RemoteKeyLogicTest.kt` | Whitelist, unknown names, repeat clamp, rate limiter (burst, refill, reject). | CLAUDE.md section 17. |

Not changed: `PlayerScreen.kt` and every other player file (they only receive the same key events as from the real remote),
the code check and lock, existing api names.

Alternative for the injection (if device tests show screens react differently): `Instrumentation.sendKeyDownUpSync()`
from the server thread. It goes through the full input pipeline like the real remote, works without permission only for the
app's own window (a `SecurityException` otherwise, which then means "idle"). **Unverified** on Fire OS. Recommended: start
with `dispatchKeyEvent` (simpler, no thread blocking), switch only if the device test fails.

### T-160c – colour keys as shortcuts

Needs its own short approval before implementation (new stored setting). Outline:

| File | Change |
|---|---|
| New `ColourKeyLogic.kt` (pure) | Shortcut ids (Last channel, Favorites, TV guide, Search, Movies, Series, Live TV, Recently watched, None), defaults red = last channel, green = favorites, yellow = TV guide, blue = search, parse and write of the stored string, damaged value falls back to the default. |
| `MainActivity.kt` (`dispatchKeyEvent`) | `KEYCODE_PROG_RED/GREEN/YELLOW/BLUE` on key down: look up the shortcut and run it through the same `AppNav` signal as T-160b; consume the key. Phone colour keys go through `key` and therefore the same code path. |
| Settings (file to confirm: `SettingsHub.kt` or the remote section) | Four rows "Red key", "Green key", "Yellow key", "Blue key", each a choice list. |
| New SharedPreferences key (name to agree, e.g. `colour_keys` in an existing settings file) | New key only. `Backup.kt` `NAMES` only after approval. |
| `RemoteHub.kt` / `RemoteLogic.kt` | The page reads the four labels (through the existing `state` answer extended with a new field, or a new api name: to decide) and shows them on the colour keys. |
| `app/src/test/java/com/ipvio/stream/ColourKeyLogicTest.kt` | Defaults, unknown id, round trip, all four keys. |

## Acceptance criteria

T-160a
1. `/r` shows the tabs Remote, Search, Setup. Search opens by default on the first visit; the last tab stays chosen while the page is open.
2. Search behaves exactly as today: search, the five content buttons, Continue watching, categories, favorites, Sport, TV guide, player strip and "now playing" line.
3. Setup shows today's gear view (Playlists, categories, import, favorite teams, parental control, app language) and works as today.
4. Remote tab shows the layout from the issue; dark by default, light with the phone's light theme; no emoji; touch targets at least 44 px.

T-160b
5. With the right code, the D-pad moves the focus on Home, in lists, in Settings and in the player; OK selects; Back goes back one step; holding an arrow repeats.
6. Play/Pause, CH+ and CH- act like the same keys on the real remote; Mute toggles the sound; VOL still works.
7. Live, Guide, Movies, Series open the matching area on the TV (Guide = last channel with the guide, as the sidebar entry).
8. Without the code or with a wrong code the TV does nothing (403 / 429 as for every api name). Unknown key names do nothing. More than the rate limit is dropped.
9. With the app in the background the TV does nothing and the phone shows "Nothing is playing."-style idle text (exact text to decide).

T-160c
10. Each colour key can be set in Settings; the choice survives a restart; "None" does nothing.
11. Pressing a colour key on the phone or on a remote with colour keys runs the same shortcut; the phone shows its label.

All
12. Routes `/r`, all existing api names and parameters, stored keys and backup names are unchanged. `behaviour-check.sh` passes.

## Risks

- **Security (section 6):** a found or sniffed code now allows full navigation of the app. Mitigations in this plan: rate
  limit, whitelist, injection only into the app's own window, the custom header against cross-site requests. Not in this
  plan (separate decision): longer code, growing lock, per-client lock, HTTPS.
- **Unverified:** whether every screen reacts to injected key events like to the real remote (focus restore, long press,
  screens that read `repeatCount`, `onPreviewKeyEvent` Back handlers). Device test on Fire TV and Google TV needed.
- **Unverified:** Back on Android 16+ with `targetSdk 37` (predictive back). Fallback planned, still needs a device test.
- **Unverified:** which remotes have colour keys (most Fire TV remotes have none). Without them T-160c works only from the phone.
- **Colour keys in the player:** `MainActivity.dispatchKeyEvent` runs before the player, so a shortcut also fires while
  watching. "Last channel" inside the player is private to `PlayerScreen.kt` (protected); see open question 7.
- **Visible change** for existing users of the phone page (section 6): the page gets a tab bar; the gear may move.
- `page()` grows; keep the new parts in separate private functions inside `RemoteLogic.kt`.
- New texts without translations make `pre-release-check.py` report ERRORs (section 16).
- Nothing can be built or run here (no Gradle, no SDK, no device).

## Documentation (with the implementation)

`docs/BEHAVIOUR-REGISTER.md` (one entry per subtask, next free ID at that time; B-149 is taken by PR #256), `CHANGELOG.md`,
`docs/FEATURES.md` (phone remote row), `docs/SECURITY.md` (key route, rate limit, header), `NOTICE` or README credit
for the layout idea from `lennylxx/webos-iptv-player` (no code copied: their page is TypeScript built with esbuild),
`docs/tasks/WORK_STATE.md`.

## Test steps for the maintainer (after implementation)

1. Fire TV: sidebar > phone remote, scan the QR code. The page opens on Search; search a film and start it: plays on the TV.
2. Switch to Setup: Playlists, categories, language work as before. Back returns to Search.
3. Switch to Remote: on Home press Right, Down, OK: focus moves and the item opens. Back closes it. Hold Down in a long list: it scrolls.
4. Settings on the TV via the phone D-pad: open a setting and close it with Back.
5. Start a live channel; press CH+, CH-, Play/Pause, Mute, VOL+ on the phone: same result as the real remote.
6. Press Live, Guide, Movies, Series: the matching area opens.
7. Enter a wrong code 5 times: the page shows the code prompt, the TV ignores keys for one minute.
8. Put the app in the background (Home key) and press keys on the phone: nothing happens on the TV.
9. Phone in light mode: the Remote tab is light and readable.
10. Repeat 3 to 6 on a Google TV device with Android 14 or newer (Back check).
11. T-160c: set red = Favorites in Settings, press red on the phone and, if available, on the remote.

## Test results

None. Plan only. `behaviour-check.sh` and `english-check` run on this plan commit only (see the commit report).

## Status

PLAN. Waiting for approval of T-160a and T-160b; T-160c needs a second approval after the open questions are answered.
