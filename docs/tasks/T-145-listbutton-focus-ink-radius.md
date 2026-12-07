# T-145 – ListButton correction: white focus, OnAccent ink, RadiusPanel

## Goal

Findings F1 to F3 of `docs/DESIGN-CRITIQUE-2026-12-07.md`. The focused main action turns white with dark ink like every other button (it keeps the accent fill at rest); its text uses `OnAccent` for contrast on dark accents; the button uses `RadiusPanel` (22 dp) and `DS.RadiusButton` is removed. The rule "one accent-filled main action per screen" is a maintainer decision of 7 Dec 2026 (it is not a stored pick, see `docs/DESIGN-REVIEW-2026-12-07.md` C2).

## Changes

- `app/src/main/java/com/ipvio/stream/Ui.kt`: `ListButton` focus fill, ink and shape; delete `DS.RadiusButton` (definition at line 136, uses at lines 272 and 277 on `dev`).
- `app/src/main/java/com/ipvio/stream/AddPlaylistScreen.kt` (line 594 uses `DS.RadiusButton`): use the new radius.
- `docs/BEHAVIOUR-REGISTER.md`: entry for the list button focus; `CHANGELOG.md` line.

## Not changed

`docs/DESIGN.md` (maintainer only), `FocusButton`, `PillButton`, `SmallPill`, the player, stored names, UI strings.

## Acceptance criteria

1. Focused main action: white fill, dark ink, 1.04, 160 ms, no ring, no shadow.
2. Text on the accent fill at rest uses `OnAccent`; contrast checked by calculation on all four themes (IPVIO Navy, Vampire, Sunburn, Ice blue), focused and at rest.
3. No `DS.RadiusButton` left; no new raw radius or colour (`ui-check.sh` at baseline).
4. `behaviour-check.sh` reports 0 missing markers.

## Risks

- Visible change for users: needs the maintainer's approval of the plan (CLAUDE.md section 6).
- Contrast was only calculated, never seen on a device.
- Open question 1 of the review: does the Detail 'Play' pill follow the same rule?

## Documentation

`docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/TESTING.md` if a test is added.

## Test results

- Everything: not run (plan only, no code written for this task yet unless stated in Goal).

## Status

Needs maintainer approval before implementation.

planned
