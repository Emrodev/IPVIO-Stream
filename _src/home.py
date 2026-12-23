"""The home page: texts (T), the click-through preview (preview) and the page (home). Called by build.py."""
import html, json
import screens as SC
e = html.escape
BASE = "https://emrodev.github.io/IPVIO-Stream/"
APPS = "https://github.com/Emrodev/IPVIO-Stream/releases/latest/download/IPVIO-Stream.apk"
FILMS = ["orbit", "dunes", "harbor", "ridge", "forest", "tide"]
T = {
"en": dict(
 title="IPVIO: free IPTV player for Fire TV, Google TV and Android TV",
 desc="IPVIO is a free, open-source IPTV player for Fire TV, Google TV and Android TV. TV guide, recording, phone remote, 16 languages. No ads, no account.",
 h1="The free IPTV player for your TV", lead="IPVIO turns your own playlist into real television. For Fire TV, Google TV and Android TV. Free, open source and without ads.",
 get="Download IPVIO", code="Downloader code", sample="Made-up titles. The app contains no channels or films.",
 tryb="Click through the app", ah="Click through the app", ap="These are real screens of the app. Click a tile, a channel or the menu on the left, or use your arrow keys.", aalt="Home screen of the IPVIO app on a television", bk="Back", fs="Full screen", fc="Close",
 tab=dict(home="Home", live="Live TV", guide="TV guide", play_ctl="Player", movies="Movies", series="Series", search="Search", fav="Favorites", settings="Settings", phone="Phone"),
 cap=dict(home="The home screen: suggestions, live channels and what is new.", live="Your channels, sorted by category.", guide="What is on now and what comes next, for every channel.", play_ctl="Live TV: pause, rewind, record or go back to the start.", movies="Your films in rows, with description and rating.", series="Series with seasons and episodes.", search="One search for channels, films and series.", fav="Everything you saved, in one place.", settings="Everything can be changed, and it has a search.", phone="Scan the code and your phone becomes keyboard and remote."),
 ph="Type on your phone, not with the remote", pp="Scan the code on the TV. Your phone becomes remote control, keyboard and search, right in the browser. You do not need a second app.", plink="Connect your phone", palt="Smartphone showing the IPVIO remote page in front of a television",
 wh="Everything a TV app needs", wp="Free, without a paid version.",
 feats=[("tv-guide", "TV guide", "Programme, reminders and catch-up on one timeline."), ("rewind-record", "Pause, rewind, record", "Hold live TV or save a show to USB."), ("google-drive", "The same on every TV", "Favourites and history travel through your own Google Drive."), ("profiles-parental", "Profiles", "Own favourites and history for everyone, with a PIN for children."), ("boomer-mode", "Boomer Mode", "Only big channel tiles, for people who just want to watch."), ("audio-subtitles", "Sound and subtitles", "Choose your languages once. Missing subtitles can be found online."), ("posters-ratings", "Posters and ratings", "Descriptions, cast and scores for your films."), ("design-menu", "Your look", "Colours, fonts, card size and menu, as you like them.")],
 ih="On your TV in three steps", steps=[("Get Downloader", "Install the free app “Downloader” from the app store of your TV."), ("Enter the code", "Type 4200542 and install IPVIO."), ("Add your playlist", "M3U link, Xtream login or Stalker portal. By phone it takes seconds.")], ilink="Guide with every step", idl="Or download the APK directly", ireq="For Android 7.0 or newer.",
 hh="Stuck? You will find the answer here", hp="28 short guides, step by step.", hall="All guides",
 top=["playlist-not-loading", "channel-not-playing", "buffering", "no-sound", "add-playlist", "guide-empty"],
 fh="Frequently asked questions", faq=[("Is IPVIO really free?", "Yes. There are no ads, no subscription and no paid extras. The source code is public under the GPL-3.0 licence."), ("Does the app come with channels?", "No. IPVIO is only a player and contains no channels, films or series. You add a playlist that you are allowed to use."), ("Which devices does it run on?", "Fire TV, Google TV, Android TV and Android boxes with Android 7.0 or newer, and also Android phones and tablets. There is no version for Samsung Tizen, LG webOS or Apple TV."), ("Which playlists work?", "M3U and M3U8 links or files, Xtream Codes logins and Stalker portals. You can combine several playlists."), ("Do I need an account?", "No. Install the app, add your playlist and watch.")],
 eh="Turn your TV on", only="IPVIO is only a player. It contains no channels, films or series. You add your own legal playlist.", priv="No cookies, no tracking.", src="Source code", help="Help", lang="Deutsch", lcode="de", report="Report a problem", room="Living room at night with a television showing the IPVIO app"),
"de": dict(
 title="IPVIO: kostenloser IPTV-Player für Fire TV, Google TV und Android TV",
 desc="IPVIO ist ein kostenloser Open-Source-IPTV-Player für Fire TV, Google TV und Android TV. TV-Guide, Aufnahme, Handy als Fernbedienung. Ohne Werbung und Konto.",
 h1="Der kostenlose IPTV-Player für deinen Fernseher", lead="IPVIO macht aus deiner eigenen Playlist richtiges Fernsehen. Für Fire TV, Google TV und Android TV. Kostenlos, Open Source und ohne Werbung.",
 get="IPVIO herunterladen", code="Downloader-Code", sample="Erfundene Titel. Die App enthält keine Sender oder Filme.",
 tryb="App ausprobieren", ah="Klick dich durch die App", ap="Das sind echte Screens der App, hier auf Englisch. Klick auf eine Kachel, einen Sender oder das Menü links, oder nimm die Pfeiltasten.", aalt="Startbildschirm der App IPVIO auf einem Fernseher", bk="Zurück", fs="Vollbild", fc="Schließen",
 tab=dict(home="Start", live="Live-TV", guide="TV-Guide", play_ctl="Player", movies="Filme", series="Serien", search="Suche", fav="Favoriten", settings="Einstellungen", phone="Handy"),
 cap=dict(home="Die Startseite: Vorschläge, Live-Sender und Neues.", live="Deine Sender, nach Kategorien sortiert.", guide="Was jetzt läuft und was danach kommt, für jeden Sender.", play_ctl="Live-TV: anhalten, zurückspulen, aufnehmen oder von vorn starten.", movies="Deine Filme in Reihen, mit Beschreibung und Bewertung.", series="Serien mit Staffeln und Folgen.", search="Eine Suche für Sender, Filme und Serien.", fav="Alles, was du gespeichert hast, an einem Ort.", settings="Alles ist einstellbar, und eine Suche gibt es auch.", phone="Code scannen, und dein Handy wird Tastatur und Fernbedienung."),
 ph="Tipp am Handy, nicht mit der Fernbedienung", pp="Scanne den Code am Fernseher. Dein Handy wird zu Fernbedienung, Tastatur und Suche, direkt im Browser. Eine zweite App brauchst du nicht.", plink="Handy verbinden", palt="Smartphone mit der IPVIO-Fernbedienung vor einem Fernseher",
 wh="Alles, was eine TV-App braucht", wp="Kostenlos, ohne Bezahlversion.",
 feats=[("tv-guide", "TV-Guide", "Programm, Erinnerungen und Verpasstes auf einer Zeitleiste."), ("rewind-record", "Anhalten, zurückspulen, aufnehmen", "Live-TV anhalten oder eine Sendung auf USB speichern."), ("google-drive", "Auf jedem Fernseher gleich", "Favoriten und Verlauf wandern über dein eigenes Google Drive mit."), ("profiles-parental", "Profile", "Eigene Favoriten und eigener Verlauf für jeden, mit PIN für Kinder."), ("boomer-mode", "Boomer Mode", "Nur große Senderkacheln, für alle, die einfach schauen wollen."), ("audio-subtitles", "Ton und Untertitel", "Einmal deine Sprachen wählen. Fehlende Untertitel findest du online."), ("posters-ratings", "Poster und Bewertungen", "Beschreibung, Besetzung und Wertungen zu deinen Filmen."), ("design-menu", "Dein Aussehen", "Farben, Schrift, Kartengröße und Menü, wie du es magst.")],
 ih="In drei Schritten auf deinem Fernseher", steps=[("Downloader holen", "Installiere die kostenlose App „Downloader“ aus dem App-Store deines Fernsehers."), ("Code eingeben", "Tippe 4200542 ein und installiere IPVIO."), ("Playlist hinzufügen", "M3U-Link, Xtream-Zugang oder Stalker-Portal. Mit dem Handy dauert das nur Sekunden.")], ilink="Anleitung mit jedem Schritt", idl="Oder die APK direkt herunterladen", ireq="Für Android 7.0 oder neuer.",
 hh="Du hängst fest? Hier ist die Lösung", hp="28 kurze Anleitungen, Schritt für Schritt.", hall="Alle Anleitungen",
 top=["playlist-not-loading", "channel-not-playing", "buffering", "no-sound", "add-playlist", "guide-empty"],
 fh="Häufige Fragen", faq=[("Ist IPVIO wirklich kostenlos?", "Ja. Es gibt keine Werbung, kein Abo und keine Extras gegen Geld. Der Quellcode ist öffentlich, unter der Lizenz GPL-3.0."), ("Sind Sender dabei?", "Nein. IPVIO ist nur ein Player und enthält keine Sender, Filme oder Serien. Du fügst eine Playlist hinzu, die du nutzen darfst."), ("Auf welchen Geräten läuft die App?", "Auf Fire TV, Google TV, Android TV und Android-Boxen ab Android 7.0, außerdem auf Android-Handys und -Tablets. Für Samsung Tizen, LG webOS und Apple TV gibt es keine Version."), ("Welche Playlists gehen?", "M3U- und M3U8-Links oder -Dateien, Xtream-Codes-Zugänge und Stalker-Portale. Du kannst mehrere Playlists kombinieren."), ("Brauche ich ein Konto?", "Nein. App installieren, Playlist hinzufügen, schauen.")],
 eh="Schalt deinen Fernseher ein", only="IPVIO ist nur ein Player. Die App enthält keine Sender, Filme oder Serien. Du fügst deine eigene legale Playlist hinzu.", priv="Ohne Cookies und ohne Tracking.", src="Quellcode", help="Hilfe", lang="English", lcode="en", report="Problem melden", room="Wohnzimmer bei Nacht, auf dem Fernseher läuft die App IPVIO")}
