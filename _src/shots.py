#!/usr/bin/env python3
"""The screenshots of the home page: which ones exist (SHOTS) and the import.

Import: put the PNG (or JPG) files in one folder, each file name starting with its number (01.png, 05-player.png,
25a.png, m03 movie.png), then run  python3 _src/shots.py <folder>  (without a folder: _src/inbox/).
It writes the small web files to _src/static/img/shots/, notes their sizes in _src/shots.json and builds the pages.
Needs Pillow for the import; the build alone does not."""
import json, os, re, subprocess, sys
SRC = os.path.dirname(os.path.abspath(__file__)); DIR = SRC + "/static/img/shots/"; SIZES = SRC + "/shots.json"

TV, PHONE, PHONE_WIDE, TABLET = (1920, 1080), (1080, 2340), (2340, 1080), (2560, 1600)
# number: (file name, size of the placeholder, temporary picture of the old design in img/app, English, German)
SHOTS = {
 "01": ("home", TV, "home", "Home, top of the page", "Startseite, oben"),
 "02": ("home-scrolled", TV, "home2", "Home, scrolled down", "Startseite, weiter unten"),
 "03": ("live-list", TV, "live_all", "Live TV channel list", "Live-TV, Senderliste"),
 "04": ("tv-guide", TV, "guide", "TV guide", "TV-Guide"),
 "05": ("live-player", TV, "play_ctl", "Live player with controls", "Live-Player mit Leiste"),
 "06": ("movies", TV, "movies", "Movies", "Filme"),
 "07": ("movie-page", TV, "low", "Movie page", "Filmseite"),
 "08": ("series", TV, "series", "Series", "Serien"),
 "09": ("series-page", TV, "signal", "Series page with episodes", "Serienseite mit Folgen"),
 "10": ("search", TV, "search", "Search", "Suche"),
 "11": ("settings", TV, "settings", "Settings overview", "Einstellungen"),
 "12": ("discover-mood", TV, None, "Discover: choosing a mood", "Discover: Stimmung wählen"),
 "13": ("discover-suggestion", TV, None, "Discover: a suggestion", "Discover: ein Vorschlag"),
 "14": ("smart-categories", TV, None, "Smart categories on the home screen", "Smarte Kategorien auf der Startseite"),
 "15": ("anime-hub", TV, None, "Anime hub", "Anime-Bereich"),
 "16": ("sports-overview", TV, None, "Sports Hub overview", "Sports Hub, Übersicht"),
 "17": ("sports-game", TV, None, "Sports Hub: a game or a table", "Sports Hub: Spiel oder Tabelle"),
 "18": ("boomer-mode", TV, None, "Boomer Mode", "Boomer Mode"),
 "19": ("downloads", TV, None, "Downloads", "Downloads"),
 "20": ("api-keys", TV, None, "API keys, empty fields", "API-Schlüssel, leere Felder"),
 "21": ("movie-player", TV, None, "Movie player with controls", "Film-Player mit Leiste"),
 "22": ("subtitle-search", TV, None, "Online subtitle search", "Untertitel online suchen"),
 "23": ("multi-view", TV, None, "Multi view with several channels", "Mehrfachansicht mit mehreren Sendern"),
 "24": ("design-colour", TV, "design", "Design and colour settings", "Design und Farbe"),
 "25a": ("style-a", TV, None, "Another style", "Ein anderer Stil"),
 "25b": ("style-b", TV, None, "A second style", "Ein zweiter Stil"),
 "25c": ("style-c", TV, None, "A third style", "Ein dritter Stil"),
 "26": ("profiles", TV, None, "Profile choice", "Profilauswahl"),
 "27": ("phone-remote", PHONE, None, "Remote control on the phone", "Fernbedienung am Handy"),
 "28": ("phone-search", PHONE, None, "Search on the phone", "Suche am Handy"),
 "m01": ("app-phone-home", PHONE_WIDE, None, "Phone, landscape: home", "Handy quer: Startseite"),
 "m02": ("app-phone-movie", PHONE_WIDE, None, "Phone, landscape: movie page", "Handy quer: Filmseite"),
 "m03": ("app-phone-player", PHONE_WIDE, None, "Phone, landscape: player with controls", "Handy quer: Player mit Leiste"),
 "m04": ("app-phone-upright", PHONE, None, "Phone, upright: home", "Handy hochkant: Startseite"),
 "m05": ("app-tablet-home", TABLET, None, "Tablet: home", "Tablet: Startseite"),
 "m06": ("app-tablet-sports", TABLET, None, "Tablet: Sports Hub with a game open", "Tablet: Sports Hub mit offenem Spiel"),
}

def sizes():
    return json.load(open(SIZES, encoding="utf-8")) if os.path.exists(SIZES) else {}

def file(n):
    return f"{n}-{SHOTS[n][0]}"

def load(folder):
    from PIL import Image, ImageOps
    found, unknown = {}, []
    for f in sorted(os.listdir(folder)):
        if not f.lower().endswith((".png", ".jpg", ".jpeg")): continue
        m = re.match(r"(m\d\d|\d\d[a-c]?)(?![0-9a-z])", f.lower())
        if not m or m[1] not in SHOTS: unknown.append(f); continue
        if m[1] in found: sys.exit(f"Two files for number {m[1]}: {found[m[1]]} and {f}")
        found[m[1]] = f
    if not found: sys.exit(f"No numbered PNG or JPG files in {folder}. Names start with the number, for example 01.png or m01.png.")
    os.makedirs(DIR, exist_ok=True); known = sizes()
    def save(img, path, side, quality):
        k = min(1, side / max(img.size))
        out = img.resize((round(img.width * k), round(img.height * k)), Image.LANCZOS) if k < 1 else img
        out.save(path, quality=quality, method=6); return out.size
    for n, f in found.items():
        img = ImageOps.exif_transpose(Image.open(os.path.join(folder, f))).convert("RGB")
        if SHOTS[n][1] == TV and abs(img.width / img.height - 16 / 9) > .01:
            print(f"Warning: {f} is {img.width} x {img.height}, expected 16:9 (1920 x 1080). Click areas would not fit.")
        w, h = save(img, DIR + file(n) + ".webp", 1920 if img.width >= img.height else 2000, 82)
        sw, _ = save(img, DIR + file(n) + "-s.webp", 960 if img.width >= img.height else 1000, 80)
        known[n] = [w, h, sw]
        print(f"{n}: {f} -> img/shots/{file(n)}.webp ({w} x {h})")
    json.dump(dict(sorted(known.items())), open(SIZES, "w", encoding="utf-8"), separators=(",", ":"))
    if unknown: print("Not imported (name does not start with a known number): " + ", ".join(unknown))

if __name__ == "__main__":
    folder = sys.argv[1] if len(sys.argv) > 1 else SRC + "/inbox"
    if not os.path.isdir(folder): sys.exit(f"Folder not found: {folder}")
    load(folder)
    subprocess.run([sys.executable, SRC + "/build.py"], check=True)
