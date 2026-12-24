"""Part c of full_test.py: hours of use of the TEST app against the test provider, until the time is up.

Crashes, "app isn't responding", steps that stop working and memory that keeps growing only show after a long time.
Live steps run in one app process for a while (so that memory can be compared), then steps that start the app fresh.
Never on the installed app, and never with your playlist: the app is set up again with the test provider first.
"""
import random, re, subprocess, time, traceback

import tv_e2e as e2e
import safeset
import scenarios as s

check = e2e.check
STEP_SECONDS = 420     # limit of one step
LIVE_BLOCK = 20 * 60   # seconds of live steps in one app process
MAX_SHOTS = 12         # pictures kept in the report
GIVE_UP = 8            # failures in a row: set up again; twice without a pass between: stop


def watch(r):
    """Just watching, as in the evening."""
    time.sleep(120)
    check(r.tv.plays(30), "the channel stopped playing")


def zap(r):
    for key in ("CHANNEL_UP",) * 6 + ("CHANNEL_DOWN",) * 3:
        r.tv.key(key, pause=4)
    check(r.tv.plays(45), "nothing plays after changing channels")


def zap_fast(r):
    for _ in range(25):
        r.tv.key("CHANNEL_UP", pause=0.4)
    time.sleep(4)
    check(r.tv.plays(45), "nothing plays after fast channel changes")


def rewind(r):
    r.tv.key("CHANNEL_UP", pause=0.3)
    r.tv.key(s.REWIND_KEY, s.REWIND_KEY, pause=0.3)
    time.sleep(8)
    check(r.tv.plays(45), "nothing plays after rewinding")


def pause(r):
    r.tv.key(s.PAUSE_KEY, pause=45)
    if r.tv.sounding():
        return "the pause key did not pause on this device"
    r.tv.key(s.PAUSE_KEY, pause=3)
    check(r.tv.plays(45), "the channel does not go on after a pause")


def home_back(r):
    r.tv.key(s.HOME_KEY, pause=30)
    r.tv.launch()
    check(r.tv.plays(45), "no picture after Home and back")


def outage(r):
    r.faults = {}
    s.dropout(r)


def movie(r):
    r.tv.home()
    s.play_movie(r)
    time.sleep(90)
    check(r.tv.sounding(), "the movie stopped within 90 s")


def cold_starts(r):
    for _ in range(5):
        r.tv.home()


def search(r):
    r.tv.home()
    r.tv.search(*s.CHANNEL)
    check(r.tv.plays(45), "the channel found by the search does not play")


LIVE = (("watch", "Watch a channel for 2 minutes", watch), ("zap", "Change channels", zap),
        ("zapfast", "25 channel changes in a row", zap_fast), ("rewind", "Rewind right after a channel change", rewind),
        ("pause", "Pause for 45 s and go on", pause), ("home", "Home for 30 s and back", home_back),
        ("outage", "Connection gone for 20 s", outage))
FRESH = (("search", "Search a channel and play it", search), ("movie", "Play a movie for 90 s", movie),
         ("starts", "Five starts in a row", cold_starts))


def memory(tv):
    m = re.search(r"TOTAL(?: PSS:)?\s+(\d+)", tv.sh("dumpsys meminfo " + e2e.PKG))
    return round(int(m.group(1)) / 1024) if m else None


