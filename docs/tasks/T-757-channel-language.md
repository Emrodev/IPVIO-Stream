# T-757 – Sports Hub: channels of a game by language

Session 2 of the Sports Hub plan. The short plan and the choices below are **not yet confirmed by the maintainer**
(see "Decisions for the maintainer to confirm").
IDs: B-1175, TESTING T757. Branch `feature/t-751-channel-language`.
The session text planned T-751, B-1166 and T751. Another open pull request (677) took these numbers first, so this task uses
the reserved next free ones. The branch keeps its name.

## Goal

When several channels show a game, the ones in the user's language come first.

## Facts from the code (checked 2026-12-31)

- `SportWatch.resolve` returns the hits in the order chosen by hand, TV guide, channel name, and stores them with a signature.
- `Item.lang` holds the language tag found by `LangTagLogic` (`?` = unknown).
- `LangVersions.pref()` gives the audio language, the second audio language, then the app language.
- The Channels tab and the choice window of the calendar order with `SportShowGroupLogic.channelOrder`.
- The page "Channels for this game" is `WatchPage` in `SportWatch.kt` (the plan named `SportChannelShows.kt`).
- The settings name Croatian, Serbian and Bosnian (`hr`, `sr`, `bs`); channel tags only have `yu`.

## Changes

- `SportChannelLangLogic.kt` (new, pure): rank of a language, order of the hits, language name of a row.
- `SportWatch.kt`: `resolve` orders the hits (also the partial results while the sports channels are still being filtered);
  the preferred languages are part of the stored signature; `WatchPage` shows the language in front of the reason, and on a
  narrow screen that line may take two lines.
- `SportShowGroupLogic.channelOrder`: the language after favorites and recently watched, before the quality.
- `SportChannelShows.kt`: `orderedShows` and `CalendarPick` pass the language.

## Behaviour

- Order: assigned by hand, audio language, second audio language, app language, unknown, others. Inside a group as before.
- The language counts before the source: a channel found by its name in the user's language stands before a TV guide hit in
  another language, so "Watch live" starts it.
- Without an audio setting the app language counts, so the order can change for everyone.
- The language is shown only on the page "Channels for this game", not in the choice window.
- No setting, no stored key, no request, no new text (language names come from `LangTagLogic.NAMES`). No channel is hidden.

## Decisions for the maintainer to confirm

1. The language counts before the source of a hit (see above), as the session text describes.
2. No language name in the choice window of the calendar and the Channels tab.
3. Croatian, Serbian and Bosnian count for the channel tag `yu`.
4. The app language counts without any audio setting, so the change is visible to all users (CLAUDE.md section 6: a visible
   effect on existing users needs the maintainer's approval).

## Not changed

Matching rules, `ipvio_sportfix`, the rules of `LangTagLogic`, `SportBar.kt`, `SportHub.kt`, player, playlist sources.

## Acceptance criteria

1. German first and English second in the settings gives German, English, unknown, others.
2. A channel chosen by hand is still first.
3. No language tag at all gives exactly the order as before.
4. No new work on the main thread (the order is applied to the few hits of a game).

## Risks

- The language comes from tags in name and category and can be wrong or missing. Unknown therefore ranks before a known
  foreign language.
- "Watch live" and alerts can start another channel than before.

## Test steps (device, not done)

1. Fire TV: audio language German, second English. Open a running game with several channels > hold OK or the game page >
   channels. Expected: German channels first, then English, then channels without a language, then others; each row with a
   known language starts with its name. Focus on the first row; Up and Down reach the header keys and every row.
2. "Watch live" starts the first channel of that page.
3. Assign a foreign channel by hand: it stands first. Remove it with the X key: it returns to its place.
4. Change the audio language to French, go back to the game: French channels first, without a restart.
5. Channels tab > a game with several channels: a favorite and a recently watched channel stay first, then the language.
6. Calendar ("All sports channels") > a game with several channels: the same order in the window; no language name there.
7. Phone and tablet: the rows of "Channels for this game" show the language and stay readable; the X key of an assigned
   channel is easy to hit.

## Test results

Run in the cloud session on 2026-12-31:

- `testDebugUnitTest assembleDebug`: see the pull request for the numbers. Android Lint not run.
- behaviour-check, ui-check, focus-check, untranslated-check, protected-check, english-check.
- Pictures of the real code (Roborazzi on Robolectric, temporary test, not committed): TV, phone, tablet, Arabic, large text,
  before and after. Checked there: order with one and two audio languages, untagged channel, cursor on a lower row.
- `/impeccable audit` of the page: 15/20. Fixed: the second line was cut at large text on a phone. Open, not part of this task:
  "Add channels" is cut off on a phone at large text (existed before); a language name in another script is read by TalkBack
  with the app's voice; the second line is 12.5 sp.
- Not checked: the focus looks "Accent colour" and "Outline only", the other styles, phone in landscape, TalkBack.
- Found on the way, not fixed: `docs/redesign/tools/AppShotTest.kt.txt` still names `MainActivity::class` (a class only until
  T-740), so `shots.sh` does not compile on `dev`.

## Status

Implemented, not device tested.
