# T-261 – Respect secondary playlist refresh plans (#217)

[GitHub issue #217](https://github.com/Emrodev/IPVIO-Stream/issues/217) reports a complete playlist re-read on each launch. The issue does not identify the provider, refresh plan, device, or whether the app downloaded the file.

T-241 on `dev` adds diagnostics for the main playlist's cache read. It does not change automatic refresh decisions. This task fixes a separately reproduced case in which a due main playlist downloaded a secondary playlist set to Manual only.

## Emulator results

Tested the signed release-like 1.5.7 build on a disposable Android 14 TV emulator. Each synthetic M3U had its own HTTP path. A loopback server counted requests while the app was force-stopped and reopened.

| Configuration | Observed |
| --- | --- |
| One cached playlist, default Daily plan already satisfied by the initial load | Two cold launches logged a cache hit and made zero playlist requests. |
| One cached playlist, On every app start | Two successful cold launches logged a cache hit and downloaded the playlist about four seconds later. Each made one playlist request. |
| One cached playlist, per-playlist Manual only and global On every app start | The cold launch logged a cache hit and made zero requests. |
| The Manual only playlist shown alongside a main playlist set to refresh on launch | Two cold launches downloaded both the main and secondary playlists when the main refresh ran. Each launch produced one request per fixture endpoint. |

## Cause and scope

The main playlist uses its effective refresh plan. After a successful download, `PlaylistStore.loadInner` calls `loadExtras(c, network = true)` and the extra playlists are fetched without consulting their own plans. `UpdateWorker` also refreshes all extra playlists when the main background refresh succeeds. The foreground case was reproduced. The background case was identified by tracing the code.

A missing or invalid cache can still cause either a local re-parse from the saved compressed copy or a provider download when no usable local data remains. A log reporting a cache hit can also be followed by a scheduled download. The reporter's original case remains undetermined. This investigation did not exercise a large database-mode playlist or simulate a damaged cache.

## Acceptance criteria

- An automatic refresh of the main playlist keeps the saved copy of any already-cached secondary playlist whose effective plan is not due, including Manual only.
- An automatic extra refresh records the time for the playlist actually downloaded. A failed download preserves the old cache and does not advance the successful-refresh timestamp.
- An explicit reload still works for a Manual only playlist. First loads and missing-cache recovery still fetch the playlist when needed.
- Verify foreground startup and the background worker with provider request counts. The emulator baseline was recorded before the fix.

## Fix

Startup and WorkManager now evaluate additional playlists independently. A shown playlist can inherit the general refresh plan or use its own override. A hidden secondary playlist still needs its own plan to refresh automatically. New refresh times are recorded per additional playlist. Older inherited playlists use the saved download's modification time until the next successful refresh. The startup pass skips an every-start playlist already fetched during initial cache recovery in that launch. The worker skips every-start plans.

## Earlier fixture verification

The original branch's signed Fasttest APK was installed over the failing setup on a disposable Android TV emulator. A cold launch with the main playlist set to refresh on launch made one request to the main playlist and zero to the manual-only secondary across the full startup refresh window. The secondary's own Reload button then made one request to the secondary only. Forced the real Android scheduled job with a due main playlist and the same manual-only secondary. Both the cache-only worker and the worker with a playlist already in memory made one request to the main playlist and zero to the secondary. That branch's unit tests passed with 1,686 passes and two skips.

On the isolated branch based on `dev` at `58605b7e`, `testDebugUnitTest` passed locally with 1,792 passes, two skips and no failures. The behaviour register check found 761 markers and none missing. A fresh device run of this integrated branch remains open.
