# T-095 – 1.5.3 closes itself after the playlist has loaded

Status: fixed in code, not built, not device tested. Branch `claude/eager-fermat-ap8n2u`, from `dev` 291d33b.

## Report
A user (Fire TV, Fire OS 8.1.8.5, and an Android 13 device) wrote that 1.5.3 closes by itself as soon as the server list has finished loading; 1.5.2 works. Stack trace from the user:

```
java.lang.IllegalStateException: Unsupported concurrent change during composition. A state object was modified by
composition as well as being modified outside composition.
  at androidx.compose.runtime.Recomposer.applyAndCheck
  at androidx.compose.runtime.Recomposer.performRecompose
  ...
```

(The frame `SettingsHubKt$$ExternalSyntheticLambda34` in the trace is an R8-merged lambda class and does not point to the settings page.)

## Cause (code reading)
Compose throws this when one state object is written inside a composition and, at the same time, by another thread outside it.

- `Diag.note` / `Diag.report` wrote the Compose state `Diag.history` (and `lastError`, `lastErrorAt`, `errorCount`) directly, from whatever thread called them.
- New in 1.5.3 (T-085), `DownloadStore.manager()` writes `Diag.note("Download engine started: …")` and raises `DownloadStore.version`. The first call of `manager()` comes from the composition of the sidebar (`Sidebar` → `DownloadStore.hasAny` → `manager`), i.e. when the home screen with its sidebar appears after the playlist has loaded.
- At the same moment the playlist load writes `Diag.note` from background threads: new in 1.5.3 `PlaylistDiag.log` (T-083) and the memory line of the load report (#73), plus the Stalker guide probe (`StalkerApi.probeEpg`, T-083), plus the older load report lines.
- Both writes hit `Diag.history` → the composition cannot be applied → the app closes. It is a race: it depends on timing, so not every user sees it. In 1.5.2 nothing wrote `Diag.history` during a composition.

## Change
| File | Change | Reason |
|---|---|---|
| `Diag.kt` | Messages are kept in plain fields under the object lock. The observable state (`history`, `lastError`, `lastErrorAt`, `errorCount`) is copied from them only on the main thread through `Handler.post`, i.e. never inside a composition and never from a background thread. Several messages in a row cause one copy. The setters of the observable values are now private (nothing else wrote them). | Fix |

No change to what is logged, the log length (60 lines), stored data or UI text. The log in Settings > Diagnostics shows a new line one main-thread step later (not visible).

Not changed (follow-up, see below): `DownloadStore.manager()` still writes `progress` and `version` during the sidebar's composition. Those two are written elsewhere only on the main thread (download listener, `removeId` posted to the main thread), so they cannot collide with a composition today, but writing state during composition is fragile.

## Checks
- `Diag.kt` + `DiagLogic.kt` compiled with Kotlin 2.0.21 against small stubs for `android.os.Handler/Looper` and the Compose state functions; run: 8 threads × 500 calls (`note`/`report`) wrote no observable state off the "main loop", produced one queued copy, and after the main loop `history` had 60 lines and `errorCount` 576 (= 8 × 72, correct).
- No JVM unit test added: the fix is the thread hand-off to Android's main looper and Compose's snapshot system, which cannot run in a plain JVM test (CLAUDE.md section 17). Manual steps below.
- Behaviour check: see the report in WORK_STATE.
- Not run: Gradle build, device test.

## Device test steps (maintainer)
1. Install the build over 1.5.3 on the Fire TV. Use a playlist (also a Stalker portal if one is at hand). Start the app 5 times in a row (also with "Reload active playlist" in Settings > Playlists): the app must not close after the list has loaded.
2. If a download exists, also start with it present (the Downloads entry in the sidebar shows): no close.
3. Settings > Diagnostics > Log: lines such as "Download engine started: …", the load report lines and (Stalker) "Stalker EPG probe: …" appear as before; "Errors since start" counts as before.
4. Optional, before the fix: the same steps with 1.5.3 should reproduce the close at least now and then.

## Risks
- Low. `Diag` is only a log. If the main thread were blocked, the log would show new lines later; nothing waits for it.
