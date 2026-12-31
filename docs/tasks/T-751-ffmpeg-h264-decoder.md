# T-751 – Option "FFmpeg decoder for H.264 video"

IDs used: B-1166, TESTING T751.

## Goal

On devices where the hardware decoder and Android's software decoder cannot play some H.264 channels, the user can have the FFmpeg
decoder tried first.

## Facts (measured 2026-12-31 on a Raspberry Pi 4 with Android TV, `dev` at 0d998585)

- Two H.264 channels showed no frame or one frame in 45 s with `c2.v4l2.avc.decoder`; a third showed about 8 frames per second.
- The frozen-picture restart (T-674) did not start: the picture either never moved or still moved slowly.
- With the option on (`c2.ffmpeg.h264.decoder`) the three played at 25, 25 and 48 frames per second.

## Affected files

`H264DecoderLogic.kt` and `DictT751.kt` (new), `VideoDecoderSwitch.kt`, `SoftAudio.kt`, `Playback.kt`, `SettingsExtra.kt`,
`SettingsReset.kt`, `Lang.kt`, the tests `H264DecoderLogicTest.kt`, `BackupCheckLogicTest.kt`, `SettingsResetCoverageTest.kt`.

## Acceptance criteria

- Off by default, and off means Media3's own decoder order.
- On: a channel that showed no picture with the other decoders plays, on a device that has the FFmpeg decoder.
- "Reset all settings" switches it off.

## Decisions and risks

- Kept on the device like "Tunneled playback": the key `ffmpeg_h264` in `ipvio_playback` is not part of the backup's typed keys.
- The decoder list does not know the picture size, so the option also applies to H.264 above 1080p, where software decoding may be too slow.
- Texts in all 16 languages, written by the assistant and not yet checked by native speakers.

## Documentation

CHANGELOG, behaviour register B-1166, TESTING T751, PLAYER.md, a row in WEBSITE.md.

## Test results

- `testDebugUnitTest` on this branch: 5,397 tests, 10 failed, 3 skipped. The same 10 fail on unchanged `dev` on the Windows
  machine used. `assembleDebug` builds.
- behaviour-check, ui-check, focus-check, untranslated-check and protected-check are clean; english-check lists the two new German translation keys as CODE.
- Android Lint and mobsfscan not run.
- Device (Raspberry Pi 4): tested in one build together with T-752. The translations were added after that build and have not been seen on a device.

## Status

Implemented. Preview, second picture and Fire TV not device tested. Waiting for the maintainer's approval (change in the player core,
CLAUDE.md section 6).
