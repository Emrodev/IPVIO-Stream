#!/usr/bin/env python3
"""End-to-end test of IPVIO Stream on an Android TV emulator or a TV, against the mock provider.

It installs the debug build, adds the mock playlist through the app's phone page (as a user does), then drives the app
with the remote's keys and checks what is on screen, what plays and what the provider was asked. Needs python3, adb and
ffmpeg (for the mock's videos); no Python packages.

  python3 tools/device-test/tv_e2e.py --device emulator-5556 --apk app/build/outputs/apk/debug/app-debug.apk
  python3 tools/device-test/tv_e2e.py --device emulator-5556 --only P2,P3     # some scenarios, app as it is installed
  python3 tools/device-test/tv_e2e.py --list

SAFETY: a run CLEARS THE DATA of the test build (com.ipvio.stream.test). On anything that is not an emulator it therefore
stops unless --wipe-test-app is given. The normal app is never touched, only stopped if it runs (one player at a time).
Media volume is set to 0 for the run and put back afterwards.

Result: a table, <out>/results.json, and a screenshot per scenario. Exit code 0 = nothing failed.
"""
import argparse, json, os, re, signal, socket, subprocess, sys, time, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MOCK = os.path.join(ROOT, "docs", "testing", "mock")
PKG = "com.ipvio.stream.test"
ACTIVITY = PKG + "/com.ipvio.stream.MainActivity"
SCENARIOS = []
# Provider settings that stay on while a source is tested
PROFILES = {"portal": {"profile": "replica", "replica_search": True, "replica_plant": ["Crimson Skye", "Velvet Quarry"],
                       "replica_front": ["Crimson Skies", "Crimson Skyline", "Crimson Sky"], "replica_max_total": 400}}


class Fail(Exception):
    pass


class Skip(Exception):
    pass


def scenario(ident, title, source="xtream"):
    def add(f):
        SCENARIOS.append((ident, title, source, f))
        return f
    return add


def check(ok, why):
    if not ok:
        raise Fail(why)


class Mock:
    """The mock provider in its own state folder, so a mock you run by hand keeps its settings."""

    def __init__(self, state, port):
        self.port, self.state = port, os.path.join(state, "e2e")
        self.log = os.path.join(self.state, "server.log")
        self.proc = None
        media = os.path.join(state, "media")
        os.makedirs(media, exist_ok=True)
        os.makedirs(self.state, exist_ok=True)
        link = os.path.join(self.state, "media")
        if not os.path.exists(link):
            os.symlink(media, link)
        snap, own = os.path.join(state, "portal_snapshot.json"), os.path.join(self.state, "portal_snapshot.json")
        if os.path.exists(snap) and not os.path.exists(own):
            os.symlink(snap, own)
        self.base = {}
        self.fault()

    def big_portal(self):
        """The shape of a real portal; its snapshot is made by portal_snapshot.py and never in the repository."""
        return os.path.exists(os.path.join(self.state, "portal_snapshot.json"))

    def fault(self, **cfg):
        """Sets the provider's faults on top of [base]; no argument = everything works."""
        cfg = {**self.base, **cfg}
        tmp = os.path.join(self.state, "config.json.tmp")
        with open(tmp, "w") as f:
            json.dump(cfg, f)
        os.replace(tmp, os.path.join(self.state, "config.json"))

    def start(self):
        with socket.socket() as s:
            if s.connect_ex(("127.0.0.1", self.port)) == 0:
                sys.exit("port %d is in use; choose another with --port" % self.port)
        out = open(self.log, "w")
        self.proc = subprocess.Popen([sys.executable, "-u", os.path.join(MOCK, "mock_iptv.py"), "--port", str(self.port),
                                      "--state", self.state], stdout=out, stderr=subprocess.STDOUT)
        for _ in range(300):
            if self.proc.poll() is not None:
                sys.exit("the mock provider did not start, see " + self.log)
            if "mock IPTV on port" in open(self.log).read():
                return
            time.sleep(1)
        sys.exit("the mock provider did not start within 5 minutes, see " + self.log)

    def stop(self):
        if self.proc:
            self.proc.terminate()

    def mark(self):
        return os.path.getsize(self.log)

    def since(self, mark):
        with open(self.log, errors="replace") as f:
            f.seek(mark)
            return f.read()


