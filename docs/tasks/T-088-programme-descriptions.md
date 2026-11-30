# T-088 Read programme descriptions

- Open a scrollable description from the standalone guide, the guide in the player and the player's channel information panel. Read more and the Info key open the window. In the guide, holding OK on a programme also opens it.
- Keep short XMLTV previews in memory and read their longer text on demand from disk. The cache keeps up to two generations of 32 MiB and accepts individual descriptions up to 64 KiB. A missing cache entry uses the existing preview.
- `EpgDescriptionsTest` verifies long UTF-8 descriptions, offsets and handling of entries above the cache limit. Remote test steps are in B-030 in the [behaviour register](../BEHAVIOUR-REGISTER.md).
- The Android TV emulator showed the first and last paragraphs of a long XMLTV description. Verified Info and holding OK in the guide, and Right then Read more in the player channel list.
