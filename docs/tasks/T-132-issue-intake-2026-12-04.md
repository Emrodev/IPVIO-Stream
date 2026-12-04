# T-132 Issue intake (4 Dec 2026)

- **Status:** intake only. No code changed, nothing built, nothing device tested.
- **Branch:** `claude/admiring-wozniak-m0xmtx`
- **Goal:** record the reports and feature requests of 4 Dec 2026, match them with existing tasks, and sort them into
  "fix next", "plan first (needs approval)" and "question for the maintainer" (CLAUDE.md sections 6, 7 and 14).

## Sorting rules used

- **Covered:** an existing task or issue comment already describes it. Its status is taken from that task.
- **New bug:** a defect with no task yet. Cause is a hypothesis until analysed on the code.
- **Plan first:** a feature or a change to protected areas (CLAUDE.md sections 5 and 6). No implementation before approval.
- **Question:** the request is not clear enough to plan, or the maintainer must decide.

## A. Bugs and reports

| # | Report (short) | Sort | Existing link | Next step |
|---|---|---|---|---|
| A1 | Category reordered in Live TV, but the EPG shows the old order | New bug (reporter is not sure it is a bug) | T-011 (own category order) | Analyse which order the EPG screen reads. Confirm it is a bug, then fix. |
| A2 | Playlist disappeared after reopening the app (twice); the same playlist cannot be added again | Covered, not device tested | #112 in `ISSUE-COMMENTS-2026-11-25.md`, branch `claude/exciting-johnson-9gi5zn` | Check that the re-add block is part of the same cause. The reporter says it happens on Fire TV. Ask for the device model. |
| A3 | On every app start the whole playlist is read again | New, to verify | T-026 (playlist cache), T-093 (start speed) | Check whether the cache is used on start. Reporter's device model needed. |
| A4 | Many movies and series have no info, even with TMDB and OMDB keys set | Question, partly bug (see A5) | T-032 (OMDB age rating only) | Partly normal when the title does not match. Check the match rate on the device log first. |
| A5 | Series with a year at the end of the name (example "Tulsa King 2022") show no info at all | New bug, hypothesis: the year in the title is not used for the lookup | — | Read how the title and year are parsed for the TMDB/OMDB lookup. Test with this title. |
| A6 | "Recently added" row never changes; one provider category stays at the front | Covered, not device tested | T-058 (#125, row = page order) | Check whether T-058 also fixes "one category stays at the front". If not, extend T-058. |
| A7 | Movies: a provider category (4K) shows 65 titles in Movies > Categories, but 619 in Settings > Genres & categories. Disabling other categories shows all 619. Enabling all changes nothing. | New bug, high priority | T-067 (partial lists, API fallback), T-099 (merge by title and year) | Hypothesis: titles are merged or dropped per category, or a limit applies while other categories are loaded. Reproduce with the reporter's 4K category. |

## B. Feature requests

| # | Request | Sort | Existing link | Next step |
|---|---|---|---|---|
| B1 | Interactive TV guide preview: OK once plays the channel in the preview, OK twice opens full screen; setting in Live TV; also in the category and channel view | Plan first (player and live preview) | T-104 (LivePreview, muted preview), T-062 (player buttons) | Write a plan with the live preview reuse and the key handling. Maintainer approval first. |
| B2 | Indian languages for the "Tags" (Tamil, Telugu, Kannada, Gujarati, Marathi, Punjabi) | Question (see Q2) | T-029 (Arabic full UI, same pattern) | Decide what "Tags" means and the translation scope. |
| B3 | Smaller text for subtitle names; show the number of downloads (SubDL) so popular ones can be seen | Question (see Q3) | — | Request text is cut off. Need the screen and whether SubDL gives a download count. |
| B4 | After a movie or episode ends, return to its movie or series page instead of a black screen | Plan first (player core: `PlayerScreen.kt` is protected) | — | Needs approval and a behaviour register entry. |
| B5 | Search button at the top of the Categories screen, like the other screens | Small feature, UI | T-122 (screens), DESIGN.md | Plan with the ui-system rules. Small change once approved. |
| B6 | Remote config source: a playlist read from a JSON file (LAN or URL) with type and host, user, password, so changing credentials does not need the TV remote | Plan first (new source type, playlist storage, secrets) | — | Large feature. Needs approval (CLAUDE.md section 6). Security review of plain HTTP on the LAN (section 10). |
| B7 | Partial update of a playlist (host, user, password, backups) without deleting it, so favourites, resume points and cache are kept | Plan first (storage, playlist identity) | Edit playlist dialog (T-119 look only) | Needs approval. Storage and backup risk (sections 5 and 6). Can be combined with B6. |

## Open questions for the maintainer

1. **Q1 (A7, A5, A3):** Which playlist type is the reporter's (Xtream, Stalker, M3U)? Is a device model available? For A7 the 4K category name and the number of titles per category would help.
2. **Q2 (B2):** What is a "Tag" in the app: the genre labels on the Movies and Series filter, or something else? Should all 14 UI languages get the new names, or only the dictionary (`Dict*.kt`) languages?
3. **Q3 (B3):** Which screen is the subtitle list (player or detail page)? The request text is cut off after "Open subdl". Is the download count in the SubDL reply? (**unverified**, not checked yet.)
4. **Q4 (B1, B4, B6, B7):** Approve planning for these four feature requests? CLAUDE.md section 6 requires approval before implementation. B4 changes player behaviour. B6 and B7 change playlist storage. I suggest planning B5 and A-items first (small, no protected area).
5. **Q5 (A2):** Was the playlist saved in a profile other than profile 0? Profile files use `_p<ID>` (section 5).

## Test steps for the maintainer

None yet. No code is changed in this task. Each follow-up task gets its own test steps.

## Checks

- Documents only. No Gradle, no syntax check needed. No behaviour check: no code changed.
- Not run: `.claude/scripts/behaviour-check.sh` (no code change).
