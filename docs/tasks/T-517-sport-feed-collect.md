# T-517 – Sports Hub: collect league answers before building the pages

## Goal
Opening the Sports Hub builds its overview a few times instead of once per league answer.

## Cause (performance audit, checked on `dev`)
`SportHub.kt` published a new list of games after every single league answer; each one rebuilds the overview.

## Changes
Answers are collected for 200 ms, then published once (`SportFeedLogic`).

## Not part of this task
The audit also named a double match of channels against guide shows. On `dev` there is only one place that does it
(`SportWatch.guideScan`, stored for 30 minutes); the former `SportTab.kt` is gone. Nothing changed there.

## Risks
Games appear up to 200 ms later.

## Documentation
`CHANGELOG.md` (no register entry: no behaviour a user can tell apart).

## Test results
`SportFeedLogicTest`; Gradle unit tests and debug build (see the commit). Not run: device, no time was measured.

## Status
Done in code, not device tested.
