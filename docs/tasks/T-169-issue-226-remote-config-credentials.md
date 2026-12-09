# T-169: Remote configuration source for playlist credentials (issue #226)

**Status:** analysed, plan only. Not implemented: it adds a new playlist source that reads login data over the network, which is an authentication and network area (CLAUDE.md sections 6 and 10). Needs the maintainer's approval.
**Issue:** #226, "Feature request: remote config source (JSON on LAN or URL) for playlist credentials".
**Behaviour entries:** none yet; a new entry is needed with the decision.

## Goal

A playlist can take its Xtream login (server, user, password) from a small JSON file on the LAN or at a URL. The app reads the file at start and at each refresh, and does not turn the subscription into a static M3U.

## Checked on origin/dev (a791ba3)

- No remote config exists. The Xtream login is read from an address in `XtreamLogic.fromUrl` (`XtreamLogic.kt:26`), which takes `…/get.php?username=…&password=…` style URLs and returns an `Acct`.
- Playlists are stored by address (`PlaylistStore`, key `key(u)`); the stored list is a cache keyed by that address. Credentials in the address are stored on the device.
- Downloads go through `Net.base` and the playlist user agent (`PlaylistUaLogic`). Plain HTTP is allowed on the LAN (known open item in CLAUDE.md section 10).
- Secrets: the app's own secrets handling (`Secrets`) falls back to plaintext without a keystore (CLAUDE.md section 10, open item).

## Affected files (if approved)

- `XtreamLogic.kt` / `PlaylistLogic.kt`: a new address form (for example a `conf://` or `https://…conf.json` address) and its parser (pure, JVM tested).
- `PlaylistStore.kt`: read the config at start and at refresh before the download; the cache key must not change for existing playlists.
- `AddPlaylistScreen.kt`: input of the config address (new texts in all 15 languages).
- `Backup.kt`: stored addresses are in the backup; the config address is stored like a playlist address (no new key, if possible).
- `docs/SECURITY.md`, `docs/PRIVACY.md`, `CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md`.

## Risks

- Credentials: the config file holds the login. It is read from a LAN or URL in plain HTTP (no TLS on the LAN). A man-in-the-middle on the LAN can read or change the login.
- Changing the login at the source: if the file is wrong or empty at start, the app must keep the stored list and not clear the playlist (protects user data).
- Cache key and stored data: a playlist that switches from a fixed address to a config address must keep its stored list and favourites (storage format, CLAUDE.md section 5 and 6).
- Validation of the JSON (CLAUDE.md section 10: validate input from playlists): size limit, type check, no secrets in logs.

## Options

**A (recommended): config address that is https only, plus a LAN option with a clear warning.** Accept `https://` config addresses by default. Accept `http://` LAN addresses only when the user confirms the warning. On a failed read at start the stored list stays and the error is shown. Smallest surface: one parser and one read step before the existing download.

**B: LAN and plain HTTP without a warning.** Simplest, but it sends logins over an unencrypted network. Not recommended.

**C: no change; the user keeps static M3U or Xtream entries.** Lowest risk; the issue is not met.

## Affected decision points

- Keep the stored list when the config cannot be read (must be the rule).
- Config fields: only `type`, `xtream_server`, `xtream_user`, `xtream_pass` (other fields ignored). No other keys are read.
- Refresh: the config is read on each refresh (the issue asks for start and refresh).

## Open questions for the maintainer

1. Approve option A (https by default, LAN http only with warning)?
2. Is a new address form acceptable, or should the config be a separate playlist type?
3. Should the login be masked in the UI and logs (yes, proposal)?

## Test steps for the maintainer (once implemented)

1. Put a config JSON on a HTTPS URL: add the playlist by the config address, the Xtream list loads.
2. Change the password in the JSON, refresh: the new login is used, the stored list stays until the refresh succeeds.
3. Make the URL fail: the app keeps the stored list and shows an error.
4. Use a LAN http address without the warning: refused (option A).

## Documentation needed after a decision

- `docs/SECURITY.md` (plain HTTP on the LAN, what is stored), `docs/PRIVACY.md`, `docs/IPTV.md`, `CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md`.

## Test results

- Checks run: code read on `origin/dev` (a791ba3). No build, no JVM test, no device test (no Android SDK or device here).
