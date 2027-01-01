#!/usr/bin/env python3
"""Builds the IPVIO website (home page: home.py, guides: one .md file per language). Needs only Python 3. Run: python3 _src/build.py
Texts: _src/en.md and _src/de.md. Guide pictures: _src/static/img/<name>.webp|png|jpg (add "-de" for a German one);
a missing one is left out. Screenshots of the home page: _src/shots.py. Everything missing is listed at the end of the run."""
import datetime, html, json, os, re, shutil, sys
SRC = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.dirname(SRC)
BASE = "https://emrodev.github.io/IPVIO-Stream/"
REPO = "https://github.com/Emrodev/IPVIO-Stream"
APK = REPO + "/releases/latest/download/IPVIO-Stream.apk"
sys.path.insert(0, SRC); sys.dont_write_bytecode = True
import home as H
import lang as LG
import shots as SH
CATS = ["fix", "start", "watch", "setup"]
# The languages in the menu, in this order. English is the root of the site, the others are folders.
ORDER = ["en", "de", "es", "fr", "it", "pt", "tr", "pl", "nl", "ar"]
T = {
 "en": dict(tag="en", name="English", locale="en_US", lang_label="Language", hint="Read this page in English", home="IPVIO", help="Help", download="Download",
  cats=dict(fix="Something does not work", start="First steps", watch="Watching", setup="Make it yours", about="About IPVIO"),
  title="IPVIO: free IPTV player for Android TV and Fire TV",
  desc="Free, open-source IPTV player for Android TV, Google TV and Fire TV. Download, step-by-step guides and quick fixes for every problem.",
  h1="Your playlist, made for the TV", lead="A free, open-source IPTV player for Fire TV, Google TV and Android TV. No ads, no subscription, no account.",
  get="Download the app", code="Downloader code", ask="What do you need help with?", ph="For example: 403, no sound, favourites",
  none="Nothing found. Try one word, or", nonelink="report the problem", hits="guides found",
  remoteh="Press a button", remotep="See what it does in the app.", live="Live TV", movie="Movie", lists="Lists",
  only="IPVIO is only a player. It contains no channels, movies or series. You add your own legal playlist.",
  feats="What the app can do", more="All guides", moreh="Every guide", back="All guides", next="More on this topic", solved="Did this solve it?",
  yes="Yes", no="No", thanks="Great, enjoy watching.", sorry="Then let us look at it together.", report="Report the problem",
  reddit="Ask on Reddit", github="Report on GitHub", priv="No cookies and no tracking.", src="Source code", missing="This page does not exist", missp="Search for your question instead.",
  tpl="What did I do?\n\nWhat happened?\n{p}\nDevice: {d}\nApp version: {v}\n\nDiagnostics report (Settings > Diagnostics > Open on phone):\n",
  privacy="Privacy", verify="Verify the APK", fdev="Device", fver="App version", fprob="What is the problem?",
  fhint="Nothing is sent until you choose Reddit or GitHub. Then your text is part of the link that opens there.",
  fwarn="This looks like it contains a playlist address or a login (web address, user name, password or MAC address). Your text is not passed on to Reddit or GitHub until you remove it. Do not paste it there by hand either.",
  skip="Skip to content"),
 "de": dict(tag="de", name="Deutsch", locale="de_DE", lang_label="Sprache", hint="Diese Seite auf Deutsch lesen", home="IPVIO", help="Hilfe", download="Herunterladen",
  cats=dict(fix="Etwas funktioniert nicht", start="Erste Schritte", watch="Fernsehen und Filme", setup="Einrichten und anpassen", about="Über IPVIO"),
  title="IPVIO: kostenloser IPTV-Player für Android TV und Fire TV",
  desc="Kostenloser Open-Source-IPTV-Player für Android TV, Google TV und Fire TV. Download, einfache Anleitungen und schnelle Hilfe bei jedem Problem.",
  h1="Deine Playlist, gemacht für den Fernseher", lead="Ein kostenloser Open-Source-IPTV-Player für Fire TV, Google TV und Android TV. Ohne Werbung, ohne Abo, ohne Konto.",
  get="App herunterladen", code="Downloader-Code", ask="Wobei brauchst du Hilfe?", ph="Zum Beispiel: 403, kein Ton, Favoriten",
  none="Nichts gefunden. Versuch ein einzelnes Wort oder", nonelink="melde das Problem", hits="Anleitungen gefunden",
  remoteh="Drück eine Taste", remotep="Sieh, was sie in der App macht.", live="Live-TV", movie="Film", lists="Listen",
  only="IPVIO ist nur ein Player. Die App enthält keine Sender, Filme oder Serien. Du fügst deine eigene legale Playlist hinzu.",
  feats="Das kann die App", more="Alle Anleitungen", moreh="Alle Anleitungen", back="Alle Anleitungen", next="Mehr dazu", solved="Hat das geholfen?",
  yes="Ja", no="Nein", thanks="Super, viel Spaß beim Schauen.", sorry="Dann schauen wir uns das gemeinsam an.", report="Problem melden",
  reddit="Auf Reddit fragen", github="Auf GitHub melden", priv="Ohne Cookies und ohne Tracking.", src="Quellcode", missing="Diese Seite gibt es nicht", missp="Such stattdessen nach deiner Frage.",
  tpl="Was habe ich gemacht?\n\nWas ist passiert?\n{p}\nGerät: {d}\nApp-Version: {v}\n\nDiagnosebericht (Einstellungen > Diagnose > Am Handy öffnen):\n",
  privacy="Datenschutz", verify="APK prüfen", fdev="Gerät", fver="App-Version", fprob="Was ist das Problem?",
  fhint="Nichts wird gesendet, bevor du Reddit oder GitHub wählst. Dann steckt dein Text in dem Link, der dort geöffnet wird.",
  fwarn="Das sieht nach einer Playlist-Adresse oder einem Login aus (Webadresse, Benutzername, Passwort oder MAC-Adresse). Dein Text wird erst an Reddit oder GitHub weitergegeben, wenn du das entfernt hast. Füge es dort auch nicht von Hand ein.",
  skip="Zum Inhalt"),
}
FEATS = {
 "en": [("tv-guide", "Live TV with a guide", "Now, next, reminders and past shows."), ("rewind-record", "Pause and record", "Rewind live TV or save a show to USB."),
  ("phone-setup", "Phone as the remote", "Scan a code, then type and search on your phone."), ("google-drive", "Every TV in sync", "Favourites and history through your own Google Drive."),
  ("profiles-parental", "Profiles for everyone", "Own favourites, own history, PIN for children."), ("boomer-mode", "Simple Mode", "Big tiles for people who just want to watch.")],
 "de": [("tv-guide", "Live-TV mit Programm", "Jetzt, danach, Erinnerungen und Verpasstes."), ("rewind-record", "Anhalten und aufnehmen", "Live-TV zurückspulen oder auf USB speichern."),
  ("phone-setup", "Handy als Fernbedienung", "Code scannen, dann am Handy tippen und suchen."), ("google-drive", "Alle Fernseher gleich", "Favoriten und Verlauf über dein eigenes Google Drive."),
  ("profiles-parental", "Profile für alle", "Eigene Favoriten, eigener Verlauf, PIN für Kinder."), ("boomer-mode", "Einfacher Modus", "Große Kacheln für alle, die nur schauen wollen.")]}
