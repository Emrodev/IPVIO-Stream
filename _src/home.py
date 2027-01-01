"""The home page: texts (T), screenshots (shot), the click-through preview (preview) and the page (home). Called by build.py.
Facts come from the app (branch dev: CHANGELOG.md, docs/, code); screen labels are the English ones of its Dict*.kt files."""
import html, json
TAG = {"pt": "pt-BR"}  # the language tag of a folder, where it differs
import screens as SC
import shots as SH
import lang as LG
e = html.escape
BASE = "https://emrodev.github.io/IPVIO-Stream/"
APPS = "https://github.com/Emrodev/IPVIO-Stream/releases/latest/download/IPVIO-Stream.apk"
SIZES = SH.sizes()

# tags: off = off by default, key = needs the user's own free key, prov = depends on the provider
T = {
"en": dict(
 title="IPVIO: free IPTV player for Fire TV, Google TV and Android TV",
 desc="IPVIO is a free, open-source IPTV player for Fire TV, Google TV and Android TV. TV guide, recording, downloads, Sports Hub, phone remote, 16 languages. No ads, no account.",
 h1="The free, open-source IPTV player for your TV: your own playlist, no ads, no account.",
 devices="For Fire TV, Google TV, Android TV, phones and tablets with Android 7.0 or newer.",
 get="Download IPVIO", code="Downloader code", only="IPVIO is only a player. It contains no channels, films or series. You add your own legal playlist.",
 nav="Features", jump="On this page", allf="All features", mobl="Phone and tablet", instl="Install",
  big="Open the large picture",
 ah="Click through the app", ap="Click through the app: pick an area, then click the screen or “Next”. Keyboard: arrow keys and Enter.",
 ap_en="", bk="Back", nx="Next", fs="Full screen", fc="Close",
 tab=dict(home="Home", live="Live TV", guide="TV guide", player="Player", movies="Movies", series="Series", search="Search", discover="Discover", smart="Smart categories", sports="Sports Hub", boomer="Simple Mode", downloads="Downloads", settings="Settings"),
 tags=dict(off="Off by default", key="Needs your own free key", prov="Depends on your provider"),
 also="And there is more", hh2="What makes it good", more="Guide",
 hi=[
  ("discover", ["12", "13"], "Discover: what shall we watch today?", "Pick a genre, a mood, how much time you have and movie or series. Discover suggests up to five titles from your own playlist, with trailer, “More like this”, “Not interested” and “My list”. It learns from that on your device.", ["key"], "movies-series"),
  ("cinema", ["06", "30"], "Movies and series, browsed your way", "Go through the categories as a grid of posters, or take the cinema view: one row of posters with the details of the marked title below. Filter by rating, year, genre, country and language, and hold OK on a category to make it a favourite.", [], "categories-languages"),
  ("smart", ["14", "15"], "Smart categories and Anime hub", "53 extra collections such as “Heists” or “Time travel and time loops”, built from your playlist, as rows on the home screen, Movies and Series. The Anime hub adds its own menu entry with only your anime. The app asks before it loads the lists from TMDB. The Kids hub collects children's and family titles up to the age you choose.", ["off", "key"], "categories-languages"),
  ("sports", ["16", "31", "32", "34", "35", "36", "37"], "Sports Hub", "What is on now and next, schedules, tables, your favourite teams and the channels in your playlist that show a game. Alerts for kick-off and goals, and results can be hidden. Scores come from public ESPN data; which games you can watch depends on your channels.", ["prov"], "sports-hub"),
  ("boomer", ["18"], "Simple Mode, extra simple", "For people who just want to watch: at most three big areas (TV, Continue watching, Movies and series), no menu and no search. Up and down change the channel. A visible exit, protected by a PIN if you want.", ["off"], "boomer-mode"),
  ("downloads", ["19"], "Downloads", "Save movies and episodes on the device, a USB stick or SD card and watch them without internet. Optional: only on Wi-Fi, and automatic deletion after 14, 30 or 90 days. Use it only for content you are allowed to keep.", ["prov"], "movies-series"),
  ("keys", ["20"], "Your own API keys", "Add free keys for TMDB (posters, descriptions, cast, trailers), OMDb (IMDb and Rotten Tomatoes), MDBList (Metacritic, Letterboxd, Trakt) and SubDL or OpenSubtitles. “Save and check” tests them. They stay on your device. Without keys the app uses what your provider sends.", ["key"], "posters-ratings"),
  ("player", ["21", "22"], "A player with online subtitle search", "Choose audio and subtitles, remembered per title. Missing subtitles? “Search subtitles online” looks on SubDL and OpenSubtitles and attaches the file to the running film. Also: skip intro, next episode, quality choice.", ["key"], "audio-subtitles"),
  ("multiview", ["23"], "Multi view", "Watch up to four live channels at once; one of them has sound. Or show a second channel as picture-in-picture or side by side. Many providers allow only one or two connections at the same time.", ["prov"], "live-tv"),
  ("styles", ["24", "25a", "25b", "25c"], "Styles and colours", "Seven styles from IPVIO to Cinema and “Weak device”, plus colour theme, background, fonts, text size and the look of the focus. The real app sits next to the settings, so you see every change at once. Rows and menu can be reordered. There are also ready-made designs, which change the whole look in one step, and eight icons for the app.", [], "design-menu"),
  ("profiles", ["26"], "Profiles", "Up to five profiles, each with its own favourites, history and downloads. A 4-digit PIN protects parental controls. A Kids profile shows only titles up to the age you choose and the channels you pick; leaving it needs your PIN.", [], "profiles-parental"),
  ("remote", ["27", "28", "29"], "Your phone as the remote", "Scan the QR code on the TV. In the phone browser you get remote control, search and setup: type logins and API keys on the phone, choose categories, import lists. No second app; phone and TV must be on the same Wi-Fi.", [], "phone-setup"),
 ],
 sh=["What runs now and what comes next, and on which channel: every game names its channel.", "Past games with their result, next to the upcoming ones.", "Your favourite teams and leagues, with tables, rounds and form.", "Several channels for one game, a search over the whole playlist, and channels you assign by hand.", "Reminders for kick-off, and goal alerts with a score window during playback. Results can be hidden.", "57 more competitions, among them boxing, wrestling, rugby, MotoGP, darts and CFL. They stay off until you switch them on, and have no live minute.", "Your own layout: tabs in your order, a start tab, size Compact, Normal or Large, and hide what you do not use.", "Team and competition pictures from TheSportsDB are not shown; short names stand in their place.", "Show only games on your channels or in your languages, and save your filters.", "Several running games side by side, and all games of a week in one list."],
 mh="On phone and tablet", mp="The same app runs on Android phones and tablets. It starts in landscape; switch that off in the settings to use it upright.",
 wh="All features", wp="Free, without a paid version.",
 topics=[
  ("Live TV", [("TV guide with preview, now and next", ""), ("Reminders", ""), ("Pause and rewind live TV, up to 4 hours with enough storage", ""), ("Plan recordings from the TV guide", ""), ("Search inside the channel list, and new channels of the last 7 days", ""), ("Record to the device or a USB stick", ""), ("Catch-up and watch from the start", "prov"), ("Your own channel lists and favourite order", ""), ("Own XMLTV guide address", ""), ("Multi view and picture-in-picture", "prov")]),
  ("Movies and series", [("Continue watching and “Because you watched”", ""), ("Filters by genre, year, rating and country", ""), ("Automatic genres", "key"), ("Posters, cast and trailers from TMDB", "key"), ("Extra ratings and public MDBList lists", "key"), ("Search for channels, titles and people, also by voice", ""), ("Downloads", "prov"), ("Import from Letterboxd, MyAnimeList and Trakt", ""), ("Sync your Trakt history (read only)", "")]),
  ("Player", [("Audio and subtitle choice, remembered per title", ""), ("Online subtitle search", "key"), ("Skip intro and credits where times are known", ""), ("Next episode automatically", ""), ("AC3, E-AC3 and DTS sound", ""), ("Louder quiet channels, clearer speech, night mode", ""), ("Frame-rate matching and picture format", ""), ("Other source or quality when a stream fails", "prov")]),
  ("Phone", [("App for Android phones and tablets", ""), ("Phone as remote control and keyboard", ""), ("Search on the phone, play on the TV", ""), ("Add and edit playlists from the phone", ""), ("Manage categories from the phone", "")]),
  ("Backup and sync", [("Back up to a file, over Wi-Fi or to Google Drive", ""), ("Favourites and history in sync through your own Google Drive", "off"), ("Move everything to another device", ""), ("Updates inside the app", ""), ("Continue watching and suggestions on the Android TV home screen", "off")]),
  ("Network and privacy", [("No account, no ads", ""), ("VPN with your own WireGuard file, with a kill switch for this app", "off"), ("Own DNS server, also encrypted", "off"), ("Parental controls with PIN", "off"), ("API keys stay on the device", "")]),
  ("Playlists and languages", [("M3U link or file, Xtream Codes, Stalker portal", ""), ("Your own server at home: Jellyfin and Tvheadend", ""), ("Several playlists at once", ""), ("Load only Live TV, movies or series", ""), ("Try it first without a playlist (demo mode)", ""), ("16 app languages: Deutsch, English, Türkçe, Bosanski, Hrvatski, Srpski, Español, Français, Italiano, Nederlands, العربية, Polski, 简体中文, Português (Brasil), עברית, Українська", "")]),
 ],
 ih="On your TV in three steps", steps=[("Get Downloader", "Install the free app “Downloader” from the app store of your TV."), ("Enter the code", "Type 4200542 and install IPVIO."), ("Add your playlist", "M3U link, Xtream login or Stalker portal. By phone it takes seconds.")], ilink="Guide with every step", idl="Or download the APK directly", ireq="For Android 7.0 or newer.",
 hh="Stuck? You will find the answer here", hp="{} short guides, step by step.", hall="All guides",
 top=["playlist-not-loading", "channel-not-playing", "buffering", "no-sound", "add-playlist", "guide-empty"],
 fh="Frequently asked questions", faq=[("Is IPVIO really free?", "Yes. There are no ads, no subscription and no paid extras. The source code is public under the GPL-3.0 licence."), ("Does the app come with channels?", "No. IPVIO is only a player and contains no channels, films or series. You add a playlist that you are allowed to use."), ("Which devices does it run on?", "Fire TV, Google TV, Android TV and Android boxes with Android 7.0 or newer, and also Android phones and tablets. There is no version for Samsung Tizen, LG webOS or Apple TV."), ("Which playlists work?", "M3U and M3U8 links or files, Xtream Codes logins and Stalker portals. You can combine several playlists."), ("Do I need an account?", "No. Install the app, add your playlist and watch.")]),
"de": dict(
 title="IPVIO: kostenloser IPTV-Player für Fire TV, Google TV und Android TV",
 desc="IPVIO ist ein kostenloser Open-Source-IPTV-Player für Fire TV, Google TV und Android TV. TV-Guide, Aufnahme, Downloads, Sports Hub, Handy als Fernbedienung. Ohne Werbung und Konto.",
 h1="Der kostenlose Open-Source-IPTV-Player für deinen Fernseher: deine Playlist, ohne Werbung, ohne Konto.",
 devices="Für Fire TV, Google TV, Android TV, Handys und Tablets ab Android 7.0.",
 get="IPVIO herunterladen", code="Downloader-Code", only="IPVIO ist nur ein Player. Die App enthält keine Sender, Filme oder Serien. Du fügst deine eigene legale Playlist hinzu.",
 nav="Funktionen", jump="Auf dieser Seite", allf="Alle Funktionen", mobl="Handy und Tablet", instl="Installieren",
  big="Großes Bild öffnen",
 ah="Klick dich durch die App", ap="Klick dich durch die App: Bereich wählen, dann auf den Bildschirm oder „Weiter“. Tastatur: Pfeiltasten und Enter.",
 ap_en="Die Screenshots zeigen die App auf Englisch.", bk="Zurück", nx="Weiter", fs="Vollbild", fc="Schließen",
 tab=dict(home="Start", live="Live-TV", guide="TV-Guide", player="Player", movies="Filme", series="Serien", search="Suche", discover="Discover", smart="Smarte Kategorien", sports="Sports Hub", boomer="Einfacher Modus", downloads="Downloads", settings="Einstellungen"),
 tags=dict(off="Standardmäßig aus", key="Eigener kostenloser Schlüssel nötig", prov="Hängt vom Anbieter ab"),
 also="Und außerdem", hh2="Was die App besonders macht", more="Anleitung",
 hi=[
  ("discover", ["12", "13"], "Discover: Was schauen wir heute?", "Wähle Genre, Stimmung, wie viel Zeit du hast und Film oder Serie. Discover schlägt bis zu fünf Titel aus deiner eigenen Playlist vor, mit Trailer, „Mehr davon“, „Kein Interesse“ und Merkliste. Daraus lernt es, direkt auf deinem Gerät.", ["key"], "movies-series"),
  ("cinema", ["06", "30"], "Filme und Serien, wie du sie magst", "Stöbere in den Kategorien als Raster mit Postern oder nimm die Kinoansicht: eine Reihe Poster, darunter die Details zum markierten Titel. Filtere nach Bewertung, Jahr, Genre, Land und Sprache. Halte OK auf einer Kategorie, um sie als Favorit zu merken.", [], "categories-languages"),
  ("smart", ["14", "15"], "Smarte Kategorien und Anime-Bereich", "53 zusätzliche Sammlungen wie Raubzüge oder Zeitreisen, gebaut aus deiner Playlist, als Reihen auf der Startseite, bei Filmen und Serien. Der Anime-Bereich bekommt einen eigenen Menüpunkt nur mit deinen Anime. Die App fragt, bevor sie die Listen von TMDB lädt. Der Kids-Bereich sammelt Kinder- und Familientitel bis zum gewählten Alter.", ["off", "key"], "categories-languages"),
  ("sports", ["16", "31", "32", "34", "35", "36", "37"], "Sports Hub", "Was jetzt läuft und was kommt, Spielpläne, Tabellen, deine Lieblingsteams und die Sender in deiner Playlist, die ein Spiel zeigen. Hinweise zu Anstoß und Toren, Ergebnisse lassen sich verbergen. Die Spielstände kommen aus öffentlichen ESPN-Daten; welche Spiele du sehen kannst, hängt von deinen Sendern ab.", ["prov"], "sports-hub"),
  ("boomer", ["18"], "Einfacher Modus, ganz leicht", "Für alle, die nur schauen wollen: höchstens drei große Bereiche (TV, Weiterschauen, Filme und Serien), kein Menü, keine Suche. Hoch und runter wechselt den Sender. Ein sichtbarer Ausgang, auf Wunsch mit PIN.", ["off"], "boomer-mode"),
  ("downloads", ["19"], "Downloads", "Speichere Filme und Folgen auf dem Gerät, einem USB-Stick oder einer SD-Karte und schau sie ohne Internet. Auf Wunsch nur im WLAN und mit automatischem Löschen nach 14, 30 oder 90 Tagen. Nur für Inhalte, die du speichern darfst.", ["prov"], "movies-series"),
  ("keys", ["20"], "Eigene API-Schlüssel", "Trag kostenlose Schlüssel ein für TMDB (Poster, Beschreibungen, Besetzung, Trailer), OMDb (IMDb und Rotten Tomatoes), MDBList (Metacritic, Letterboxd, Trakt) und SubDL oder OpenSubtitles. „Speichern und prüfen“ testet sie. Sie bleiben auf deinem Gerät. Ohne Schlüssel zeigt die App, was dein Anbieter liefert.", ["key"], "posters-ratings"),
  ("player", ["21", "22"], "Player mit Untertitel-Suche im Netz", "Ton und Untertitel wählen, pro Titel gemerkt. Untertitel fehlen? „Untertitel online suchen“ schaut bei SubDL und OpenSubtitles und hängt die Datei an den laufenden Film. Außerdem: Intro überspringen, nächste Folge, Qualität wählen.", ["key"], "audio-subtitles"),
  ("multiview", ["23"], "Mehrfachansicht", "Bis zu vier Live-Sender gleichzeitig, einer davon mit Ton. Oder ein zweiter Sender als Bild-im-Bild oder nebeneinander. Viele Anbieter erlauben nur eine oder zwei Verbindungen zur selben Zeit.", ["prov"], "live-tv"),
  ("styles", ["24", "25a", "25b", "25c"], "Stile und Farben", "Sieben Stile von IPVIO über Cinema bis „Schwaches Gerät“, dazu Farbschema, Hintergrund, Schriften, Textgröße und die Art des Fokus. Die echte App steht neben den Einstellungen, du siehst jede Änderung sofort. Reihen und Menü lassen sich umsortieren. Dazu gibt es fertige Designs, die den ganzen Look auf einmal ändern, und acht Symbole für die App.", [], "design-menu"),
  ("profiles", ["26"], "Profile", "Bis zu fünf Profile, jedes mit eigenen Favoriten, eigenem Verlauf und eigenen Downloads. Eine vierstellige PIN schützt die Kindersicherung. Ein Kinderprofil zeigt nur Titel bis zum gewählten Alter und die Sender, die du aussuchst; zum Verlassen braucht es deine PIN.", [], "profiles-parental"),
  ("remote", ["27", "28", "29"], "Dein Handy als Fernbedienung", "Scanne den QR-Code am Fernseher. Im Browser des Handys hast du Fernbedienung, Suche und Einrichtung: Logins und API-Schlüssel am Handy tippen, Kategorien wählen, Listen importieren. Keine zweite App; Handy und Fernseher müssen im selben WLAN sein.", [], "phone-setup"),
 ],
 sh=["Was jetzt läuft und was als Nächstes kommt, mit dem Sender: Jedes Spiel nennt seinen Sender.", "Vergangene Spiele mit Ergebnis, neben den kommenden.", "Deine Lieblingsteams und -ligen, mit Tabellen, Spieltagen und Form.", "Mehrere Sender für ein Spiel, eine Suche über die ganze Playlist und Sender, die du von Hand zuordnest.", "Erinnerungen an den Anstoß und Tor-Hinweise mit Spielstand-Fenster während der Wiedergabe. Ergebnisse lassen sich verbergen.", "57 weitere Wettbewerbe, darunter Boxen, Wrestling, Rugby, MotoGP, Darts und CFL. Sie sind aus, bis du sie einschaltest, und haben keine Live-Minute.", "Dein eigenes Layout: Reiter in deiner Reihenfolge, ein Startreiter, Größe Kompakt, Normal oder Groß, und ausblenden, was du nicht nutzt.", "Mannschafts- und Wettbewerbsbilder von TheSportsDB werden nicht gezeigt; Kürzel stehen an ihrer Stelle.", "Nur Spiele auf deinen Sendern oder in deinen Sprachen zeigen und Filter speichern.", "Mehrere laufende Spiele nebeneinander und alle Spiele einer Woche in einer Liste."],
 mh="Auf Handy und Tablet", mp="Dieselbe App läuft auf Android-Handys und -Tablets. Sie startet im Querformat; schalte das in den Einstellungen ab, um sie hochkant zu nutzen.",
 wh="Alle Funktionen", wp="Kostenlos, ohne Bezahlversion.",
 topics=[
  ("Live-TV", [("TV-Guide mit Vorschau, jetzt und danach", ""), ("Erinnerungen", ""), ("Live-TV anhalten und zurückspulen, bei genug Speicher bis zu 4 Stunden", ""), ("Aufnahmen im TV-Guide planen", ""), ("Suche in der Senderliste und neue Sender der letzten 7 Tage", ""), ("Aufnehmen auf das Gerät oder einen USB-Stick", ""), ("Verpasstes und von vorn schauen", "prov"), ("Eigene Senderlisten und Favoriten-Reihenfolge", ""), ("Eigene XMLTV-Adresse", ""), ("Mehrfachansicht und Bild-im-Bild", "prov")]),
  ("Filme und Serien", [("Weiterschauen und „Weil du gesehen hast“", ""), ("Filter nach Genre, Jahr, Bewertung und Land", ""), ("Automatische Genres", "key"), ("Poster, Besetzung und Trailer von TMDB", "key"), ("Weitere Wertungen und öffentliche MDBList-Listen", "key"), ("Suche nach Sendern, Titeln und Personen, auch per Sprache", ""), ("Downloads", "prov"), ("Import von Letterboxd, MyAnimeList und Trakt", ""), ("Trakt-Verlauf abgleichen (nur lesend)", "")]),
  ("Player", [("Ton- und Untertitelwahl, pro Titel gemerkt", ""), ("Untertitel online suchen", "key"), ("Intro und Abspann überspringen, wenn Zeiten bekannt sind", ""), ("Nächste Folge automatisch", ""), ("AC3-, E-AC3- und DTS-Ton", ""), ("Leise Sender lauter, Sprache klarer, Nachtmodus", ""), ("Bildrate anpassen und Bildformat", ""), ("Andere Quelle oder Qualität, wenn ein Stream ausfällt", "prov")]),
  ("Handy", [("App für Android-Handys und -Tablets", ""), ("Handy als Fernbedienung und Tastatur", ""), ("Am Handy suchen, am Fernseher abspielen", ""), ("Playlists am Handy hinzufügen und ändern", ""), ("Kategorien am Handy verwalten", "")]),
  ("Sichern und synchronisieren", [("Sicherung als Datei, über WLAN oder auf Google Drive", ""), ("Favoriten und Verlauf abgleichen über dein eigenes Google Drive", "off"), ("Alles auf ein anderes Gerät übertragen", ""), ("Updates direkt in der App", ""), ("Weiterschauen und Vorschläge auf der Android-TV-Startseite", "off")]),
  ("Netzwerk und Datenschutz", [("Kein Konto, keine Werbung", ""), ("VPN mit eigener WireGuard-Datei, mit Kill-Switch für diese App", "off"), ("Eigener DNS-Server, auch verschlüsselt", "off"), ("Kindersicherung mit PIN", "off"), ("API-Schlüssel bleiben auf dem Gerät", "")]),
  ("Playlists und Sprachen", [("M3U-Link oder -Datei, Xtream Codes, Stalker-Portal", ""), ("Eigener Server zu Hause: Jellyfin und Tvheadend", ""), ("Mehrere Playlists gleichzeitig", ""), ("Nur Live-TV, Filme oder Serien laden", ""), ("Erst ohne Playlist ausprobieren (Demo-Modus)", ""), ("16 Sprachen der App: Deutsch, English, Türkçe, Bosanski, Hrvatski, Srpski, Español, Français, Italiano, Nederlands, العربية, Polski, 简体中文, Português (Brasil), עברית, Українська", "")]),
 ],
 ih="In drei Schritten auf deinem Fernseher", steps=[("Downloader holen", "Installiere die kostenlose App „Downloader“ aus dem App-Store deines Fernsehers."), ("Code eingeben", "Tippe 4200542 ein und installiere IPVIO."), ("Playlist hinzufügen", "M3U-Link, Xtream-Zugang oder Stalker-Portal. Mit dem Handy dauert das nur Sekunden.")], ilink="Anleitung mit jedem Schritt", idl="Oder die APK direkt herunterladen", ireq="Für Android 7.0 oder neuer.",
 hh="Du hängst fest? Hier ist die Lösung", hp="{} kurze Anleitungen, Schritt für Schritt.", hall="Alle Anleitungen",
 top=["playlist-not-loading", "channel-not-playing", "buffering", "no-sound", "add-playlist", "guide-empty"],
 fh="Häufige Fragen", faq=[("Ist IPVIO wirklich kostenlos?", "Ja. Es gibt keine Werbung, kein Abo und keine Extras gegen Geld. Der Quellcode ist öffentlich, unter der Lizenz GPL-3.0."), ("Sind Sender dabei?", "Nein. IPVIO ist nur ein Player und enthält keine Sender, Filme oder Serien. Du fügst eine Playlist hinzu, die du nutzen darfst."), ("Auf welchen Geräten läuft die App?", "Auf Fire TV, Google TV, Android TV und Android-Boxen ab Android 7.0, außerdem auf Android-Handys und -Tablets. Für Samsung Tizen, LG webOS und Apple TV gibt es keine Version."), ("Welche Playlists gehen?", "M3U- und M3U8-Links oder -Dateien, Xtream-Codes-Zugänge und Stalker-Portale. Du kannst mehrere Playlists kombinieren."), ("Brauche ich ein Konto?", "Nein. App installieren, Playlist hinzufügen, schauen.")]),
}

