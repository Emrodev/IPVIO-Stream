# T-760 – Ask IPVIO: questions answered inside the app

Working title "Ask IPVIO". Plan only; no code has been written.

## Goal

The user asks a question about the app or a problem ("How do I record a show?", "My channel keeps stuttering") and reads the answer
inside the app, in their language.

- **Without an API key:** the app finds the matching section of the guides and shows it. This works for everyone and offline.
- **With the user's own API key (BYOK):** an AI service writes a short answer from the sections that were found.

Out of scope: movie suggestions, controlling the app, playing titles, and questions that have nothing to do with the app.

## Facts from the code (checked 2027-01-01, `dev` at `1acaa7bb`)

- The website guides are on `gh-pages` in `_src/<lang>.md`, ten languages, about 50 KB each. Every page starts with
  `=== slug | group | keywords`, so there is already a list of search words per language. Sections start with `## ` or, for choices, `= `;
  error codes stand in braces.
- The app has 16 languages (`I18nCore.CODES`). No guides exist for `bs`, `hr`, `sr`, `zh`, `he`, `uk`.
- Help today is a QR code to the website: `HelpUi.kt` (`HelpButton`, `HelpQr`), `HelpLinkLogic.kt` (topics and error codes).
- `MdbListApi.kt` is the pattern for a key that stays on the device: encrypted with `Secrets`, own preferences file, not in the backup,
  nothing stored without a keystore. `ipvio_keys` does travel in backups, so the AI key must not go there.
- Every new network path must pass the VPN kill switch (`NetGate`, `docs/SECURITY.md`).
- `VoiceSearch.kt` offers speech input where the device allows it, not on Fire TV. Phone typing into TV fields exists (T-502).
- `docs/WEBSITE.md` has many open rows. The guides are behind the app in these places.

## Changes

Each step is its own pull request and needs its own go-ahead.

### T-760a: bring the guides up to date (branch `gh-pages`)

Work through the open rows of `docs/WEBSITE.md` in all ten languages. Can run next to T-760b, but T-760b must not be released before it.

### T-760b: search in the guides, no AI

| File | Reason |
|---|---|
| `app/src/main/assets/guide/<lang>.md` (new) | Copy of the guides, so answers match the installed version and work offline. About 500 KB before compression |
| `.claude/scripts/guide-sync.py` (new) | Copies the guides from `gh-pages` and reports when the copy is old. Run while a release is prepared; the copy is never edited by hand |
| `GuideLogic.kt` (new, no Android imports) | Splits the guides into sections; scores them by page keywords, headings and text; returns the best ones or none |
| `AskGuide.kt` (new) | Loads the file of the app language on first use, on a background thread; English for the six languages without guides |
| `AskUi.kt` (new) | Page with input field, microphone where available, answer, and the existing QR code to the full guide. Built with `/ui-system` |
| `SettingsHub.kt`, `HelpUi.kt` | Entry next to the existing help |
| `DictT760.kt` (new) | New texts in all app languages |

### T-760c: AI answer with the user's own key

| File | Reason |
|---|---|
| `AskAiLogic.kt` (new, no Android imports) | Builds the request, reads the answer, maps errors (wrong key, limit reached, no network), limits lengths |
| `AskAi.kt` (new) | One request with OkHttp through the gated client; stores address, model and key like `MdbListApi` |
| `AskUi.kt`, `SettingsHub.kt`, `ApiKeyLogic.kt` | Provider, key, test button, delete button, notice about the data that is sent |
| `PhoneImport.kt` | Key entry on the phone page |

- One format first: the OpenAI-compatible chat interface. It covers Groq, OpenRouter, OpenAI and a local Ollama. No new dependency.
- Groq as the suggested free choice, **after** its limits, terms and model names were read on its own pages. They were not reachable
  from the planning session. Gemini is left out at first: according to a copy of its terms, apps offered to users in the EEA,
  Switzerland and the UK may use only the paid services. Whether this covers BYOK is **unverified**.
- One request per question with the three to five best sections. No conversation history at first.
- The AI is told to answer only from the sections, to keep menu paths as written, to answer briefly in the app language, and to say so
  when the guides hold no answer. When no section is found, no request is sent.
- Any failure falls back to the section found by T-760b.

### Later, not part of this task

A button on error messages that opens the matching section, other API formats, follow-up questions.

## Privacy and security

- Off until the user enters a key. The notice names the service before the first question.
- Sent: the question, the guide sections, the app language. Never sent: playlist addresses, logins, channel names from the app, history,
  device model.
- The user can type private data into the question. The page warns about it, and addresses with login data are removed before sending.
- The key and the questions never go into logs, diagnostics or the backup.
- HTTPS only, except for an address in the local network (Ollama).
- The phone page uses plain HTTP in the local network (known open item). This applies to this key as well.
- The answer is shown as plain text. Links from the AI are not opened.

## Not changed

Existing preferences files and keys, `Backup.NAMES`, page names and error codes of the website, existing phone routes, player, playlist
sources, TV guide. The QR codes stay as they are.

## Decisions for the maintainer

1. Name and place. Recommendation: "Ask IPVIO" as the first entry of the help page in Settings; no entry in the main menu at first.
2. Release T-760b on its own first. Recommendation: yes, it helps everyone and shows whether the search is good enough.
3. Only questions about the app. Recommendation: yes; answers to general questions cannot be checked against the guides.
4. The six languages without guides. Recommendation: show English and say so; with a key the AI answers in the app language.
5. Keep the key out of the backup. Recommendation: yes, as with MDBList; it has to be entered again on a new device.

## Acceptance criteria

1. A list of at least 50 real questions (from issues and task files, in at least English, German and Turkish, with everyday wording) is a
   JVM test. The right section is among the first three for at least 90 %.
2. A question without a match says so and offers the QR code; nothing is sent.
3. Without a key the page works offline, and no AI setting is needed.
4. With a key, one question sends exactly one request, and its body holds only what "Privacy and security" allows (JVM test).
5. Wrong key, limit reached and no network each show a clear message and the section that was found.
6. With the VPN kill switch closed, no request leaves the device.
7. The key is not in a backup file, in the log or in diagnostics.
8. The page can be used with the remote only, on a phone, and with text at the largest size.
9. App start does not get slower: the guides are read only when the page opens.

## Risks

- Outdated guides give wrong answers. Countered by T-760a and the sync report.
- The AI can still be wrong. The section it used stays visible under the answer.
- Free services change limits, models and terms without notice. Address and model stay editable.
- The search may miss everyday wording; the keyword lines of the guides are extended where the test shows gaps.
- The APK grows by the packed guides (size to be measured).

## Documentation

`CHANGELOG.md`, `docs/FEATURES.md`, `docs/FUNCTIONS.md`, `docs/SETTINGS.md`, `docs/FAQ.md`, `docs/PRIVACY.md`, `docs/SECURITY.md`,
`docs/TESTING.md`, a new entry in `docs/BEHAVIOUR-REGISTER.md`, a row in `docs/WEBSITE.md` (new guide page, page `privacy`), and
`docs/RELEASE.md` for the sync step.

## Test results

Not run. No code yet.

## Status

Needs maintainer approval before implementation (new visible feature, key storage, new network path, phone page).

planned