# key: (live, movie, lists)
KEYS = {
 "en": dict(up=("Previous channel", "Show the controls", "Move up"), down=("Next channel", "Show the controls", "Move down"),
  left=("Open the channel list", "Skip back", "Move left, at the edge to the menu"), right=("Open the TV guide", "Skip forward", "Move right"),
  ok=("Show the controls", "Pause and continue", "Open"), hold=("Back to the last channel", "", "Open the menu: favourites, sort, hide"),
  back=("Close the channel", "Close the movie", "One step back"), red=("No function at first. You choose it yourself", "", ""), num=("Go to a channel number. 0 = last channel", "Jump to 0 % to 90 %", "")),
 "de": dict(up=("Voriger Sender", "Steuerung zeigen", "Nach oben"), down=("Nächster Sender", "Steuerung zeigen", "Nach unten"),
  left=("Senderliste öffnen", "Zurückspulen", "Nach links, am Rand ins Menü"), right=("TV-Guide öffnen", "Vorspulen", "Nach rechts"),
  ok=("Steuerung zeigen", "Pause und weiter", "Öffnen"), hold=("Zurück zum letzten Sender", "", "Menü öffnen: Favoriten, Ordnen, Ausblenden"),
  back=("Sender schließen", "Film schließen", "Ein Schritt zurück"), red=("Am Anfang ohne Funktion. Du wählst sie selbst", "", ""), num=("Zu einer Sendernummer. 0 = letzter Sender", "Springt zu 0 % bis 90 %", ""))}
