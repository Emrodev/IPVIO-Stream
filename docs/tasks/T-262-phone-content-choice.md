# T-262: Choose groups and languages on the phone

Status: in progress (step 1 done, steps 2 to 5 open)
Plan agreed with the maintainer (see also the plan in this chat): the TV waits on the content choice while the phone
chooses; when the phone page opens it receives what the TV has chosen so far; "Done" on the phone sends the choice back.

## Goal

After a playlist is added, the content choice (languages and category folders) can be done on the phone with the
remote browser page: fast sorting, search by title, group, country or language, and one-tap helpers (e.g. filter "DE",
then "Select all" keeps all shown German groups).

## Steps

1. **Logic (done in this branch)**: `PhoneContentLogic.kt` (pure): keep set from the phone form ("0,3,7", numbers
   only, range checked), excluded set <-> keep set, whole-word code filter ("DE" matches "DE | Kinder" but not
   "DEUTSCH"), search plus code filter, select / clear all for what is shown. Tests: `PhoneContentLogicTest.kt`.
2. **Phone page and server route**: `/choose` in `PhoneImport.kt` (new route; existing routes unchanged). GET shows the
   categories with the current choice, POST takes `keep=` and the 4-digit code. Texts in English (as on the other
   phone pages, B-022).
3. **TV waits**: `ContentPicker` shows "Choose on the phone" with address and code while the phone is open; the TV
   applies the answer from the phone. The TV keeps its own screen as fallback.
4. **Phone design**: search at the top, quick filters (code, All, None), large touch targets, one "Done" button.
   Applied to the remote browser page (`RemoteBrowse` / `RemoteUi`) with the design rules of `docs/DESIGN.md`.
5. **Docs**: behaviour register entry (markers, device test steps), CHANGELOG, TESTING.md row.

## Affected files

- `app/src/main/java/com/ipvio/stream/PhoneContentLogic.kt` (new, step 1)
- `app/src/test/java/com/ipvio/stream/PhoneContentLogicTest.kt` (new, step 1)
- Steps 2 to 5: `PhoneImport.kt`, `ContentChoiceScreen.kt`, `PlaylistStore.kt` (ContentAsk), `RemoteBrowse.kt`,
  `RemoteUi.kt`, `docs/BEHAVIOUR-REGISTER.md`, `docs/TESTING.md`, `CHANGELOG.md`

## Risks

- Phone pages use plain HTTP on the local network with a 4-digit code (CLAUDE.md section 10, known open item).
- Choices must not be lost when the phone closes without "Done": the TV keeps its own state.
- Category numbers are only valid for the list the TV sent: the phone page must be built from the same list.

## Tests

- Step 1: JVM test `PhoneContentLogicTest` written. Not run here: the compile closure of `ContentChoiceLogic`
  (Kind, LoadLogic, ParseFastLogic, Models) does not compile on the JVM alone. Syntax check of the two new files
  passed. CI (`build.yml`) runs the unit tests.
- Device: not yet (phone page and TV waiting screen come in steps 2 to 4).

## Documentation needed

Behaviour register entry, CHANGELOG line, TESTING.md row (after steps 2 to 4).