class Node:
    def __init__(self, e):
        a = e.attrib
        self.text = a.get("text") or ""
        self.desc = a.get("content-desc") or ""
        self.focused = a.get("focused") == "true"
        self.box = tuple(int(x) for x in re.findall(r"\d+", a.get("bounds", "[0,0][0,0]")))
        self.label = self.text or self.desc
        self.inner = [x.attrib.get("text") or x.attrib.get("content-desc") for x in e.iter()
                      if x.attrib.get("text") or x.attrib.get("content-desc")]

    @property
    def center(self):
        x1, y1, x2, y2 = self.box
        return (x1 + x2) // 2, (y1 + y2) // 2


class Tv:
    def __init__(self, serial, out, host):
        self.serial, self.out, self.host = serial, out, host

    def adb(self, *args, timeout=60, binary=False):
        r = subprocess.run(["adb", "-s", self.serial, *args], capture_output=True, timeout=timeout)
        return r.stdout if binary else r.stdout.decode("utf-8", "replace")

    def sh(self, cmd, timeout=60):
        return self.adb("shell", cmd, timeout=timeout)

    # -- screen
    def nodes(self):
        for _ in range(4):
            raw = self.adb("exec-out", "uiautomator", "dump", "/dev/tty")
            i, j = raw.find("<?xml"), raw.rfind("</hierarchy>")
            if i >= 0 and j > 0:
                return [Node(e) for e in ET.fromstring(raw[i:j + 12]).iter("node")]
            time.sleep(0.5)
        raise Fail("the screen could not be read")

    def labels(self):
        return [n.label for n in self.nodes() if n.label]

    def find(self, pattern, nodes=None):
        rx = re.compile(pattern)
        return next((n for n in (nodes or self.nodes()) if rx.search(n.text) or rx.search(n.desc)), None)

    def wait(self, pattern, seconds=20, why=None):
        end = time.time() + seconds
        while True:
            n = self.find(pattern)
            if n:
                return n
            if time.time() > end:
                raise Fail(why or "not on screen after %d s: %s (screen: %s)" % (seconds, pattern, " | ".join(self.labels())[:300]))
            time.sleep(0.7)

    def gone(self, pattern, seconds=20):
        end = time.time() + seconds
        while self.find(pattern):
            check(time.time() < end, "still on screen after %d s: %s" % (seconds, pattern))
            time.sleep(0.7)

    def focused(self):
        """The focused element (the smallest one, containers can be focused too) or None."""
        f = [n for n in self.nodes() if n.focused]
        return min(f, key=lambda n: (n.box[2] - n.box[0]) * (n.box[3] - n.box[1])) if f else None

    def focus(self):
        """Labels inside the focused element."""
        n = self.focused()
        return n.inner if n else []

    def reach(self, pattern, key="DPAD_DOWN", presses=12):
        """Presses [key] until the text is on screen."""
        for _ in range(presses):
            n = self.find(pattern)
            if n:
                return n
            self.key(key, pause=1.2)
        raise Fail("not reached with %d x %s: %s" % (presses, key, pattern))

    def shot(self, name):
        p = os.path.join(self.out, name + ".png")
        with open(p, "wb") as f:
            f.write(self.adb("exec-out", "screencap", "-p", binary=True))
        return p

    # -- input
    def key(self, *names, pause=0.6):
        for n in names:
            self.sh("input keyevent " + n)
            time.sleep(pause)

    def tap(self, pattern, seconds=15):
        n = self.wait(pattern, seconds)
        self.sh("input tap %d %d" % n.center)
        time.sleep(0.8)

    # -- app
    def pid(self):
        return self.sh("pidof " + PKG).strip().split(" ")[0]

    def stop(self):
        self.sh("am force-stop " + PKG)

    def launch(self):
        self.sh("am start -n " + ACTIVITY)

    def home(self):
        """Fresh app process on the Home page, remote mode (the first key after a touch only ends the touch mode)."""
        self.stop()
        self.launch()
        self.wait(r"^Recently added|^Continue watching|^Live now|^Watch now$", 60)
        time.sleep(3)

    def sounding(self):
        """True while the app has a running audio track (also at volume 0)."""
        pid = self.pid()
        return any("/" + pid + " " in l and "state:started" in l for l in self.sh("dumpsys audio").splitlines()
                   if "AudioPlaybackConfiguration" in l) if pid else False

    def plays(self, seconds=25):
        end = time.time() + seconds
        while time.time() < end:
            if self.sounding():
                return True
            time.sleep(1)
        return False

    def crashes(self):
        """Crashes of the app. Not every FATAL EXCEPTION: the tool that reads the screen (uiautomator) can crash too."""
        return [l for l in self.adb("logcat", "-d", "-v", "brief", timeout=90).splitlines()
                if re.search(r"AndroidRuntime.*Process: " + re.escape(PKG) + r"\b", l) or ("ANR in " + PKG in l)]

    def type_search(self, text, opened=False):
        """Search page: types [text] on the app's own keyboard."""
        if not opened:
            self.tap(r"^Search\.\.\.$")
        time.sleep(1)
        keys = self.nodes()
        for ch in text:
            n = next((n for n in keys if n.text == ("Space" if ch == " " else ch)), None)
            check(n, "key %r is missing on the search keyboard" % ch)
            self.sh("input tap %d %d" % n.center)
            time.sleep(0.25)
        later = self.find(r"^Later$")   # the notice about a new version came up while typing
        if later:
            self.sh("input tap %d %d" % later.center)
            time.sleep(1)
            self.tap(r"^Clear all$")
            self.type_search(text, opened=True)

    def search(self, text, result):
        """Searches [text] and opens the hit [result] with the remote's keys."""
        self.type_search(text)
        hits = lambda: [n for n in self.nodes() if n.text == result and n.box[0] > 680 and n.box[1] > 800]
        end = time.time() + 25
        while not hits():
            check(time.time() < end, "search for %r does not show %r" % (text, result))
            time.sleep(1)
        self.go_to(lambda: hits()[0].center if hits() else None)
        self.key("DPAD_CENTER", pause=1.5)

    def go_to(self, target, presses=30):
        """Moves the focus with the remote's keys onto the card above the text at [target]. No touch: after a touch Android
        gives buttons no focus until the next key, which never happens on a TV."""
        for _ in range(presses):
            f, t = self.focused(), target()
            if f and t:
                x, y, (l, u, r, d) = t[0], t[1] - 80, f.box
                if l <= x <= r and u <= y <= d:
                    return
                self.key("DPAD_RIGHT" if r < 680 or (x > r and u <= y <= d) else "DPAD_DOWN" if y > d else "DPAD_UP" if y < u else "DPAD_LEFT")
            else:
                self.key("DPAD_RIGHT")
        raise Fail("the focus does not reach the hit")


