# T-538 – Home shows "No channels yet" while the background job refreshes the playlist

## Problem

The hourly job (`UpdateWorker`) refreshes a playlist that is due. When the list is not in memory, it only renews the stored
files (`PlaylistStore.refreshCacheOnly`) and holds the load lock while it downloads, reads and stores. If the app is opened
during that time, the start-up `load()` finds the lock taken and returns at once. Home then shows "No channels yet" with
"Add playlist" although a playlist is stored, without a loading indicator. The job only writes files, so the screen stays
empty until "Reload" or a restart.

This breaks B-287. The same code path is in release 1.5.8.

Reproduced on an Android TV emulator with `dev` (`d04ab02f`) and a slow test playlist: empty after 12 s, and still empty
100 s later, after the download had finished.

## Solution

The background refresh is stopped when the screen needs the playlist, and the stored list is shown at once.

- While it downloads or reads the list: it is stopped. Nothing of the half download is kept. The refresh stays due, so the
  app's own silent update after the start does it.
- Once it has started to replace the stored files (from the database swap on): it is not stopped, and the screen waits for
  it, showing the stored Home snapshot, or the loading skeleton when there is none. Stopping there could leave files of
  two different downloads.
- For 60 s after the screen asked, no background refresh takes the lock, so none slips in between.

Only the refreshes of the background job can be stopped. "Reload" of another playlist and a changed address are user
actions and run to the end as before. A user action during the background refresh (switching, reloading) stops it in the
same way, where before it did nothing.

Waiting for the whole refresh instead was rejected: on a large list and a weak TV it takes minutes.

## Changes

All under `app/src/main/java/com/ipvio/stream/`.

- New `BackgroundRefresh.kt`: whether a running refresh may still be stopped, and the hold-off. No Android imports.
- `PlaylistStore.kt`: `refreshCacheOnly` runs its work in a child of its own (the job itself is not cancelled);
  `yieldToBackgroundRefresh`; a check before the database swap and before the stored list is written.
- `Updater.kt`: marks the job's refreshes as stoppable.

## Tests

`BackgroundRefreshTest` covers the stop decision and the hold-off. The wiring in `PlaylistStore` needs a device; see
`docs/TESTING.md` T425.

## Not changed

- A background refresh of a list that is already in memory is a normal `load()` and keeps the list on screen.
- When the screen had to wait for the storing, the start can still download the list once more: it decided that a refresh
  is due before it waited.
- A large playlist was not measured, and no real TV or provider was used for this change.
