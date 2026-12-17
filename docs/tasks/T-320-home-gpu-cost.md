# T-320 - GPU cost at the top of Home

**Status:** T-320a done in code (17 Dec 2026), **not device tested, the PowerShell script not run**. T-320b (the fix, chosen from the numbers) is not started. Follows `docs/quality/fire-tv-t318-compare-2026-12-17.md` (moving with the arrow keys on Home: frame time p95 73-89 ms, GPU p95 about 70 ms, main thread p95 8-20 ms; with the key test staying in the rows the settled GPU p95 was 19.5 ms, with a return to the top of Home every 15 s it was 67-68 ms). The cause at the top of Home is a suspicion, **not proven**.

## T-320a - test-build switches and a sweep script (the app for users does not change)

### Goal
Find out which drawing step at the top of Home (and while scrolling between the Hero and the rows) costs the GPU time. Test builds get switches for every step (new bits of `bb_mask`), the device script measures every mask with the same key pattern in one run.

### Files
- `BillboardPerfLogic.kt`: new bits above 128, `DIAGNOSIS`, `CANDIDATES`, `sweepMasks()`, `describe()` names. Existing bits and meanings unchanged.
- `BillboardPerf.kt`: `set` also logs `BBMASK <n>` to logcat (tag `IPVIO-AUTO`), so the script can check that the mask arrived (test builds only: `set` is not reached otherwise).
- `HeroBaked.kt`, `HomeScreen.kt`, `Look.kt`, `Billboard.kt`, `MainActivity.kt`: one `BbSwitch.off(...)` test at each step below. With mask 0 every line behaves as before.
- `HeroSlideLogic.kt`: `pausedByKeys` (pure rule for the bit HERO_CALM_KEYS).
- `BillboardPerfLogicTest.kt`, `HeroSlideLogicTest.kt`: JVM tests.
- `tools/device-test/t320-gpu-sweep.ps1` and `.cmd` (new). Register B-335, `docs/TESTING.md` T162, CHANGELOG line.

