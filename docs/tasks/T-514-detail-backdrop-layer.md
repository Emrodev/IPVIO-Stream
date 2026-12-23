# T-514 – Detail page: picture and shades in one layer

## Goal
Scrolling the detail page fills the screen less often. No visible change.

## Cause (performance audit, checked on `dev`)
`DetailScreen.kt` draws the backdrop picture and two or three full-screen shades under the scrolling list in every frame, without a
layer of their own.

## Changes
Picture and shades are one box with an offscreen layer while no trailer hole exists (the way `LiveBackdrop` does it). The trailer
placeholder, which draws nothing itself, stands after this box instead of between picture and shades.

## Not changed
Picture, shades, trailer behaviour.

## Test
No JVM test: the effect is drawing on the device only. Manual steps: B-796.

## Risks
About 8 MB of graphics memory at 1080p while the page is open, also on weak devices (movie page).

## Documentation
`CHANGELOG.md`, B-796.

## Test results
Gradle unit tests and debug build (see the commit). Not run: device, no time or frame was measured.

## Status
Done in code, not device tested.
