# T-786 – Purple picture with Dolby Vision profile 5 (#705)

**Analysis only, no code.**

## Goal

Issue #705: Dolby Vision profile 5 titles are purple on a Shield TV 2019 with a TV without Dolby Vision. Plex shows them right.

## Findings

- The request is to use the Dolby Vision decoder of the Shield also when the TV does not report Dolby Vision. **That already
  happens:** the log in the issue says `v OMX.Nvidia.DOVI.decode`, smooth, no dropped frames.
- Read in Media3 1.11.1 (`MediaCodecVideoRenderer.getDecoderInfos`, `MediaCodecUtil.getAlternativeMimeType`): without a Dolby
  Vision display Media3 looks for an HEVC decoder, but not for profile 5, because it has no HDR10 compatible picture. So it
  keeps the Dolby Vision decoder. Another decoder order cannot help.
- The wrong colours therefore appear behind the decoder: its picture is shown without the conversion to HDR10 or SDR
  (conclusion, **not verified** on a device). Just Player, also built on Media3, shows the same.
- How Plex gets the right colours is **unknown**. Its server may convert the picture; "Forced" direct play speaks against it.

## Possible ways, none verified

1. Ask the decoder for a converted picture (`MediaFormat.KEY_COLOR_TRANSFER_REQUEST`). Needs Android 12 and support by the
   decoder; the Android version of the reporter is not known.
2. Convert the colours in the app, with a shader between decoder and screen. A large change to the player core, heavy for 4K,
   and the dynamic data of the file is not at hand there. Needs approval and a Shield to test.
3. Recognise profile 5 on a display without Dolby Vision and say so, with the offer of another source. Small, no better picture.

## Open questions for the reporter

- Android version of the Shield, and the display mode set there (HDR10 or SDR).
- Plex: does its dashboard say "Direct Play" for the video while this title plays?
- "Selecting the second source does nothing": on the title page or in the player, and is that source profile 5 too? In the
  code no fault was found.

## Status

Not solved. Waits for the answers and for the maintainer's choice of a way.
