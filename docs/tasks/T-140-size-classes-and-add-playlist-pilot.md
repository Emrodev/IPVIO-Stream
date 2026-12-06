# T-140 – Size classes (TV, tablet, phone) and the Add Playlist screen as pilot

Status: **plan only, decisions recorded, awaiting approval to implement** (6 Dec 2026). No code changed. Not compiled, not device tested.

Source: critique of `AddPlaylistScreen.kt` (score 27/40, findings F1–F14, archive `.impeccable/critique/2026-12-06T12-31-39Z__ava-com-ipvio-stream-addplaylistscreen-kt-b9a773f1.md`) and the maintainer request to go through the whole app and adapt the phone and tablet views at the same time as the TV view.

## Goal

1. One shared **size class** for the whole app (TV, tablet, phone) as a token in `DS`, so every screen decides its layout the same way.
2. The Add Playlist screen (first screen of the app) becomes the pilot: one composition per size class, readable text, big QR on TV, touch targets of at least 48 dp on tablet and phone.
3. Afterwards: the rest of the app screen by screen, one task each (T-141 ff.), each with its own plan.

## Facts found in the code (verified by reading)

- `AddPlaylistScreen.kt` knows two classes only: `compact = widthDp < 900 || heightDp > widthDp`; everything else is drawn like a TV.
- The whole screen is drawn with `Density × 0.85` (TV) or `× 0.92` (compact). Text is `12/14/16/17 sp`, so it renders smaller than `docs/DESIGN.md` small text (15 sp) and body text (18 sp).
- On compact the phone card (QR, steps) is not drawn at all.
- `FocusButton(compact = true)` is about 36 dp high (9 dp padding, 16 sp text), below the 48 dp touch minimum.
- A tablet in landscape (width at least 900 dp) gets the TV composition.
- How the app detects TV versus tablet versus phone elsewhere (leanback feature, UI mode): **unverified**, to be read in step 1.

## Proposed steps (each step needs its own approval and test)

1. **Analyse (read only):** where the app already tells TV, tablet and phone apart (search for `screenWidthDp`, `isTv`, `UiModeManager`, `compact`); list the screens that already have a phone layout.
2. **Size class token:** `DS.SizeClass` (TV, TABLET, PHONE) from one function, pure logic in a `*Logic.kt` file with JVM tests. Touch target minimum 48 dp as `DS.TouchMin`.
3. **Add Playlist, TV:** remove the density override, text at the DESIGN.md sizes, QR at 220 dp or more, expert controls (user agent, box model, backup servers) behind one "Advanced" entry, one clear primary action.
4. **Add Playlist, tablet and phone:** tablet in two columns for touch and remote; phone in one column with Paste, File and Backup first (sending from a phone makes no sense on a phone).
5. **Behaviour register and CHANGELOG** entries, test steps for Fire TV, tablet and phone.

## Affected files (expected)

`Ui.kt` (new tokens only), new `SizeClassLogic.kt` and test, `AddPlaylistScreen.kt`. No change to `PlaylistStore`, `PhoneImport`, the phone-remote routes, stored names or the dictionaries' German keys. New UI texts go through the dictionaries in every language.

## Acceptance criteria

- On TV: no text below the DESIGN.md small size; the QR is readable from 3 m; focus order starts on the primary route; all existing ways to add a playlist still work (M3U, Xtream, Stalker, clipboard, file, backup, phone send, resume after interruption, demo mode).
- On tablet and phone: every touch target at least 48 dp; no text clipped at font scale 1.3; both orientations work.
- `ui-check.sh` stays at baseline; `behaviour-check.sh` reports 0 missing markers.

## Risks

- Visible change for every user on the first screen and on every device class (CLAUDE.md section 6).
- The phone-remote receiver (`PhoneImport`) is started from this screen; the layout change must not change when it starts or stops.
- Focus and scrolling on the D-pad cannot be checked here (no device, no emulator).
- Phone and tablet rendering is **not verifiable** from this session; only the maintainer can confirm it.
- Open decisions are listed below; nothing is implemented until they are answered.

## Decisions (maintainer, 6 Dec 2026)

1. TV direction: **phone-first in two steps** (step 1: big QR plus "Enter manually"; step 2: only the fields of the chosen mode).
2. Stays as visible as today: **Stalker and Xtream** as equal choices next to M3U. Backup restore and "Continue without playlist" were not marked, so they may move into a quiet footer line (F12) and out of the scrolling row (F11).
3. Scope: **all 14 findings** (F1–F14), split into subtasks (steps 3 and 4 above, plus the P2/P3 items as step 4b).
4. Order after the pilot: **loading screen and start**, then Home (T-141 ff.).
5. Phone and tablet are adapted in the same pass as the TV view (maintainer request, same day).

Still awaiting approval: this plan as a whole. No code is written until the maintainer says so.

## Documentation needed

`docs/BEHAVIOUR-REGISTER.md` (new entry for the Add Playlist screen per size class), `CHANGELOG.md`, `docs/DESIGN.md` (size classes; maintainer edits it), `docs/TESTING.md` (new JVM tests).

## Test results

None. Plan only.