KN = {"en": dict(up="Up", down="Down", left="Left", right="Right", ok="OK", hold="Hold OK", back="Back", red="Red", num="0-9", nothing="No function here"),
      "de": dict(up="Hoch", down="Runter", left="Links", right="Rechts", ok="OK", hold="OK halten", back="Zurück", red="Rot", num="0-9", nothing="Hier ohne Funktion")}
for c, m in LG.MODS.items():
    T[c], FEATS[c], KEYS[c], KN[c] = m.T, m.FEATS, m.KEYS, m.KN
missing = set(); e = html.escape

def load(lang):
    arts = {}
    for block in re.split(r"(?m)^=== ", open(f"{SRC}/{lang}.md", encoding="utf-8").read())[1:]:
        head, body = block.split("\n", 1); slug, cat, kw = [x.strip() for x in head.split("|")]
        lines = body.strip().split("\n")
        arts[slug] = dict(slug=slug, cat=cat, kw=kw, title=lines[0][2:].strip(), sum=lines[1].strip(), body=lines[2:])
    return arts

def inline(s, arts):
    s = e(s, quote=False)
    s = re.sub(r"\[\[(.+?)\]\]", lambda m: '<span class="ui">' + ' <i>›</i> '.join(p.strip() for p in m[1].split("&gt;")) + "</span>", s)
    def link(m):
        if m[2].startswith("http"): return f'<a href="{m[2]}" rel="noopener">{m[1]}</a>'
        if m[2] not in arts: sys.exit(f"Broken link: {m[2]}")
        return f'<a href="../{m[2]}/">{m[1]}</a>'
    s = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", link, s)
    s = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", s)
    return re.sub(r"\*([^*]+)\*", r"<em>\1</em>", s)

def picture(name, alt, lang, root):
    for n in (f"{name}-{lang}", name):
        for x in ("webp", "png", "jpg"):
            if os.path.exists(f"{SRC}/static/img/{n}.{x}"):
                return f'<figure><img src="{root}img/{n}.{x}" alt="{e(alt)}" loading="lazy"><figcaption>{e(alt)}</figcaption></figure>'
    missing.add(name); return ""

def remote(lang):
    t, n = T[lang], KN[lang]
    b = lambda k, c, x: f'<button type="button" data-k="{k}" class="{c}" aria-label="{n[k]}">{x}</button>'
    ar = lambda d: f'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="{d}"/></svg>'
    data = json.dumps(dict(keys=KEYS[lang], names=n), ensure_ascii=False).replace("<", "\\u003c")
    return f'''<div class="remote" data-remote>
<div class="body" dir="ltr"><div class="lens"></div><div class="ring">{b("up","u",ar("M6 15l6-6 6 6"))}{b("left","l",ar("M15 6l-6 6 6 6"))}{b("ok","o","OK")}{b("right","r",ar("M9 6l6 6-6 6"))}{b("down","d",ar("M6 9l6 6 6-6"))}</div>
<div class="keys">{b("back","",ar("M10 6L5 11l5 5M5 11h9a5 5 0 010 10h-2"))}{b("hold","w",n["hold"])}{b("red","red","")}{b("num","w","0-9")}</div></div>
<div class="say"><p class="sayh">{t["remoteh"]}</p><p>{t["remotep"]}</p>
<div class="modes" role="group">{"".join(f'<button type="button" data-m="{i}" aria-pressed="{str(i==0).lower()}">{t[x]}</button>' for i,x in enumerate(("live","movie","lists")))}</div>
<p class="out" aria-live="polite"><b>{n["right"]}</b><span>{KEYS[lang]["right"][0]}</span></p></div>
<script type="application/json">{data}</script></div>'''