TABS = ("home", "live", "guide", "play_ctl", "movies", "series", "search", "fav", "settings", "phone")
def preview(lang, root):
    t = T[lang]; data = dict(root=root, screens=SC.SCREENS, text=t["cap"], full=t["fs"], close=t["fc"])
    return f'''<section class="try" id="try"><h2>{t["ah"]}</h2><p class="lead">{t["ap"]}</p>
<div class="app" id="app"><div class="tabs">{"".join(f'<button type="button" data-go="{n}" aria-current="{str(n == "home").lower()}">{t["tab"][n]}</button>' for n in TABS)}</div>
<div class="frame"><div class="shots"><img src="{root}img/app/home.webp" alt="{e(t["aalt"])}" width="1920" height="1080" loading="lazy"></div><div class="spots"></div></div>
<div class="under"><button type="button" class="bk" disabled>{t["bk"]}</button><p class="cap" aria-live="polite">{t["cap"]["home"]}</p><button type="button" class="fs">{t["fs"]}</button></div>
<script type="application/json" id="appd">{json.dumps(data, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script></div><p class="smp">{t["sample"]}</p></section>'''

def home(lang, root, arts, search, repo):
    t = T[lang]
    li = lambda s: f'<li><a href="help/{s}/">{e(arts[s]["title"])}</a></li>'
    ld = [{"@context": "https://schema.org", "@type": "SoftwareApplication", "name": "IPVIO", "alternateName": "IPVIO Stream", "applicationCategory": "MultimediaApplication", "operatingSystem": "Android 7.0+, Android TV, Google TV, Fire OS", "description": t["desc"], "url": BASE + ("" if lang == "en" else "de/"), "downloadUrl": APPS, "installUrl": BASE + ("" if lang == "en" else "de/") + "help/install/", "image": BASE + "img/share.jpg", "license": "https://www.gnu.org/licenses/gpl-3.0.html", "isAccessibleForFree": True, "inLanguage": lang, "sameAs": [repo, "https://www.reddit.com/r/ipvio"], "offers": {"@type": "Offer", "price": "0", "priceCurrency": "EUR"}},
          {"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": [{"@type": "Question", "name": q, "acceptedAnswer": {"@type": "Answer", "text": a}} for q, a in t["faq"]]}]
    if lang == "en": ld.append({"@context": "https://schema.org", "@type": "WebSite", "name": "IPVIO", "alternateName": "IPVIO Stream", "url": BASE})
    wall = "".join('<div>' + "".join(f'<img src="{root}img/art/{FILMS[(i+k*2) % 6]}-s.webp" alt="" width="320" height="180" loading="lazy">' for i in range(12)) + "</div>" for k in range(3))
    return f'''<section class="hero" id="hero">
<div class="scene"><picture><source media="(max-width:899px)" srcset="{root}img/room-m.webp"><img class="room" src="{root}img/room.webp" alt="{e(t["room"])}" width="2200" height="1375" fetchpriority="high"></picture>
<a class="tvbox" href="#try" aria-label="{t["tryb"]}">{"".join(f'<img src="{root}img/app/{n}.webp" alt="" width="1920" height="1080"{"" if i == 0 else " loading=lazy"}>' for i, n in enumerate(("home", "guide", "low", "play_ctl")))}</a></div>
<div class="intro"><h1>{t["h1"]}</h1><p class="lead">{t["lead"]}</p>
<p class="acts"><a class="btn" href="help/install/">{t["get"]}</a><a class="btn ghost" href="#try">{t["tryb"]}</a></p><p class="dl">{t["code"]} <b>4200542</b></p></div>
</section>
{preview(lang, root)}
<section class="phone"><div class="txt"><h2>{t["ph"]}</h2><p>{t["pp"]}</p><p><a href="help/phone-setup/">{t["plink"]}</a></p></div>
<div class="pic"><img src="{root}img/phone.webp" alt="{e(t["palt"])}" width="1400" height="1050" loading="lazy"></div></section>
<section class="what"><h2>{t["wh"]}</h2><p class="lead">{t["wp"]}</p><div class="duo"><img src="{root}img/app/guide.webp" alt="{e(t["tab"]["guide"])}" width="1920" height="1080" loading="lazy"><img src="{root}img/app/movies.webp" alt="{e(t["tab"]["movies"])}" width="1920" height="1080" loading="lazy"></div><ul>{"".join(f'<li><a href="help/{s}/"><b>{a}</b><span>{b}</span></a></li>' for s, a, b in t["feats"])}</ul></section>
<section class="inst" id="install"><h2>{t["ih"]}</h2><ol>{"".join(f"<li><h3>{a}</h3><p>{b.replace('4200542', '<strong>4200542</strong>')}</p></li>" for a, b in t["steps"])}</ol>
<p class="acts"><a class="btn" href="help/install/">{t["ilink"]}</a><a class="dl" href="{APPS}">{t["idl"]}</a><span class="req">{t["ireq"]}</span></p></section>
<section class="ask"><h2>{t["hh"]}</h2><p>{t["hp"]}</p>{search(lang, "")}<ul class="top6">{"".join(li(s) for s in t["top"])}</ul><p><a class="btn" href="help/">{t["hall"]}</a></p></section>
<section class="faq"><h2>{t["fh"]}</h2><div>{"".join(f"<details><summary>{q}</summary><div><p>{a}</p></div></details>" for q, a in t["faq"])}</div></section>
<section class="end"><div class="wall" aria-hidden="true">{wall}</div><div class="fin"><h2>{t["eh"]}</h2><p class="acts"><a class="btn" href="help/install/">{t["get"]}</a><a class="dl" href="#install">{t["code"]} <b>4200542</b></a></p></div></section>
<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script>'''
