# T-741 Competitor watch: weekly check of open-source IPTV apps

Status: **open (recurring)**. Analysis only. No code change until the maintainer approves a feature (CLAUDE.md sections 6 and 7).

## Goal

Every Wednesday, check the six repositories below for new features, releases and changes. For each new idea, decide whether IPVIO should:

- **copy** it (idea only, own implementation),
- **adopt** it (code reused, only if the licence allows it),
- **improve** it (the idea works better in IPVIO), or
- **skip** it (does not fit, needs a protected-area change, or has a security or licence problem).

Put every idea that fits IPVIO into the list in this file, with the reason it helps.

## Repositories watched

| Repo | Licence | Notes |
|---|---|---|
| opentvproject/opentv | GPL-3.0-or-later | Kotlin, Compose, Media3. Closest in stack. |
| ohmybahgosh/TiviBro | MIT | Mainly LG webOS; Android TV side is Kotlin, Compose, Media3. |
| NoXqc/VesperTV | GPL-3.0 (App Store exception) | Flutter, not Kotlin. Ideas only for code. |
| Amitk2108/tiviate (now TVphile) | GPL-3.0 | Kotlin, Compose for TV, Media3, Room. |
| Davidona/StreamVault-IPTV | **Source-available, non-commercial (not open source)** | **Do not copy code.** Ideas only, and check the licence first. |
| ProdigyV21/ARVIO | Apache-2.0 | Kotlin, Compose. Code may be reused with attribution (GPL-3 compatible). |

Facts come from the public README pages (fetched 2027-01-01, unverified against the code). Commit dates were not visible on the pages.

## Feature ideas that fit IPVIO

Effort and risk: S = small, M = medium, L = large. "Approval" = needs the maintainer's approval (CLAUDE.md section 6).

| # | Idea | Seen in | What it brings IPVIO | Fit with IPVIO | Effort / risk | Decision |
|---|---|---|---|---|---|---|
| 1 | Live rewind / timeshift window (15 min to 2 h) | TVphile, StreamVault, opentv | Pause and go back in live TV without a recording | Already planned as T-527 (live rewind 4 h). Use their UI and range options. | L, player core, approval | improve (extend T-527) |
| 2 | Multiview, up to 4 streams | opentv, TiviBro, VesperTV, TVphile, StreamVault | Sports and news at once; very often requested by IPTV users | New feature. Needs decoder load checks on weak boxes (T-070 performance setting). | L, player core, approval | copy, after a design decision |
| 3 | Picture-in-picture on Android TV and phone | opentv, TiviBro, TVphile, VesperTV | Watch a second channel small while the main one plays | Fits the multiview work; can come first as a small window. | L, player core, approval | copy (with #2) |
| 4 | Skip intro / skip credits button | VesperTV, TiviBro (summary only) | Faster series watching; the button only shows when a chapter marker exists | Needs chapter data from the source; not all IPTV feeds have it. Show only when present. | M, approval (player) | copy, check data sources first |
| 5 | Sync between devices by code, no account | TVphile (end-to-end encrypted), VesperTV (up to 4 devices), opentv (device-to-device) | Settings and favourites on a second TV without Google Drive | IPVIO has Drive backup (DriveSync.kt) and phone pairing. A code-based sync would be a second way to move data. | L, security, approval (section 6, phone-to-TV transfer) | improve later; needs a security review first (SECURITY.md) |
| 6 | Simkl scrobbling (next to Trakt) | VesperTV, TVphile, ARVIO | Users of Simkl can keep their history | IPVIO has Trakt (T-030, T-031). Simkl would be a second service in the same pattern. | M, new network and credentials (approval, section 10) | copy, after Trakt checks are stable |
| 7 | "Starting soon" / release calendar (Radar) | TVphile (Radar), ARVIO (release calendar) | Shows upcoming shows and films on one screen | IPVIO has reminders (T-600, T-701) and a Search/Guide base. Could reuse both. | M, UI (design system, section 19) | improve (extend reminders) |
| 8 | Sound levelling and dialogue boost | TiviBro (dialogue boost) | Clearer speech on TV | IPVIO has sound levelling planned (T-028). Dialogue boost is an extra audio filter. | M, player core, approval | improve (extend T-028) |
| 9 | Frame-rate matching on playback | ARVIO (automatic) | Smoother film playback on TVs that support it | IPVIO has a frame-rate probe (T-270). Check whether it already switches the display mode. | S–M, player, approval | improve (check T-270 first) |
| 10 | OLED pixel-shift / screensaver | TiviBro | Protects OLED TVs from burn-in on long live TV sessions | Small, visible, no player change. Needs design check (DESIGN.md). | S, UI | copy |
| 11 | Encrypted backup file | TiviBro (summary only) | Backup cannot be read without a password | IPVIO has backup and protected full backup (T-668). Compare before changing. | M, storage format, approval | improve (check T-668 first) |
| 12 | Live subtitle translation with the user's own API key | StreamVault, ARVIO (own key or premium) | Subtitles in more languages | Uses an external key, so request_credential and a privacy review are needed. | L, security, approval | skip for now |
| 13 | Cast to Chromecast / DLNA | opentv, StreamVault | Send playback to another screen | New dependency and network path; the phone remote (T-660 area) is a related start. | L, dependency, approval | skip for now |
| 14 | Recording to USB or network folder, series recording | VesperTV, TVphile, StreamVault | Recording for users without Drive | IPVIO has recordings (T-575, T-707 planned, T-710 network folder). Compare and extend. | L, approval | improve (extend T-707, T-710) |

## Ideas we do not take

- **Provider passwords in readable backups** (StreamVault README warns about this). IPVIO must keep secrets out of backups (CLAUDE.md section 10).
- **Code from StreamVault**: licence forbids commercial use and it is not open source. Ideas only.
- **Stremio add-ons and debrid streams** (StreamVault, ARVIO). Large scope, legal and provider questions. Not a fit for IPVIO's IPTV focus.
- **Plex, Jellyfin, Emby as media hub** (opentv, TiviBro, VesperTV, TVphile, ARVIO). Jellyfin is already planned as T-709. Plex and Emby: no task; revisit only on request.
- **AI voice assistant** (VesperTV, TVphile). Needs a cloud service and a user key. Not planned.

## Overlap with existing tasks

Several ideas extend work that is already planned: T-527 (live rewind), T-028 (sound levelling and second EPG source), T-270 (frame rate), T-668 (protected backup), T-707 (planned recordings), T-710 (network folder), T-709 (Jellyfin), T-030/T-031 (Trakt). Extend those tasks instead of starting new ones.

## Weekly check (every Wednesday)

1. Check each repository: new releases, commits since the last check, README feature list changes.
2. Add new ideas to the table above with: source, what it brings, fit, effort, decision.
3. Mark anything that needs a protected area or approval (CLAUDE.md section 5 and 6).
4. Do not implement anything from this list without the maintainer's approval.
5. Write the date of the check in the log below.

## Check log

- 2027-01-01: first pass over the README pages (six repos). Commit and release dates not visible; to be added on the next check via the GitHub releases page.

## Test steps

Not applicable: analysis only. No app code changes.

## Documentation needed

None for this task. Ideas that become tasks get their own documentation in their own task.

## Risks

- Public README pages may describe features that the code does not have. Check the code or a running build before a decision.
- StreamVault's licence is not open source; copying its code would break the licence.