for c, m in LG.MODS.items(): T[c] = m.H

missing = set()

# "All features": open in the page (readable without JavaScript), folded on phone width. Inline, so that it runs
# before the first paint and a link to a section below still lands correctly.
FOLD = """{const q=matchMedia("(max-width:639px)"),all=document.querySelectorAll(".topics details"),set=()=>{for(const d of all){d.open=!q.matches;const s=d.firstElementChild;q.matches?s.removeAttribute("tabindex"):s.tabIndex=-1}};set();q.addEventListener("change",set);for(const d of all)d.firstElementChild.addEventListener("click",e=>{if(!q.matches)e.preventDefault()})}"""

def have(ids):
    """The screenshots of ids that exist; the others are left out of the page and listed at the end of the build."""
    missing.update(n for n in ids if n not in SIZES)
    return [n for n in ids if n in SIZES]

def label(n, lang):
    return SH.SHOTS[n][2 if lang == "en" else 3] if lang in ("en", "de") else LG.MODS[lang].SHOTS[n]

def shot(n, lang, root, wide="(min-width:900px) 800px, 100vw", eager=False, open_=True):
    """A screenshot with its fixed size."""
    t = T[lang]; w, h, sw = SIZES[n]; base = f"{root}img/shots/{SH.file(n)}"; src = base + ".webp"
    form = "tall" if h > w else "flat"
    load = ' fetchpriority="high"' if eager else ' loading="lazy" decoding="async"'
    sets = f' srcset="{base}-s.webp {sw}w, {src} {w}w" sizes="{wide}"'
    img = f'<img src="{src}"{sets} alt="{e(label(n, lang))}" width="{w}" height="{h}"{load}>'
    if open_: img = f'<a href="{src}" aria-label="{e(t["big"] + ": " + label(n, lang))}">{img}</a>'
    return f'<figure class="shot {form}" style="--r:{w}/{h}">{img}</figure>'

