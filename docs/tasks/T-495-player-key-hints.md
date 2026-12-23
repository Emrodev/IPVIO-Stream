# T-495 Player: key hints in the bottom corner

Feedback round 3, H6.

- Goal: the key hints of the player stand at the bottom left instead of centred under the keys.
- Affected files: `PlayerScreen.kt` (layout of the bar only), `PlayerControls.kt` (`PKeyHints`), `PlayerMenuLogic.kt`, `PlayerTheme.kt`, `PlayerLive.kt` (recent channel chip), `PlayerFilmKeysTest.kt`, docs.
- Acceptance: one solid plate in the bottom start corner for films, series and Live TV; keys keep place and size; nothing overlaps; mirrored in right-to-left languages; no remote hints on touch; playback, keys and focus paths unchanged.
- Decisions: film hints only while the timeline has the cursor (as before), one line per part. The line that repeated the name of a focused recent channel is gone; the focused chip is wider instead (240 to 420 dp).
- Risks: with text at 130 % the film plate ends just below the position time (checked with Ukrainian, the longest translation).
- Documentation: register B-690 (B-520 adjusted), CHANGELOG, DESIGN.md.
- Test results: see the last section.
- Status: done in code, not device tested.
