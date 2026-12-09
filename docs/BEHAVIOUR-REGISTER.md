

### B-159 A failed start refresh does not count as the day's refresh (T-172, issue #233)

- Expected: when the planned refresh at the app start cannot download the playlist (no network, server down) and only the stored list is shown, the day is not marked as refreshed. The next start (or the hourly background job) tries again. A successful download marks the refresh as before.
- Marker: `StartupLogic.shouldMarkRefreshed(ok, skip, PlaylistStore.refreshError)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps (**not device tested**): 1. Refresh plan daily at 04:00. Network off, start the app after 04:00: the stored list shows. 2. Close the app, network on, start again: the list is refreshed at this start. 3. Start once more right after: no download.
- Status: not device tested. Not compiled with Gradle.
