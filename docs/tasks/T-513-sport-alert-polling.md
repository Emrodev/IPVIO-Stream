# T-513 – Sports notifications: ask only the leagues that matter

## Goal
Much less network traffic and parsing while a favorite team is marked, also during streaming. Notifications stay on time.

## Cause (performance audit, checked on `dev`)
`SportAlerts.run` asked every team league (39) every 30 to 60 s as soon as one favorite team was marked.

## Changes
`SportAlertPlanLogic`: full round every 30 minutes and after a change of favorites, picked games or day; in between only leagues with
a watched game that runs or starts within 15 minutes, and leagues that did not answer.

## Not changed
Loop timing (30 s with a running game, else 60 s), reminders, delay, notification texts, stored settings.

## Risks
- A game that the provider adds or moves earlier with less notice than the next full round (up to 30 minutes) is noticed late.
- After a full round an unanswering league is asked every round until it answers (as before).

## Documentation
`CHANGELOG.md`, B-795.

## Test results
See the commit; Gradle unit tests and debug build. Not run: device, live score data.

## Status
Done in code, not device tested.
