# IPVIO website

This branch holds only the website (GitHub Pages). The app is on `main` and `dev`.

| Change | File |
|---|---|
| Home page texts and structure | `_src/home.py` |
| Home page look, scrolling | `_src/static/home.css`, `home.js` |
| Click-through app preview: screens and click areas | `_src/screens.py`, `_src/static/app.js`, pictures in `_src/static/img/app/` |
| Guides | `_src/en.md` and `_src/de.md` (same pages in both) |
| Pictures | `_src/static/img/<name>.webp`, `.png` or `.jpg`; add `-de` or `-en` for one language |
| Design and behaviour | `_src/static/style.css`, `_src/static/site.js` |

The pages `privacy` and `verify-apk` summarise `docs/PRIVACY.md`, `docs/SECURITY.md` and the README of `main`: update them when those change.

Then run `python3 _src/build.py` (only Python 3 needed) and commit everything. The run lists the pictures that are still missing; a missing picture is simply left out of the page. Do not edit the files in `help/` and `de/` by hand, they are overwritten. The build never deletes anything: remove the folder of a deleted guide yourself.

## Pictures of the home page

All pictures are our own Blender renders of made-up titles; no real films, people or channel logos. `_src/render/art.py` (landscapes), `scene.py` (living room, phone), `views.js` (share picture), then `_src/pictures.py <folder>` turns them into small web files. The logo comes from `ic_brand_mark.png` and `ic_brand_wordmark.png` of the app. If the living room changes, copy the printed `SCREEN` values into `.tvbox` in `home.css`.

The app screens are real screenshots (1920 x 1080, English) of the app with a made-up playlist: run `_src/demo/server.py <renders folder> <work folder> 8181`, add it to the app as Xtream login `demo` / `demo`, take the screenshots, name them `app-<screen>.png` and run `_src/pictures.py` on the folder. Never use screenshots with a real playlist, real channel logos or film posters.

## Turn the website on (once, needs repository admin)

Settings > Pages > Source "Deploy from a branch" > branch `gh-pages`, folder `/ (root)` > Save.
Address: https://emrodev.github.io/IPVIO-Stream/

## Links from the app (QR code)

`https://emrodev.github.io/IPVIO-Stream/go/?t=<page>&e=<error code>&l=<language>&v=<app version>&d=<device>`

`t` is the page name, for example `channel-not-playing`. An unknown page opens the help overview. `e` opens the matching answer on that page: an option line in the guides carries its codes in braces, for example `= Access denied (401 or 403) {401 403}`. The app sends the codes of `HelpLinkLogic.kt`. Do not rename pages or codes: older app versions keep using them. `v` and `d` are only used to prefill a problem report. Never put playlist addresses or logins into the link.

## Trakt sign-in page

`trakt-callback/` is part of the app's Trakt sign-in (`TraktLogic.REDIRECT_URI`). Never remove or move it. Its source is `_src/static/trakt-callback/index.html`.
