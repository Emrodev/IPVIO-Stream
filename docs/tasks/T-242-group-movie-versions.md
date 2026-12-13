# T-242 Group the versions of the same movie under one card

- **Issue:** #333 "Feature requests: Recently updated TV series and grouping movie versions", request 2 (split from request 1, which is T-241).
- **Status:** PLANNED. No code change yet. Waiting for the maintainer's approval for the merge rule and for any change to the detail page (CLAUDE.md section 6).
- **Branch:** `claude/plan-333-features` (from `dev`). Planning only. No pull request.
- **Depends on:** T-227a / B-240 (merge by provider TMDB id), T-099 / B-038 (language versions), T-227f (database mode merge limit), T-227g (trusted cached ids, not built yet).
- **IDs:** T-242 is the next free ID after T-241 in this plan. Register and test IDs are not reserved yet: next free are B-259 and TESTING T82 (see T-241). Taken when implementation starts.

## 0. What the maintainer already said on the issue

On 2026-12-11 the maintainer replied on #333: the current merging of versions is "not good enough yet". Titles with different names or quality tags are not always merged. The maintainer is working on better merging of movies and series, keeps the request open for that work, and does not promise a version selection menu yet.

So this plan follows the maintainer's own direction: better merging first. The menu is a separate decision.

## 1. Goal

Several versions of the same movie (for example 4K, Dolby Vision, Full HD, HD) show as **one card** in the lists, when the app can be sure they are the same film. The detail page shows all versions and the user can pick one. The rule must not merge two different films.

## 2. Current state (read from the code)

| Item | Where | Fact |
|---|---|---|
| One card per movie with the same provider TMDB id | B-240 / T-227a, `LangVersions.kt`, `LangMergeLogic.kt` | Titles with the same provider TMDB id are one card, even with different names ("The Godfather" and "Godfather"). Versions keep their own id. |
| Titles without an id | B-240 | Keep the old rule: same name and same language stay two cards. A language version without an id still merges with its siblings that have one. |
| Quality tags in names | `TitleKeyLogic.kt`, `LangMergeLogic.kt` | **Unverified:** whether quality tags such as "4K", "FHD", "HDR", "Dolby Vision" are removed from the grouping key. The maintainer's comment says quality tags are not always merged, so they are probably not. |
| Trusted cached ids | `TitleKeyLogic.trustedCachedId` returns 0 (stub) | No id from the metadata cache is used yet (T-227g not built). |
| Detail page: sources and quality | `DetailScreen.kt` lines ~208–214: `movieAlts`, `movieQs` (quality order `QORDER`), `movieVars` (`Sources.asVariants`); line ~696: "N sources · switches automatically when one fails" | The detail page already lists the sources of a movie with their quality. |
| Play button | `DetailScreen.kt` (play action) | **Unverified:** whether Play starts the best version directly or opens a choice when several qualities exist. Must be checked on the code before the menu question is answered. |
| Database mode | T-227f: "large playlists in database mode are unchanged" | Grouping may not apply to large playlists in database mode. Size of the user's playlist unknown. |
| Stored keys | `Item.mk` (merge key) is used by history, progress, "My list" and downloads (B-240 says `Item.mk` is unchanged) | A new grouping rule must not change `mk`, or user data is lost or split. |

## 3. Options

**Option A (recommended, first step): a stricter name rule for titles without a provider id.**
- Build a separate **grouping key** for movies, not `mk`: lower-case title, remove quality and format tokens (4K, UHD, 2160p, FHD, Full HD, 1080p, HD, 720p, SD, HDR, Dolby Vision, DV, HEVC, x265, H265, and similar), remove the language prefix and brackets, keep letters and digits.
- Merge only when **both** the grouping key and the **year** are equal and both titles have a year. Titles without a year stay as they are.
- Titles with a provider id keep the id rule (B-240). The name rule applies only when the id rule does not apply.
- Sequels ("Part 2", "II", "3") and remakes with another year stay separate, because the number or the year is part of the key.
- No change to `Item.mk`. The grouping key only decides which card is shown, as in B-240.

**Option B: trust the metadata cache ids (T-227g).**
- Would merge many more titles, but the cache ids are not trusted yet (stub). A wrong id merges two films. Needs its own decision and tests. Not in this task.

**Option C: version picker on Play.**
- If Play already starts the best version, a picker changes what the user does on every movie with several versions. Visible change, design rules apply (`docs/DESIGN.md`, `/ui-system`). Approval needed. Decide after the check in section 2 and after option A is done.

**Recommended order:** check the current behaviour on the user's list (which cards are doubled and why) → option A → option C only if the maintainer asks for it.

## 4. Affected files (Option A)

