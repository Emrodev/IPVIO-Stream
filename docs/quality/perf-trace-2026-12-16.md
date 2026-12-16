# Device trace comparison, 16 Dec 2026 (old → new)

Source: the maintainer's Perfetto traces on the device, reported in the chat on 16 Dec 2026. Numbers copied as reported; not re-measured here.

**Unknown in this file:** the exact builds compared as "old" and "new" and the scenario definitions (S2, S4, S5, nav, idle_live) were not given with the numbers. The comparison was made after the ANR fixes (T-277 to T-283) and the later work on `claude/vesper-refactor`; which commit "new" is must be added by the maintainer.

## Results

Frames slower than 16.7 ms (one frame at 60 Hz), counted per scenario.

| Scenario | `doFrame` > 16.7 ms (old → new) | `DrawFrame` > 16.7 ms (old → new) |
|---|---|---|
| S2 | 178 → 18 (of about 470) | 61 → 161 |
| S4 | 221 → 237 | 244 → 268 |
| S5 | 27 → 25 | 52 → 51 |
| nav | 287 → 275 | 306 → 296 |
| idle_live | 0 → 1 | no frames → 3 |

## Reading (maintainer)

- **S2:** the main thread is much faster (average `doFrame` 16.6 → 9.6 ms). The render thread gets worse (`DrawFrame` > 16.7 ms: 61 → 161). Looks like the load moved from the main thread to the render thread.
- **S4 and nav:** bad in both versions, 33–38 ms per `DrawFrame`. The change did not improve them.
- **S5:** unchanged.
- **idle_live:** the old build draws almost nothing; the new one has 223 `doFrame` calls while idle. Conspicuous: something keeps requesting frames with nothing on screen changing.
- **GC:** the GC sums contain overlapping, concurrent phases and must be read with care. S2 has fewer GC runs (45 → 25).
- **Frame timeline:** the traces contain none (`actual_frame_timeline_slice` is empty). The jank numbers are therefore derived from slice durations, not from the frame timeline.

## Open questions (not analysed yet)

1. idle_live: which state or animation requests the 223 frames while idle (candidates to check, unverified: a running animation or clock, a `produceState` / `LaunchedEffect` that writes state repeatedly, the live preview).
2. S2: what moved to the render thread (`DrawFrame` 61 → 161).
3. S4 and nav: GPU-bound `DrawFrame` 33–38 ms; see the billboard work T-292 to T-297 (measurement per `bb_mask` still open).
4. Record the build heads of "old" and "new" and the scenario steps next to these numbers.