def report(lang):
    t = T[lang]
    field = lambda k, label, el: f'<label for="r{k}">{label}</label>{el}'
    one = lambda k, n: f'<input id="r{k}" data-f="{k}" maxlength="{n}" autocomplete="off">'
    form = (f'<div class="report" data-form hidden>{field("d", t["fdev"], one("d", 60))}{field("v", t["fver"], one("v", 30))}'
        + field("p", t["fprob"], '<textarea id="rp" data-f="p" rows="5" maxlength="1500" autocomplete="off"></textarea>')
        + f'<p class="hint2">{t["fhint"]}</p><p class="note" role="alert" hidden>{t["fwarn"]}</p></div>')
    return form + f'<p class="acts"><a class="btn" data-report="reddit" href="https://www.reddit.com/r/ipvio/submit">{t["reddit"]}</a><a class="btn ghost" data-report="github" href="{REPO}/issues/new">{t["github"]}</a></p>'

def body(a, arts, lang, root):
    out, L, i, opt = [], a["body"], 0, False
    I = lambda s: inline(s, arts)
    def close():
        nonlocal opt
        if opt: out.append("</div></details>"); opt = False
    group = False
    while i < len(L):
        s = L[i].rstrip()
        if s == "```":
            j = L.index("```", i + 1); out.append("<pre><code>" + e("\n".join(L[i+1:j]), quote=False) + "</code></pre>"); i = j + 1; continue
        if s.startswith("## "):
            close()
            if group: out.append("</div>"); group = False
            out.append(f"<h2>{I(s[3:])}</h2>")
        elif s.startswith("? "):
            out.append(f'<div class="pick"><p class="q">{I(s[2:])}</p>'); group = True
        elif s.startswith("= "):
            close(); m = re.match(r"(.*?)(?: \{([a-z0-9 ]+)\})?$", s[2:])
            code = f' data-e="{m[2]}"' if m[2] else ""
            out.append(f'<details name="p"{code}><summary>{I(m[1])}</summary><div>'); opt = True
        elif re.match(r"\d+\. ", s) or s.startswith("- "):
            tag = "ul" if s[0] == "-" else "ol"; items = []
            while i < len(L) and re.match(r"\d+\. |- ", L[i]): items.append("<li><span>" + I(re.sub(r"^(\d+\.|-) ", "", L[i])) + "</span></li>"); i += 1
            out.append(f"<{tag}>{''.join(items)}</{tag}>"); continue
        elif s.startswith("| "):
            rows = []
            while i < len(L) and L[i].startswith("| "): rows.append([I(c.strip()) for c in L[i].strip().strip("|").split(" | ")]); i += 1
            hd = rows[0]
            out.append("<table><thead><tr>" + "".join(f"<th>{c}</th>" for c in hd) + "</tr></thead><tbody>" + "".join("<tr>" + "".join(f'<td data-l="{e(re.sub("<.*?>","",h))}"><span>{c}</span></td>' for h, c in zip(hd, r)) + "</tr>" for r in rows[1:]) + "</tbody></table>"); continue
        elif s.startswith("! "):
            if opt and not (i + 1 < len(L) and L[i+1].startswith("= ")):
                close(); out.append("</div>"); group = False
            out.append(f'<p class="note">{I(s[2:])}</p>')
        elif s.startswith("{img:"): 
            if group: close(); out.append("</div>"); group = False
            out.append(picture(*s[5:-1].split("|"), lang, root))
        elif s == "{remote}": out.append(remote(lang))
        elif s == "{report}": out.append(report(lang))
        elif s: out.append(f"<p>{I(s)}</p>")
        i += 1
    close()
    if group: out.append("</div>")
    return "\n".join(out)