| File | Reason |
|---|---|
| `app/src/main/java/com/ipvio/stream/LangMergeLogic.kt` | Add the grouping key for movies with quality tokens removed and year required (pure logic, no Android). Only where the name rule is applied. |
| `app/src/main/java/com/ipvio/stream/LangVersions.kt` | Use the grouping key where versions are collected, if the current key does not already do it. Check first (section 2). |
| `app/src/main/java/com/ipvio/stream/TitleKeyLogic.kt` | Only if the quality tokens are in the id key path (unverified). No change to the trusted cache ids (T-227g). |
| `app/src/test/java/com/ipvio/stream/LangMergeLogicTest.kt`, `TitleKeyLogicTest.kt` | New cases: 4K/FHD/HD of one film merge; same title with different years stay apart; sequels stay apart; no year stays apart; titles with a provider id follow the id rule. |
| `docs/BEHAVIOUR-REGISTER.md` | Update B-038 and B-240 wording where the rule grows; new entry (next free B-260) for quality-version grouping. |
| `docs/FEATURES.md` | Row for movie versions. |
| `docs/TESTING.md` | Test entry T83 with the JVM cases. |
| `CHANGELOG.md` | Entry under `## Unreleased`. |
| `docs/tasks/WORK_STATE.md` | Handoff. |

Option C would add `DetailScreen.kt` (play action, version list) and `DESIGN.md` checks. Not in this plan until approved.

## 5. Acceptance criteria (Option A)

1. A movie that exists as "Film (2019) 4K" and "Film (2019) HD" from the same provider, with no provider id, is **one** card in Home, Movies and search. The detail page lists both sources with their quality.
2. Two films with the same name and different years stay two cards.
3. A sequel ("Film 2" and "Film") stays two cards.
4. A movie with a provider id keeps the B-240 rule (one card by id, names may differ).
5. History, progress, "My list" and downloads keep the version the user played: each version keeps its own id (B-240). No change to `Item.mk` (`protected-check.sh` clean, JVM test for the key).
6. Titles without a year stay as they are today.
7. Database mode: unchanged or documented as a known limit (open question 2).
8. Behaviour register updated, device test steps written, entries marked **not device tested** until run.

## 6. Risks

- **Wrong merge.** Two different films with the same name and year (remakes in the same year, or a film and its TV version) would be hidden behind one card. Mitigation: year required; id rule first; list of test pairs; the maintainer checks a sample of the user's list.
- **Hidden version.** A user may want to see or choose a specific version. The detail page lists all sources (existing), so no version is lost. Check this on a device.
- **User data keyed by the card.** If history or progress is stored under the displayed card's key, a changed card could move progress to another version. Must be checked in the code before the change (open point, section 2, row "Stored keys").
- **Performance.** A new key for every movie on large lists (Fire TV Stick). Build the map once per list.
- **Database mode.** Grouping may differ between memory and database mode (T-227f). Document it.
- **Provider names.** Quality tags in other languages or unusual tags ("Ultra HD", "4 K") may not be removed. Known limit; list them in the register.

## 7. Documentation needed

- `docs/BEHAVIOUR-REGISTER.md`: new entry B-260 for quality-version grouping; B-038 and B-240 updated if their rule changes.
- `docs/FEATURES.md`: row "Movie versions".
- `docs/TESTING.md`: T83.
- `CHANGELOG.md`: English user text, no German labels (CLAUDE.md section 4). Quote English labels from `Dict*.kt` only.
- `docs/tasks/WORK_STATE.md`: handoff.
- Release notes: only at release time (CLAUDE.md section 18).

## 8. Test plan

**Checks that can run here:**
- JVM tests for `LangMergeLogic` and `TitleKeyLogic` (pure Kotlin) with kotlinc and JUnit. Report as run only when run.
- `behaviour-check.sh`, `english-check.sh`, `protected-check.sh`.

**Device steps for the maintainer (not device tested yet):**
1. Xtream playlist with a film in several qualities and no provider id (the user's case): Home, Movies and search show one card.
2. Open the card: the detail page lists all versions with their quality. Play starts the chosen source; automatic switching when a source fails still works (`DetailScreen.kt`, "N sources" line; register entry to be looked up before implementation).
3. Two films with the same name in different years: two cards.
4. Film and its sequel: two cards.
5. Watch part of a film in 4K, then open the HD version from the card: progress is per version as before (B-240 rule).
6. Database mode on: repeat steps 1 and 3 and note the result.

## 9. Open questions for the maintainer

1. **Merge rule:** is "same grouping key and same year" enough for titles without a provider id, or should the rule wait for trusted cache ids (T-227g)? Recommendation: year plus name key now, cache ids later.
2. **Database mode:** should large playlists in database mode get the same grouping (needs a database rebuild for existing users, approval), or stay as they are for now?
3. **Version picker (option C):** does the maintainer want Play to open a quality choice? This is a visible change, so it needs approval and a design pass. Recommendation: decide after option A is on a device.
4. **Sample data:** can the user send the names (not the URLs) of the duplicate films from the issue, so the rule can be tested on real names?

## 10. Decisions taken in this plan (assumptions, change if wrong)

- Option A is the plan. Options B and C are described, not chosen.
- `Item.mk` and stored data are not changed in this task.
- No version picker in this task.
- No new GitHub comment, no pull request.

## 11. Status

- Analysis: done from the code (not run on a device). Items marked **unverified** are not checked: the quality tag handling, the Play action, and the user data keys.
- Implementation: not started (approval pending).
- Test results: none. No Gradle, no device, no run.