def preview(lang, root):
    t = T[lang]; screens = {}; shown = [(tab, ids) for tab, ids in ((tab, have(ids)) for tab, ids in SC.TABS) if ids]
    for tab, ids in shown:
        for n in ids:
            screens[n] = dict(tab=tab, src=f"{root}img/shots/{SH.file(n)}.webp", s=SC.AREAS.get(n, []), name=label(n, lang))
    data = dict(screens=screens, order=[n for _, ids in shown for n in ids], full=t["fs"], close=t["fc"])
    tabs = "".join(f'<button type="button" data-tab="{tab}" data-go="{ids[0]}" aria-current="{str(tab == "home").lower()}">{t["tab"][tab]}</button>' for tab, ids in shown)
    return f'''<section class="try" id="try"><h2 class="sr">{t["ah"]}</h2><p class="intro needjs">{t["ap"]} {t["ap_en"]}</p>
<div class="app" id="app" dir="ltr"><div class="tabs needjs">{tabs}</div>
<div class="frame"><div class="shots">{shot("01", lang, root, "(min-width:1200px) 1100px, 100vw", eager=True, open_=False)}</div><div class="spots"></div></div>
<div class="under needjs"><button type="button" class="bk" disabled>{t["bk"]}</button><p class="cap" aria-live="polite">{e(label("01", lang))}</p><button type="button" class="nx">{t["nx"]}</button><button type="button" class="fs">{t["fs"]}</button></div>
<pre class="area" hidden></pre>
<script type="application/json" id="appd">{json.dumps(data, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script></div></section>'''