def prefix(lang):
    """The folder of a language: none for English (the root), "de/" for German, and so on."""
    return "" if lang == "en" else lang + "/"

# Google Search Console checks this tag on the English start page again and again: do not remove it.
GOOGLE = "fXbWIhH-gA2EYxLnR8zZNVFg6bIhhineamjY35WWMis"

def page(lang, path, title, desc, main, root, alt=True, index=True, css="", crumbs=()):
    t = T[lang]; pre = prefix(lang)
    if index:
        links = f'<link rel="canonical" href="{BASE}{pre}{path}">' + "".join(f'\n<link rel="alternate" hreflang="{T[c]["tag"]}" href="{BASE}{prefix(c)}{path}">' for c in ORDER) + f'\n<link rel="alternate" hreflang="x-default" href="{BASE}{path}">'
    else: links = '<meta name="robots" content="noindex">'
    h = root + pre
    extra = js = ""
    if css == "home":
        extra = f'<link rel="stylesheet" href="{root}home.css">'; js = f'<script src="{root}app.js" defer></script>'
    if lang == "en" and path == "" and index: extra += f'\n<meta name="google-site-verification" content="{GOOGLE}">'
    if crumbs: extra += '\n<script type="application/ld+json">' + json.dumps({"@context": "https://schema.org", "@type": "BreadcrumbList", "itemListElement": [{"@type": "ListItem", "position": i+1, "name": n, "item": BASE + pre + u} for i, (n, u) in enumerate(crumbs)]}, ensure_ascii=False).replace("<", "\\u003c") + "</script>"
    def item(c):
        tag = T[c]["tag"]; cur = ' aria-current="page"' if c == lang else ""
        return f'<li><a href="{root}{prefix(c)}{path}" lang="{tag}" hreflang="{tag}" data-lang="{c}" data-hint="{e(T[c]["hint"])}"{cur}>{e(T[c]["name"])}</a></li>'
    menu = f'<details class="lang"><summary><span class="sr">{t["lang_label"]}: </span>{e(t["name"])}</summary><ul>' + "".join(item(c) for c in ORDER) + "</ul></details>"
    rtl = ' dir="rtl"' if t.get("dir") == "rtl" else ""
    return f'''<!DOCTYPE html>
<html lang="{t["tag"]}"{rtl} data-root="{root}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{e(title)}</title>
<meta name="description" content="{e(desc)}">
{links}
<meta property="og:title" content="{e(title)}"><meta property="og:description" content="{e(desc)}"><meta property="og:type" content="website"><meta property="og:site_name" content="IPVIO"><meta property="og:url" content="{BASE}{pre}{path}"><meta property="og:locale" content="{t["locale"]}">
<meta property="og:image" content="{BASE}img/share.jpg"><meta property="og:image:width" content="1200"><meta property="og:image:height" content="630"><meta name="twitter:card" content="summary_large_image">
<meta name="theme-color" content="#070b14">
<link rel="icon" href="{root}icon.png" type="image/png" sizes="192x192"><link rel="apple-touch-icon" href="{root}icon.png">
<link rel="preload" href="{root}fonts/outfit-regular.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="{root}style.css">{extra}
</head>
<body class="{css}">
<a class="skip" href="#main">{t["skip"]}</a>
<header><a class="logo" href="{h or './'}"><img src="{root}img/mark.webp" alt="" width="34" height="36"><img src="{root}img/wordmark.webp" alt="IPVIO" width="83" height="16"></a>
<nav>{f'<a href="#features">{H.T[lang]["nav"]}</a>' if css == "home" else ""}<a href="{h}help/">{t["help"]}</a><a href="{h}help/install/">{t["download"]}</a>{menu}</nav>
</header>
<main id="main">
{main}
</main>
<footer><p>{t["only"]}</p><p><a href="{REPO}">{t["src"]}</a><a href="https://www.reddit.com/r/ipvio">Reddit</a><a href="{h}help/report-problem/">{t["report"]}</a><a href="{h}help/privacy/">{t["privacy"]}</a><a href="{h}help/verify-apk/">{t["verify"]}</a></p><p>{t["priv"]}</p></footer>
<script src="{root}site.js" defer></script>{js}
</body>
</html>
'''

