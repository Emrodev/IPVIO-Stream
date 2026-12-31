# T-758 – Sports Hub: lead time and notifications for reminders

Session 3 of the Sports Hub plan. IDs: B-1176, TESTING T758. The plan had T-752, B-1167 and T752; pull request #678 uses them already, so the next
numbers were taken. The branch name and the first commits keep T-752. The short plan was confirmed by a contributor, not by the maintainer.

## Goal

Choose how early a reminder comes, and get it with the app closed.

## Behaviour

- Settings > Sports Hub > Alerts > "Remind me": 5, 10 (default), 15 or 30 minutes before the start. It counts for marked games and shows and for
  "Your team plays soon". New key `lead` (number, minutes) in `ipvio_sportalerts`, per profile; "Reset all settings" sets 10.
- App in front: the card, as before. App in the background, in the small window or closed: a notification. Both take the reminder off the same list, so
  it comes once. A tap opens the channel of a show; for a game it opens the app.
- The alarm is set again when a reminder is set or removed, when the lead or the switch changes, after a reset, at the start of the app (a profile
  switch restarts it) and after a restart of the device.
- "Reminder for games you marked" off: no notification. Only the active profile counts; a Kids profile gets none.
- The app asks for the notification permission when a reminder is set, as in Live TV. Without it the reminder stays for the card, which still shows up
  to 30 minutes after the start.

## Decisions for the maintainer to confirm

1. A game marked inside its lead (starts in 20 minutes, lead 30) is reminded of at once, as before and as in Live TV.
2. In Simple mode the notification comes too. The card inside the app stays off there, as before.

## What the code showed

- The loop in `SportAlerts.run` goes on while the app is in the background. It took due reminders off the list although nobody could see the card. Now it
  only takes them while the app is in front.
- `SportAlertPlanLogic` asks a league with a waiting game every 5 minutes and only from 15 minutes before the start every minute. "Plays soon" is
  now checked against the games of the last answer (`Ahead`), so 30 minutes are on time **without additional requests**.

## Files

`SportReminderLogic.kt`, `SportAlertPlanLogic.kt`, `SportAlerts.kt`, `SportReminderAlarm.kt` (new), `Live.kt` (receiver; alarm and notification code shared),
`General.kt` (restart), `MainActivity.kt` (alarm at the start), `SportUi.kt`, `SportChannels.kt` (permission), `SportSettings.kt`, `SettingsHub.kt` (search),
`BackupCheckLogic.kt`, `DictT758.kt` (new), `Lang.kt`. No new manifest component, permission or dependency.

## Limits

- A game that was moved keeps the stored time.
- Without the permission for exact alarms the system may deliver a few minutes late, as in Live TV.
- A force-stopped app gets no alarms until it is opened again.
- In Simple mode a reminder that is due while the app is in front is used up without a card (as before).
- Whether Fire TV shows the notification is **unverified**.
- Not part of this task: reminders for all games of favorite teams, score alerts with the app closed (both need regular background requests).

## Test results

Run on 2026-12-31 in the cloud container:

- `testDebugUnitTest` 5,410 tests, 0 failed, 3 skipped; `assembleDebug`. Android Lint not run.
- Check scripts (behaviour, ui, focus, untranslated, protected, english) clean.
- Robolectric on the real code, not part of the repository: alarm time after marking, changed lead, switch off and on, removed reminder; no notification in
  front; without the permission the reminder stays; closed = one notification with the channel of the show, for a game without one; alarm after a restart of
  the device; reset to 10 minutes. This is no device test: standby, exact alarms and the display of the notification are not covered.
- Pictures of the page before and after: TV, upright phone, tablet, Arabic with large text. The choice in the list and the cursor after closing it were only
  read in the code (existing `SelectRow`).

Audit of the page (`/impeccable audit`, native): 17/20. Accessibility 3, performance 4, theming 4, platform 3, adaptivity 3.

- Fixed: the first title of the row was cut off on an upright phone; now "Remind me", as in Live TV. The second explanation is shorter.
- Open, outside this task: `SelectRow` shows its title on one line and cuts a longer one; its open list covers the title of the row.
- Found on the way: `docs/redesign/tools/AppShotTest.kt.txt` still names `MainActivity`, the class is `AppActivity` since T-740, so `shots.sh` does not
  compile. Changed only in a throwaway copy.

## Device steps (**not device tested**)

Fire TV stick, a Google TV, one phone, one tablet.

1. Settings > Sports Hub > Alerts: "Remind me" is under "Reminder for games you marked", shows "10 min before", OK opens the four choices, Back closes
   them and the cursor is on the row. The settings search finds "Reminder for games you marked" and opens this tab.
2. Android 13 or newer, permission not given yet: mark a game. The system asks once; the cursor is on the game afterwards.
3. App in front, lead 5: mark a game. The card comes 5 minutes before the start, no notification.
4. Home key, app in the background: the notification comes, no card when you return. Then the same with the app swept away from the recent apps.
5. Mark a show on the Channels tab, close the app: a tap on the notification opens its channel. For a game the app opens.
6. Device in standby before the reminder is due; note whether and when it comes.
7. Mark a game, restart the device, do not open the app: the notification comes.
8. Change the lead from 10 to 30 with a game in 40 minutes: it comes 30 minutes before. Remove the reminder: nothing comes.
9. Switch "Reminder for games you marked" off: nothing comes. On again before the start: it comes.
10. Profile A has a reminder, switch to profile B: nothing comes. Back to A: it comes.
11. A favorite team plays, lead 30, app open: "Your team plays soon" comes 30 minutes before, once.
12. Fire TV: where does the notification appear, if at all?
13. Live TV reminders still work: card in the app, notification with the app closed, a tap opens the channel.
