# T-138 Player look: design tokens (step 1 done, rest needs decisions)

Status: step 1 implemented on `integration/1.6` (5 Dec 2026), not built, not device tested. Remaining values need the maintainer's decisions (below).
Scope: player UI only (`Player*.kt`). Player logic, playback, EPG and IPTV core are not touched (CLAUDE.md section 5).

## Step 1 (done): exact matches only
Raw colours that are identical to an existing token (same ARGB value), so nothing looks different:
| Value | Token | Uses |
|---|---|---|
| `0x14FFFFFF` | `DS.Overlay1` | 1 (`PlayerLive.kt`) |
| `0x33FFFFFF` | `DS.Overlay3` | 2 (`PlayerLive.kt`) |
| `0x40FFFFFF` | `DS.GlassLine` | 2 (`PlayerControls.kt`, `PlayerGuide.kt`) |
Checks: `ui-check.sh` baseline lowered (player files now 86 colours / 14 radii in total, down from 91). Not compiled here.

## Step 2 (open, needs decisions): the rest
About 80 raw colours and 14 raw radii remain in the player. They are translucent overlays on video (`0x0F`, `0x1F`, `0x24`, `0x29`, `0x2E`, `0x59`, `0x8C`, `0xB3`, `0xCC` … white or black) and a few fixed colours (`PlayerTheme.kt`: `Live`, `Ink`, `T2`; block colours in `PlayerGuide.kt`). None of them equals a token, so replacing them changes how the player looks. Each group needs a choice:

1. **Focus colour:** `PlayerControls.kt` (line ~128) draws a focused button with an accent border (`Accent1`). The design rules say focus is white (DESIGN.md section 1 and 3). Change to white, or keep the accent for the player only?
2. **Translucent overlays:** map to `DS.Overlay1..4` (14, 22, 33, 40 % white) or keep the exact percentages? Mapping changes the look slightly (for example 0x24 is 14 %, 0x29 is 16 %).
3. **Live red** (`PlayerLive.kt`, `0xFFE5484D`, `PlayerTheme.Live` `0xFFFF3B5C`): `DS.Error` (`0xFFFF4D4F`) or keep? The two reds differ.
4. **Radii:** `RoundedCornerShape(50)` and `RoundedCornerShape(10.dp)` / `(6.dp)` → `DS.RadiusPillPercent`, `DS.RadiusS`, `DS.RadiusBadge`? A pill `50` is a percentage shape in the design tokens, so the shape is the same for square boxes only.
5. **Guide blocks** (`PlayerGuide.kt`, `BlockBase`, `BlockPast`, `BlockLine`): keep as their own palette, or move to tokens?

## Test steps (maintainer, after the decisions)
1. Play a live channel: controls, focus ring, progress bar and the red LIVE badge look as before (or as decided).
2. Open the guide (EPG) during playback: blocks and focus look as before (or as decided).
3. Pause and resume: the overlay buttons keep their focus colour.
