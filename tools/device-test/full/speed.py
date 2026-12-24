"""Speed of the two bench builds, in turns, and a short test of the optimised audit build (full_test.py)."""
import re, time

import tv_e2e as e2e

PKG = e2e.PKG
ROUNDS, STARTS = 3, 3
MEASURES = (("start_ms", "Cold start (ms until the first screen)"), ("frames_janky", "Scrolling: janky frames (%)"),
            ("frames_p90", "Scrolling: 90th percentile frame time (ms)"), ("frames_total", "Scrolling: frames drawn"),
            ("pss_mb", "Memory after scrolling (MB, PSS)"))


def median(values):
    v = sorted(values)
    n = len(v)
    return None if not n else v[n // 2] if n % 2 else round((v[n // 2 - 1] + v[n // 2]) / 2, 1)


def prepare(ctx, build):
    """The bench build with the mock playlist: set up with the debug build (English, playlist), then installed over it."""
    ctx.build = build
    ctx.tv.limit(1500)
    ctx.dev.install(ctx.apk("debug"))
    ctx.mock.fault()
    ctx.setup("xtream")
    ctx.dev.install(ctx.apk("bench"), keep=True)
    ctx.tv.home()
    time.sleep(20)   # the first start of a new build does work that later starts do not


def measure(tv):
    got = {k: [] for k, _ in MEASURES}
    for _ in range(STARTS):
        tv.stop()
        time.sleep(3)
        tv.adb("logcat", "-c")
        out = tv.sh("am start -W -n " + e2e.ACTIVITY, timeout=90)
        time.sleep(5)
        m = re.search(r"TotalTime: (\d+)", out)
        if m:
            got["start_ms"].append(int(m.group(1)))
        else:   # "am" gives up after 10 s; the system's own line still comes
            d = re.search(r"Displayed %s/[^:]+: \+(?:(\d+)s)?(\d+)ms" % re.escape(PKG), tv.adb("logcat", "-d", "-b", "system"))
            if d:
                got["start_ms"].append(int(d.group(1) or 0) * 1000 + int(d.group(2)))
    tv.ready()
    time.sleep(8)
    tv.sh("dumpsys gfxinfo %s reset" % PKG)
    for key, times in (("DPAD_DOWN", 8), ("DPAD_RIGHT", 10), ("DPAD_LEFT", 10), ("DPAD_UP", 8)):
        for _ in range(times):
            tv.key(key, pause=0.4)
    g = tv.sh("dumpsys gfxinfo " + PKG)
    for key, rx in (("frames_total", r"Total frames rendered: (\d+)"), ("frames_janky", r"Janky frames: \d+ \(([\d.]+)%"),
                    ("frames_p90", r"90th percentile: (\d+)ms")):
        m = re.search(rx, g)
        if m:
            got[key].append(float(m.group(1)))
    mem = tv.sh("dumpsys meminfo " + PKG)
    m = re.search(r"TOTAL(?: PSS:)?\s+(\d+)", mem)
    if m:
        got["pss_mb"].append(round(int(m.group(1)) / 1024))
    return got


def smoke(ctx):
    """Start, channel, movie, search, settings with the optimised build: none of it was ever run as a release build."""
    tv = ctx.tv

    def channel():
        tv.search("sport arena", "SPORT ARENA 1 HD")
        e2e.check(tv.plays(45), "the channel does not play")

    def movie():
        ctx.mock.fault(vod_long=True)
        tv.search("night guardian", "Night Guardian Returns")
        tv.wait(r"^(Play|Resume.*|Play again)$", 30)
        time.sleep(1)
        tv.key("DPAD_CENTER")
        e2e.check(tv.plays(45), "the movie does not play")

    def settings():
        tv.tap(r"^Settings$", 20)
        tv.wait(r"Playlists|General", 20)

    out = []
    for name, f in (("App starts", lambda: None), ("Search finds and a channel plays", channel), ("A movie plays", movie), ("Settings open", settings)):
        tv.limit(420)
        tv.adb("logcat", "-c")
        ctx.mock.fault()
        try:
            tv.home()
            f()
            log = tv.adb("logcat", "-d", "-b", "crash")
            e2e.check(PKG not in log, "the app crashed")
            out.append({"name": name, "result": "PASS"})
        except (e2e.Fail, OSError) as e:
            tv.deadline = None
            out.append({"name": name, "result": "FAIL", "why": str(e)})
            tv.shot("smoke-%d" % len(out))
    tv.deadline = None
    return out


def run(ctx, results, say, deadline):
    sp = results.data["speed"]
    samples = sp.setdefault("samples", {})
    say("Speed: %d rounds with each bench build, in turns" % ROUNDS)
    for r in range(ROUNDS):
        for build in ("main", "audit") if r % 2 == 0 else ("audit", "main"):
            key = "%d-%s" % (r, build)
            if key in samples or time.time() > deadline:
                continue
            try:
                prepare(ctx, build)
                if build == "audit" and results.data["smoke"] is None:
                    results.data["smoke"] = smoke(ctx)
                ctx.tv.limit(900)
                samples[key] = measure(ctx.tv)
                say("  round %d %s: start %s ms" % (r + 1, build, median(samples[key]["start_ms"])))
            except (e2e.Fail, OSError) as e:
                say("  round %d %s failed: %s" % (r + 1, build, e))
                results.data["notes"].append("Speed round %d with %s failed: %s" % (r + 1, build, e))
            ctx.tv.deadline = None
            table(sp)
            results.save()


def table(sp):
    rows = []
    for key, label in MEASURES:
        values = {b: [x for k, s in sp["samples"].items() if k.endswith(b) for x in s.get(key, [])] for b in ("main", "audit")}
        m, a = median(values["main"]), median(values["audit"])
        diff = "%+.0f %%" % ((a - m) * 100 / m) if m and a is not None else "-"
        rows.append([label, "-" if m is None else m, "-" if a is None else a, diff, "%d / %d" % (len(values["main"]), len(values["audit"]))])
    sp["rows"] = rows
