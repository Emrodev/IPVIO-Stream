# T-140 App-wide redesign plan (staged, approval per step)

Status: **planned, awaiting maintainer approval** (no code changed by this task)

## Goal
Make the whole app look like one app. The maintainer decides every open look point (visual drafts, as in
earlier rounds); the decisions go into `docs/DESIGN.md`. Impeccable (`.claude/skills/impeccable`, T-139) reviews and
refines a screen inside those decisions. It does not write new rules (`DESIGN.md` stays the rule source).

## Starting point (verified in the repository, 2026-12-06)
- `docs/DESIGN.md`: stage A (T-113) implemented; stages B and C merged into branch `ui/redesign` (origin), not yet in `dev`.
- `ui-check.sh`: 84 raw colours and 3 raw radii left, almost all in the player files (protected). No new entries over baseline.
- Open points (DESIGN.md §8 "Open"): Manrope font, posters without title, active tab dot, toggle and select rows,
  settings screens, dialogs, toasts, empty and error states, status colours, default background, logo, player parts,
  playlist screens. WORK_STATE also lists: loading screen counters (needs `PlaylistStore.kt` hooks), big channel numbers in simple mode.
- Open playlist branches on origin (not merged): `feat/playlist-reload-button`, `feature/T-108-playlist-database`,
  `feature/T-109-playlist-setup-choice`, `fix/playlist-cache`, `claude/trakt-on-dev`. Files they change must not be
  edited in parallel (DESIGN.md §6): check with `git diff --name-only origin/dev...origin/<branch>` before each step.

## Order of merges (proposal, maintainer decides)
1. The playlist branches go into `dev` first (they are not part of this redesign).
2. `ui/redesign` goes into `dev` as one pull request, when the maintainer says so (DESIGN.md §6).
3. Remaining redesign steps are new branches from `dev`.

## Steps

### P0 Decision sheet (maintainer, no code)
- Decide each open point from the list above, with visual drafts where it helps.
- Output: the decided rows in `docs/DESIGN.md` (status "decided"), plus a short note per row.
- Approval: maintainer (CLAUDE.md §14).

### P1 Shared building blocks (used on every screen)
- Files: `Ui.kt` (FocusButton, Field, Spinner, StatusLine), `Components.kt` (PillButton, SmallPill, Badge, PosterCard,
  LiveCard, SectionHeader), `SettingsHub.kt` (ToggleRow, SelectRow, ChoiceChip), `Dropdown.kt` (OptionPopup), `Visuals.kt` (EmptyState).
- Why first: every screen uses them; one change makes the whole app look consistent.
- Approval: required (visible change, CLAUDE.md §6).

### P2 Start, details, search, browse
- Files: `HomeScreen.kt`, `DetailScreen.kt`, `SearchScreen.kt`, `BrowseScreen.kt`, `CastUi.kt`. Partly done in stage C (T-122).
- Check the remaining open points in these screens against the decided sheet.

### P3 Settings
- File: `SettingsHub.kt` (large, 1849 lines). Findings from the critique (not yet decided): flat 20-tile grid without
  groups; tile colour depends on the tile index; gradient on every tile; small subtitle text (contrast not measured).
- Approval: required; the grouping is a visible change.

### P4 Live TV, playlists and add flows
- Files: `ViewLive.kt`, `AddPlaylistScreen.kt`, `PlaylistEditDialog.kt`, `ListImportUi.kt`, `LiveSettingsUi.kt`.
- Precondition: P0 decided and playlist branches merged (see order above). Loading counters need `PlaylistStore.kt`,
  which is also in the open database work: do it after those branches are merged.

### P5 Dialogs, toasts, empty and error states
- Files: `UpdatePrompt.kt`, `WhatsNew.kt`, `PhoneEdit.kt`, `RemoteUi.kt`, `LoadingOverlay.kt`, `DriveUi.kt`,
  `VpnSettings.kt`, `TransferUi.kt`, plus the toast and empty-state code. Partly done in stage B (T-120) and stage C (T-124 to T-125).

### P6 Logo, default background, status colours
- Files: `Brand.kt`, `Look.kt`, logo drawables (`docs/brand/make_assets.py`).
- Approval: required; logo files need an approved plan (DESIGN.md §5).

### P7 Player (last, separate plan)
- Files: `PlayerScreen.kt`, `PlayerControls.kt`, `PlayerGuide.kt`, `PlayerLive.kt`, `PlayerTheme.kt`, and related.
- Protected (CLAUDE.md §5). Own plan and own approval; not part of the first redesign release.

### P8 Refinement per screen (Impeccable)
For each screen after its step:
1. `/impeccable critique <screen>`: findings only, no changes.
2. The maintainer decides which findings to apply. Findings that conflict with `DESIGN.md` are not applied.
3. `/impeccable polish <screen>` for the remaining details, inside the decided rules.
4. Note: the detector reads web files only. For Compose, the review is manual; `audit.native` is a reference, not a tool.

## Acceptance criteria (each step)
- `ui-check.sh` exit 0, no new entries over baseline.
- `behaviour-check.sh` exit 0; behaviour register entries for touched screens checked.
- CHANGELOG line per step (user-visible text in English; German UI texts stay as keys).
- Task file per step (T-141 onward), with device test steps for the maintainer.

## Risks
- The app stays mixed until P1 and P2 are merged. Mitigation: do P1 first.
- Conflicts with the open playlist branches. Mitigation: merge them first, check the diff before each step.
- Tests cannot be run here (no Gradle, no device). Every step ends with device test steps for the maintainer.
- Impeccable's detector does not read Compose code; its review is advisory.
- `ui/redesign` is large (stages A to C); the merge into `dev` needs its own review.

## Questions for the maintainer
1. Order of P1 to P6 as above, or another order?
2. Merge the playlist branches into `dev` first (recommended), or keep them parallel?
3. Visual drafts for P0: one sheet for all open points, or one screen group at a time?

## Dependencies
T-112 and T-113 (rules, stage A); T-139 (Impeccable review tool, `.claude/skills/impeccable`); the open playlist branches.
