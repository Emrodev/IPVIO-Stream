# T-255 – Keep credentials out of the phone browser

## Goal and scope

Keep playlist logins, API keys and parental PINs in native IPVIO screens. Preserve browser editing of playlist name and content mode and the encrypted phone setup path from T-253.

## Changes and acceptance

`PhoneImport.kt`, `PhoneEditLogic.kt`, `RemoteMore.kt`, `RemoteUi.kt` and `SettingsHub.kt` remove the browser forms and routes that handled secrets. Browser playlist responses omit connection details; browser saves accept only name and content mode. Native screens accept the private fields. The browser remote QR carries its code in a URL fragment, and the page removes it from the visible address after loading.

The legacy browser remote still uses LAN HTTP when explicitly enabled. T-256 provides a pinned TLS Android phone remote for ordinary controls.

## Checks and remaining risk

JVM phone editing and endpoint tests cover rejected connection fields and preserved native settings. Verify the browser and native editing flows on a physical phone and TV before release. Existing data in external backups is not changed by this task.
