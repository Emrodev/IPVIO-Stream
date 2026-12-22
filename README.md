# IPVIO Stream website

This branch holds only the website (GitHub Pages). The app is on `main` and `dev`.

| Change | File |
|---|---|
| Guides | `_src/en.md` and `_src/de.md` (same pages in both) |
| Pictures | `_src/static/img/<name>.webp`, `.png` or `.jpg`; add `-de` or `-en` for one language |
| Design and behaviour | `_src/static/style.css`, `_src/static/site.js` |

Then run `python3 _src/build.py` (only Python 3 needed) and commit everything. The run lists the pictures that are still missing; a missing picture is simply left out of the page. Do not edit the files in `help/` and `de/` by hand, they are overwritten. The build never deletes anything: remove the folder of a deleted guide yourself.

## Turn the website on (once, needs repository admin)

Settings > Pages > Source "Deploy from a branch" > branch `gh-pages`, folder `/ (root)` > Save.
Address: https://emrodev.github.io/IPVIO-Stream/

## Links from the app (QR code)

`https://emrodev.github.io/IPVIO-Stream/go/?t=<page>&e=<error code>&l=<language>&v=<app version>&d=<device>`

`t` is the page name, for example `channel-not-playing`. An unknown page opens the help overview. `e` opens the matching answer on that page: an option line in the guides carries its codes in braces, for example `= Access denied (401 or 403) {401 403}`. The app sends the codes of `HelpLinkLogic.kt`. Do not rename pages or codes: older app versions keep using them. `v` and `d` are only used to prefill a problem report. Never put playlist addresses or logins into the link.

## Trakt sign-in page

`trakt-callback/` is part of the app's Trakt sign-in (`TraktLogic.REDIRECT_URI`). Never remove or move it. Its source is `_src/static/trakt-callback/index.html`.
