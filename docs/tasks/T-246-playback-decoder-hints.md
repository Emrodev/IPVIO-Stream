# T-246 – Playback decoder hints

The Android TV emulator downloaded and opened the public H.264 HLS sample. Its HEVC decoder accepted the 3840 × 2160 SDR stream configuration and raised a MediaCodec exception during decoding. This demonstrates a decoder failure after source retrieval on the tested emulator.

The existing player already enables Media3 decoder fallback and can switch between provider sources. PlayerScreen now gives separate audio and video guidance if fallback runs out. The details retain the error code and format information. No new video decoder is bundled. HDR output and Dolby Vision compatibility need testing on supported physical hardware.

On the updated build, the SDR sample produced the video guidance and reported `ERROR_CODE_DECODING_FAILED`, HEVC, 3840 × 2160 and 10-bit. Audio failure guidance still needs a device test.

See B-267 and T87.
