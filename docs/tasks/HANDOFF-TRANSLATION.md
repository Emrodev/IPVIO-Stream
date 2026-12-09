# Handoff: translation queue (IPVIO Stream)

For: contributor taking over the translation work.
Read first: `CLAUDE.md` (sections 3, 4, 5, 16, 17), then this file.

## 1. The job

About 614 texts in the app show German or English in languages where they have no translation.
They are listed in `docs/tasks/TRANSLATION-QUEUE.md`. Each text needs a real translation in every
dictionary language that is missing it.

Languages: de (key), en, tr, bs, hr, sr, es, fr, it (main block) and nl, ar, pl, zh, pt, he (extra columns).

The maintainer decided that translation comes after the UI work. It is still a release requirement
(`CLAUDE.md` section 16 and the pre-release check). No release until the queue is done or the
maintainer accepts the remaining gaps in writing.

## 2. How the dictionaries work

- Main rows: `de¦en¦tr¦bs¦hr¦sr¦es¦fr¦it` (9 columns, one row per text, one row per line).
- Extra languages: `de¦translation`, loaded with `I18nCore.loadColumn(...)` for nl, ar, pl, zh, pt, he.
- Template: `app/src/main/java/com/ipvio/stream/DictUi.kt` (`loadUiTexts()`, called from `Lang.kt`).
- New rows for an existing German key go into a new block object, registered in `Lang.kt`.
- A missing row shows German or English. That is the gap the queue tracks.
- Check the column count of every row after you edit (9 for main rows, 2 for extra columns).

## 3. What the script does

`.claude/scripts/translate-queue.sh` works through the queue in batches of 60 texts, without
asking anything:

1. Splits the queue into batch files (unique texts only).
2. For each batch, starts one non-interactive Claude Code run that adds the rows in
   `DictQueue<N>.kt`, registers the block in `Lang.kt`, and runs the checks.
3. Commits that batch on your feature branch, with an English message.

It never pushes, never merges, and refuses to run on `main` or `dev`.

Run it on a feature branch created from `dev`:

```bash
git checkout dev && git pull
git checkout -b feature/translation-queue
.claude/scripts/translate-queue.sh --dry-run   # writes the batch files only
.claude/scripts/translate-queue.sh --max-batches 1   # first batch, check the result
.claude/scripts/translate-queue.sh             # all remaining batches
```

Options: `--batch-size N` (default 60), `--max-batches N`, `--max-turns N` (default 80).
Logs are in the work folder the script prints at the start.

Needs: `git`, `python3`, and the `claude` CLI logged in with your account.

## 4. Rules the script follows, and you must follow

- Never change a German key, an existing English value, an identifier or a comment.
- No German text and no English copies in any non-German column (`CLAUDE.md` section 4).
- Do not touch protected areas (`CLAUDE.md` section 5): SharedPreferences names and keys, stored
  file names, backup keys (`Backup.kt`), manifest components, phone-remote routes, `PlayerScreen.kt`,
  playlist sources and EPG. If a queued text lives there, skip it and list it.
- Machine-drafted translations are not reviewed. **ar, he and zh rows need a native speaker review**
  before release.
- The checker in `pre-release-check.py` checks that rows exist, not that they are good.

## 5. Checks after each batch

```bash
python3 .claude/scripts/pre-release-check.py   # section 2 (Translations)
bash .claude/scripts/english-check.sh
```

Important: `pre-release-check.py` compares with `origin/main` by default. Section 2 shows only the
rows changed since then, so a clean section 2 does not mean the whole queue is done. The number
of remaining texts is in `TRANSLATION-QUEUE.md`; update that file when a batch is finished.

Gradle cannot run in the assistant's environment (`CLAUDE.md` section 3). The build and the
device test are the maintainer's job.

## 6. Test steps for the maintainer

1. Check out the feature branch and build the debug APK in Android Studio.
2. Set the app language to each of the 15 languages in Settings, one by one.
3. Open the screens that the batches touched (Settings, Home, Details, Playlists) and confirm
   that no German or English text shows where a translation exists.
4. Check that the labels still fit on a TV screen (long texts can be cut off at the edges).
5. Ask a native speaker to read the ar, he and zh rows.

Status of these steps: **not run** (no device or Gradle in the assistant's environment).

## 7. Open points for the maintainer

- `DictHe9.kt`: 10 texts are in no main block, so they are never shown. Decide whether they belong
  to a screen or can be removed.
- Release notes for 1.5.6 are missing (`docs/release-notes/v1.5.6.md`).
- The checker needs `PYTHONUTF8=1` on Windows.
- Decide whether a language with no translation should fall back to English or German (currently
  English for new texts, see `docs/tasks/T-045-dictw-not-loaded.md`).

## 8. Hand back

When you stop, update `docs/tasks/WORK_STATE.md`: last batch done, number of texts left, branch
name, checks run and their result, open points. Do not push unless the maintainer asks.
