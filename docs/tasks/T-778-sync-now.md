# T-778 "Sync now" for the Google Drive live sync

## Problem
There is "Back up to Drive now" but no way to fetch the changes of other devices at once. The user waits for the next round
without knowing when it ran.

## Change
- `LiveSync.kt`: `syncNow` fetches, merges and then uploads, on the scope of the live sync, so leaving the page does not stop it.
  A failed fetch stays shown, also when the upload works.
- `DriveUi.kt`: button "Sync now" under "Last synced", with the live sync on. Existing texts only.

Favorites and history are merged at once. The areas under "Sync more areas" are still written at the next start (B-1101).

## Acceptance criteria
B-1193.

## Test results
See T-777.
