# IPVIO website

This branch holds only the website (GitHub Pages). The app is on `main` and `dev`.

| Change | File |
|---|---|
| Home page texts and structure | `_src/home.py` |
| Home page look | `_src/static/home.css` |
| Screenshots: list, numbers and import | `_src/shots.py` |
| Click-through app preview: tabs, order and click areas | `_src/screens.py`, `_src/static/app.js` |
| Guides | `_src/en.md` and `_src/de.md` (same pages in both) |
| Guide pictures | `_src/static/img/<name>.webp`, `.png` or `.jpg`; add `-de` or `-en` for one language |
| Design and behaviour | `_src/static/style.css`, `_src/static/site.js` |

The pages `privacy` and `verify-apk` summarise `docs/PRIVACY.md`, `docs/SECURITY.md` and the README of `main`: update them when those change.

Then run `python3 _src/build.py` (only Python 3 needed) and commit everything. The run lists the pictures that are still missing; a missing picture is simply left out of the page. Do not edit the files in `help/` and `de/` by hand, they are overwritten. The build never deletes anything: remove the folder of a deleted guide yourself.

## Screenshots of the home page

TV screenshots are 1920 x 1080 PNG with the app in English. Each has a number (`SHOTS` in `_src/shots.py`: `01` to `28` for TV and phone remote, `m01` to `m06` for the app on phone and tablet).

1. Put the files in one folder; each name starts with its number, for example `01.png`, `25a.png`, `m03 player.png`.
2. Run `python3 _src/shots.py <folder>` (needs Pillow). It writes the web files to `_src/static/img/shots/`, notes their sizes in `_src/shots.json` and builds the pages.
3. Commit `_src/static/img/shots/`, `_src/shots.json`, `img/shots/` and the pages.

A missing screenshot shows as a marked placeholder; some show a picture of the old design (`_src/static/img/app/`), marked as temporary. The build lists what is missing. Never use screenshots with a real playlist, real channel logos or film posters. A made-up provider for screenshots: `_src/render/art.py` renders its pictures, `_src/demo/server.py <renders folder> <work folder> 8181` serves it (Xtream login `demo` / `demo`).

**Click areas** of the preview: import the screenshot, open the home page with `#areas` at the end of the address, drag over the picture and copy the line into `AREAS` in `_src/screens.py`. Then build. Without areas a click goes to the next screen.

When all temporary pictures are replaced, delete `_src/static/img/app/`, `img/app/` and `OLD` in `_src/screens.py`.

The share picture `img/share.jpg` comes from `node _src/render/views.js` (needs Playwright), then build; run it again after importing screenshot `01`. The logo comes from `ic_brand_mark.png` and `ic_brand_wordmark.png` of the app.

## Turn the website on (once, needs repository admin)

Settings > Pages > Source "Deploy from a branch" > branch `gh-pages`, folder `/ (root)` > Save.
Address: https://emrodev.github.io/IPVIO-Stream/

## Links from the app (QR code)

`https://emrodev.github.io/IPVIO-Stream/go/?t=<page>&e=<error code>&l=<language>&v=<app version>&d=<device>`

`t` is the page name, for example `channel-not-playing`. An unknown page opens the help overview. `e` opens the matching answer on that page: an option line in the guides carries its codes in braces, for example `= Access denied (401 or 403) {401 403}`. The app sends the codes of `HelpLinkLogic.kt`. Do not rename pages or codes: older app versions keep using them. `v` and `d` are only used to prefill a problem report. Never put playlist addresses or logins into the link.

## Trakt sign-in page

`trakt-callback/` is part of the app's Trakt sign-in (`TraktLogic.REDIRECT_URI`). Never remove or move it. Its source is `_src/static/trakt-callback/index.html`.
