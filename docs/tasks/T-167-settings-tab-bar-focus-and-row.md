# T-167 – Settings tab bar: focus returns to the open tab, one row

Status: **IMPLEMENTED (9 Dec 2026), not compiled, not device tested.**

## Change
`SettingsTabs.kt` (`SettingsTabBar`): the wrapping `FlowRow` becomes one `Row` with `horizontalScroll`; `focusProperties { onEnter }` sends focus entering from above or below to the open tab (a `FocusRequester` on the selected tab). Left/Right inside the bar are untouched. Stored data unchanged.

## Risks (unverified, no compiler)
- `onEnter`/`cancelFocusChange` API names of the Compose version in use; `chosen.requestFocus()` inside `onEnter` may need a check on device.
- Very long tab lists rely on the focus scrolling the row into view.

## Tests
Compose focus behaviour, no pure logic: manual steps in B-176.
