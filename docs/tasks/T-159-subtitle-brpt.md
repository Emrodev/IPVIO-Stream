# T-159 Subtitle search finds Brazilian Portuguese (issue #208)

**Status:** implemented, not compiled, not device tested.

**Goal:** the online subtitle search (SubDL, OpenSubtitles) also returns Brazilian Portuguese when the wanted language is Portuguese.

**Cause (verified in code):** `SubSearchLogic.langs()` uses ISO 639-1 (`pt`). `sdSearchUrl()` sent `languages=PT` only, so SubDL's `BR_PT` was never requested. `osSearchUrl()` sent `languages=pt` only; OpenSubtitles lists Brazilian Portuguese as `pt-br`.

**Approved change (maintainer, 9 Dec 2026):** SubDL `PT,BR_PT`; OpenSubtitles `pt-pt,pt-br`. Ranking by Brazil or app locale was declined and is not changed.

**Affected files:**
- `app/src/main/java/com/ipvio/stream/SubSearchLogic.kt`: new `sdLanguages()` and `osLanguages()` (no Android imports); `osSearchUrl()` and `sdSearchUrl()` use them.
- `app/src/test/java/com/ipvio/stream/SubSearchPortugueseTest.kt`: new JVM tests.
- `docs/BEHAVIOUR-REGISTER.md`: B-146.
- `CHANGELOG.md`: line under Unreleased.

**Not changed:** stored subtitle language values, SharedPreferences keys, UI strings, ranking, `sdLang()`.

**Acceptance criteria:**
- `pt` gives `PT,BR_PT` (SubDL) and `pt-pt,pt-br` (OpenSubtitles); other languages unchanged.
- Existing `SubSearchLogicTest` expectations still hold (de,en).

**Risks:**
- The live API parameter values are **unverified**; they come from the issue report.
- Portuguese results from both variants are shown under the same language label.

**Checks run:** `behaviour-check.sh` (marker check only). **Not run:** Gradle, JVM tests (no Gradle or SDK in this environment), device.

**Maintainer test steps:**
1. Settings > Audio & subtitles: subtitle language Portuguese.
2. Play "The King's Speech" (2010) and open "Search subtitles online" with your own SubDL and OpenSubtitles keys.
3. Expect Brazilian Portuguese hits next to Portuguese ones.
4. Set subtitle language to German: no Portuguese hits.

## Addendum 9 Dec 2026: audio track language (approved)

- Problem: with an empty subtitle setting and app language English, the search asked for English only. German subtitles were never requested, even for a German audio track.
- Change: `SubSearchLogic.langs()` and `query()` take the language of the playing audio track (`audioLang`, default empty). Order: subtitle setting, app language, audio track, English. `PlayerScreen.selectedAudioLang()` reads the selected audio track with `TrackLogic.guess()`.
- Files: `SubSearchLogic.kt`, `PlayerScreen.kt` (new helper and one call argument), `SubSearchAudioLangTest.kt` (new), `BEHAVIOUR-REGISTER.md` (B-147), `CHANGELOG.md`.
- Risk: more languages per search means more API calls (quota **unverified**). Audio language is unknown for live channels and some streams; then the order is as before.
- Checks: not compiled, no JVM tests run (no Gradle here). Test steps: see B-147.
