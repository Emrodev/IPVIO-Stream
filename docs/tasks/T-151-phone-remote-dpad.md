# T-151 Phone remote: D-pad tab and tab layout (idea from webos-iptv-player)

Status: **PLAN (updated after the maintainer's screenshot and design review), waiting for approval** (CLAUDE.md sections 5 and 6: phone-remote routes are protected, phone-to-TV control).

## Subtasks

- **T-152** three-tab layout of the phone page (first, can ship with inactive keys).
- **T-151** (this file) key route and TV-side key injection for the D-pad.
- **T-153** colour keys as configurable shortcuts (after T-152).

Order: T-152, then T-151, then T-153.

## Goal

The phone page (`/r`) gets the three-tab layout of the reference project: **Remote** (D-pad, like the Fire TV app), **Search** (what we have today) and **Setup** (the existing gear page). Today the page has search plus player controls (skip, pause, stop, volume) but no way to move around the TV screens.

## Reference (verified by reading the code)

- Repo: `lennylxx/webos-iptv-player`, licence **Apache-2.0**. Apache-2.0 code may go into a GPL-3.0 project. Copied code needs its copyright and licence notice kept.
- Phone page: `bundled-service/src/phone-page/` (`index.html`, `remote.ts`, `remote.css`). Tabs `remote | search | setup`; Remote tab = now-playing card, quick-nav (Live, Guide, Movies, Series), D-pad with OK, Back and Play/Pause, colour keys, channel and volume keys, audio and subtitle track pills.
- Key press = one command per press; Up, Down, Left, Right and channel keys repeat while held (450 ms delay, then every 160 ms); the TV decides what the key does.
- Their page is TypeScript built with esbuild. We have no web build. Copy the **design and behaviour**, not the files.

## Plan

1. **Page (`RemoteLogic.kt`, `page()`)**: add a tab bar (Remote, Search, Setup) above the current page. Search tab = today's content, unchanged. Remote tab = new D-pad block (HTML/CSS/JS inside the existing generated page; follows the system theme like C18). The player strip (`#ctl`) stays on the Search tab and moves into the Remote tab as "now playing" buttons.
2. **Route (`RemoteHub.kt`)**: one new api name `key` (`/api/key?k=up|down|left|right|select|back|...`). Existing routes `/r`, `/b/CODE` and all existing api names stay unchanged. Input is checked against a fixed list; anything else is ignored.
3. **TV side**: inject the key into the app's own window with `activity.dispatchKeyEvent(KeyEvent(...))` on the main thread (`onMain`). Works only inside IPVIO Stream, needs no extra permission. **Unverified:** whether every screen reacts to injected events like to the real remote (Compose focus should; the player screen is protected and is not touched, it only receives the same events).
4. **Pure logic (`RemoteLogic.kt`)**: key name to Android key code mapping, so a JVM test can cover it (`RemoteKeysTest`).
5. **Texts**: German key plus English as everywhere in `RemoteLogic.tr`. New labels need the other languages in the dictionaries (see translation queue).
6. **Docs**: `docs/BEHAVIOUR-REGISTER.md` (new entry), `CHANGELOG.md`, `docs/FEATURES.md`, licence notice for the copied design ideas (`docs/SECURITY.md` note: keys only on the local network, same access code as now).

## Affected files

`RemoteLogic.kt`, `RemoteHub.kt`, `MainActivity.kt` (hand over the activity for `dispatchKeyEvent`; **unverified** how the current `RemoteHub` reaches it), new `app/src/test/.../RemoteKeysTest.kt`, docs above.

## Acceptance criteria

- Phone shows three tabs; Search and Setup behave as before.
- D-pad moves focus on the TV in Home, lists and settings; OK selects; Back goes back; holding an arrow repeats.
- Keys work only with the valid access code, like the other api calls.
- Existing routes and the backup-protected names are unchanged.

## Risks

- Phone-to-TV control is a security-relevant surface (section 6): any device on the LAN with the code can press keys. Same trust level as the existing `stop`/`play` commands, but now with full navigation. Rate limit of the key route to decide.
- Large HTML string in `RemoteLogic.kt` grows; keep it readable.
- Not testable here (no Gradle, no device).

## Decisions so far (maintainer)

- Screenshot received: three tabs (Remote, Search, Setup). Remote tab = now-playing card, quick-nav (Live, Guide, Movies, Series), round D-pad with OK, Back, Play/Pause, four colour keys, VOL and CH columns with Mute.
- **Look:** our own. Same structure, but dark with IPVIO green, following `docs/DESIGN.md` and the system theme (C18). No copy of the reference colours.
- **Scope of step 1:** copy the layout only. Design-review findings F1 (one primary accent), F3 (colour key labels) and F4 (connection state) are **not** part of step 1.
- **Not copied:** the AI chat in the Search tab (needs an external AI server). Our current search, recently watched and favourites stay.
- Audio and subtitle pills and the now-playing card wait until we know what the protected player can report (unverified).
- Still open: approval of this plan to start implementation.

## Open questions for the maintainer

1. Screenshot: none arrived in the chat. Please send it, so the layout matches your idea.
2. Scope: D-pad + tabs only (recommended), or also colour keys, channel up/down, track pills and quick-nav (Live, Guide, Movies, Series) in the first step?
3. Dialog or page text in German or English only for now, other languages later (as in the open translation queue)?

## Test results

None yet.
