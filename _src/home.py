"""The home page: texts (T), the working TV demo (tv) and the page (home). Called by build.py."""
import html, json
e = html.escape
BASE = "https://emrodev.github.io/IPVIO-Stream/"
APPS = "https://github.com/Emrodev/IPVIO-Stream/releases/latest/download/IPVIO-Stream.apk"
# art, title en, title de, year, minutes, genre en, genre de, text en, text de. All titles are made up, all pictures are our own renders.
FILMS = [
 ("orbit", "Low Orbit", "Low Orbit", 2026, 118, "Science fiction", "Science-Fiction", "A repair crew loses contact for eleven minutes. When the radio comes back, it is answering someone else.", "Eine Crew verliert elf Minuten lang den Kontakt. Als der Funk zurückkommt, antwortet er jemand anderem."),
 ("dunes", "The Long Sand", "Der lange Sand", 2025, 104, "Adventure", "Abenteuer", "One water bottle, one old map and a town that nobody has seen since the storm.", "Eine Wasserflasche, eine alte Karte und eine Stadt, die seit dem Sturm keiner mehr gesehen hat."),
 ("harbor", "Night Harbor", "Nachthafen", 2024, 96, "Thriller", "Thriller", "Every night at 2:40 the lights go out in one single building.", "Jede Nacht um 2:40 Uhr gehen in genau einem Haus die Lichter aus."),
 ("ridge", "North Ridge", "Nordgrat", 2026, 91, "Documentary", "Doku", "Four climbers, one winter and the last wall without a name.", "Vier Bergsteiger, ein Winter und die letzte Wand ohne Namen."),
 ("forest", "The Quiet Wood", "Der stille Wald", 2023, 109, "Mystery", "Mystery", "The birds stopped singing on a Tuesday.", "An einem Dienstag hörten die Vögel auf zu singen."),
 ("tide", "Last Tide", "Letzte Flut", 2025, 99, "Drama", "Drama", "Two sisters return to an island that is only there at low water.", "Zwei Schwestern kehren auf eine Insel zurück, die es nur bei Ebbe gibt.")]
