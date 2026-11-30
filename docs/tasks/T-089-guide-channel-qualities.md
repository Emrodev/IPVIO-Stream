# T-089 Channel quality choices in the guide

- Apply the existing Bundle channel qualities setting to both TV guide entry points. Merge provider categories that differ by quality labels and bundle the channels within each category. Preserve private filtering and the different language variants.
- Show the base channel name for bundled rows. OK starts the highest labelled resolution. Hold OK on the channel name or use the Quality button in the standalone guide to choose a distinct variant. RAW is shown as a source label and has no inferred resolution.
- Preserve the active group when choosing a variant and remember the grouped row for Back. The quick player channel list shows each grouped channel once and uses the best stream by default. The channel list tools retain their existing quality menu.
- `LiveBundleLogicTest` covers grouping HD and RAW with UHD, keeping TVN24 BIS separate and preserving the channel order when playing the alternate variant. Device steps are in B-031 in the [behaviour register](../BEHAVIOUR-REGISTER.md).
- On the Android TV emulator, the test playlist grouped two provider categories and showed one TVN24 row with UHD, HD and RAW choices. The test server received the RAW stream request after manual selection and the UHD request after regular OK. Back restored the same channel row.
