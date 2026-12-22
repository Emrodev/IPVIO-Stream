# IPVIO Stream website

This branch holds only the website (GitHub Pages). The app is on `main` and `dev`.

| Change | File |
|---|---|
| Guides | `_src/en.md` and `_src/de.md` (same pages in both) |
| Pictures | `_src/static/img/<name>.webp`, `.png` or `.jpg`; add `-de` or `-en` for one language |
| Design and behaviour | `_src/static/style.css`, `_src/static/site.js` |

Then run `python3 _src/build.py` (only Python 3 needed) and commit everything. The run lists the pictures that are still missing; a missing picture is simply left out of the page. Do not edit the files in `help/` and `de/` by hand, they are overwritten.

## Turn the website on (once, needs repository admin)

Settings > Pages > Source "Deploy from a branch" > branch `gh-pages`, folder `/ (root)` > Save.
Address: https://emrodev.github.io/IPVIO-Stream/

## Links from the app (QR code)

`https://emrodev.github.io/IPVIO-Stream/go/?t=<page>&l=<language>&v=<app version>&d=<device>`

`t` is the page name, for example `channel-not-playing`. An unknown page opens the help overview. `v` and `d` are only used to prefill a problem report. Never put playlist addresses or logins into the link.