class Run:
    def __init__(self, tv, mock):
        self.tv, self.mock, self.source = tv, mock, None

    def setup(self, source):
        """Clean app with the mock playlist of [source], added through the phone page."""
        tv, base = self.tv, "http://%s:%d" % (self.tv.host, self.mock.port)
        self.mock.base = PROFILES.get(source, {})
        self.mock.fault()
        tv.stop()
        tv.sh("pm clear " + PKG)
        time.sleep(1)
        tv.launch()
        code = tv.wait(r"^\d{4}$", 60).text   # pairing code beside the QR code
        port = 18900 + self.mock.port % 100
        tv.adb("forward", "tcp:%d" % port, "tcp:8765")
        form = {"xtream": {"url": base + "/get.php?username=demo&password=demo&type=m3u_plus"},
                "m3u": {"url": base + "/playlist.m3u"},
                "stalker": {"portal": base + "/c/", "mac": "00:1A:79:00:00:01"},
                "portal": {"portal": base + "/c/", "mac": "00:1A:79:00:00:01"}}[source]
        data = urllib.parse.urlencode({"code": code, **form}).encode()
        with urllib.request.urlopen("http://127.0.0.1:%d/send" % port, data, timeout=20) as r:
            check(r.status == 200, "the phone page did not accept the playlist")
        end, on_home = time.time() + 180, r"^Recently added|^Live now|^Watch now$"
        while not tv.find(on_home):
            check(time.time() < end, "no Home page 3 minutes after adding the playlist")
            # A tap, not OK: an OK too many would press "Load" on the next page, which keeps only some countries
            for b in (r"^Choose on the TV$", r"^Load everything", r"^Start watching"):
                n = tv.find(b)
                if n:
                    tv.sh("input tap %d %d" % n.center)
                    break
            time.sleep(2)
        time.sleep(8)
        later = tv.find(r"^Later$")   # the notice about a new version
        if later:
            tv.sh("input tap %d %d" % later.center)
            time.sleep(1)
        self.source = source


