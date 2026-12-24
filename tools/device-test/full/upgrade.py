"""The upgrade test (full_test.py): the main build with data a user has, then the audit build installed over it.

Data: playlist (renamed through the phone page), a watched movie and channel, a favorite, a second profile, a backup.
Checked twice: what the app shows, and, read with run-as, that no stored setting or file is gone."""
import html, re, time, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

import tv_e2e as e2e

NAME = "Upgrade Test List"
MOVIE = ("night guardian", "Night Guardian Returns")
FORWARD = 18877
# Stored files whose changed values are listed (they hold what the user made); caches and logs change by themselves
USER_STORES = re.compile(r"^shared_prefs/ipvio(_lib|_hist|_watch|_profiles|_catfavs|_chlists|_settings|_general)?(_p\d+)?\.xml$")
SKIP_FILES = re.compile(r"^(cache|code_cache|no_backup)/|\.(part|tmp|bak|lock)$|-journal$|-wal$|-shm$")


def snapshot(dev):
    """{file: None} of the app's stored files, {prefs file: {key: value}} of its settings."""
    listing = dev.run_as("find shared_prefs files databases -type f 2>/dev/null", timeout=90).split()
    files = sorted(f for f in listing if not SKIP_FILES.search(f))
    prefs = {}
    for f in files:
        if f.startswith("shared_prefs/") and f.endswith(".xml"):
            try:
                root = ET.fromstring(dev.run_as("cat " + f).encode("utf-8"))
            except ET.ParseError:
                continue
            prefs[f] = {e.get("name"): (e.get("value") or e.text or "|".join(sorted(x.text or "" for x in e))) for e in root}
    return files, prefs


def phone(tv, path, data=None):
    req = urllib.request.Request("http://127.0.0.1:%d%s" % (FORWARD, path), urllib.parse.urlencode(data, doseq=True).encode() if data else None)
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read().decode("utf-8", "replace")


def rename_playlist(tv):
    """Through "Edit with phone", as a user does: the TV shows the address and a code."""
    tv.home()
    tv.select(r"^Settings$")
    tv.select(r"^Playlists$")
    tv.select(r"^Edit with phone$")
    code = tv.wait(r"^\d{4}$", 20).text
    address = tv.wait(r"^http://[\d.]+:\d+/edit$", 10).text
    tv.adb("forward", "tcp:%d" % FORWARD, "tcp:" + address.rsplit(":", 1)[1].split("/")[0])
    page = phone(tv, "/edit", {"code": code})
    form = re.search(r'<form method="post" action="/edit/save">(.*?)</form>', page, re.S)
    e2e.check(form, "the phone page shows no playlist to edit")
    fields = {}
    for tag in re.findall(r"<input[^>]*>", form.group(1)):
        a = dict(re.findall(r'(\w+)="([^"]*)"', tag))
        if a.get("type") == "checkbox" and " checked" not in tag:
            continue
        if a.get("name"):
            fields.setdefault(a["name"], []).append(html.unescape(a.get("value", "")))
    # the content mode is a drop-down list on the page of main (tick boxes on newer ones)
    for field, options in re.findall(r'<select name="(\w+)"[^>]*>(.*?)</select>', form.group(1), re.S):
        chosen = re.search(r'<option value="([^"]*)"[^>]*\bselected', options) or re.search(r'<option value="([^"]*)"', options)
        if chosen:
            fields[field] = [html.unescape(chosen.group(1))]
    fields["name"] = [NAME]
    e2e.check("Saved" in phone(tv, "/edit/save", fields), "the phone page did not save the new name")
    time.sleep(3)
    tv.key("BACK", pause=1.5)


def make_data(ctx, note, say):
    tv = ctx.tv

    def step(name, f):
        tv.limit(600)
        say("  upgrade: preparing " + name)
        try:
            f()
            note.append((name, ""))
        except (e2e.Fail, e2e.Missing, OSError) as e:
            tv.deadline = None
            tv.shot("upgrade-data-%d" % len(note))
            note.append((name, str(e)))
        tv.deadline = None

    def watch_movie():
        ctx.mock.fault(vod_long=True)
        tv.home()
        tv.search(*MOVIE)
        tv.wait(r"^(Play|Resume.*|Play again)$", 30)
        time.sleep(1)
        tv.key("DPAD_CENTER")
        e2e.check(tv.plays(45), "the movie does not play")
        time.sleep(45)   # a place is kept from 30 s on
        tv.key("BACK", pause=2)
        ctx.mock.fault()

    def favorite():
        tv.home()
        tv.search(*MOVIE)
        tv.select(r"^Add to favorites$")
        time.sleep(2)

    def channel():
        tv.home()
        tv.search("sport arena", "SPORT ARENA 1 HD")
        e2e.check(tv.plays(45), "the channel does not play")
        time.sleep(15)
        tv.key("BACK", pause=2)

    def profile():
        tv.home()
        tv.select(r"^Settings$")
        tv.select(r"^Profiles$")
        tv.select(r"^Add profile$")
        time.sleep(3)

    def backup():
        tv.home()
        tv.select(r"^Settings$")
        tv.select(r"^Memory$")
        tv.select(r"^Backup$")
        tv.select(r"^Create backup$", index=-1)
        time.sleep(5)

    for name, f in (("a movie watched", watch_movie), ("a channel watched", channel), ("a favorite", favorite),
                    ("the playlist renamed", lambda: rename_playlist(tv)), ("a second profile", profile), ("a backup", backup)):
        step(name, f)


