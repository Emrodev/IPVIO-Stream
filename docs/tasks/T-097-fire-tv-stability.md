# T-097 Live TV recovery and playlist startup stability

The upstream fixes for [stalled live playback](https://github.com/Emrodev/IPVIO-Stream/commit/3a8befe84) and [a Compose crash during playlist startup](https://github.com/Emrodev/IPVIO-Stream/commit/6782aeff2) apply to code paths used by NexoTV.

- The player samples Media3's rendered-frame count in its existing update loop. If live video stops rendering for ten seconds, playback is stopped and the live source is reopened. The watchdog also restarts a stuck live buffer. It ignores a pause or an unavailable frame counter. The usual error handling retries a live disconnect sooner and keeps the first two retry messages quiet.
- Diagnostics changes go through the main looper. The sidebar starts the download manager from an effect after composition and observes the download state. The manager reads already saved downloads when its asynchronous initialization completes.
- The checks in B-038 and B-039 specify how to exercise recovery, cold startup and the Downloads sidebar on Fire TV. Playback smoothness on a physical Fire TV depends on the device and the source and has yet to be measured.
- The debug APK built, all 862 JVM tests passed, and all 70 behaviour markers were present. A cold start on the Android TV emulator restored the guide with a cached test playlist.
