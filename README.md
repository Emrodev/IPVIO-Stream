# IPVIO website

This branch holds only the website (GitHub Pages). The app is on `main` and `dev`.

| Change | File |
|---|---|
| Home page texts and structure | `_src/home.py` |
| Home page look | `_src/static/home.css` |
| Screenshots: list, numbers and import | `_src/shots.py` |
| Click-through app preview: tabs, order and click areas | `_src/screens.py`, `_src/static/app.js` |
| Guides (one file per language) | `_src/en.md`, `_src/de.md`, `_src/es.md`, `_src/fr.md`, `_src/it.md`, `_src/pt.md`, `_src/tr.md`, `_src/pl.md`, `_src/nl.md`, `_src/ar.md` (same pages in all ten) |
| Texts of one language (page, home page, labels) | `_src/build.py` (English and German), `_src/home.py` (their home page), `_src/lang/<code>.py` (the other eight) |
| Guide pictures | `_src/static/img/<name>.webp`, `.png` or `.jpg`; add `-de` or `-en` for one language (new languages use the English one) |
| Design and behaviour | `_src/static/style.css`, `_src/static/site.js` |

The pages `privacy` and `verify-apk` summarise `docs/PRIVACY.md`, `docs/SECURITY.md` and the README of `main`: update them when those change. **A changed text must be changed in all ten languages.** The build stops with an error when one language misses a page, an option line, an error code or a key that English has.

Then run `python3 _src/build.py` (only Python 3 needed) and commit everything. The run lists the pictures that are still missing; a missing picture is simply left out of the page. Do not edit the files in `help/`, `de/` and the other language folders by hand, they are overwritten. The build never deletes anything: remove the folder of a deleted guide yourself.

## Languages

Ten languages: English (the root of the site, `/`), German `/de/`, Spanish `/es/`, French `/fr/`, Italian `/it/`, Brazilian Portuguese `/pt/` (`lang="pt-BR"`), Turkish `/tr/`, Polish `/pl/`, Dutch `/nl/` and Arabic `/ar/` (right to left). The page names, anchors and error codes in braces are the same in every language: the app links to them. The language menu in the header lists the ten names, each in its own language; it leads to the same page in the other language and remembers the choice in `localStorage` (`ipvio-lang`).

The app labels inside the guides (`[[Settings > Live TV & guide]]`) and in the home page are taken from the app's own dictionaries (branch `dev`, `app/src/main/java/com/ipvio/stream/Dict*.kt`, column per language). A label without a translation there is written in English. The screenshots show the app in English, and the pages say so.

**To add a language** (for example `sv`):
1. Create `_src/lang/sv.py` with the same names as `_src/lang/es.py`: `T` (page texts, including `tag`, `name`, `locale`, `hint`, `lang_label`), `H` (home page texts), `FEATS`, `KEYS`, `KN`, `SHOTS` (picture labels). Copy `es.py` and translate it; the build loads every file in `_src/lang/` by itself.
2. Write `_src/sv.md`: the same pages in the same order, with the same option lines, error codes in braces, `{img:…}` and `{remote}` / `{report}` lines. Copy `en.md` and translate it.
3. Add `"sv"` to `ORDER` in `_src/build.py` (the order of the menu). `pt` is the folder of Brazilian Portuguese; its `tag` is `pt-BR`.
4. Run the build. It stops with a list of what is missing. For a right-to-left language, add `dir="rtl"` to its `T` (as `ar.py` does).
5. Check the fonts: `fonts/` holds Outfit, which covers the Latin letters of all ten languages. A script that Outfit does not cover falls back to the system fonts (see `:lang(ar)` in `style.css`). Nothing may be loaded from another server.

Right-to-left languages use logical CSS properties (`inset-inline-start`, `padding-inline-start`, …). The app preview and the phone remote are kept left to right (`dir="ltr"`), so the click areas of the screenshots stay where they are.

## Screenshots of the home page

TV screenshots are 1920 x 1080 PNG with the app in English. Each has a number (`SHOTS` in `_src/shots.py`: `01` to `30` for TV and phone remote, `m01` to `m06` for the app on phone and tablet).

1. Put the files in one folder; each name starts with its number, for example `01.png`, `25a.png`, `m03 player.png`.
2. Run `python3 _src/shots.py <folder>` (needs Pillow). It writes the web files to `_src/static/img/shots/`, notes their sizes in `_src/shots.json` and builds the pages.
3. Commit `_src/static/img/shots/`, `_src/shots.json`, `img/shots/` and the pages.

A missing screenshot is left out: its screen and tab disappear from the preview, and a highlight without any picture becomes a text card. The build lists what is missing. **Before importing, check every picture:** no provider name or playlist address (the "Playlist" button in the header of Movies and Series can show it), login, MAC address, API key or active QR code. Cover such places with a solid colour, not with blur. No empty pages.

**Click areas** of the preview: import the screenshot, open the home page with `#areas` at the end of the address, drag over the picture and copy the line into `AREAS` in `_src/screens.py`. Then build. Without areas a click goes to the next screen.

The share picture `img/share.jpg` comes from `node _src/render/views.js` (needs Playwright), then build; run it again after importing screenshot `01`. The logo comes from `ic_brand_mark.png` and `ic_brand_wordmark.png` of the app.

## Turn the website on (once, needs repository admin)

Settings > Pages > Source "Deploy from a branch" > branch `gh-pages`, folder `/ (root)` > Save.
Address: https://emrodev.github.io/IPVIO-Stream/

## Google Search Console

The tag `google-site-verification` on the English start page (`GOOGLE` in `_src/build.py`) proves the ownership. Keep it, otherwise the access is lost. The sitemap to submit is `sitemap.xml`.

## Links from the app (QR code)

`https://emrodev.github.io/IPVIO-Stream/go/?t=<page>&e=<error code>&l=<language>&v=<app version>&d=<device>`

`l` is the language: a folder code (`en`, `de`, `es`, `fr`, `it`, `pt`, `tr`, `pl`, `nl`, `ar`) or a browser tag such as `pt-BR` or `ar-EG`. Without `l` the browser language decides; an unknown language opens English.

`t` is the page name, for example `channel-not-playing`. An unknown page opens the help overview. `e` opens the matching answer on that page: an option line in the guides carries its codes in braces, for example `= Access denied (401 or 403) {401 403}`. The app sends the codes of `HelpLinkLogic.kt`. Do not rename pages or codes: older app versions keep using them. `v` and `d` are only used to prefill a problem report. Never put playlist addresses or logins into the link.

## Trakt sign-in page

`trakt-callback/` is part of the app's Trakt sign-in (`TraktLogic.REDIRECT_URI`). Never remove or move it. Its source is `_src/static/trakt-callback/index.html`.
