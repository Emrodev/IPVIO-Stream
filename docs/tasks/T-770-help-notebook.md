# T-770 QR code for the NotebookLM help notebook on Settings > Help

Issue #699.

## Goal
A second way to help: the AI notebook that answers from the app's documentation, next to the help website.

## Change
- `HelpUi.kt` (`HelpPage`): order "Ask Vio", website, notebook. TV: the two QR codes side by side, the notebook with its address,
  title and note. Phone and tablet: a second button.
- `HelpLinkLogic.kt`: the notebook address. `DictT770.kt`: three texts. `docs/PRIVACY.md`: one section.

## Decisions
- Side by side on TV: below "Ask Vio" nothing takes the cursor, so a remote could not scroll to a second code below the first.
- The website code is now 160 dp instead of 220 dp, so both fit.

## Open, for the maintainer
- Confirm that the notebook is meant to be public and that viewers may ask questions.
- The notebook's sources have to be refreshed with each release.
- The website needs the privacy line too (`docs/WEBSITE.md`).

## Acceptance criteria
B-1187.

## Test results
`DictT770Test`. Pictures with Robolectric (TV). Neither code was scanned, the notebook was not opened. Not device tested.

## Device steps
1. TV: Settings > Help: "Ask Vio" first, below it both QR codes, fully visible.
2. Scan each code with a phone: the website and the notebook open. Type the shown notebook address into a browser: the same notebook.
3. Phone or tablet: Settings > Help: both buttons open the browser.

## Status
Done in code. Next: device steps.
