# T-772: new donation text

## Problem
The maintainer asked for a new donation text, with an exact English wording, in the app and on GitHub.

## Cause
Not a defect: a wording change.

## Change
- `Donate.kt`: heading "Support the project" and the new paragraphs. The links stand beside the QR code (below it on a phone held upright), Ko-fi first as in the wording.
- `DictT772.kt` (new, registered in `Lang.kt`): German keys, English as given without Markdown, 14 more languages.
- `RestTouchLogic.kt`: `donateClosingFocus`.
- `README.md`: section "Support the project" with the text verbatim (one line break added between the two links, so GitHub shows two lines).

## Decisions
- New keys; the old rows stay in the dictionaries (protected, now unused).
- The label "Ko-Fi" is now "Ko-fi", and Ko-fi stands before PayPal, as in the wording. The QR code is still the PayPal link.
- "(GPL-3.0)" is no longer part of the donation text.
- The closing lines are a focus stop only on a TV where they end below the screen. Without it they cannot be reached by remote at the largest sizes.
- `.github/FUNDING.yml` holds only the links (unchanged). The website has no donation text (searched `gh-pages`), so no row in `docs/WEBSITE.md`.

## Acceptance
English page shows the wording; other languages show a translation; links and QR code unchanged; everything reachable with a remote.

## Risks
Translations written by the assistant, not checked by native speakers. The heart sign depends on the emoji font of the device.

## Test results
- JVM: dictionary, coverage, settings and `RestTouchLogicTest` tests, 731 run, 0 failed. behaviour-check (0 missing), ui-check, focus-check and untranslated-check clean; protected-check and english-check show nothing from this task.
- Robolectric pictures: TV 960x540 dp and phone upright 392x850 dp in all 16 languages at normal size; largest text, and largest text with largest display size, in a few languages. Key run at the largest sizes: Down scrolls to the closing lines, a second Down goes to the Back arrow.
- Not tried: swiping on the phone, phone in landscape, tablet.

## Device steps
1. TV: Settings > Donate. The whole text, the QR code and both links are on one screen; the cursor is on the Back arrow.
2. TV, largest display size and "Very large" text: press Down: the page scrolls to the closing lines. Press Down again: back to the Back arrow.
3. Scan the QR code: PayPal opens.
4. Phone held upright: Settings > Donate, swipe to the end; tap "Ko-fi" and "PayPal": the browser opens the link.
5. Switch the app language to German: the page is in German.

## Status
Done in code. Device test open (TV and phone).
