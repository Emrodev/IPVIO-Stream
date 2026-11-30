# T-090 NexoTV 1.5.5 review and release

- Review the application with Android Lint, all JVM tests, the debug build and the behaviour markers. Manually inspect the changed guide, quality selection, Filmweb metadata and trailer paths.
- Decide whether an XMLTV programme is needed before parsing its title and description. Publish one schedule snapshot with its channel mappings and clear the old programme caches on refresh.
- Preload the nearest guide rows with a bounded traversal. Add tests for retention windows and guide order near the selected channel.
- Prepare version 1.5.5 with version code 21. Use the existing signed Personal release workflow in the NexoTV fork and check the APK, update manifest and certificate against the previous release.
- The debug APK built as `com.ipvio.stream.test` version 1.5.5, code 21. All 847 JVM tests passed. Android Lint reported 0 errors and 331 warnings. The emulator loaded a guide containing unwanted and expired XMLTV entries, showed matching programmes and scrolled to the last paragraph of a retained description.