def local_ip():
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
        s.connect(("192.0.2.1", 9))   # no packet is sent, this only picks the network card
        return s.getsockname()[0]


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--device", help="adb serial")
    ap.add_argument("--apk", help="debug APK to install first")
    ap.add_argument("--only", help="scenario ids, comma separated")
    ap.add_argument("--keep", action="store_true", help="use the app as it is (playlist of the mock already added)")
    ap.add_argument("--out", default=os.path.join(ROOT, "build", "tv-e2e"))
    ap.add_argument("--state", default=os.path.join(MOCK, ".state"), help="folder with the mock's videos")
    ap.add_argument("--port", type=int, default=8198)
    ap.add_argument("--wipe-test-app", action="store_true", help="allow clearing the test build's data on a real device")
    ap.add_argument("--list", action="store_true")
    o = ap.parse_args()
    if o.list:
        for i, t, s, _ in SCENARIOS:
            print("%-4s %-8s %s" % (i, s, t))
        return 0
    if not o.device:
        ap.error("--device is required")
    only = set(o.only.split(",")) if o.only else None
    unknown = (only or set()) - {s[0] for s in SCENARIOS}
    if unknown:
        ap.error("unknown scenario: " + ", ".join(sorted(unknown)))
    os.makedirs(o.out, exist_ok=True)
    tv = Tv(o.device, o.out, "10.0.2.2")
    emulator = tv.sh("getprop ro.kernel.qemu").strip() == "1" or tv.sh("getprop ro.boot.qemu").strip() == "1"
    if not emulator:
        if not (o.wipe_test_app or o.keep):
            sys.exit("%s is not an emulator. The run clears the data of %s; add --wipe-test-app if that is fine." % (o.device, PKG))
        tv.host = local_ip()
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))   # so that the mock is stopped below
    mock = Mock(o.state, o.port)
    mock.start()
    volume = re.search(r"volume is (\d+)", tv.sh("cmd media_session volume --stream 3 --get"))
    results = []
    try:
        tv.sh("cmd media_session volume --stream 3 --set 0")
        tv.sh("am force-stop com.ipvio.stream")
        if o.apk:
            r = tv.adb("install", "-r", o.apk, timeout=180)
            if "Success" not in r:
                sys.exit("install failed: " + r.strip())
        tv.adb("logcat", "-c")
        run = Run(tv, mock)
        for source in ("xtream", "m3u", "stalker", "portal"):
            todo = [s for s in SCENARIOS if s[2] == source and (not only or s[0] in only)]
            if not todo:
                continue
            if source == "portal" and not mock.big_portal():
                print("     no portal_snapshot.json: %s not run" % ", ".join(s[0] for s in todo))
                continue
            if o.keep:
                run.source = source
            else:
                t0 = time.time()
                try:
                    run.setup(source)
                    print("     set up: %s, %.0f s" % (source, time.time() - t0), flush=True)
                except (Fail, OSError) as e:
                    tv.shot("setup-" + source)
                    results += [{"id": i, "title": t, "result": "FAIL", "why": "setup: %s" % e} for i, t, _, _ in todo]
                    print("FAIL setup %s: %s" % (source, e), flush=True)
                    continue
            for ident, title, _, f in todo:
                mock.fault()
                before, t0, why = len(tv.crashes()), time.time(), ""
                try:
                    tv.home()
                    why = f(run) or ""
                    check(len(tv.crashes()) == before, "the app crashed")
                    result = "PASS"
                except Skip as e:
                    result, why = "SKIP", str(e)
                except (Fail, subprocess.TimeoutExpired) as e:
                    result, why = "FAIL", str(e)
                tv.shot(ident)
                results.append({"id": ident, "title": title, "result": result, "why": why, "seconds": round(time.time() - t0)})
                print("%-4s %-4s %4.0f s  %s%s" % (result, ident, time.time() - t0, title, "  -- " + why if why else ""), flush=True)
    finally:
        mock.stop()
        tv.stop()
        if volume:
            tv.sh("cmd media_session volume --stream 3 --set " + volume.group(1))
        with open(os.path.join(o.out, "results.json"), "w") as f:
            json.dump(results, f, indent=1)
    bad = [r for r in results if r["result"] == "FAIL"]
    print("%d passed, %d failed, %d skipped" % (sum(r["result"] == "PASS" for r in results), len(bad), sum(r["result"] == "SKIP" for r in results)))
    return 1 if bad else 0


if __name__ == "__main__":
    import tv_e2e_scenarios  # noqa: F401  (registers the scenarios)
    sys.exit(main())