def write(path, s):
    if os.path.exists(f"{OUT}/{path}") and open(f"{OUT}/{path}", encoding="utf-8").read() != s or not os.path.exists(f"{OUT}/{path}"): changed.add(path)
    p = f"{OUT}/{path}"; os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w", encoding="utf-8").write(s)

def search(lang, h):
    t = T[lang]
    return f'''<form class="search" role="search" action="{h}help/"><label for="q">{t["ask"]}</label>
<input id="q" name="q" type="search" placeholder="{t["ph"]}" autocomplete="off" data-index="{h}search.json" data-help="{h}help/">
<div id="res" data-none="{t["none"]}" data-link="{t["nonelink"]}" data-hits="{t["hits"]}" aria-live="polite"></div></form>'''

def lists(arts, h, lang, tag="h2"):
    t = T[lang]
    return "".join(f'<section class="cat {c}"><{tag}>{t["cats"][c]}</{tag}><ul>' + "".join(f'<li><a href="{h}help/{a["slug"]}/">{e(a["title"])}</a></li>' for a in arts.values() if a["cat"] == c) + "</ul></section>" for c in CATS)

GO = """<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex"><title>IPVIO help</title><link rel="stylesheet" href="../style.css">
<script>{const p=new URLSearchParams(location.search),s=SLUGS,t=p.get("t"),e=p.get("e")||"",P=PREFIXES,
l=(p.get("l")||navigator.language||"en").toLowerCase().split(/[-_]/)[0],d=Object.prototype.hasOwnProperty.call(P,l)?P[l]:"";
try{for(const k of["v","d","e"])sessionStorage.setItem("ipvio-"+k,(p.get(k)||"").slice(0,60))}catch(x){}
location.replace("../"+d+"help/"+(s.includes(t)?t+"/"+(/^[a-z0-9]{1,12}$/.test(e)?"?e="+e:""):""))}</script></head><body><main><p><a href="../help/">Open the help</a></p><ul>LINKS</ul></main></body></html>
"""

# Guides that got a new page name: old name -> new name. The old address forwards, so shared links keep working.
MOVED = {"quick-start-pc": "quick-start-tv"}
FORWARD = """<!DOCTYPE html><html lang="LANG"><head><meta charset="utf-8"><meta name="robots" content="noindex"><title>IPVIO</title><link rel="canonical" href="URL"><meta http-equiv="refresh" content="0; url=../NEW/"></head><body><p><a href="../NEW/">TITLE</a></p></body></html>
"""

def sig(a):
    """What a translated guide must keep from English: its headings, option lines, error codes, pictures and boxes."""
    L = [x.strip() for x in a["body"]]
    return dict(heads=sum(x.startswith("## ") for x in L), picks=sum(x.startswith("? ") for x in L), notes=sum(x.startswith("! ") for x in L),
        opts=sum(x.startswith("= ") for x in L), codes=sorted(m[1] for x in L if x.startswith("= ") for m in [re.search(r"\{([a-z0-9 ]+)\}$", x)] if m),
        pics=sorted(m[1] for x in L for m in [re.match(r"\{img:([^|}]+)", x)] if m), boxes=sorted(x for x in L if x in ("{remote}", "{report}")),
        code=sum(x == "```" for x in L), tables=sum(x.startswith("| ") for x in L))

