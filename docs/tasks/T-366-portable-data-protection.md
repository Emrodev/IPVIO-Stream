# T-366 – Protect portable data and resume history

Split from draft #366 for focused review. Full backups that include playlist credentials require a passphrase and encrypt the payload. File and Wi-Fi restores accept this format and legacy backups. A new-device restore accepts the same passphrase. Backup input is capped at 4 MiB and preference records are validated before writes.

Watch history and live-sync resume records omit stream URLs, which may contain provider credentials. Current stream addresses are resolved from the playlist when playback resumes. Removing a profile also removes its live-sync base and avoids reusing its ID.

Checks: `PortableLogicTest` passes (3 cases); `compileDebugKotlin` passes. A device round trip for encrypted file and Wi-Fi backup, legacy restore, and series resume remains to be run.
