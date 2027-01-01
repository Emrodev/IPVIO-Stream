# T-760 – Ask IPVIO: questions answered inside the app

## Status (2027-01-01): AI part removed, guide search kept

- Maintainer decision 2027-01-01: the AI answers with the user's own key (T-760c, T-760d) are removed again. Reason: a key on the
  user's side is too much effort for the user. The guide search (T-760b, B-1177) stays.
- Removed: `AskAi.kt`, `AskAiKeys.kt`, `AskAiLogic.kt`, `AskPageLogic.kt`, `DictT760d.kt`, their tests, `docs/redesign/tools/AskAiShotTest.kt.txt`,
  the tab "Ask Vio" in Settings > API keys, the AI fields on the phone page, the keys in `Config.savePhoneKeys`, the preference `ipvio_askai`
  (never in a release), behaviour B-1178 and the AI sections of the docs.
- Kept: `AskUi.kt` (search only), `AskGuide.kt`, `GuideLogic.kt`, `DictT760.kt`, `HelpUi.kt`, B-1177. No network, no key, no AI.
- Possible future work, not planned: a way to ask the guides that needs no user key. Needs a new decision (CLAUDE.md section 6).
- The sections below describe the AI plan as it was. They are history, not the state of the app.


Working title "Ask IPVIO"; on screen "Ask Vio" since the decision below. 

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

### T-760c: AI services and key storage, no UI (next to T-760b)

| File | Reason |
|---|---|
| `AskAiLogic.kt` (new, no Android imports) | Services, request bodies, answers, error kinds (wrong key, limit reached, no network, service error), length limits, removal of addresses with login data |
| `AskAi.kt` (new) | One OkHttp request through the gated client; stores service, model and one key per service like `MdbListApi` |

- **Gemini, Claude and Groq** can be chosen, each with the user's own key (maintainer decision, 2027-01-01). A key per service is kept; one
  service is active.
- Groq and Gemini have an OpenAI-compatible chat interface, Claude has its own Messages API: two formats. To be verified on the pages of
  the services, like default models, free limits and terms. No new dependency.
