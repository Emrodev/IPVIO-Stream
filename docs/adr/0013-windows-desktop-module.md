# ADR 0013: Windows app – module `:desktop` on the shared Kotlin sources, mpv as the player

## Status

Accepted (maintainer, 23 Dec 2026: decisions D1 to D5 of `docs/tasks/T-486-windows-app-PLAN.md`). The player part is confirmed only when phase W0 passes on a real PC. If it fails, this record is revised.

## Context

IPVIO Stream should run on Windows 10 and 11. About 80 % of the code has no or little Android use. Media3 does not exist on the desktop.
VesperTV (GPL-3.0) has a Windows version in Flutter with proven playback rules. Its files cannot be copied into Kotlin.

## Decision

- **One repository, second module.** `:desktop` (Compose Multiplatform) compiles `app/src/main/java` with an exclude list. No file moves.
- **Compatibility layer** in `desktop/`: small `android.*` and `androidx.*` replacements with real behaviour, not a change of the app code.
- **Player:** mpv through MediaMP, reached only through the own interface `MpvEngine`. `PlayerScreen.kt` stays as it is; the desktop has its own `DesktopPlayerScreen`.
- **New dependencies only in `:desktop`:** Compose Multiplatform, MediaMP, Coil 3, JDBC SQLite, JNA. `:app` keeps its dependencies.
- **VesperTV rules are ported with attribution** (file header and `THIRD_PARTY_NOTICES.md`). Its name, logo and pairing server are not used.
- **First beta without code signing**, after W4, without recording and multi view.

## Consequences

- A change in shared code can break Windows. A compile job on Windows reports that.
- Two player screens exist. Common rules live in `*Logic.kt`.
- MediaMP is before 1.0 and is updated only together with Compose Multiplatform.
- Its bundled FFmpeg lacks parts that IPTV needs, so the native libraries are built by the project.
