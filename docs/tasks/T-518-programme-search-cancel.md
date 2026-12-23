# T-518 – Programme search: stop with the typing, ask the provider later

## Goal
Typing in the search stays smooth; no guide queries for half-typed words.

## Cause (performance audit, checked on `dev`)
`SearchScreen.progMatch` went over all live channels without a cancellation point, and up to 40 short guides were asked 250 ms
after a key.

## Changes
The loop checks for cancellation every 256 channels. The short guides are asked after 550 ms more (800 ms after the last key).
Without channels that need a query nothing is delayed.

## Not changed
Matching, result order, limits.

## Risks
When short guides are missing, the programme hits appear about half a second later.

## Documentation
`CHANGELOG.md` (no register entry).

## Test results
Gradle unit tests and debug build (see the commit); the change is in a composable's coroutine, no new JVM test. Not run: device.

## Status
Done in code, not device tested.