- Gemini: according to a copy of its terms, apps offered to users in the EEA, Switzerland and the UK may use only the paid services.
  Whether this covers BYOK is **unverified**. The result is reported to the maintainer before a release. (Read in T-760c, see "What the Gemini
  terms say".)
- One request per question with the three to five best sections. No conversation history at first.
- The AI is told to answer only from the sections, to keep menu paths as written, to answer briefly in the app language, and to say so
  when the guides hold no answer. When no section is found, no request is sent.
- Returns error kinds, not texts, so it needs no dictionary and shares no file with T-760b.

### T-760d: AI answer on the page (after T-760b and T-760c)

| File | Reason |
|---|---|
| `AskUi.kt`, `SettingsHub.kt`, `ApiKeyLogic.kt` | Choice of the service, key, test button, delete button, notice about the data that is sent, answer with the section it used |
| `PhoneImport.kt` | Key entry on the phone page (new fields on the existing page) |
| `DictT760d.kt` (new) | New texts in all app languages |

Any failure falls back to the section found by T-760b.

Gemini: the notice at the key field is visible before a key is saved, also on the phone page (see "What the Gemini terms say").

### Later, not part of this task

A button on error messages that opens the matching section, other services (OpenRouter, OpenAI, Ollama), follow-up questions.

## T-760c: findings on the services (read 2027-01-01)

The pages on `ai.google.dev` now redirect to `aistudio.google.com/docs`; they were read there. No call with a key was made.

| | Gemini | Claude | Groq |
|---|---|---|---|
| Address (POST) | `https://generativelanguage.googleapis.com/v1beta/openai/chat/completions` | `https://api.anthropic.com/v1/messages` | `https://api.groq.com/openai/v1/chat/completions` |
| Key | `Authorization: Bearer` | `x-api-key`, with `anthropic-version: 2026-10-21` | `Authorization: Bearer` |
| Default model | `gemini-3.5-flash-lite` (stable, no shutdown date announced) | `claude-haiku-5-5` | `openai/gpt-oss-20b` (production model) |
| Price per 1M tokens, input / output | free plan: free; paid: $0.30 / $2.50 | $0.10 / $0.50 (prompts up to 100,000 tokens) | $0.17 / $0.36 |
| Free limits | exist, the numbers are only shown in the account; per project, the day ends at midnight Pacific time | no lasting free plan found, **unverified** | 10 requests/min, 100 requests/day, 8,000 tokens/min, 200,000 tokens/day, per organization (see below) |
| Use of the data | free plan: used to improve products, people may read it; paid plan, **and every plan for people in the EEA, Switzerland and the UK**: not used for that | no training on customer content | not kept by default; up to 30 days for faults or abuse, can be switched off in the account |
| "Not for consumer use" in the terms | yes | yes | yes |
| Age | 18, and no app "likely to be accessed by" people under 18 | not looked up | 18 |

Sources:

- Gemini: https://aistudio.google.com/docs/openai, `/models`, `/models/gemini-3.5-flash-lite`, `/pricing`, `/rate-limits`, `/deprecations`, `/thinking`,
  `/api-errors`, `/api-key`, and `/terms` (effective 2026-03-23).
- Claude: skill `claude-api`, https://platform.claude.com/docs/en/about-claude/pricing, `/en/models/overview`, `/en/api/errors`, `/en/api/versioning`,
  `/en/api/rate-limits`, and https://www.anthropic.com/legal/commercial-terms (effective 2025-06-17).
- Groq: https://console.groq.com/docs/api-reference, `/docs/models`, `/docs/rate-limits`, `/docs/errors`, `/docs/reasoning`, `/docs/deprecations`,
  `/docs/your-data`, and `/docs/legal/services-agreement` (2026-06-22).

### What the Gemini terms say

Exact words of the terms: "You may use only Paid Services when making API Clients available to users in the European Economic Area, Switzerland, or the
United Kingdom." An API client is "a website, application, or other service". The Gemini API counts as paid "only when accessing the API through a
Cloud Project associated with an active billing account". Also: "for developers building with Google AI models for professional or business
purposes, not for consumer use", and no use in an app that "is likely to be accessed by individuals under the age of 18".

- The terms have **no exception for an app in which users bring their own key**, and do not mention the case. Whether the sentence binds the maker of
  such an app, its user, or both is **unverified**. A search of Google's developer forum showed the same question several times and no binding answer.
- Read strictly, a key of the free plan may not be used in this app in the EEA, Switzerland and the UK, and the age sentence is a problem for an app
  for families in every country. This is not legal advice.
- **Decision of the maintainer (2027-01-01): Gemini is offered, with a notice at the key field** (T-760d). The notice says that in the EEA,
  Switzerland and the UK the key has to belong to a Google project with billing switched on, and that Gemini is for people from 18 years on. The app
  cannot see whether a key belongs to a paid project, so it can only say so. How Google reads its terms for users' own keys stays unverified.
- "Not for consumer use" stands in the terms of all three services, so the question of private users is not one of Gemini alone.

### Unverified

- Groq heads its table of low limits "base limits for the Developer plan", while its models page gives that plan 250,000 tokens per minute. The low
  numbers are taken for the free plan.
- Whether Groq counts the reserved output against the tokens per minute. The length limits are chosen so that both together stay below 8,000.
- Gemini's page of the OpenAI format names no field for the length of an answer, so none is sent; the instructions ask for at most 120 words.
- Gemini documents 401 for a wrong key. 400 with the reason `API_KEY_INVALID`, and an error inside a list, are handled as well, from experience only.
- Groq: that a switched-off model answers with the code `model_decommissioned`.
- Claude: a spending limit the user has set in the account comes as 400 with nothing but a text for people, so it counts as `SERVICE`. The
  monthly cap of the account has a code and counts as `ACCOUNT`.
- How good the answers of the three default models are, and how well they keep to the sections.

## T-760c: what was built

- `AskAiLogic.kt`: the three services, clean-up of the question, limits, request, reading of answers and errors. `AskAi.kt`: storage and sending.
- New preferences file `ipvio_askai` (not in `Backup.NAMES`): `service`, `key_<service>` (encrypted), `model_<service>` (only when changed).
- Limits: question 500 characters; five sections, 4,000 characters each and 10,000 together; answer 2,048 tokens (not Gemini) and 4,000 characters.
- Every address is removed from the question, not only those with a login: a question about the app never needs one. Also removed: mail addresses,
  IPv4 addresses, portal MACs, `password=...` and the like, API keys. A name or password written as an ordinary word cannot be recognised.
- Redirects are not followed, so the key goes to the fixed address only.
- The request also carries the usual `User-Agent` of the app (name and version), as every other service gets it.

For T-760d:

| Function | Use |
|---|---|
| `AskAi.init(c)` | Before reading the states below |
| `AskAi.service`, `AskAi.withKey`, `AskAi.ready` | Chosen service, services with a key, whether a question can be sent (Compose states) |
| `AskAi.choose(c, service)` | Choice of the service |
| `AskAi.saveKey(c, service, key)`, `AskAi.clearKey(c, service)` | `false` = the device has no keystore, nothing stored. The first key also chooses its service |
| `AskAi.model(c, service)`, `AskAi.saveModel(c, service, text)` | Editable model; empty = default |
| `AskAi.check(c, service, key, model)` | Test button: one real request, `null` = works. Empty key = the stored one |
| `AskAi.ask(c, question, sections, lang)` | `Answer(text, cut)` or `Failed(error)` |
| `AskAiLogic.Section(title, text)` | Input, best section first |
| `AskAiLogic.usedSections(sections)` | The sections that were sent, for showing the source |
| `AskAiLogic.Error` | Kinds of errors, each explained in the code; the texts belong to T-760d |

## Privacy and security

- Off until the user enters a key. The notice names the service before the first question.
- Sent: the question, the guide sections, the app language. Never sent: playlist addresses, logins, channel names from the app, history,
  device model.
- The user can type private data into the question. The page warns about it, and addresses with login data are removed before sending.
- The key and the questions never go into logs, diagnostics or the backup.
- HTTPS only, to the fixed addresses of the three services.
- The phone page uses plain HTTP in the local network (known open item). This applies to this key as well.
- The answer is shown as plain text. Links from the AI are not opened.

## Not changed

Existing preferences files and keys, `Backup.NAMES`, page names and error codes of the website, existing phone routes, player, playlist
sources, TV guide. The QR codes stay as they are.

## Decisions of the maintainer

All five recommendations were accepted on 2027-01-01. Services: Gemini, Claude and Groq.
The German guide and the German test questions may be in the repository (exception in CLAUDE.md section 4).

1. Name and place. Recommendation: "Ask IPVIO" as the first entry of the help page in Settings; no entry in the main menu at first.
2. Release T-760b on its own first. Recommendation: yes, it helps everyone and shows whether the search is good enough.
3. Only questions about the app. Recommendation: yes; answers to general questions cannot be checked against the guides.
4. The six languages without guides. Recommendation: show English and say so; with a key the AI answers in the app language.
5. Keep the key out of the backup. Recommendation: yes, as with MDBList; it has to be entered again on a new device.

### Name of the helper (2027-01-01)

Passed on by the session that coordinates T-760: the helper is called **"Vio"**. The page is "Ask Vio", in every app language with the name untranslated.

- It greets on the empty page and speaks in the first person when it finds nothing or gets no answer. Calm tone, no jokes in error messages.
- The trademark check is open, so the name stands in one constant (`VIO` in `DictT760.kt`); documents quote it as text. Files, classes, stored names and this
  file keep their names. The settings search still finds "Ask IPVIO".
- The AI is told its name and that it must never claim to be a person.
- No picture of a character: that needs a design decision of its own.

### Gemini in the release (2027-01-01)

Passed on by the session that coordinates T-760: **Gemini is offered in the release, with a notice.** `AskAiLogic.GEMINI_OFFERED` stays `true`; constant and tests for
both states stay, so that it can be switched off quickly. The notice stands out before a Gemini key is saved, on the TV and on the phone page: in the EEA,
Switzerland and the UK only with a key of a Google project with billing switched on, from 18 years on. It says that the app cannot check this.

**Still open:** Google's terms do not name the case of an app in which users bring their own key, and they exclude apps that are likely to be used by people
under 18. The notice does not settle either point.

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
10. The key field of Gemini shows the notice about billing (EEA, Switzerland, UK) and age before a key is saved, on the TV and on the phone page.

## Risks

- Outdated guides give wrong answers. Countered by T-760a and the sync report.
- The AI can still be wrong. The section it used stays visible under the answer.
- Free services change limits, models and terms without notice. The model stays editable.
- The search may miss everyday wording; the keyword lines of the guides are extended where the test shows gaps.
- The APK grows by the packed guides (size to be measured).

## Documentation

`CHANGELOG.md`, `docs/FEATURES.md`, `docs/FUNCTIONS.md`, `docs/SETTINGS.md`, `docs/FAQ.md`, `docs/PRIVACY.md`, `docs/SECURITY.md`,
`docs/TESTING.md`, a new entry in `docs/BEHAVIOUR-REGISTER.md`, a row in `docs/WEBSITE.md` (new guide page, page `privacy`), and
`docs/RELEASE.md` for the sync step.

## T-760b as built (2027-01-01)

- Settings > Help starts with the entry "Ask IPVIO". It opens the page inside Help (`AskNav` in `AskUi.kt`), so the numbers of the settings pages
  stay as they are. The settings search opens it directly.
- `GuideLogic.find` returns up to three `GuideSection` (title, text, page name, name of the page, language). T-760d can hand exactly these to the
  AI service; `AskResult` in `AskUi.kt` holds them together with the question.
- Search: words without filler words; a word counts more the fewer places have it, most in a heading, then in the search words of the page, its
  title, the text. Endings, compound words and one wrong letter (from six letters on) are accepted. `GuideWords.kt` has the filler words and short
  lists of words with the same meaning for the ten languages.
- The page shows the best section and offers the other two as buttons. The QR code leads to the guide the section is from.
- New file beside the plan: `GuideWords.kt`. Changed beside the plan: `ListButton` in `Ui.kt` got `raw` (text that is not translated), `Lang.kt`
  registers the dictionary, `untranslated-allow.txt` has one line for the Turkish endings.
- Size: 860 KB, about 280 KB packed (zip of the ten files; not measured on a release APK).

### Device steps T-760b

1. Settings > Help: the first entry is "Ask Vio", below it the QR code as before. OK opens the page, the cursor is on the field.
2. Type "How do I record a show" and press "Done" on the keyboard: the answer appears, the cursor stands on it. The text has no brackets, stars or links.
3. Scan the QR code beside it: the matching guide opens on the phone.
4. Press Down through the answer to the buttons below, OK on one: the other section is shown and the cursor is on it.
5. Ask for something else ("pizza"): "I found nothing about that." and the QR code to all guides.
6. Back: Help with the cursor on "Ask Vio". Back again: the overview. The same with the arrow at the top.
7. Flight mode or network unplugged: steps 2 and 5 work the same.
8. App language Hebrew or Ukrainian: the page says that the guides are in English; an English question works, the English text reads from the left.
9. Google TV: "Speak question" opens the speech input and searches by itself. Fire TV: the button is not there.
10. Phone page > keyboard: text typed on the phone arrives in the field, "Done" searches.
11. Phone and tablet, upright and across: nothing is cut off, "Open full guide" opens the browser.
12. Settings > Design and color > text size at the largest: nothing is cut off. Focus looks "Accent colour" and "Outline only": the cursor is always visible.
13. Settings search "ask": "Ask Vio" opens the page directly.
14. Weak stick: the answer comes without a noticeable wait; the start of the app is as fast as before.

## T-760d as built (2027-01-01)

- Settings > API keys has a fourth tab "Ask Vio": choice of the service, then a box per service with key, model and notice. The common button "Save and
  check" is the test button, as for the other services. A test is a real request, so the other tabs test only an AI service that was changed.
- The chosen service is the only one that answers. If its key is deleted, the page is without AI until another service is chosen; a key that is stored
  while the chosen service has none chooses its own service.
- New names in `ipvio_askai`: `notice_<service>` = the user agreed to what is sent. It goes with the key.
- "Ask Vio": section at once, then the window before the first question, then the box of the answer above the section. All found sections (up to three) are
  sent, each with the name of its guide.
- Gemini: one constant, `AskAiLogic.GEMINI_OFFERED` (now `true`). `false` hides it in settings, settings search and phone page and stops it as the active service.
- New files: `AskAiKeys.kt`, `AskPageLogic.kt`, `DictT760d.kt`, tests, `docs/redesign/tools/AskAiShotTest.kt.txt`. Changed beside the plan: `Config.kt` (keys from
  the phone remote), `SettingsTabLogic.kt`, `Lang.kt`, `AskAi.kt`, `AskAiLogic.kt`.
- "Claude needs credit" in the notice follows from its prices; that there is no free plan at all stays **unverified**.

### Device steps T-760d

Use a key of your own account and never post it anywhere.

1. No key stored: Settings > Help > Ask Vio looks and works as in "Device steps T-760b"; no window, no mention of AI.
2. Settings > API keys > "Ask Vio": the notices can be read. Type a key for one service, "Save and check": "Key valid" below it, and "AI service" names it.
3. Change one letter of the key, "Save and check": "... rejected the key". Enter the right key again.
4. Type a model that does not exist, "Save and check": "... does not know the model". Empty the field, check again: valid.
5. Steps 2 to 4 with each of the three services. Choose each one under "AI service" and ask a question.
6. First question to a service: the section is there at once, then the window "Send question to ...?" with the cursor on "Do not send". Choose it: only the section.
   Ask again, "Send question": "... is answering" with the cursor on it, then the answer in the app language. Ask again: no window.
7. Down through answer, section and the buttons below; OK on one shows that section, the answer stays.
8. Network unplugged: "... cannot be reached" and the section. The same with the VPN kill switch on and the VPN off.
9. Ask for "pizza": "I found nothing about that.", no answer box.
10. Phone page > Setup > API keys (code): send a key for an AI service; it is on the TV page. "Enter on phone" on the TV page does the same. An empty field keeps the key.
11. Red X: question with the cursor on "Cancel"; after "Delete" the field is empty and the cursor on it. "Remove keys" removes all.
12. Create a backup and open the file: neither the key nor "askai" is in it. Restore it: the keys on the device are unchanged. Diagnostics report: no key, no question.
13. A box without secure storage, if there is one: "This device cannot store the key securely", and after a restart no key is there.
14. Phone and tablet, upright and across; text size at the largest; Arabic or Hebrew; focus looks "Accent colour" and "Outline only".
15. Hebrew or Ukrainian: an English question gets an answer in the app language.
16. Leave the page while "... is answering": no crash, and no answer appears later.

## Test results

### T-760d (2027-01-01)

- `testDebugUnitTest` (with the name Vio and the Gemini notice): 5,681 tests, 0 failed, 3 skipped; `assembleDebug` built. The tests of this task also ran with `GEMINI_OFFERED = false`: 0 failed.
- `behaviour-check.sh` 2,774 markers, 0 missing; `ui-check.sh` nothing over the baseline; `focus-check.py` and `untranslated-check.py` no finding;
  `protected-check.sh origin/dev` only the new name `ipvio_askai`; `english-check.sh` against T-760b: nothing in texts or comments, 2 code lines with existing keys.
- Pictures and key runs of the real app code (`AskAiShotTest`, service and keystore are stand-ins): TV with waiting, answer, way down, notice with both answers,
  rejected key, keys page with test and delete question, no keystore on a weak device, largest text size; phone upright (Hebrew, English) and across. They also
  checked that one question is one request, that nothing is sent before the notice, and that the stored key is encrypted and not in `ipvio_keys`.
- Not run: Android Lint, a release build, a device, a live call with a key, the phone page in a real browser, focus looks "Accent colour" and "Outline only", a tablet.
- Seen, not changed, **unverified**: in the phone picture a tap on the exact middle of the input field did not open it, a tap nearer to its edge did
  (`Field` in `Ui.kt`, all pages). To be tried on a phone.

### T-760c (2027-01-01)

T-760c (2027-01-01): `testDebugUnitTest` 5,639 tests, 0 failed, 3 skipped (34 of them new: `AskAiLogicTest` 27, `AskAiSendTest` 7); `assembleDebug` built; `behaviour-check.sh` 2,759 markers, 0 missing; `protected-check.sh` only the new name `ipvio_askai`; `english-check.sh` no finding. Android Lint not run. **No live call with a key was made**, storage and keystore were not tried on a device.

### T-760b (2027-01-01)

**Hit rate** (right section among the first three). Guides: old = `gh-pages` at `6e474c5b`, new = T-760a at `4129d559` (the copy in the app).

| List | Old guides, first run | Old guides, adjusted search | New guides, same search | New guides, final search |
|---|---|---|---|---|
| First list (English 45, Turkish 32, German 35) | 83 of 112 | 104 of 112 | 96 of 112 | 100 of 112 |
| Control list (28, 20, 20) | 59 of 68 | 66 of 68 | 64 of 68 | 64 of 68 |
| Both | 142 of 180 (79 %) | 170 of 180 (94 %) | 160 of 180 (89 %) | 164 of 180 (91 %) |
| Second control list (16, 15, 16), **measured once, nothing adjusted to it** | – | – | – | 40 of 47 (85 %) |

Final search by language, both lists: English 67 of 73 (92 %), Turkish 46 of 52 (88 %), German 51 of 55 (93 %).

How to read this:

- **Expect about 85 % for new questions, not 91 %.** The search was improved with a look at the misses of the first two lists: word weights,
  Turkish endings, split German verbs, words with the same meaning, filler words. The second control list was written before the last change.
- With the new guides the rate fell, because there are more sections (five new pages) that share words with a question.
- No question and no expected section was changed because of the new guides. In one case that is strict: "Remind me when a show starts" now finds
  "Automatic reminders", which is a right answer, but counts as a miss.
- All questions are made up by the assistant in the wording of users; the issues hold mostly error reports and wishes. Only questions with an
  answer in the guides are in the lists. Spanish, French, Italian, Portuguese, Polish, Dutch and Arabic were not measured.
- Words that are missing in the search words of the guides, seen in the misses: team (German), record tonight, two channels at once, stop (recording),
  turn off trailers (Turkish). They belong into the search words on the website, not into the copy.
- The German question lists and the German guide are in the repository as an exception to CLAUDE.md section 4 (maintainer decision, 2027-01-01).

Known limits: some sections only point to another guide ("Go to The picture stutters or stops"); the page then shows that sentence first and the
guide itself among the other two.

**Checks:** debug compile and all unit tests with Gradle and the Android SDK: 5620 tests, 3 skipped, 0 failed. `behaviour-check.sh`, `protected-check.sh origin/dev`, `ui-check.sh`, `focus-check.py` and
`untranslated-check.py`: no findings. `english-check.sh origin/dev`: 787 lines in the copied guides (688 in `de.md`, the rest words of other
languages) and 10 in code (nine lines of the word lists in `GuideWords.kt`, one existing key); nothing in documents or comments.
Pictures with `docs/redesign/tools/shots.sh`: TV (English, German, Hebrew on a weak device), phone across (English) and upright (Arabic), with the
cursor driven by keys. Not run: Android Lint, release build, a device, speech input, typing from the phone, the largest text size, the focus
looks "Accent colour" and "Outline only".

## Status

T-760b is implemented on `claude/t-760b-ask-guide-search`, not device tested. Approved by the maintainer on 2027-01-01. Publishing the website (push to `gh-pages`) still needs a separate approval.

Reserved: B-1177 for T-760b, B-1178 for T-760d. T-760a, T-760b and T-760c run in parallel sessions; T-760d follows.

- T-760c: implemented on `claude/t-760c-ask-ai-services`, part of T-760d.
- T-760d: implemented on `claude/t-760d-ask-ai-page` (holds T-760b and T-760c), no pull request yet, not device tested. Open: live calls with a key,
  device steps, translations by native speakers. Gemini stays in the release with a notice at the key field (maintainer, 2027-01-01).

in progress
