# T-752 – Transport streams with audio and video far apart

IDs used: B-1167, TESTING T752.

## Goal

A channel whose audio and video timestamps are minutes apart plays normally.

## Facts (measured on a Raspberry Pi 4 with Android TV)

- Seen on some channels of one provider, not always at the same time: audio and video 170 s to 2300 s apart from the first packet.
- The player keeps time by the audio, so the pictures count as late or wait: a few frames per second and repeated stalls.
- T-268 handles jumps inside a connection, not a gap that is there from the start. With 171 s added to the audio times, `dev`
  (0d998585) showed 2.5 frames per second; with this change 48.

## Affected files

`TsAvSyncExtractor.kt` and `TsClockLogic.kt` (new), `CuelessMkvExtractor.kt`, `TsClockLogicTest.kt`.

## Acceptance criteria

- A stream within 10 s keeps its timestamps and plays as before.
- A stream further apart plays at the full frame rate, and no sample is dropped.

## Decisions and risks

- Always on: it acts only above 10 s, which no healthy stream reaches.
- The true offset is not in a broken stream. 0.4 s of audio lead is kept, chosen by ear on one channel: lip sync is approximate.
- When a channel starts with several seconds of audio before any video, that sound plays over a still picture.
- Samples are held for up to 3 s of audio on a broken stream only; a healthy stream is released at the first comparison.
- Subtitle tracks are not moved. When the video is moved, live subtitles depend on T-729 to follow (not tested). HLS is not covered.

## Documentation

CHANGELOG, behaviour register B-1167, TESTING T752, PLAYER.md, a row in WEBSITE.md.

## Test results

- `testDebugUnitTest` on this branch: 5,406 tests, 10 failed, 3 skipped. The same 10 fail on unchanged `dev` on the Windows
  machine used. `assembleDebug` builds.
- behaviour-check, ui-check, focus-check, untranslated-check and protected-check are clean.
- Android Lint and mobsfscan not run.
- Device (Raspberry Pi 4): tested in one build together with T-751.

## Status

Implemented. Fire TV and phones not device tested. Waiting for the maintainer's approval (change in the player core,
CLAUDE.md section 6).