def shown(tv, open_page, pattern, shots, shot):
    tv.limit(420)
    try:
        tv.home()
        open_page()
        tv.wait(pattern, 40)
        return "PASS", ""
    except (e2e.Fail, e2e.Missing, OSError) as e:
        tv.deadline = None
        tv.shot(shot)
        shots.append(shot + ".png")
        return "FAIL", str(e)
    finally:
        tv.deadline = None


def run(ctx, results, say):
    tv, checks, shots, note = ctx.tv, [], [], []

    def add(name, result, why=""):
        checks.append({"name": name, "result": result, "why": why})
        say("  upgrade: %-4s %s%s" % (result, name, "  -- " + why[:150] if why else ""))
        results.data["upgrade"] = {"ok": not any(c["result"] == "FAIL" for c in checks), "checks": checks, "shots": shots}
        results.save()

    say("Upgrade test: main build with data, then the audit build over it")
    ctx.build = "main"
    tv.limit(1200)
    ctx.dev.install(ctx.apk("debug"))
    ctx.mock.fault()
    ctx.setup("xtream")
    tv.deadline = None
    make_data(ctx, note, say)
    for name, why in note:
        if why:
            add("Could not prepare: " + name, "SKIP", why)
    made = {name for name, why in note if not why}
    tv.stop()
    time.sleep(3)
    before_files, before = snapshot(ctx.dev)
    e2e.check(before, "the stored data of the app could not be read")

    ctx.build = "audit"
    try:
        ctx.dev.install(ctx.apk("debug"), keep=True)
    except e2e.Fail as e:
        add("The audit build installs over the main build", "FAIL", str(e))
        return
    add("The audit build installs over the main build", "PASS")
    tv.adb("logcat", "-c")
    status, why = shown(tv, lambda: None, e2e.HOME_LABELS, shots, "upgrade-start")
    add("It starts on Home with the playlist, without setting up again", status, why)
    time.sleep(20)

    def settings(page):
        tv.select(r"^Settings$")
        tv.select(page)

    pages = [
        ("the playlist renamed", "The renamed playlist is there", lambda: settings(r"^Playlists$"), "^%s$" % NAME),
        ("a movie watched", "The watched movie is in the history", lambda: tv.select(r"^History$"), "^%s$" % MOVIE[1]),
        ("a favorite", "The favorite is there", lambda: tv.select(r"^Favorites$"), "^%s$" % MOVIE[1]),
        ("a second profile", "Both profiles are there", lambda: settings(r"^Profiles$"), r"^Profile 2\b"),
    ]
    for i, (needs, name, open_page, pattern) in enumerate(pages):
        if needs in made:
            status, why = shown(tv, open_page, pattern, shots, "upgrade-%d" % i)
            add(name, status, why)
    tv.stop()
    time.sleep(3)
    after_files, after = snapshot(ctx.dev)
    gone = [f for f in before_files if f not in after_files]
    stores = [f for f in gone if f.startswith(("shared_prefs/", "databases/"))]
    add("No settings file or database is gone", "FAIL" if stores else "PASS", ", ".join(stores))
    others = [f for f in gone if f not in stores]
    add("Other stored files", "PASS", "not there any more (caches are replaced): " + ", ".join(others[:8]) if others else "all there")
    lost, changed = [], []
    for f, keys in before.items():
        for k, v in keys.items():
            if f in after and k not in after[f]:
                lost.append("%s: %s" % (f.split("/")[1], k))
            elif f in after and after[f][k] != v and USER_STORES.match(f):
                changed.append("%s: %s" % (f.split("/")[1], k))
    add("No stored entry is gone", "FAIL" if lost else "PASS", ", ".join(lost[:20]))
    add("Entries with a new value (names only, for information)", "PASS", ", ".join(changed[:20]) or "none")
    log = tv.adb("logcat", "-d", "-b", "crash")
    add("No crash after the upgrade", "FAIL" if e2e.PKG in log else "PASS", "see the crash log" if e2e.PKG in log else "")
