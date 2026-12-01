# T-093 Guide and catalogue performance

- Reuse the player channel indexes in the TV guide. Remember the category and restored channel positions for their current inputs, and prepare quality choices only for a channel that needs them.
- Reuse the metadata read when building catalogue filter choices and when applying the year filter. Compute genres once for the include and exclude filters and read the year once when sorting oldest first.
- Check the guide with grouped channels and an XMLTV schedule. Open the quality menu and check the selected row on returning from playback. In Movies, apply a year filter to titles from distinct decades and compare the results.
- The debug APK built and all 848 JVM tests passed. Android Lint reported 0 errors and all 62 behaviour markers were present. On the Android TV emulator, the quality menu showed UHD, HD and RAW. Returning from RAW playback restored the TVN24 row and its guide. The year filter selected the 2012 title from three test titles, and sorting oldest first selected the 1995 title first.
- The change reduces repeated lookups and allocations on large lists. The end-to-end speed on a physical TV has not been measured.