T = {
"en": dict(
 title="IPVIO: free IPTV player for Fire TV, Google TV and Android TV",
 desc="IPVIO is a free, open-source IPTV player for Fire TV, Google TV and Android TV. TV guide, recording, phone remote, 16 languages. No ads, no account.",
 h1="The free IPTV player made for your remote", lead="IPVIO turns your own playlist into real television. For Fire TV, Google TV and Android TV. Free, open source and without ads.",
 get="Download IPVIO", code="Downloader code", try_="This TV works. Press the remote or your arrow keys.", sample="Made-up titles. The app contains no channels or films.",
 more="More", guide="TV guide", watch="Watch now", info="More info", live="Live TV", all="Show all", now="Now", chan="Channel", list="Channels", rowf="Movies", min="min", ends="Ends at",
 shows=[["Orbit Live", "Space Weekly", "Night Sky"], ["Desert Roads", "The Long Sand", "Late News"], ["City Lights", "Night Harbor", "Jazz Hour"], ["Summit", "North Ridge", "Weather"], ["Wild Woods", "The Quiet Wood", "Owls"], ["Sea Today", "Last Tide", "Lighthouse"]],
 say=dict(start="Try it: Right moves on, OK opens.", home="Left and Right choose a title, OK plays it.", play="Now playing. Up and Down change the channel.", zap="Up and Down: next channel, right away.", guide="Right opens the TV guide.", list="Left opens the channel list.", ctl="OK shows the controls.", back="Back always goes one step back.", fav="Hold OK: saved as a favourite.", unfav="Hold OK: removed from favourites.", gsel="Arrow keys move through the guide, OK watches."),
 keys=dict(up="Up", down="Down", left="Left", right="Right", ok="OK (hold for favourites)", back="Back", home="Home", play="Play and pause"),
 rh="Three keys do almost everything", rl=[("Left: your channels", "The channel list slides in while the picture keeps running."), ("Right: the TV guide", "What is on now, what comes next, and what you missed if your provider keeps an archive."), ("Hold OK: the menu", "Favourites, sorting, hiding. It works on almost every tile in the app.")], rlink="All keys at a glance",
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
 h1="Der kostenlose IPTV-Player für deine Fernbedienung", lead="IPVIO macht aus deiner eigenen Playlist richtiges Fernsehen. Für Fire TV, Google TV und Android TV. Kostenlos, Open Source und ohne Werbung.",
 get="IPVIO herunterladen", code="Downloader-Code", try_="Dieser Fernseher geht wirklich. Drück die Fernbedienung oder deine Pfeiltasten.", sample="Erfundene Titel. Die App enthält keine Sender oder Filme.",
 more="Mehr", guide="TV-Guide", watch="Jetzt ansehen", info="Mehr Infos", live="Live-TV", all="Alle anzeigen", now="Jetzt", chan="Sender", list="Sender", rowf="Filme", min="Min.", ends="Endet um",
 shows=[["Orbit Live", "Weltraum heute", "Sternenhimmel"], ["Wüstenstraßen", "Der lange Sand", "Spätnachrichten"], ["Stadtlichter", "Nachthafen", "Jazzstunde"], ["Gipfel", "Nordgrat", "Wetter"], ["Wilder Wald", "Der stille Wald", "Eulen"], ["Meer heute", "Letzte Flut", "Leuchtturm"]],
 say=dict(start="Probier es: Rechts geht weiter, OK öffnet.", home="Links und Rechts wählen einen Titel, OK startet ihn.", play="Läuft. Hoch und Runter schalten um.", zap="Hoch und Runter: sofort der nächste Sender.", guide="Rechts öffnet den TV-Guide.", list="Links öffnet die Senderliste.", ctl="OK zeigt die Steuerung.", back="Zurück geht immer einen Schritt zurück.", fav="OK gehalten: als Favorit gespeichert.", unfav="OK gehalten: aus den Favoriten entfernt.", gsel="Die Pfeiltasten bewegen dich im Guide, OK schaltet ein."),
 keys=dict(up="Hoch", down="Runter", left="Links", right="Rechts", ok="OK (halten für Favoriten)", back="Zurück", home="Startseite", play="Pause und weiter"),
 rh="Drei Tasten können fast alles", rl=[("Links: deine Sender", "Die Senderliste fährt herein, das Bild läuft weiter."), ("Rechts: der TV-Guide", "Was läuft jetzt, was kommt danach und was hast du verpasst, wenn dein Anbieter ein Archiv hat."), ("OK halten: das Menü", "Favoriten, Ordnen, Ausblenden. Das geht auf fast jeder Kachel in der App.")], rlink="Alle Tasten auf einen Blick",
 ph="Tipp am Handy, nicht mit der Fernbedienung", pp="Scanne den Code am Fernseher. Dein Handy wird zu Fernbedienung, Tastatur und Suche, direkt im Browser. Eine zweite App brauchst du nicht.", plink="Handy verbinden", palt="Smartphone mit der IPVIO-Fernbedienung vor einem Fernseher",
 wh="Alles, was eine TV-App braucht", wp="Kostenlos, ohne Bezahlversion.",
 feats=[("tv-guide", "TV-Guide", "Programm, Erinnerungen und Verpasstes auf einer Zeitleiste."), ("rewind-record", "Anhalten, zurückspulen, aufnehmen", "Live-TV anhalten oder eine Sendung auf USB speichern."), ("google-drive", "Auf jedem Fernseher gleich", "Favoriten und Verlauf wandern über dein eigenes Google Drive mit."), ("profiles-parental", "Profile", "Eigene Favoriten und eigener Verlauf für jeden, mit PIN für Kinder."), ("boomer-mode", "Boomer Mode", "Nur große Senderkacheln, für alle, die einfach schauen wollen."), ("audio-subtitles", "Ton und Untertitel", "Einmal deine Sprachen wählen. Fehlende Untertitel findest du online."), ("posters-ratings", "Poster und Bewertungen", "Beschreibung, Besetzung und Wertungen zu deinen Filmen."), ("design-menu", "Dein Aussehen", "Farben, Schrift, Kartengröße und Menü, wie du es magst.")],
 ih="In drei Schritten auf deinem Fernseher", steps=[("Downloader holen", "Installiere die kostenlose App „Downloader“ aus dem App-Store deines Fernsehers."), ("Code eingeben", "Tippe 4200542 ein und installiere IPVIO."), ("Playlist hinzufügen", "M3U-Link, Xtream-Zugang oder Stalker-Portal. Mit dem Handy dauert das nur Sekunden.")], ilink="Anleitung mit jedem Schritt", idl="Oder die APK direkt herunterladen", ireq="Für Android 7.0 oder neuer.",
 hh="Du hängst fest? Hier ist die Lösung", hp="28 kurze Anleitungen, Schritt für Schritt.", hall="Alle Anleitungen",
 top=["playlist-not-loading", "channel-not-playing", "buffering", "no-sound", "add-playlist", "guide-empty"],
 fh="Häufige Fragen", faq=[("Ist IPVIO wirklich kostenlos?", "Ja. Es gibt keine Werbung, kein Abo und keine Extras gegen Geld. Der Quellcode ist öffentlich, unter der Lizenz GPL-3.0."), ("Sind Sender dabei?", "Nein. IPVIO ist nur ein Player und enthält keine Sender, Filme oder Serien. Du fügst eine Playlist hinzu, die du nutzen darfst."), ("Auf welchen Geräten läuft die App?", "Auf Fire TV, Google TV, Android TV und Android-Boxen ab Android 7.0, außerdem auf Android-Handys und -Tablets. Für Samsung Tizen, LG webOS und Apple TV gibt es keine Version."), ("Welche Playlists gehen?", "M3U- und M3U8-Links oder -Dateien, Xtream-Codes-Zugänge und Stalker-Portale. Du kannst mehrere Playlists kombinieren."), ("Brauche ich ein Konto?", "Nein. App installieren, Playlist hinzufügen, schauen.")],
 eh="Schalt deinen Fernseher ein", only="IPVIO ist nur ein Player. Die App enthält keine Sender, Filme oder Serien. Du fügst deine eigene legale Playlist hinzu.", priv="Ohne Cookies und ohne Tracking.", src="Quellcode", help="Hilfe", lang="English", lcode="en", report="Problem melden", room="Wohnzimmer bei Nacht, auf dem Fernseher läuft die App IPVIO")}