def run(ctx, data, out, save, say, deadline, crash_log):
    """[data] is results["soak"]; [crash_log] gives the log of a crash or ANR, or ""."""
    tv, rng = ctx.tv, random.Random(data.setdefault("seed", int(time.time())))
    data.setdefault("steps", {})
    data.setdefault("failures", [])
    data.setdefault("live", [])      # one list of MB per app process of live steps
    data.setdefault("seconds", 0)

    def set_up():
        tv.deadline = None
        tv.stop()
        ctx.mock.fault()
        ctx.dev.install(ctx.apk("debug"))
        tv.limit(2 * STEP_SECONDS)
        ctx.setup("xtream")
        ctx.dev.set_prefs("ipvio_livetv", ts=True)   # "Rewind live TV" on, for the rewind step
        tv.deadline = None

    def step(ident, title, f):
        row = data["steps"].setdefault(ident, {"title": title, "done": 0, "failed": 0})
        tv.deadline, tv.system_dialogs, why, note = None, [], "", ""
        t0 = time.time()
        try:
            tv.limit(STEP_SECONDS)
            ctx.dev.volume("--set 0")     # the TV stays silent, also after a restart of the stick
            tv.adb("logcat", "-c")
            note = f(ctx) or ""
            check(tv.front() == e2e.PKG, "the app is not in front")
        except e2e.DeviceGone:
            raise
        except (e2e.Fail, e2e.Skip, e2e.Missing, subprocess.TimeoutExpired, OSError) as e:
            why = str(e) or type(e).__name__
        except Exception as e:   # a mistake in the test itself must not end the night
            traceback.print_exc()
            why = "error in the test script: %r" % e
        tv.deadline = None
        try:
            log = crash_log(tv)
        except e2e.Fail:
            log = ""
        if log or tv.system_dialogs:
            why = ("crash or ANR. " + why).strip()
        row["done"] += 1
        data["seconds"] += round(time.time() - t0)
        if why:
            row["failed"] += 1
            fail = {"step": ident, "title": title, "why": safeset.redact(why), "at": time.strftime("%H:%M"),
                    "log": safeset.redact(log), "shot": ""}
            if sum(bool(x["shot"]) for x in data["failures"]) < MAX_SHOTS:
                fail["shot"] = "C-%03d.png" % len(data["failures"])
                try:
                    tv.shot(fail["shot"][:-4])
                except e2e.Fail:
                    fail["shot"] = ""
            data["failures"].append(fail)
            say("FAIL soak %-8s %s" % (ident, why[:140]))
        elif note:
            row["note"] = note
        save()
        return not why

    def start_live():
        tv.home()
        s.play_channel(ctx)

    say("Part c: long run on the test app until %s" % time.strftime("%H:%M", time.localtime(deadline)))
    set_up()
    bad, setups, last_said = 0, 0, time.time()
    while time.time() < deadline:
        if bad >= GIVE_UP:
            setups += 1
            if setups > 1:
                data["stopped"] = "%d steps in a row failed twice; the long run was stopped early." % GIVE_UP
                break
            say("Many failures in a row: setting the test app up again")
            set_up()
            bad = 0
        series, data_start = [], time.time()
        ok = step("live", "Start the app and play a channel", lambda r: start_live())
        bad = 0 if ok else bad + 1
        if ok:
            data["live"].append(series)
            todo = []
            while time.time() < min(deadline, data_start + LIVE_BLOCK):
                if not todo:
                    todo = rng.sample(LIVE, len(LIVE))
                ok = step(*todo.pop())
                bad, setups = (0, 0) if ok else (bad + 1, setups)
                if not ok:
                    break      # a fresh process for the next step
                try:
                    mb = memory(tv)
                except e2e.Fail:
                    mb = None
                if mb:
                    series.append(mb)
                    save()
                if time.time() - last_said > 900:
                    last_said = time.time()
                    done = sum(x["done"] for x in data["steps"].values())
                    say("Long run: %d steps, %d failed, memory %s MB" % (done, len(data["failures"]), series[-1] if series else "?"))
        for ident, title, f in rng.sample(FRESH, len(FRESH)):
            if time.time() >= deadline:
                break
            if not step(ident, title, f):
                bad += 1
            elif ident != "starts":   # starting works even when nothing plays
                bad = 0
    tv.deadline = None
    tv.stop()
    ctx.mock.fault()
    save()


def growth(series):
    """MB more at the end of a live block than at its start (medians of three), or None when it is too short."""
    if len(series) < 6:
        return None
    mid = lambda v: sorted(v)[len(v) // 2]
    return mid(series[-3:]) - mid(series[:3])
