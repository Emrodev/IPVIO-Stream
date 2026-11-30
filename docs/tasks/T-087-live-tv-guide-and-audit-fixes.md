# T-087 Live TV guide and audit fixes

- Live TV and the EPG entry open a standalone guide. Keep the existing guide grid, search, archive and reminder actions. The standalone screen adds a compact program summary and a toolbar entry to the channel list tools.
- Save the guide's group key and channel ID when starting playback. The guide finds them again on return and falls back to the first entry when a saved item is unavailable.
- Apply private channel filtering to both guide entry points, guide search and player channel selection. The channel list tools still provide access inside a private provider group.
- Retry focus only when the target has actually accepted it. Track recent history by its contents and order. Keep Filmweb rating cache keys separate for movies and series. Previously cached scores are fetched again on demand.
- Address the lint errors from the [code review](../quality/review-2026-11-30.md). Observe configuration for locale and resources, attach focus requesters to composition, spell BOM characters as escapes, and scope the intentional superclass event dispatch exception to the Activity override.
- `GuideWrapLogicTest` and `FilmwebLogicTest` cover group and channel restoration and score cache identity. Device checks are in B-003, B-028 and B-029 in the [behaviour register](../BEHAVIOUR-REGISTER.md).
- The debug APK built. All 842 JVM tests passed and Android Lint reported 0 errors, 331 warnings and 21 hints. The behaviour check found all 53 markers.
- On Android TV emulator with 20 test channels and XMLTV, entering the guide made no stream request. Program data appeared after the XMLTV load. The remote wrapped at both ends of the channel list, started the chosen test stream and restored the same group and channel after playback. The separate channel list tools opened and returned to the guide.
- Six test channels in a private group were absent from standalone and in-player All channels. The separate channel list tools still showed the private group. The test stream supplied audio. Archive playback and physical TV hardware are unverified.
