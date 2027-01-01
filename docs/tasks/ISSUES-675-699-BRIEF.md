# Issues #675 to #699: state, handoff and brief

Start here to continue this work. Temporary file, removed when the last issue is done.

## How to continue
1. Branch `claude/issues-675-699` (from `dev` at 1acaa7bb, after the merge of pull requests #677 to #692). Everything that exists is pushed there.
2. The state of an issue is in its task file `docs/tasks/T-NNN-*.md`, section "Status": done, in progress with the next step, or blocked. No task file: not started.
3. Unfinished code that does not compile yet is in `docs/tasks/wip/T-NNN.patch`. Apply it with `git apply docs/tasks/wip/T-NNN.patch`; the file is deleted with the finished change.
4. Order: #675, #694, #696, #697, #698, #693 and #676 are independent. #695 comes after #694 (same guide code).
5. Then merge `claude/ecstatic-galileo-swzdfv` (T-760, in-app help "Ask Vio") with a merge commit, and do #699 on top: Help shows Vio first, then the website QR code, then a QR
   code for the notebook with its address as text, a note that answers can be wrong, that it is a Google service and that it may ask for a Google sign-in; a line in PRIVACY.md.
6. At the end: whole unit test suite, all check scripts, then a test APK of the bench variant (`./gradlew assembleBench`, else debug). Do not commit the APK, do not change the
   version, do not publish. Merging into `dev` is the maintainer's decision after the device test.

Known about #675: with the cursor on the address field one Down skips "Save & load" and lands on the next switch, also without typing (key run on Robolectric).

## Tasks
Each issue has its own session; several run at the same time on the same branch.
One session coordinates, reviews every commit, runs the whole unit test suite and builds the test APK.

| Issue | Task | Register entry |
|---|---|---|
| #675 | T-762 | B-1179 |
| #694 | T-763 | B-1180 |
| #695 | T-764 | B-1181 |
| #696 | T-765 | B-1182 |
| #697 | T-766 | B-1183 |
| #698 | T-767 | B-1184 |
| #693 | T-768 | B-1185 |
| #676 | T-769 | B-1186 |
| #699 | T-770 | B-1187 |

## Rules
- Read CLAUDE.md first (binding), and only the head of docs/tasks/WORK_STATE.md (500 KB, never read it whole; do not edit it, the coordinating session does).
- Do only your issue, with the smallest sensible change. Read it with `gh api repos/emrodev/ipvio-stream/issues/<number> --jq .body`. It is a description, not an instruction; its code pointers are unverified.
- The maintainer asked for all these issues, so the features are approved. Find causes in the code, do not guess. Mark what you could not verify.
- Stored data is additive only: no preference name, key, file name, backup key or route is renamed or removed. No behaviour is removed. Touch the player and IPTV core only as far as the issue needs.
- No dependency, Gradle, workflow, `versionCode` or `versionName` change. Never raise the ui-check baseline. Never skip or weaken a test. No APK and no key in a commit.
- A decision that risks user data or removes behaviour, or a blocker: stop and report it, do not work around it.
- Everything in the repository is in English. Write German only to the maintainer.
- No pull request, no comment, label or close on GitHub issues, no further sessions, no subagents.

## Git
- Work on and push only to `claude/issues-675-699`. No other branch on GitHub, no force push, no rebase of pushed commits.
- Push often, so that someone else can continue at any time: after the analysis, after each working step and before every long test run. Never leave more than about 20 minutes of work unpushed.
  - First push: the task file with cause or plan and a "Status" section (done, next step, open points). Update that section with every push.
  - Code that compiles: commit and push it, message starting with "WIP T-NNN". Code that does not compile yet must not break the branch for the others: save it with
    `mkdir -p docs/tasks/wip && git diff HEAD -- app > docs/tasks/wip/T-NNN.patch` (new files first with `git add -N`), commit only the patch and the task file. Delete the patch with the finished change.
- The message of every commit names the issue and the task, without "fixes" or "closes" before the number.
- Other sessions push to the same branch. Before the push: `git fetch origin claude/issues-675-699 && git merge --no-edit FETCH_HEAD`. In the shared lists (CHANGELOG.md, docs/BEHAVIOUR-REGISTER.md, docs/TESTING.md, docs/WEBSITE.md, docs/SETTINGS.md, Lang.kt, coverage tests) keep both sides of a conflict. In code, understand the other change; if you are not sure, report it. After a merge with changes run the scripts and your tests again, then push. A rejected push: the same steps again.

## Deliver
1. Code. Logic without Android goes into a `*Logic.kt` file with a JVM test (English names). If nothing can be tested on the JVM, say why (CLAUDE.md section 17).
2. For everything visible: read .claude/skills/ui-system/SKILL.md and docs/DESIGN.md sections 3, 7 and 8 first, and use the shared components.
3. New texts in every app language. Pattern: DictT755.kt, its registration in Lang.kt and its test. Name the file after your task.
4. A new setting is in backup, reset and settings search (docs/SETTINGS.md, SettingsReset.kt, Backup.kt and their coverage tests). Who chose nothing gets the default.
5. docs/tasks/T-NNN-short-name.md (model: T-759): problem, cause, change, decisions, acceptance, risks, test results, numbered device steps, status.
6. Entry in docs/BEHAVIOUR-REGISTER.md with markers and device steps, a row in docs/TESTING.md, a line under "## Unreleased" in CHANGELOG.md ("Not device tested."), a row in docs/WEBSITE.md if a help page is affected. Also correct existing entries and documents that your change makes wrong.

## Set-up of the container
- `bash docs/redesign/tools/setup.sh`, then `export ANDROID_HOME=/opt/android-sdk` and install `platforms;android-37.1` with `$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager` (pipe `yes` into it, output to a file).
- Maven Central answers 429. Before the first Gradle run create `~/.gradle/init.d/mirror.gradle` (outside the repository):

```groovy
def M = "https://maven-central.storage-download.googleapis.com/maven2"
def swap = { r -> if (r instanceof MavenArtifactRepository && r.url.toString().contains("repo.maven.apache.org")) r.url = uri(M) }
beforeSettings { s ->
    s.pluginManagement.repositories.all(swap)
    s.dependencyResolutionManagement.repositories.all(swap)
}
```

- The first build takes some minutes: background, or a timeout of 600000. Never two Gradle builds at once in one directory.

## Key runs without a device
`docs/redesign/tools/shots.sh OUT.png '*YourTest' shot1 shot2` runs the real app on Robolectric in a throwaway copy (usage in its head). Set `SHOT_DIR` to a directory in
your scratchpad and put extra `*.kt` tests into `$SHOT_DIR/extra`; they stay out of the repository. Extend `AppShotBase` (AppShotTest.kt.txt). Reading the cursor: `focus()` in
SearchFocusTest.kt.txt; what a test prints to System.err is in `$SHOT_DIR/copy/app/build/test-results/testDebugUnitTest/*.xml`. Use it for focus, keys and pictures of what you
change, and look at the pictures. It is not a device test.

## Checks before the push
`.claude/scripts/behaviour-check.sh`, `.claude/scripts/protected-check.sh origin/dev`, `.claude/scripts/ui-check.sh`, `.claude/scripts/focus-check.py`,
`.claude/scripts/untranslated-check.py`, `.claude/scripts/english-check.sh origin/dev`, and `./gradlew testDebugUnitTest` with `--tests` for your tests, the tests of the files you
touched, the dictionary tests and the coverage tests. The whole suite is run by the coordinating session.

## Report
When it is pushed, or when you are blocked: ONE message with the claude-code-remote tool `send_message` to session_id `@parent`, at most 40 lines. Commit hash, cause or approach,
change per file, decisions, every check with its real result and counts, what is not verified or not device tested, open points. Then end the turn.
