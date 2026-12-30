# T-739: App icon to choose from

Status: icons drawn, **app part planned, waiting for approval** (manifest components, CLAUDE.md sections 5 and 6).

## Goal

The user chooses the app icon and TV banner in the settings: the current logo (default) or one of seven more.

## Icons

Third set. The maintainer rejected a flat set and most of a 3D set, chose "variants of the current logo" and kept Soft and Night.

- Gold, Platinum, Crimson, Ice, Light: the original emblem (`docs/brand/ipvio-logo-source.png`) in other colours,
  `docs/brand/make_logo_variants.py`.
- Soft, Night: rendered with Blender, scenes `soft` and `disc` in `docs/brand/make_choice_icons.py`. Its other scenes are unused.

Pictures in `docs/brand/icons/`: per icon the adaptive picture (864 px = 108 dp) and the banner (640 x 360); overview `preview.png`.

## Plan

| File | Change |
|---|---|
| `AndroidManifest.xml` | One `activity-alias` per icon, all with target `.MainActivity`, own `icon`, `roundIcon` and `banner`. The launcher filter moves from `.MainActivity` to the aliases; only the alias of the current logo is enabled. `.MainActivity` keeps its name and stays exported, so notifications, Watch Next and preview cards still open it |
| `res/` | Per icon: adaptive icon, icons for Android 7, one-colour version, banner 640 x 360 |
| `AppIconLogic.kt`, `AppIcon.kt` (new) | List of icons; switch with `PackageManager.setComponentEnabledSetting`: enable the new alias first, then disable the others. The system remembers the choice, no new preference |
| Appearance settings | A picker with pictures, from the shared components |
| `Dict*.kt` | Names and texts in all languages |
| Tests, register, docs | Logic test (exactly one icon active), manifest test, new entry B-1151, TESTING, CHANGELOG, DESIGN.md section 5, `docs/WEBSITE.md` |

The logo inside the app stays as it is.

## Risks

- With the update the launcher entry changes its component once for **every** user, also without choosing an icon. Some launchers
  may drop a pinned icon or its position on the home screen. Must be tested as an update over 1.6, not only as a new installation.
- After a switch the launcher may need seconds or a restart to show the new icon; some may move it.
- Fire TV: whether its home screen shows the changed icon or banner is **unverified**.
- `Profiles.restart` uses `getLaunchIntentForPackage`: must always find exactly one enabled alias.
- The settings of Android and the installer always show the default icon.

## Acceptance criteria

- Exactly one launcher entry at any time; the default is the current logo.
- The choice survives a restart of the device and an app update.
- Profile change, notifications, Watch Next, autostart and in-app update work with every icon.

## Manual test steps (after implementation)

1. Install 1.6, pin the app on the home screen, update: the app is still there once and opens.
2. Choose every icon on Android TV, Fire TV and a phone: launcher shows it, only one entry, the app opens.
3. With a changed icon: switch the profile, open a reminder, open a Watch Next card, restart the device.
4. Go back to the current logo.

## Test results

The pictures were rendered and looked at (square, circle, small, banner). No app code changed, no build run, nothing device tested.