def check(allarts):
    """Stops the build when a language misses a page, an option line, an error code or a key that English has."""
    bad, en = [], allarts["en"]
    for c in ORDER:
        if c not in allarts or c not in T or c not in H.T: bad.append(f"{c}: no texts or no guides"); continue
        arts = allarts[c]
        if set(arts) != set(en): bad.append(f"{c}.md: pages differ: {sorted(set(en) ^ set(arts))}")
        for s in en:
            if s in arts and sig(arts[s]) != sig(en[s]):
                a, b = sig(en[s]), sig(arts[s]); bad.append(f"{c}.md, {s}: " + ", ".join(f"{k} {a[k]} (en) vs {b[k]}" for k in a if a[k] != b[k]))
        for name, d in (("T", T[c]), ("H", H.T[c])):
            miss = (set(T["en"] if name == "T" else H.T["en"]) ^ set(d)) - {"dir"}  # dir: text direction, only Arabic has it
            if miss: bad.append(f"{c}: keys of {name} differ: {sorted(miss)}")
        for k in ("cats", "tags", "tab"):
            if k in H.T[c] and set(H.T["en"][k]) != set(H.T[c][k]): bad.append(f"{c}: {k} keys differ")
        if set(KEYS[c]) != set(KEYS["en"]) or set(KN[c]) != set(KN["en"]) or [x[0] for x in FEATS[c]] != [x[0] for x in FEATS["en"]]: bad.append(f"{c}: remote keys, feature list or their order differ from English")
        if any(len(KEYS[c][k]) != 3 for k in KEYS[c]): bad.append(f"{c}: a remote key needs three texts")
        for k in ("hi", "sh", "topics", "steps", "faq", "top"):
            if len(H.T[c][k]) != len(H.T["en"][k]): bad.append(f"{c}: {k} has {len(H.T[c][k])} entries, English {len(H.T['en'][k])}")
        if [x[1] for x in H.T[c]["hi"]] != [x[1] for x in H.T["en"]["hi"]] or [x[0] for x in H.T[c]["hi"]] != [x[0] for x in H.T["en"]["hi"]]:
            bad.append(f"{c}: highlights differ in order or screenshots")
        if [[m for _, m in items] for _, items in H.T[c]["topics"]] != [[m for _, m in items] for _, items in H.T["en"]["topics"]]:
            bad.append(f"{c}: feature marks (off, key, provider) differ from English")
        if [x[5] for x in H.T[c]["hi"]] != [x[5] for x in H.T["en"]["hi"]]: bad.append(f"{c}: highlight guide links differ")
        if [len(x[1]) for x in H.T[c]["hi"]] != [len(x[1]) for x in H.T["en"]["hi"]]: bad.append(f"{c}: highlight screenshot count differs")
        if not c in LG.MODS and c not in ("en", "de"): bad.append(f"{c}: no file in _src/lang/")
        if c not in ("en", "de") and set(LG.MODS[c].SHOTS) != set(SH.SHOTS): bad.append(f"{c}: picture labels differ")
        for k in ("name", "tag", "locale", "hint", "lang_label"):
            if not T[c].get(k): bad.append(f"{c}: {k} is missing")
    if bad: sys.exit("Build stopped, texts incomplete:\n  " + "\n  ".join(bad))

