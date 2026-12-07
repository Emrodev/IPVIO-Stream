# T-152 – Phone page: three-tab layout (Remote, Search, Setup)

Parent: T-151. Depends on: none (can be built first, with the Remote tab keys inactive). Followed by: T-151 (key route), T-153 (colour key shortcuts).

## Goal

The phone page `/r` gets a tab bar: **Remote**, **Search**, **Setup**. Search = today's search, recently watched and favourites, unchanged. Setup = today's gear page (add and edit playlists). Remote = new layout from the approved mock (round D-pad with OK, Back, Play/Pause, four colour keys, VOL and CH columns with Mute, four quick-nav pills Live, Guide, Movies, Series). Our own look: navy, white focus, green only for small signals, pills and 22 dp panels (`docs/DESIGN.md`), follows the system theme (C18). No emojis; line icons as inline SVG.

Mock: scratchpad file `phone-remote-mock.html` (session-only; the approved design is described here).

## Changes

- `RemoteLogic.kt`: `page()` (HTML, CSS and JS in the generated string). The Remote tab buttons call the route from T-151; until T-151 lands they are visible but inactive.
- `DictPhone.kt` or the existing `RemoteLogic.tr` pairs for new labels (German key plus English; other languages stay in the translation queue).
- `app/src/test/java/com/ipvio/stream/`: pure-logic test for any helper moved out of the page string (for example the tab names list). Page HTML itself: manual test steps.
- `docs/BEHAVIOUR-REGISTER.md` (new entry, B-109 or next free), `CHANGELOG.md`, `docs/FEATURES.md`.

## Not changed

Routes `/r`, `/b/CODE` and their parameters, all existing api names, access code handling, `PhoneImport.kt` import and edit pages (only reached through the Setup tab), player, stored keys.

## Acceptance criteria

1. The page shows the three tabs; the last chosen tab is kept while the page stays open.
2. Search and Setup behave exactly as before.
3. Dark by default, light with the phone's light theme; no emoji anywhere; touch targets at least 44 px.
4. Existing player strip (pause, skip, stop, volume) still works from the Search tab.

## Risks

- `page()` is one large string; keep changes inside it and do not touch the api handling.
- Visible change for existing users of the phone page.
- Cannot be run here (no Gradle, no device).

## Documentation

`docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/FEATURES.md`.

## Test results

Not run (plan only).

## Status

Plan, needs maintainer approval before implementation.
