# T-241 – Support for XZ compressed EPG

- **Issue:** #346 "Support for XZ compressed EPG" (reporter's example: a public IPTV list at m3upt.com/iptv; **not opened here**, unverified what exactly it serves)
- **Status:** PLAN ONLY. No code changed. Waiting for the maintainer's approval of the dependency (CLAUDE.md section 6) and of the change in the EPG core (section 5).
- **Branch:** `claude/plan-346-xz-epg` (from `dev`). No pull request.
- **IDs reserved at implementation:** register B-259, `docs/TESTING.md` T82 (next free per `WORK_STATE.md`).
- **Maintainer instruction for this plan:** no further decisions are asked; recommend the option with the smallest new dependency and document the reason (section 4).

## 1. Goal

A guide address (XMLTV) that serves an XZ compressed file (`.xml.xz`, magic bytes `FD 37 7A 58 5A 00`) loads like a plain or gzip guide today. Nothing else changes for users whose guide is plain or gzip.

## 2. Current state (read from the code)

| Item | Where | Fact |
|---|---|---|
| Download and decode | `Epg.kt`, `Xmltv.parse` (line ~379 to ~388) | One OkHttp call, `BufferedInputStream`, the first two bytes are peeked (`mark(2)`), `1f 8b` wraps the stream in `GZIPInputStream`, then `XmlPullParser` reads the stream. Streaming, no temp file, no whole-file string. |
| Anything else | not detected | An XZ file is handed to the XML parser as it is, fails, and the guide shows the "no program data received" status. |
| Other readers of guide URLs | `EpgNet.fetch` (line ~58) reads small API texts, not the guide | Not affected. |
| Memory control | `Xmltv.memGate()` (line ~340), `MAX_PER_CHANNEL`, `truncated`/`cut` | The parser already stops adding data when the heap is tight. `android:largeHeap="true"` is set in the manifest. |
| Decoders available | `java.util.zip` only has Deflate/gzip; Android has no XZ class in the framework | No XZ decoder is in the app or in any current dependency (**unverified for transitive jars**: check `./gradlew :app:dependencies` on the maintainer's side). |
| Guide cache | `EpgCacheLogic`, `ARCHITECTURE.md` line 112 | Cache decides by age, addresses and channel signature. It is keyed on the address, not on the format, so no cache change is expected (**to be confirmed when implementing**). |

## 3. Proposed change

1. **Detection** (pure Kotlin, JVM testable): new `EpgCompressionLogic.detect(head: ByteArray, n: Int)` returns `NONE`, `GZIP` or `XZ` from the first 6 bytes. Replaces the two inline byte checks in `Xmltv.parse`.
2. **Decoder branch** in `Xmltv.parse`: `mark(6)` instead of `mark(2)`; for `XZ` wrap the stream in `XZInputStream(ins, EPG_XZ_MEMORY_LIMIT_KIB)`. Same streaming path as gzip, no temp file.
3. **Memory limit:** `XZInputStream` takes a limit in KiB for the decoder (the dictionary size is read from the file header: presets 0 to 9 use 256 KiB up to 64 MiB). A file that needs more throws `MemoryLimitException` before it allocates; the existing error handling turns it into the normal "no program data" status with the reason text (see open question Q3). Proposed limit: 32 MiB (covers presets up to 8; `xz -9` with 64 MiB is refused). **Value unverified on a real Fire TV**; to be set from the measurement in the test steps.
4. **Dependency:** see section 4.
5. **Release hygiene:** if `release` minifies with R8 (`optimization { enable = true }` is set on a build type, line ~91 of `app/build.gradle.kts`), check that the xz classes survive; the library has no reflection, so no rule is expected (**unverified**).

Not touched: guide parsing, matching, `EpgCacheLogic`, SharedPreferences, stored file names, backup keys, UI strings (unless Q3 says otherwise), phone-remote routes, `PlayerScreen.kt`.

## 4. Dependency options

| Option | New dependency | Size (approx.) | Security | Maintenance | Verdict |
|---|---|---|---|---|---|
| A. `org.tukaani:xz` (XZ for Java) | one jar, no transitive dependencies | about 150 to 170 KB jar (**unverified**) | Reference implementation by the XZ format authors; pure Java (not the unrelated 2024 `xz-utils` C backdoor); memory limit is built in; public domain / 0BSD-style licence, compatible with GPL-3.0 (**licence text to be re-checked at the chosen version**) | Active, small API that has been stable for years; last version known to me is 1.10 (**unverified, check Maven Central and use the newest stable at least two weeks old**) | **Recommended** |
| B. Apache Commons Compress | larger jar, and its XZ support still needs option A as an optional dependency | several hundred KB | Fine, but more code surface (zip, tar, ...) than needed | Active | Rejected: contains A and more |
| C. Java standard / Android framework | none | 0 | n/a | n/a | **Impossible**: neither has an XZ decoder |
| D. Own decoder (LZMA2 + XZ container, CRC) | none | about 1,000 lines of new code | Highest risk: parsing untrusted input (guide servers), easy to get memory or loop limits wrong; CLAUDE.md principle 4 forbids inventing infrastructure | We would own every bug | Rejected |
| E. Server-side: ask for gzip instead | none | 0 | n/a | n/a | Not under our control; provider choice |
| F. Native `liblzma` (NDK) | native lib | MB range, per-ABI | C code, build changes (section 6 Gradle) | Heavy | Rejected |

**Recommendation: option A.** It is the smallest real dependency (one pure-Java jar, nothing transitive) and the only option that adds no hand-written parser for untrusted input. Option D is the only one with "zero" new dependency, but it trades a small, audited dependency for new untrusted-input code in a protected area. Pin an exact version in `app/build.gradle.kts` (the file declares versions inline), and run OSV-Scanner on the chosen version (section 11).

## 5. Affected files and reason

| File | Reason |
|---|---|
| `app/build.gradle.kts` | one `implementation("org.tukaani:xz:<version>")` line; versions are inline in this project |
| `app/src/main/java/com/ipvio/stream/Epg.kt` | `Xmltv.parse`: use the detection and add the XZ branch (protected EPG core, section 5) |
| `app/src/main/java/com/ipvio/stream/EpgCompressionLogic.kt` (new, no Android imports) | format detection, memory limit constant; testable on the JVM (section 17) |
| `app/src/test/java/com/ipvio/stream/EpgCompressionLogicTest.kt` (new) | tests, see acceptance criteria |
| `docs/BEHAVIOUR-REGISTER.md` | new entry B-259 with code markers and device steps (section 7a) |
| `docs/TESTING.md` | new row T82 |
| `docs/ARCHITECTURE.md`, `docs/FEATURES.md` | guide line: "plain, gzip or XZ"; TODO on the EPG source stays |
| `docs/SECURITY.md` | one line: new dependency, memory limit, untrusted input |
| `CHANGELOG.md` | entry under Unreleased |
| `docs/tasks/WORK_STATE.md`, this file | handoff |
| `docs/release-notes/` | only when a release is prepared (section 18) |

## 6. Acceptance criteria

1. A guide address that serves `.xml.xz` loads: channels get their programmes, same as the plain file with the same content.
2. Plain XML and gzip guides load exactly as before (regression: both tests stay green).
3. Detection test: `FD 37 7A 58 5A 00` gives `XZ`, `1F 8B` gives `GZIP`, `<?xml` and short or empty input give `NONE` without an exception.
4. Decode test: a small XZ fixture (made with the `xz` tool, kept as a byte array or generated in the test) decodes to the expected XMLTV text.
5. Memory test: a fixture created with `xz -9` (64 MiB dictionary in the header) is refused with `MemoryLimitException` and does not allocate the dictionary.
6. A truncated or corrupt XZ file ends with the normal "no program data" status, no crash, no endless loop, and the previous cached guide stays.
7. The app starts and plays as before with the release build (R8 check, section 3 point 5).
8. `behaviour-check.sh` 0 missing; english-check, protected-check clean (the change to `Epg.kt` is expected and approved here).

Tests that can run here: pure-Kotlin tests with kotlinc and JUnit plus the xz jar from Maven Central (as done for earlier tasks). Not runnable here: Gradle, device. Never reported as passed unless run.

## 7. Risks

- **Memory with big files (main risk).** The XML is parsed as a stream, so the compressed size is not the issue. Cost is: (a) the XZ dictionary, up to 64 MiB for `xz -9`, held for the whole download; (b) a decompressed guide can be 10 to 20 times the compressed size, so more programme data than before can arrive; the existing gate (`memGate`, `MAX_PER_CHANNEL`, `cut`) already limits what is kept, but this was tuned for gzip sizes (**unverified**). Mitigation: the decoder memory limit (32 MiB proposal), the existing gate, `largeHeap`. To measure on a real Fire TV (low RAM): heap peak and load time with the reporter's file.
- **Speed.** Pure-Java XZ decoding is slower than gzip; on a weak TV CPU the load of a large guide may take noticeably longer (**not measured**). The load is a background job (`BgWork.io`), so the UI is not blocked, but the "loading" state lasts longer.
- **Untrusted input.** The guide URL is user-entered or from the playlist; a hostile server can send a decompression bomb. The memory limit covers the dictionary, not the output size. The output is consumed by the streaming parser and capped by the existing programme limits, but there is no cap on total decoded bytes (**unverified; consider a decoded-bytes cap as a hardening step, see Q4**).
- **New dependency** in a GPL-3.0 app: licence compatibility to be confirmed at the chosen version; OSV-Scanner run needed.
- **Protected area:** `Epg.kt` is IPVIO EPG core. The change is one branch in one function and does not touch the match or cache logic.
- **Binary size:** a small increase (jar size above, before R8).

## 8. Documentation needed

CHANGELOG entry (English, no German UI text); register B-259 with device steps; TESTING T82; ARCHITECTURE and FEATURES wording; SECURITY line; release notes when released (say honestly: very large XZ guides may load slowly or be refused on low-memory devices).

## 9. Open questions

- **Q1** Approval of the new dependency `org.tukaani:xz` (section 4) and of the `Epg.kt` change. (Maintainer already asked for the smallest dependency; this is that option.)
- **Q2** What does the reporter's list really serve (`.xml.xz` URL, content type, compressed and decoded size, dictionary preset)? The page was not opened in this plan. A sample would set the memory limit with data instead of a guess.
- **Q3** Error text on a refused or corrupt XZ file: reuse the existing guide status with the reason text, or add a new message? A new UI string needs all languages (pre-release check); the plan assumes reuse.
- **Q4** Add a cap on decoded bytes as hardening (not needed for the issue itself)? Plan default: no, unless the maintainer wants it.
- **Q5** Do other places accept a guide URL by file extension (the custom address field `Xmltv.setCustom`, the phone-remote import of the address)? Not checked; if any rejects `.xz` the check must change too.
- **Q6** Final version of the library and its licence text at that version (Maven Central was not queried in this plan).

## 10. Dependencies between tasks

None open. Related: T-237 (guide channel matching) works on the same file family but not on the same function.

## 11. Implementation order (after approval)

1. Add dependency, `EpgCompressionLogic` and its tests; run them with kotlinc and JUnit.
2. Add the branch in `Xmltv.parse`.
3. Docs, register, CHANGELOG.
4. Maintainer builds and tests on a Fire TV: reporter's list, a plain list, a gzip list, a 64 MiB dictionary file.
