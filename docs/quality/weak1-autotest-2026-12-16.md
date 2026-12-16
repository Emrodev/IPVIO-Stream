# Automatic test on the weak1 emulator, 16 Dec 2026 (after the chain T-300 to T-307)

Source: `autotest-1.txt` (phase 1: add, reload, cancel) and `autotest-2.txt` (phase 2: restart) sent by the maintainer. Test build (`com.ipvio.stream.test`, version 1.5.7 (23)), AVD `weak1`, same Xtream playlist as T-134. Numbers copied from the reports; not re-measured. **Unknown:** the exact commit of the APK and the AVD's RAM (the script writes both into `SUMMARY.txt` / `run.log`, which were not sent). The app heap limit was 603 MB, so this AVD is weak in CPU and RAM but **not** in heap size.

## Results

| Check | Result |
|---|---|
| Phase 1 | FAIL 1 of 21: "reload: list slimmed once" (0 times) |
| Phase 2 | FAIL 2 of 5: list shown only after 300 s; guide 0 channels |
| Add (first load) | 1,503 s, 61,632 titles in memory |
| Reload | 2,799 s |
| Restart to first titles (S1) | 383.9 s; Home rows (U1) 299.5 s |

## Findings

1. **T-300 works.** The list came through the API: 297,008 entries, 75 MB of text (T-134 through `get.php`: 1.83 M entries, 563 MB). 50,953 episodes instead of 1.43 M.
2. **The garbage collector stops the load most of the time.** Reload parse: wall 2,432 s, loading thread CPU 43 s, 109 blocking collections taking 1,728 s (71 % of the wall time, about 16 s each), 3,987 MB allocated for 75 MB of text (about 53 bytes per character). Collections of 16 s point to memory pressure of the whole device (swapping) next to a heap that may grow to 603 MB; the AVD's RAM is unknown. The database write (insert 656 s, ranks 119 s, indexes 87 s) is slow for the same reason (blocking collections stop every thread).
3. **The API path does the work twice.** `XtreamApi.write` reads each JSON entry into a `Map<String, String>`, writes it as M3U text, and `M3uParser` parses that text again with its regular expressions (`CatchupLogic.mentions`, `M3uParser.clean`, `LangTagLogic.stripDashTag` in the profile). VesperTV turns the JSON straight into its objects.
4. **The app draws about 13 frames per second all the time, each over 50 ms**: during the whole load and also idle after Home (phase 2, 11:03 to 11:05). Something animates without end (spinner, shimmer or loading bar; idle_live in `perf-trace-2026-12-16.md`). On a weak CPU this takes a core away from the load.
5. **The `Frames:` lines push the load lines out of the Diagnostics log.** One line every 10 s; the log keeps 300 lines (`DiagLogic.MAX`). The reload started about 10:03, the log of phase 1 begins at 10:32: the first 28 minutes are gone. The FAIL "list slimmed once" is very likely this: the slim line of the reload start was pushed out (the cancel step at 10:51 shows the same line). Likely a test artefact, not an app bug.
6. **The test build adds its own load.** Stack sampling took 651 s of the reload ("Profile parse: taking the samples took 651.0 s"); the database read, live and search key tests (`Database live test` 75 s) run during the start. User builds have none of this; the numbers above are worse than a release build would be (by how much is unknown).
7. **Restart:** the stored list (61,633 titles, of them 56,632 live channels) was read in 166.7 s (phase 1 read the same in 24.9 s), the database check took 22.8 s, one frame took 5.4 s. Database reads of the screens waited 2 to 10 s per 500 rows behind background reads (`Speed D1`). The guide was not there within 300 s because it starts after the list.

## Proposed next tasks (not started)

| ID | Subject | Why |
|---|---|---|
| T-308 | Xtream API entries straight into items (no M3U text in between) | finding 3; the biggest lever left for allocation and parse time |
| T-309 | Fewer allocations per line in `M3uParser` (ASCII fast paths for `CatchupLogic.mentions`, `clean`, `stripDashTag`, as T-135 did) | finding 2; helps M3U lists too |
| T-310 | Find and stop the endless animation (idle and during the load) | finding 4 |
| T-311 | `Frames:` lines: at most one per minute and none while a list loads, or a separate ring for them | finding 5; makes the autotest reliable |
| T-312 | Test build: profiler and read tests off in the autotest run (or only after the load) | finding 6; honest numbers |
| T-313 | Start on weak devices: no background database reads before the stored list and Home are shown; live channels read lean | finding 7 |

Recommended order: T-311 and T-312 first (cheap; make the next measurement readable), then T-310, T-308, T-309, T-313. Before T-308: send `SUMMARY.txt` and `run.log` of this run (AVD RAM, heap limit, commit).
