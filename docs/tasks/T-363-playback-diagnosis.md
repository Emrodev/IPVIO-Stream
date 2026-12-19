# T-363 – Playback diagnosis and recovery

The Android TV emulator downloaded and opened the public H.264 HLS sample. Its HEVC decoder accepted the 3840 × 2160 SDR stream configuration and raised a MediaCodec exception during decoding. This demonstrates a decoder failure after source retrieval on the tested emulator.

The existing player already enables Media3 decoder fallback and can switch between provider sources. PlayerScreen now gives separate audio and video guidance if fallback runs out. The details retain the error code and format information. No new video decoder is bundled. HDR output and Dolby Vision compatibility need testing on supported physical hardware.

On the updated build, the SDR sample produced the video guidance and reported `ERROR_CODE_DECODING_FAILED`, HEVC, 3840 × 2160 and 10-bit. Audio failure guidance still needs a device test.

See B-413 and T233.

The isolated change also keeps diagnostic track details free of titles and addresses, treats a VOD that ends before becoming ready as an error, prevents a queued retry from restarting a different stream, and learns a lower device limit only after a video decoder failure. It retains `dev`'s User-Agent and stall reconnect handling.

On the isolated branch, `PlaybackDiagnosisLogicTest` and `PlayerLogicTest` passed locally (22 tests, no failures). The behaviour check found 760 markers, none missing; the UI check found no entries above baseline. A fresh device run remains open.