ICON = dict(home="M4 11l8-7 8 7v9h-5v-6H9v6H4z", tv="M4 7h16v12H4zM8 3l4 4 4-4", film="M4 4h16v16H4zM8 4v16M16 4v16M4 12h16", heart="M12 20S4 15 4 9a4 4 0 018-1 4 4 0 018 1c0 6-8 11-8 11z", clock="M12 4a8 8 0 100 16 8 8 0 000-16zM12 8v4l3 2", gear="M12 9a3 3 0 100 6 3 3 0 000-6zM12 3v3M12 18v3M3 12h3M18 12h3M6 6l2 2M16 16l2 2M18 6l-2 2M8 16l-2 2")
ic = lambda n: f'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="{ICON[n]}"/></svg>'

def tv(lang, root):
    t = T[lang]; de = lang == "de"; f0 = FILMS[0]
    card = lambda i, f: f'<li data-i="{i}"{" class=on" if i == 0 else ""}><img src="{root}img/art/{f[0]}-s.webp" alt="" width="320" height="180"><b>{f[2] if de else f[1]}</b></li>'
    rows = "".join(f'<li data-r="{r}"><b>{t["chan"]} {r+1}</b>' + "".join(f'<span style="flex:{w}">{s}</span>' for s, w in zip(t["shows"][r], [(3, 5, 4), (4, 4, 4), (2, 6, 4), (4, 5, 3), (3, 6, 3), (4, 5, 3)][r])) + "</li>" for r in range(6))
    data = dict(films=[dict(a=f[0], t=f[2] if de else f[1], y=f[3], m=f[4], g=f[6] if de else f[5], d=f[8] if de else f[7]) for f in FILMS], shows=t["shows"], say=t["say"], chan=t["chan"], min=t["min"], root=root)
    return f'''<div class="tv" data-view="home"><div class="scr">
<div class="bg"><img src="{root}img/art/{f0[0]}.webp" alt="" width="1280" height="720"></div>
<div class="v-home"><div class="side"><img src="{root}img/mark.webp" alt="">{"".join(ic(n) for n in ICON)}</div>
<div class="inf"><p class="ti">{f0[2] if de else f0[1]}</p><p class="me">{f0[3]} · {f0[6] if de else f0[5]} · {f0[4]} {t["min"]}</p><p class="de">{f0[8] if de else f0[7]}</p><p class="bu"><span>{t["watch"]}</span><span>{t["info"]}</span></p></div>
<p class="rt"><b>{t["rowf"]}</b><small>{t["all"]}</small></p><ul class="row">{"".join(card(i, f) for i, f in enumerate(FILMS))}</ul></div>
<div class="v-guide"><p class="gh"><b>{t["guide"]}</b><span class="gt"></span></p><p class="hrs"><span>20:00</span><span>21:00</span><span>22:00</span></p><ul class="grid">{rows}</ul><i class="nowl"></i></div>
<div class="v-list"><b>{t["list"]}</b><ul>{"".join(f'<li data-c="{r}"><img src="{root}img/art/{FILMS[r][0]}-s.webp" alt="" loading="lazy"><span><b>{t["chan"]} {r+1}</b>{t["shows"][r][1]}</span></li>' for r in range(6))}</ul></div>
<div class="v-bar"><p><b class="bt"></b><span class="bs"></span></p><i><u></u></i><p class="bx"><span>21:14</span><span class="pp"></span><span>{t["ends"]} 21:50</span></p></div>
<p class="clock">21:14</p><p class="toast"></p></div></div><script type="application/json" id="tvd">{json.dumps(data, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script>'''

