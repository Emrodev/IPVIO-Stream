# T-773 Translation of live broadcast audio (plan)

Issue [#701](https://github.com/emrodev/ipvio-stream/issues/701). **Plan only, no code.** Status: waiting for the maintainer's decisions (end of file).

## Request

Hear or read a live broadcast in another language, for example English speech as Arabic. The issue mentions "downloading stored
subtitles": live channels have none to download. The online subtitle search covers films and series only (issue helper's answer on #701).

## What the code has today

| Area | Finding |
|---|---|
| Player | Media3 1.11.1, built in `PlayerBuild.kt`. |
| Audio pipeline | `SoftAudio.kt` builds `DefaultAudioSink` with one `AudioProcessor` (`AudioLevelProcessor`). A `TeeAudioProcessor` could be added there to copy the decoded PCM. Passthrough (AC-3, E-AC-3, DTS) never reaches processors (`AudioLevel.kt`), so translation would have to force decoding in the app (`NoPassthroughSink` already does this for the "Sound" setting). Tunneling probably has to be off too (**unverified**). |
| Subtitles | Rendered by the `SubtitleView` of `PlayerView`; only the style is set (`PlayerViewSetup.kt`). The app never reads the cue text. A subtitle delay and an audio delay exist (`PlayerSync`, audio up to 3 s). |
| Microphone | No `RECORD_AUDIO` permission. Copying the player's own audio needs none. |
| Speech recognition | Only the system voice search (`VoiceSearch.kt`); its comment says Fire TV gives apps no recognizer. |
| AI services and keys | "Ask Vio" (T-760) is **not on this branch yet** (`claude/ecstatic-galileo-swzdfv`). It stores Gemini, Claude and Groq keys encrypted in `ipvio_askai`, and sends **text only**, over plain HTTPS requests. Nothing there streams audio. Its consent covers questions about the app, not programme audio or subtitles. |

## What the documentation says

Read on 2027-01-01. This session's network could open only developer.android.com and github.com; the vendor pages were **not opened**.
Facts marked (S) come from web search results limited to the vendor's own domain and must be re-read in full before any code.

- **Gemini Live Translate** (S): speech to speech, 70+ languages including Arabic, WebSocket, audio in only, optional transcript of the
  input and of the translation. Guide: `gemini-3.5-live-translate-preview`; the models page also names `gemini-4-live-translate`.
  Paid: about $0.0053 per minute in and $0.0315 out, **about $0.037 per minute**. The pricing page lists a free tier (65,000 tokens per
  minute for the Gemini 4 model; daily limit not seen). Connection about 10 minutes, session at most 60 minutes, closed after 120 s
  without input. No official latency figure found. Developer forum users report stalls, cut endings and wrong output language.
- **Gemini API terms** (S, and T-760c): 18 or older; not in an app "likely to be accessed by" people under 18; "not for consumer use";
  in the EEA, Switzerland and the UK only paid services for apps offered to users there. Free tier: content is used to improve Google's
  products and people may read it (T-760c: not for users in the EEA, Switzerland and the UK).
- **OpenAI realtime translation** (S): $0.034 per minute. 13 output languages, **Arabic is not one of them**.
- **ML Kit on-device translation** (S): downloaded models, Arabic listed, minSdk 23. Its usage guidelines allow phones, tablets and
  computers only and **forbid TVs without Google's written permission**; results need "powered by Google Translate" attribution.
- **ML Kit GenAI Speech Translation** (S): alpha; needs a recent phone chip with a neural processor, AICore and Gemini Nano.
- **Android `RecognizerIntent.EXTRA_AUDIO_SOURCE`** (read): lets an app feed its own audio to a recognizer, API 33+, and the
  recognizer may ignore it.
- **Vosk** (S): small models about 50 MB, about 300 MB memory. **whisper.cpp** (read): tiny 273 MB, base 388 MB memory; no speed
  figures for TV sticks. **sherpa-onnx** (read): Apache-2.0, Android arm32/arm64, streaming models for few languages (English among them).
- **Groq speech to text** (S): file upload, not streaming; `whisper-large-v3` has a translation endpoint. Free limits not read.
  Whisper's translation goes into English only (from memory, **unverified**), so it cannot produce Arabic.
- **Azure, Google Cloud speech, DeepL: not read, not assessed.**

## Comparison

| | A. Cloud live speech translation (Gemini) | B. Translate the channel's text subtitles (user's AI key) | C. On device | D. Do nothing |
|---|---|---|---|---|
| Fire TV class device | Likely: the device only sends and receives audio. Not measured. | Likely: text only. Not measured. | **No** for a usable version (see below). | Yes |
| Works for | Any channel with speech | Only channels with **text** subtitles | Nothing today | Channels that already send Arabic |
| Delay behind the picture | A few seconds expected, no official figure, **unmeasured** | Probably 1-3 s after the original line, **unmeasured** | Unknown | None |
| Cost to the user | About $2.20 per hour paid; 2 h a day is about $130 a month | Estimate: a few US cents per hour paid, or a free plan | None | None |
| Free limits | Free tier listed; daily cap unknown; not allowed in the EEA, CH, UK (see terms) | Groq free: 10 requests/min, 100/day, 200,000 tokens/day (T-760c): too low without batching | None | None |
| What leaves the device | **The sound of the programme, all the time** | Subtitle lines of the programme | Nothing | Nothing |
| Terms | Open: age, EEA, consumer use, preview model, sending broadcast content to a third party | Same age and consumer clauses per service | ML Kit forbids TVs | None |
| Player core (protected) | Audio tap in `SoftAudio.kt`, forced decoding, tunneling off, reconnects | Read cues, replace what `SubtitleView` shows; audio path unchanged | Like A, plus heavy CPU and memory next to video | None |
| New dependencies | None (OkHttp has WebSockets) | None | Native speech library, translation engine, model downloads | None |
| Effort | Large | Medium | Very large, success doubtful | None |

