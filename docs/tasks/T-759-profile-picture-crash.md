# T-759 "Choose picture" closes the app on phone and tablet

## Problem
In 1.7, Settings > Profiles > "Choose picture" closes the app on a phone, for every profile.

## Cause
`PageWindow` draws the window inside the page on touch devices. The settings page is an item of a scrolling list, and the
picture window scrolls itself without a largest height, so Compose stops with an infinite height constraint.

## Change
- `ProfilePicture.kt`: `ProfilePictureDialog` uses `AppDialog` with `WindowCard(scroll = true)`, like the Kids profile windows.

## Acceptance criteria
B-1127.

## Risks
On TV the window now has the system's darkening and window animation, as the Kids profile windows have.

## Test results
Device-only behaviour (Compose layout), so no JVM test.

- Phone emulator (Android 16), `dev` without the fix: "Choose picture" closes the app, `IllegalStateException: Vertically
  scrollable component was measured with an infinity maximum height constraints`.
- Phone emulator with the fix: the window opens in landscape and portrait, a picture is set on the main and on a Kids profile and
  is still there after a restart.
- TV emulator (Android 14) with the fix, remote only: the cursor starts on the current picture, every row is reached, OK sets
  the picture and returns to the button, Back closes the window.
- Not tried on a real device.

## Status
Done in code. Device test open.
