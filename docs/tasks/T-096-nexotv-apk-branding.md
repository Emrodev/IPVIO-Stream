# T-096 NexoTV labels and APK filenames

- The published APK for `pl-1.5.7-29` contains the NexoTV app label, launcher icons and Android TV banner. The Personal release workflow published it as `ipvio-stream.apk`.
- Personal release now uses `NexoTV.apk` for the release asset and its URL in `update.json`. Build APK uses `NexoTV-debug.apk` inside the debug artifact.
- Workflows default to the repository running the build. Builds outside CI default to `Seba882/NexoTV`. Update discovery prefers `NexoTV.apk` and still accepts the names used by earlier releases.
- Built the debug APK and ran 859 JVM tests. Verified 68 behaviour markers. Ran the packaging and upload scripts locally with a simulated GitHub CLI and confirmed the APK filename, version and SHA-256 in the manifest. Installed the APK on an Android TV emulator and verified the NexoTV launcher tile.
- Run Personal release on `main` after merge and check the uploaded files and the update URL. The GitHub publish step has been exercised locally with a simulated CLI.
