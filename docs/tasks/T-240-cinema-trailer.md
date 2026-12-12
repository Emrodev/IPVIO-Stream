# T-240 – Cinema view: trailer (GitHub issue #336)

**Status:** PLAN ONLY. No code changed. Waiting for maintainer approval (CLAUDE.md section 6: visible change for existing users) and for the answers in "Open questions".

**Source:** GitHub issue #336, "Cinema view has no trailer" (open, no labels). The issue text refers to `docs/tasks/ISSUE-DRAFTS-2026-12-11.md`, item 2. **Unverified:** that file is not in the repository on `origin/dev` (1ff60c7), so the original report could not be read.

**Dependencies:** none on open tasks. The cinema view code (`CinemaView`, `DetailScreen` embedded) was changed by T-225 to T-231, all already in `dev`. WORK_STATE records "trailer in the cinema view is a separate task". This is that task.

**Analysis basis:** code read on `origin/dev` 1ff60c7. Device behaviour was not checked (no Android SDK here).

---

## 1. Goal

The cinema view should play the trailer of the selected title, or the maintainer decides it should not (the issue's open decision). The plan below assumes the trailer is wanted and gives the smallest change that matches the existing detail-page behaviour.

## 2. Analysis (verified in code)

| # | Finding | Where |
|---|---|---|
| A1 | The cinema view is `CinemaView`. Below the title row it shows `DetailScreen(embedded = true, showActions = open, ...)`. `open` is false in the info-only preview and true after Down or OK. | `BrowseScreen.kt:821`, call at `BrowseScreen.kt:866` |
| A2 | The automatic trailer requires `trailerOk = !embedded && showActions && kind != LIVE && !DemoMode.active && General.trailerPreview && validKey(trailerKey)`. `!embedded` blocks the trailer in the cinema view in both states. `showActions` blocks it in the info-only preview. | `DetailScreen.kt:473` |
| A3 | The trailer plays through `TrailerPreview`. It starts after `TrailerLogic.PREVIEW_DELAY_MS` = 2000 ms and only while `active` (TV: header buttons focused; touch: header on screen). | `TrailerPreview.kt:82`, `TrailerLogic.kt:42`, `DetailScreen.kt:487-489` |
| A4 | Touch: `DetailTouchLogic.autoTrailer(touch) = !touch`. No automatic trailer on phone and tablet (decision D6). | `DetailTouchLogic.kt:12`, `docs/tasks/T-224g-detail.md` |
| A5 | The manual "Trailer" button sits inside `if (showActions) { ... }` (lines 562 to 680). It is therefore shown once the cinema detail is open, also embedded. It opens the in-app dialog or YouTube. **Read from code only; not seen on a device.** | `DetailScreen.kt:562-680`, `openTrailer` at `DetailScreen.kt:54` |
| A6 | `Billboard.kt` is not on this path. `BillboardBackdrop` is called only from `HomeScreen.kt:1356` and `SearchScreen.kt:327`. Its `cinema` parameter is never passed as `true` in `app/src`. The issue's pointer to `Billboard.kt` therefore does not describe the cinema view's detail. |`Billboard.kt:110`, grep of `app/src` |
| A7 | The picture under the trailer steps aside only when `!embedded`. Removing the `!embedded` gate alone would draw the video over the still picture: the trailer hole is cut only from the background colour, not from the picture. **Visual result unverified.** | `DetailScreen.kt:484`, `TrailerPreview.kt:55-66` |
| A8 | `TrailerHole.rect` is one global value. The home trailer (`Billboard.kt`) and a cinema trailer must not set it at the same time. Not checked whether both can be on screen. | `TrailerPreview.kt:54-56` |
| A9 | Metadata (`trailerKey`, `trailerLang`) loads for embedded details too (`MetaRepo.extended`, `needAge` only differs). It needs a TMDB key, as on the detail page. | `DetailScreen.kt:164-170`, `Meta.kt:508` |
| A10 | The setting is `General.trailerPreview` (default `true`). Its UI label is "Trailer automatisch abspielen" with German help text in `SettingsHub.kt:717`. Changing that text is a protected UI area (CLAUDE.md section 5). | `General.kt:33-34`, `SettingsHub.kt:717` |
| A11 | Existing JVM tests: `TrailerLogicTest.kt`, `DetailTouchLogicTest.kt`, `BillboardLogicTest.kt`. No test covers the embedded gate. | `app/src/test/java/com/ipvio/stream/` |

**Not verified:** how the cinema view behaves on a real TV or Fire TV; focus after the trailer starts; memory and CPU cost of a second WebView while the row scrolls; whether the "Weak device" setting turns trailers off in the cinema view.

## 3. Options (recommendation: A)

| Option | What the user sees | Pros | Cons |
|---|---|---|---|
| **A (recommended)** | Trailer plays after 2 s only when the cinema detail is open (Down or OK), behind the header, like the detail page. The info-only preview stays still. | Smallest change. Matches the detail page. No autoplay while paging through the row. | The issue's wording ("wait or move the cursor") is not met. |
| B | Trailer plays after 2 s in the info-only preview too. | Matches the issue's wording. | Autoplay while paging; the preview has no buttons, so "Stop trailer" needs a new way to stop; more focus and WebView load. Largest change. |

## 4. Files (planned, not changed)

| File | Planned change | Reason |
|---|---|---|
| `DetailScreen.kt` | Change `trailerOk` (line 473) so the embedded case is allowed for option A; keep the `showActions` gate for option A. Make the picture step aside for embedded trailers (line 484). | The `!embedded` gate is the cause (A2). The picture hole is needed so the video is seen (A7). |
| `DetailTouchLogic.kt` | Add a pure function for the trailer gate (inputs: `embedded`, `showActions`, `touch`, `trailerKey`, setting). | CLAUDE.md section 17: logic without Android imports, so JVM tests can cover it. Extending the existing file avoids a new file. |
| `DetailTouchLogicTest.kt` | New cases for the gate: detail page unchanged, cinema open allowed, cinema info-only not allowed (option A), touch never automatic, no key, setting off. | Section 17: every behaviour change has a test. |
| `BrowseScreen.kt` | Expected **no change** for option A. For option B only: a parameter to stop the trailer and the call at line 866. | Only needed if the view must pass new state. |
| `TrailerPreview.kt` | Expected **no change**. Check whether the hole and size fit the embedded layout (`DetailScreen.kt:498`). | Only if A7 or the size needs a parameter. |
| `docs/BEHAVIOUR-REGISTER.md` | New entry **B-258** (expected behaviour, code marker, device test steps, marked **not device tested**). | Section 7a: every changed behaviour gets an entry. |
| `docs/TESTING.md` | New row **T81**. | Test list. |
| `CHANGELOG.md` | Entry under `## Unreleased`, in English. | Section 13. |
| `docs/tasks/WORK_STATE.md` | Handoff entry on implementation. | Section 8. |
| `docs/FEATURES.md` | Update only if it describes the cinema view trailer. **Unverified** whether it does. | Keep docs in line with code. |

**Not touched:** `PlayerScreen.kt` and the IPTV core (protected, section 5); `Billboard.kt` (not on the path, A6); `SettingsHub.kt` strings (unless the maintainer wants a new setting, see Q3).

## 5. Acceptance criteria (for the approved implementation)

1. **TV and Fire TV, option A:** a title with a TMDB trailer, TMDB key set: move to the cinema view, press Down or OK to open the detail. After 2 s the trailer plays behind the header; the picture steps aside; no black screen.
2. Leaving the title or pressing Stop trailer behaves as on the detail page.
3. Setting "Trailer automatisch abspielen" off: no trailer in the cinema view.
4. No TMDB key: no trailer and no error; the same as the detail page.
5. Phone and tablet: no automatic trailer (D6); the "Trailer" button still works.
6. Focus return after Back and after the director chips (T-225 to T-230) unchanged. Checked on device.
7. Detail page (outside the cinema view) unchanged: JVM test of the gate.
8. `behaviour-check.sh` passes; B-258 test steps done on device; new JVM tests pass in CI.
9. CHANGELOG entry in English; no German terms in docs or text.

## 6. Risks

| Risk | Note |
|---|---|
| Focus regression | The trailer's WebView sits inside a focus-managed view. The focus work T-225 to T-231 is recent; a device check is required. |
| Picture behind video | Without the picture change (A7) the video sits over the still image. |
| Hole conflict | `TrailerHole` is global (A8). Home and cinema trailers must not run together. **Unverified.** |
| Load and memory | A second WebView while the row scrolls, especially on Fire TV. **Unverified.** |
| Accidental autoplay | Option B only: paging quickly could start trailers. The 380 ms dwell (`CinemaView`) reduces this but does not remove it. |
| Network | YouTube embed traffic per title in the cinema view. Option B increases it. |
| Protected text | A new setting or label needs the German translation key decided by the maintainer (section 5, UI strings). |
| Visible change | Approval required (section 6). The issue itself says "Needs approval first". |

## 7. Documentation needed

- `docs/BEHAVIOUR-REGISTER.md`: B-258 (new). Existing entries to read first: B-045 (home trailer), B-233 (touch detail page, D6).
- `docs/TESTING.md`: T81.
- `CHANGELOG.md`: Unreleased.
- `docs/tasks/T-032-trailer-playback.md` and `docs/tasks/T-107-home-first-view-and-calm-trailer.md`: trailer decisions to keep consistent.
- `docs/DESIGN.md`: only if the trailer area needs a new layout rule. `ui-check.sh` must show no new hard-coded colours or radii.

## 8. Maintainer decisions and open questions

**Decided (maintainer reply, 12 Dec 2026):**

1. **Cinema view plays trailers:** yes.
2. **Option B:** automatic trailer after the same 2 s delay in the info-only preview too (no buttons; the trailer is the visible element).
5. **Place:** full screen, like the home screen (T-107): centred, not cut, largest 16:9 picture that fits. This replaces the picture-area proposal in option A. Impact on the layout and on the picture hole (A7) must be planned again before implementation.

**Unclear, needs one more answer:**

4. The reply "würde ich auch aktivieren" is ambiguous. It may mean the automatic trailer should also run on phone and tablet, which would reverse decision D6 (`docs/tasks/T-224g-detail.md`, B-233). Until answered, touch keeps D6 (no automatic trailer on touch).

**Still open:**

3. Setting: the existing "Trailer automatisch abspielen" controls the cinema view too (planned default), or a separate toggle? A toggle needs German UI text decided by the maintainer.
6. Is the "Trailer" button in the open cinema detail the expected behaviour, and which device did the reporter use?
7. Source: `docs/tasks/ISSUE-DRAFTS-2026-12-11.md` is still not in the repository.

**Status:** decisions recorded. Implementation not started; it was outside the plan-only request. Next step after answer on question 4: revise sections 3 to 6 for full-screen autoplay in the info preview, then implement.

## 9. Noticed, not in scope

- `General.kt:35` comments `trailerHome` as "default off", but the code default is `true` (`General.kt:36`, `147`). Documentation or code is inconsistent; not changed here.

## 10. Test steps for the maintainer (for the plan only)

No code changed, so nothing to test on device yet. The steps for the approved work will be added to B-258 and to this file.

## 11. Result

- Analysis: done (section 2), with the unverified items marked.
- Checks run: reading of code only. Gradle, Android SDK and device not available here.
- Open: section 8.