### Subtitles: why option B covers little

- DVB and PGS subtitles are **pictures**. Translating them needs text recognition first (a new dependency, and errors on top of errors).
- Teletext subtitles, common in Europe, are probably not shown by Media3 at all (from memory, **unverified**).
- Text subtitles (WebVTT in HLS, CEA-608/708) exist on some channels. **How many channels of real users have them is not known.**
- It translates what is already written; a channel without subtitles gets nothing. It is not what the issue asks for (hearing it).

### Not possible

- Arabic speech output through OpenAI's realtime translation.
- ML Kit translation on a TV, without written permission from Google.
- A Google on-device solution on Fire TV (ML Kit GenAI needs AICore; Fire OS has no Google services).
- Speech recognition, translation and speech output fully on a TV stick in live speed: recognition models alone need 300 MB of memory
  or more, and no usable, licensed on-device translation engine was found. This is a judgement, **not measured**.
- A dubbed voice in sync with the lips. Translated speech always comes later than the picture.
- Translating without decoding: on passthrough setups the receiver would get decoded audio instead while translation runs.

## Recommendation

**Do not build live translation into the app now. First measure option A outside the app**, and decide with the numbers.
It is the only option that does what the issue asks, and its price, terms and unknown quality make it a poor thing to ship unmeasured.

### Smallest useful first step

A small script (no app code, no dependency in the app, no user data) that the maintainer runs on a computer with their own **paid**
Gemini key: it sends a 5 to 10 minute English recording to Live Translate with target Arabic and writes down the transcript with
timestamps. An Arabic reader rates it. The result, added to this file: delay, quality, stalls, real cost per hour. The recording is
not committed. It says nothing about Fire TV; that is measured in the next step.

Only if the result is good, a second plan (approval needed, sections 5 and 6 of CLAUDE.md): translated **captions** (text, no dubbed
voice) for live channels, off by default, the user's own key, a notice before first use that the programme's sound goes to Google and
what it costs per hour, off in Kids mode, tested on a Fire TV.

If the result is bad or the terms are not acceptable: answer on #701 that the app can only show what the channel sends.

## Addendum: the keys of "Ask Vio" and an OpenAI key (maintainer's question)

Option A2, **chained**: cut the sound into pieces of a few seconds, turn each into text, translate the text, show it as captions.

| Key | Speech to text | Translate the text (Arabic) | Use for this |
|---|---|---|---|
| Groq | Yes, Whisper, uploaded pieces (S) | Yes | **Both steps with one key** |
| Gemini | Yes (Live Translate does both in one, option A) | Yes | Option A, or only the text step |
| Claude | **No audio input found** (S) | Yes | Text step only, needs a second key for the sound |
| OpenAI (new) | Yes (S) | Yes | Both steps; live voice only into 13 languages, not Arabic |

- Cost, list prices (S): Groq `whisper-large-v3-turbo` $0.04 per hour of audio plus a few cents for the text step (estimate); OpenAI
  `gpt-transcribe` $0.0045 per minute (about $0.27 per hour), live transcription $0.017 per minute (about $1 per hour). Gemini Live
  Translate about $2.20 per hour.
- Delay: the length of a piece plus two requests, probably 5 to 10 s behind the picture. **Unmeasured.**
- Quality: cutting into pieces breaks sentences; expected to be worse than option A. **Unmeasured.**
- Free plans: Groq's free limits for audio were not read; the limits of its text models (T-760c: 100 requests a day) are too low for
  continuous use.
- Same audio tap in the player as option A; no new dependency; captions only, no voice. The same age and consumer clauses (T-760c).
- **A new OpenAI key is not needed for the first step.** It adds something only for a translated voice in one of its 13 languages
  (German among them). It can be added later as a fourth service of "Ask Vio".

Effect on the recommendation: unchanged in form (measure first, outside the app), but the script should compare **Groq chained** with
**Gemini Live Translate** on the same recording. The Groq run needs only a Groq key.

## Decisions for the maintainer

1. **Run the measurement?** It needs a paid Gemini key and costs well under one US dollar. Yes / no (no = option D, close or park #701).
2. **Who may receive programme audio?** Is it acceptable at all that the app sends the sound of a channel to Google, with notice and opt-in?
3. **Terms.** Gemini excludes apps likely to be used by people under 18 and, in the EEA, Switzerland and the UK, free keys. The same
   question is still open for "Ask Vio" (T-760c). Accept a notice again, or rule Gemini out for audio?
4. **Cost.** Is a feature that costs the user about $2 per hour worth offering? What is the limit?
5. **If it goes on:** captions only (recommended), or also the translated voice (ducks or replaces the original sound)?
6. **Subtitle translation (option B)** as a separate, later task? Recommended only after knowing that channels carry text subtitles.

## Risks of the recommended step

None for the app and its users. The recording sent to Google is broadcast content; use a short one.

## Test results

No code, no checks run. Nothing measured; all delay and cost-per-hour figures are estimates or list prices.

## Status

Plan written. Open: decisions 1 to 6; full reading of the (S) sources before any code.
