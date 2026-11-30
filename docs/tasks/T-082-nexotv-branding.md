# T-082 NexoTV branding

Use the supplied NexoTV graphics and name for the Android launcher, TV banner and in-app branding.

- The manifest uses the app-name resource and explicitly declares the banner for the TV activity. The launcher ships regular and round icons for five densities, plus adaptive foreground and monochrome layers. The startup, setup and sidebar share the in-app brand mark.
- Updated the About, setup and phone surfaces and their existing translations. The application ID, signing configuration and update contract preserve compatibility with existing installations. The Google Drive folder, stored identifiers and upstream attribution retain their existing names.
- Acceptance checks are recorded in B-021. Verify the app label, launcher resources, TV activity and signing certificate in the built APK. Use the device steps to check appearance.

Local checks passed on 30 November 2026. Gradle assembled the debug APK and ran 832 unit tests. The APK reports the NexoTV label, both banner densities and the same signing certificate as the previous local debug build. The behaviour check found all 39 markers. Device checks are pending.

The follow-up build is version 1.5.3 with version code 19. The personal release workflow now takes both version fields from the APK build metadata. The debug build, all 832 tests and local generation of matching release metadata passed. The local APK uses the Mac debug key. A build signed with the existing personal signing key is needed for in-place updates of copies installed from GitHub.
