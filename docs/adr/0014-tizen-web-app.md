# ADR 0014: Samsung TV app – Kotlin/JS web app that shares rules and texts

## Status

Proposed (T-526). Work started on the maintainer's order of 23 Dec 2026; this record is confirmed or revised after a test on a real TV. Number 0013 belongs to the Windows app (T-486).

## Context

IPVIO Stream should run on Samsung TVs. Tizen TVs run web apps only: no Java, no Android, an old and fixed Chromium per model year. VesperTV has no Tizen version.
About 250 rule files and all dictionaries of the app are plain Kotlin.

## Decision

- An own Gradle build in `tizen/`, outside the root build, compiles these files from `app/src/main/java` to JavaScript. No file moves, no change in `app/`.
- Screens are new, as light HTML with the tokens of `docs/DESIGN.md`. No Compose for the web: too slow or not supported on most TVs in use.
- Video through Samsung's AVPlay behind the interface `TvPlayer`.
- The package (`.wgt`) is built without signing keys. Users sign it for their TV.

## Consequences

- Two user interfaces exist. New rules belong into `*Logic.kt` without Android or Java classes, so that all platforms share them.
- Features that need files, background work or a server (recording, downloads, VPN) are missing on Tizen.
- No automatic test shows real video; every release needs a test on a TV.