def tags(lang, keys):
    return "".join(f'<span class="tag {k}">{T[lang]["tags"][k]}</span>' for k in keys)

def highlight(lang, root, item):
    key, ids, title, text, marks, guide = item; t = T[lang]; ids = have(ids)
    half = "(min-width:900px) 580px, 100vw"
    if not ids: pics = ""
    elif key == "remote": pics = f'<div class="pics phones">{"".join(shot(n, lang, root, "280px") for n in ids)}</div>'
    elif len(ids) == 1: pics = f'<div class="pics">{shot(ids[0], lang, root)}</div>'
    elif len(ids) == 2: pics = f'<div class="pics two">{"".join(shot(n, lang, root, half) for n in ids)}</div>'
    else: pics = f'<div class="pics">{shot(ids[0], lang, root)}<div class="three">{"".join(shot(n, lang, root, "(min-width:900px) 260px, 33vw") for n in ids[1:])}</div></div>'
    link = f'<p><a href="help/{guide}/">{t["more"]}<span class="sr">: {e(title)}</span></a></p>' if guide else ""
    bul = f'<ul class="sh-list">{"".join(f"<li>{e(x)}</li>" for x in t["sh"])}</ul>' if key == "sports" else ""
    return f'<article class="{"card" if not ids else "hl"}{" pair" if len(ids) == 2 and key != "remote" else ""}" id="{key}"><div class="txt"><h3>{e(title)}</h3><p>{e(text)}</p>{bul}{f"<p>{tags(lang, marks)}</p>" if marks else ""}{link}</div>{pics}</article>'