changed = set()
def main():
    old = dict(re.findall(r"<loc>(.*?)</loc><lastmod>(.*?)</lastmod>", open(f"{OUT}/sitemap.xml").read())) if os.path.exists(f"{OUT}/sitemap.xml") else {}
    today = datetime.date.today().isoformat()
    shutil.copytree(f"{SRC}/static", OUT, dirs_exist_ok=True)
    urls, allarts = [], {l: load(l) for l in T}
    check(allarts)
    for lang, arts in allarts.items():
        t = T[lang]; pre = prefix(lang)
        up = "" if lang == "en" else "../"
        # Home
        home = H.home(lang, up, arts, search, REPO)
        write(f"{pre}index.html", page(lang, "", H.T[lang]["title"], H.T[lang]["desc"], home, up, css="home")); urls.append(pre)
        # Help index
        r = up + "../"
        write(f"{pre}help/index.html", page(lang, "help/", f'{t["help"]} · IPVIO', t["desc"], f'<section class="ask top"><h1>{t["moreh"]}</h1>{search(lang, "../")}</section><div class="cats">{lists(arts, "../", lang)}</div>', r)); urls.append(pre + "help/")
        r = up + "../../"
        for a in arts.values():
            rel = [x for x in arts.values() if x["cat"] == a["cat"] and x is not a]
            k = list(arts).index(a["slug"]); rel = sorted(rel, key=lambda x: (list(arts).index(x["slug"]) - k) % len(arts))[:4]
            ask = "" if a["slug"] == "report-problem" or a["cat"] == "about" else f'''<div class="solved" data-solved><p>{t["solved"]}</p><button type="button" data-a="y">{t["yes"]}</button><button type="button" data-a="n">{t["no"]}</button><p data-r="y" hidden>{t["thanks"]}</p><p data-r="n" hidden>{t["sorry"]} <a href="../report-problem/?t={a["slug"]}">{t["report"]}</a></p></div>'''
            m = f'''<article data-slug="{a["slug"]}"><p class="crumb"><a href="../">{t["back"]}</a> <i>›</i> {t["cats"][a["cat"]]}</p><h1>{e(a["title"])}</h1><p class="lead">{e(a["sum"])}</p>
{body(a, arts, lang, r)}
{ask}</article>
<aside><h2>{t["next"]}</h2><ul>{"".join(f'<li><a href="../{x["slug"]}/">{e(x["title"])}</a></li>' for x in rel)}</ul></aside>'''
            tpl = f'<script type="application/json" id="tpl">{json.dumps(t["tpl"], ensure_ascii=False)}</script>' if a["slug"] == "report-problem" else ""
            write(f'{pre}help/{a["slug"]}/index.html', page(lang, f'help/{a["slug"]}/', f'{a["title"]} · IPVIO', a["sum"], m + tpl, r, css="art", crumbs=((t["home"], ""), (t["help"], "help/"), (a["title"], f'help/{a["slug"]}/')))); urls.append(f'{pre}help/{a["slug"]}/')
        plain = lambda a: re.sub(r"\{[a-z0-9 ]+\}|[\[\]*|#{}]|\([a-z-]+\)|```|^[=?!] ", " ", " ".join(a["body"]))
        write(f"{pre}search.json", json.dumps([dict(s=a["slug"], t=a["title"], d=a["sum"], k=a["kw"], b=re.sub(r"\s+", " ", plain(a))) for a in arts.values()], ensure_ascii=False))
        for o, n in MOVED.items():
            write(f"{pre}help/{o}/index.html", FORWARD.replace("LANG", t["tag"]).replace("URL", f"{BASE}{pre}help/{n}/").replace("NEW", n).replace("TITLE", e(arts[n]["title"])))
    # QR target: go/?t=<slug>&e=<error code>&l=<lang>&v=<app version>&d=<device>
    slugs = json.dumps(sorted(allarts["en"]))
    prefixes = json.dumps({c: prefix(c) for c in ORDER})
    links = "".join(f'<li><a href="../{prefix(c)}help/" lang="{T[c]["tag"]}">{T[c]["name"]}</a></li>' for c in ORDER)
    write("go/index.html", GO.replace("SLUGS", slugs).replace("PREFIXES", prefixes).replace("LINKS", links))
    t = T["en"]
    nf = page("en", "", t["missing"], t["desc"], f'<section class="ask top"><h1>{t["missing"]}</h1><p>{t["missp"]}</p>{search("en", "/IPVIO-Stream/")}</section>', "/IPVIO-Stream/", index=False)
    write("404.html", nf)
    write("sitemap.xml", '<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">' + "".join(f"<url><loc>{BASE}{u}</loc><lastmod>{today if u + 'index.html' in changed else old.get(BASE + u, today)}</lastmod></url>" for u in urls) + "</urlset>\n")
    write(".nojekyll", "")
    print(f"{len(urls)} pages built.")
    if missing: print("Guide pictures still missing (_src/static/img/<name>.webp): " + ", ".join(sorted(missing)))
    for head, mobile in (("TV", False), ("Phone and tablet", True)):
        gone = sorted((n for n in H.missing if n.startswith("m") == mobile), key=lambda n: n)
        if gone: print(f"{head} screenshots not on the page yet (python3 _src/shots.py <folder>):\n" + "".join(f"  {n}.png  {H.SH.SHOTS[n][2]}\n" for n in gone), end="")
main()