### Drawing steps that can cost GPU time (code as of this change; line numbers move)
Top of Home (tab 0, list item `hero`):
1. **Hero picture**: `HeroBakedPicture` (`HeroBaked.kt`) draws one opaque baked bitmap (the Hero's size, full width, gradients inside) with `drawImage`, `FilterQuality.Low`, in a `drawBehind`. At 1080p about 1920 x 750 pixels of fill rate per frame, and it is redrawn on every scroll frame (the parallax offset is read in the draw step). Switches: `NO_HERO_PIC` (off), `HERO_LOW_RES` (candidate, bake at half width and height, scaled up when drawn).
2. **Slide change (cross-fade)**: `BakedDeck.show` draws two full pictures with alpha for `HeroSlideLogic.fadeMs` (300 ms on memory tier 2 with motion on, else a cut). The slideshow runs while keys are pressed (any key restarts it, `HeroSlideLogic.running`). Switches: `HERO_CUT` (candidate, always a cut), `HERO_CALM_KEYS` (candidate, no change within 5 s of a key).
3. **Parallax**: `HomeFrameLogic.parallaxPx` pushes the picture down by 40 % of the scroll and fills the freed strip with the background (`HeroBaked.kt`, `translate` plus `drawRect`). Switch: `NO_PARALLAX` (candidate).
4. **Hero layer**: `graphicsLayer { alpha = ... }` on the whole Hero box (`Hero` in `HomeScreen.kt`) for the trailer hole, plus `clipToBounds`. The alpha is 1 almost always. Switch: `NO_HERO_LAYER` (candidate, the layer exists only while a trailer hole is set).
5. **Hero text and buttons**: `Crossfade(tween(0))` with kicker, title (80 sp, extra bold), meta line, up to 3 lines of description, then two `HeroButton`s with focus scale, clip, background and border, and the slide dots. Text is cheap to draw but is redrawn when the Hero scrolls. Switch: `NO_HERO_TEXT` (off; the buttons stay because `ContentFocus.req` and `HeroFocus.second` need them).
6. **List layer**: the Home `LazyColumn` has `graphicsLayer { alpha = 1f - calmA() }` (calm trailer fade). With alpha 1 no offscreen buffer is needed, but the whole list is one render node that has to be re-recorded. Switch: `NO_LIST_LAYER` (off; the calm fade of the list is gone).
7. **List clip**: `drawWithContent` with `clipRect(top = ...)` while the billboard of a focused row shows (`HomeScreen.kt`, the list). Switch: `NO_LIST_CLIP` (off).
8. **Billboard of a focused row** (`BillboardLayer`, shown when a row is focused, fade 520 ms): the full-screen baked backdrop (`BillboardBackdrop`, already reduced by T-292 to T-297; own bits exist) and the info text (`BillboardInfo`: `graphicsLayer` alpha group while fading, `Crossfade` 450 ms between titles). Switches: `NO_BB_BACKDROP`, `NO_BB_INFO` (off).
Scroll between Hero and rows:
9. **Scroll animation of the focus steps**: `PivotSpec` (Home rows, `Billboard.kt`) and `SmoothSpec` (`MainActivity.kt`) animate each focus step (260 ms `FastOutSlowIn`); the Hero is taller than 45 % of the screen, so the move between the Hero and the first row scrolls a large area for about 15 frames. Switch: `SCROLL_CUT` (candidate, `snap()`, no animation).
10. **Focus scale of cards and buttons**: `focusZoom` (`FocusZoom.kt`, scale in the draw step of an own layer) for posters (`Components.kt`), wide cards (`WideCard`), live cards, buttons; `focusScale` caps at 1.04 and 0 with motion off. A scaled layer with a rounded clip and a bitmap needs a clip mask per frame. Switches: `NO_CARD_ZOOM` (off, every element), `NO_WIDE_ZOOM` (candidate, wide cards only).
Already covered by older bits (not repeated): baked billboard (NO_BAKE), cheap fade, covered backgrounds, own layer, Hero bake, hardware bitmaps, card underlay.

Unverified: whether Compose re-records the list's display list on every scroll frame (items placed with `placeWithLayer` or not) and whether the rounded-clip scaled layers cost more than the Hero picture. The numbers decide.

### Bits (all in `bb_mask`, test builds only: debug and bench, `TestBuildLogic.allowed`)
| Bit | Value | Kind | Effect |
|---|---|---|---|
| NO_HERO_PIC | 256 | off | Hero draws only the background |
| NO_HERO_TEXT | 512 | off | no Hero title, meta, description (buttons stay) |
| NO_CARD_ZOOM | 1024 | off | no focus scale on any card or button |
| NO_LIST_LAYER | 2048 | off | no `graphicsLayer` on the Home list |
| NO_LIST_CLIP | 4096 | off | no clip below the billboard edge |
| NO_BB_INFO | 8192 | off | no billboard info text |
| NO_BB_BACKDROP | 16384 | off | no billboard picture |
| HERO_LOW_RES | 32768 | candidate | Hero baked at half width and height |
| HERO_CUT | 65536 | candidate | Hero cut at a slide change |
| HERO_CALM_KEYS | 131072 | candidate | no slide change within 5 s of a key |
| NO_WIDE_ZOOM | 262144 | candidate | wide cards without focus scale |
| NO_PARALLAX | 524288 | candidate | Hero does not move with the scroll |
| NO_HERO_LAYER | 1048576 | candidate | Hero layer only with a trailer hole |
| SCROLL_CUT | 2097152 | candidate | focus scroll without animation |
`CANDIDATES` = 4161536 (the seven candidates together). Sweep list: 0, each bit alone, 4161536 (16 masks).

### Decisions (with reasons)
1. **Switches read at the draw or composition step with `BbSwitch.off`** (the mask is a Compose state), like the existing bits, so a mask change recomposes only where it is read. No new storage; release builds keep mask 0.
2. **NO_HERO_TEXT keeps the buttons.** Removing them would leave `ContentFocus.req` without a target, and `requestFocus()` on a detached requester throws; a crash would waste a sweep run.
3. **NO_CARD_ZOOM is in the shared `focusScale` function** (one line) instead of every card, so it covers all elements; test builds only, the diagnosis may look flat.
4. **HERO_LOW_RES changes the bake size and so the cache key** (`heroKey` holds the size), so the two never mix. Not a quality decision: T-320b decides from the numbers.
5. **`BBMASK <n>` line in logcat:** the mask was only in the in-app Diagnostics log; the script needs a way to see that the intent extra reached the app. Mask 0 is the start value and gives no line.
6. **Sweep script copies the pure parsing functions of `weak1-autotest.ps1`** (that script runs its main part when loaded; dot-sourcing is not possible).
7. **A plain hashtable for the mask names**, an ordered dictionary takes an int as a position.
8. **Key patterns:** top = Down and Up alternately (Hero buttons and the first row), back to Home every 15 s; rows = two Down presses to reach the rows, then six Right, six Left. 400 ms per key, 30 s each, as the earlier key tests. The test build with `autotest_home` before each part, gfxinfo reset after the positioning.

### Acceptance
- JVM: `BillboardPerfLogicTest` (existing tests kept, the one that cut 256 changed to the first number above all bits) and `HeroSlideLogicTest` pass.
- Mask 0 behaves as before (checked by reading: every new line is `BbSwitch.off(bit)`-guarded or `... && !off`).
- Maintainer: `tools\device-test\t320-gpu-sweep.cmd -Run <CI run>` gives `SUMMARY-gpu.txt` with 16 masks x 2 parts and a screenshot per row; every non-zero mask is reported by the app (no WARN).

### Risks
- Compile errors in the app code are possible until CI has run (no Gradle here).
- The PowerShell script was not run on Windows; the first run may need small fixes (see the checks below).
- `snap()` for `scrollAnimationSpec` (SCROLL_CUT): the type of the property is `AnimationSpec<Float>`; checked by CI only.
- A slow sweep: 16 masks, about 45 minutes; the playlist add (about 5 minutes) can be skipped with `-SkipAdd` when the test app of the run already holds the playlist.
- No change to `.github/workflows`, signing, versions, dependencies, stored keys, files or formats.

### Test results
- JVM (kotlinc 2.0.21 + JUnit 4.13.2, not Gradle): `BillboardPerfLogicTest` + `HeroSlideLogicTest` 21/21.
- See `WORK_STATE.md` (41) for the CI run and the script checks.

## T-320b - the fix (not started)
After the sweep: make the step(s) that cost the GPU time cheaper for everyone (within the T-318 approval: Home Hero and billboard may change visibly for performance), remove or keep the switches, register the new behaviour.