def pad(lang):
    k = T[lang]["keys"]
    return "".join(f'<button type="button" class="k-{n}" data-key="{n}" aria-label="{e(k[n])}"></button>' for n in ("up", "left", "ok", "right", "down", "back", "home", "play"))

def home(lang, root, arts, search, repo):
    t = T[lang]
    li = lambda s: f'<li><a href="help/{s}/">{e(arts[s]["title"])}</a></li>'
    ld = [{"@context": "https://schema.org", "@type": "SoftwareApplication", "name": "IPVIO", "alternateName": "IPVIO Stream", "applicationCategory": "MultimediaApplication", "operatingSystem": "Android 7.0+, Android TV, Google TV, Fire OS", "description": t["desc"], "url": BASE + ("" if lang == "en" else "de/"), "downloadUrl": APPS, "installUrl": BASE + ("" if lang == "en" else "de/") + "help/install/", "image": BASE + "img/share.jpg", "license": "https://www.gnu.org/licenses/gpl-3.0.html", "isAccessibleForFree": True, "inLanguage": lang, "sameAs": [repo, "https://www.reddit.com/r/ipvio"], "offers": {"@type": "Offer", "price": "0", "priceCurrency": "EUR"}},
          {"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": [{"@type": "Question", "name": q, "acceptedAnswer": {"@type": "Answer", "text": a}} for q, a in t["faq"]]}]
    if lang == "en": ld.append({"@context": "https://schema.org", "@type": "WebSite", "name": "IPVIO", "alternateName": "IPVIO Stream", "url": BASE})
    wall = "".join('<div>' + "".join(f'<img src="{root}img/art/{FILMS[(i+k*2) % 6][0]}-s.webp" alt="" width="320" height="180" loading="lazy">' for i in range(12)) + "</div>" for k in range(3))
    return f'''<section class="hero" id="hero">
<div class="scene"><picture><source media="(max-width:899px)" srcset="{root}img/room-m.webp"><img class="room" src="{root}img/room.webp" alt="{e(t["room"])}" width="2200" height="1375" fetchpriority="high"></picture>
<div class="tvbox" aria-hidden="true">{tv(lang, root)}</div></div>
<div class="intro"><h1>{t["h1"]}</h1><p class="lead">{t["lead"]}</p>
<p class="acts"><a class="btn" href="{APPS}">{t["get"]}</a><a class="dl" href="#install">{t["code"]} <b>4200542</b></a></p></div>
<div class="hand"><div class="rem"><img src="{root}img/remote.webp" alt="" width="640" height="2176">{pad(lang)}</div></div>
<div class="tip"><p>{t["try_"]}</p><p id="say" aria-live="polite">{t["say"]["start"]}</p><p class="smp">{t["sample"]}</p></div>
</section>
<section class="keysec"><div class="spin"><canvas width="640" height="720" data-turn="{root}img/turn/" data-n="32" aria-hidden="true"></canvas></div>
<div class="steps"><h2>{t["rh"]}</h2>{"".join(f"<div><h3>{a}</h3><p>{b}</p></div>" for a, b in t["rl"])}<p><a href="help/remote-keys/">{t["rlink"]}</a></p></div></section>
<section class="phone"><div class="txt"><h2>{t["ph"]}</h2><p>{t["pp"]}</p><p><a href="help/phone-setup/">{t["plink"]}</a></p></div>
<div class="pic"><img src="{root}img/phone.webp" alt="{e(t["palt"])}" width="1400" height="1050" loading="lazy"></div></section>
<section class="what"><h2>{t["wh"]}</h2><p class="lead">{t["wp"]}</p><div class="duo"><img src="{root}img/view-guide-{lang}.webp" alt="{e(t["guide"])}" width="1200" height="675" loading="lazy"><img src="{root}img/view-list-{lang}.webp" alt="{e(t["list"])}" width="1200" height="675" loading="lazy"></div><ul>{"".join(f'<li><a href="help/{s}/"><b>{a}</b><span>{b}</span></a></li>' for s, a, b in t["feats"])}</ul></section>
<section class="inst" id="install"><h2>{t["ih"]}</h2><ol>{"".join(f"<li><h3>{a}</h3><p>{b.replace('4200542', '<strong>4200542</strong>')}</p></li>" for a, b in t["steps"])}</ol>
<p class="acts"><a class="btn" href="help/install/">{t["ilink"]}</a><a class="dl" href="{APPS}">{t["idl"]}</a><span class="req">{t["ireq"]}</span></p></section>
<section class="ask"><h2>{t["hh"]}</h2><p>{t["hp"]}</p>{search(lang, "")}<ul class="top6">{"".join(li(s) for s in t["top"])}</ul><p><a class="btn" href="help/">{t["hall"]}</a></p></section>
<section class="faq"><h2>{t["fh"]}</h2><div>{"".join(f"<details><summary>{q}</summary><div><p>{a}</p></div></details>" for q, a in t["faq"])}</div></section>
<section class="end"><div class="wall" aria-hidden="true">{wall}</div><div class="fin"><h2>{t["eh"]}</h2><p class="acts"><a class="btn" href="{APPS}">{t["get"]}</a><a class="dl" href="#install">{t["code"]} <b>4200542</b></a></p></div></section>
<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False).replace("<", chr(92)+"u003c")}</script>'''