def home(lang, root, arts, search, repo):
    t = T[lang]
    li = lambda s: f'<li><a href="help/{s}/">{e(arts[s]["title"])}</a></li>'
    ld = [{"@context": "https://schema.org", "@type": "SoftwareApplication", "name": "IPVIO", "alternateName": "IPVIO Stream", "applicationCategory": "MultimediaApplication", "operatingSystem": "Android 7.0+, Android TV, Google TV, Fire OS", "description": t["desc"], "url": BASE + ("" if lang == "en" else lang + "/"), "downloadUrl": APPS, "installUrl": BASE + ("" if lang == "en" else lang + "/") + "help/install/", "image": BASE + "img/share.jpg", "license": "https://www.gnu.org/licenses/gpl-3.0.html", "isAccessibleForFree": True, "inLanguage": TAG.get(lang, lang), "sameAs": [repo, "https://www.reddit.com/r/ipvio"], "offers": {"@type": "Offer", "price": "0", "priceCurrency": "EUR"}},
          {"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": [{"@type": "Question", "name": q, "acceptedAnswer": {"@type": "Answer", "text": a}} for q, a in t["faq"]]}]
    if lang == "en": ld.append({"@context": "https://schema.org", "@type": "WebSite", "name": "IPVIO", "alternateName": "IPVIO Stream", "url": BASE})
    jump = [(h[0], t["tab"].get(h[0]) or h[2]) for h in t["hi"] if h[0] in ("discover", "sports", "boomer", "downloads")] + [("mobile", t["mobl"]), ("features", t["allf"]), ("install", t["instl"])]
    topics = "".join(f'<details open><summary><h3>{e(name)}</h3></summary><ul>{"".join(f"<li>{e(x)}{tags(lang, [m]) if m else str()}</li>" for x, m in items)}</ul></details>' for name, items in t["topics"])
    plain = [h for h in t["hi"] if not have(h[1])]
    cards = f'<h3 class="also">{t["also"]}</h3><div class="cards">{"".join(highlight(lang, root, h) for h in plain)}</div>' if plain else ""
    mobile = lambda ids, cls, wide: f'<div class="{cls}">{"".join(shot(n, lang, root, wide) for n in have(ids))}</div>' if have(ids) else ""
    upright, tablets = mobile(["m04"], "upright", "260px"), mobile(["m05", "m06"], "tablets", "(min-width:900px) 420px, 100vw")
    return f'''<section class="top"><h1>{t["h1"]}</h1>
<p class="get"><a class="btn" href="help/install/">{t["get"]}</a><span class="code">{t["code"]} <b>4200542</b></span></p>
<p class="req">{t["devices"]}</p></section>
{preview(lang, root)}
<nav class="jump" aria-label="{t["jump"]}">{"".join(f'<a href="#{k}">{e(v)}</a>' for k, v in jump)}</nav>
<section class="hls" id="highlights"><h2>{t["hh2"]}</h2>{"".join(highlight(lang, root, h) for h in t["hi"] if have(h[1]))}{cards}</section>
<section class="mobile" id="mobile"><h2>{t["mh"]}</h2><p class="intro">{t["mp"]}</p>
{mobile(["m01", "m02", "m03"], "row3", "(min-width:900px) 380px, 100vw")}
{f'<div class="mix">{upright}{tablets}</div>' if upright or tablets else ""}</section>
<section class="all" id="features"><h2>{t["wh"]}</h2><p class="intro">{t["wp"]}</p><div class="topics">{topics}</div><script>{FOLD}</script></section>
<section class="inst" id="install"><h2>{t["ih"]}</h2><ol>{"".join(f"<li><h3>{a}</h3><p>{b.replace('4200542', '<strong>4200542</strong>')}</p></li>" for a, b in t["steps"])}</ol>
<p class="get"><a class="btn" href="help/install/">{t["ilink"]}</a><a class="dl" href="{APPS}">{t["idl"]}</a><span class="req">{t["ireq"]}</span></p></section>
<section class="ask"><h2>{t["hh"]}</h2><p>{t["hp"].format(len(arts))}</p>{search(lang, "")}<ul class="top6">{"".join(li(s) for s in t["top"])}</ul><p><a class="btn ghost" href="help/">{t["hall"]}</a></p></section>
<section class="faq"><h2>{t["fh"]}</h2><div>{"".join(f"<details><summary>{q}</summary><div><p>{a}</p></div></details>" for q, a in t["faq"])}</div></section>
<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script>'''
