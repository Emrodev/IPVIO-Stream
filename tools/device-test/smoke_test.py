#!/usr/bin/env python3
"""About an hour of use of the test app on a Fire TV stick, round after round, with a short result at the end.

Only the test app com.ipvio.stream.test is used, with the playlist that is already in it. Nothing is installed, removed
or cleared. The walk can only look, move and play (safeset.py); the one other thing it confirms is the button that hides
episode pictures, which it presses twice. The normal app is not touched.

  python -u -X utf8 tools/device-test/smoke_test.py --stick 10.0.0.150 --minutes 60

The folder with the result and the pictures stays on this PC; the pictures show your channels.
"""
import argparse, os, re, shutil, sys, time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path[:0] = [HERE, os.path.join(HERE, "full")]
import tv_e2e as e2e            # noqa: E402
import full_test                # noqa: E402  (Device: connect, mute, keep awake, restore)
import safeset                  # noqa: E402
import speed_compare as sc      # noqa: E402  (say, label_table, memory_mb, find_sdk)

PKG = "com.ipvio.stream.test"
DICTS = os.path.join(HERE, "..", "..", "app", "src", "main", "java", "com", "ipvio", "stream")
PICTURES = ("Hide episode pictures", "Show episode pictures")
NO_GUIDE = "No guide data for these channels"


def long_rewind(w):
    safeset.start_channel(w)
    time.sleep(90)
    w.key("MEDIA_REWIND", 6, 1)
    e2e.check(w.tv.plays(30), "nothing plays after rewinding in a channel watched for 90 s")
    w.key("MEDIA_PLAY_PAUSE", pause=3)
    w.key("MEDIA_PLAY_PAUSE", pause=3)
    e2e.check(w.tv.plays(30), "nothing plays after pause in the rewound channel")


def new_channels(w):
    w.menu("Live TV")
    w.tv.shot("new-category")
    if not w.has("New"):
        raise safeset.NotHere("no 'New' category (normal as long as the provider added no channels)")


def episode_pictures(w):
    w.menu("Series")
    w.into_content()
    w.down_to_card()
    w.ok_card()
    w.settle(20)
    on_button = lambda: next((x for x in w.words(w.focus()) if x in PICTURES), None) if w.focus() else None
    for _ in range(10):
        if on_button():
            break
        w.key("DPAD_RIGHT")
    first = on_button()
    if not first:
        raise safeset.NotHere("the button for the episode pictures was not reached")
    w.tv.shot("episodes-before")
    w._ok()                      # the focused element is that button, checked above
    time.sleep(2)
    after = on_button()
    w.tv.shot("episodes-after")
    w._ok()                      # back to how it was
    e2e.check(after and after != first, "the button did not change from '%s'" % first)


def tv_guide(w):
    w.menu("EPG")
    time.sleep(8)
    w.tv.shot("tv-guide")
    w.alive()
    return "panel 'no guide data' shown" if w.has(NO_GUIDE) else "guide shown without the panel"


def restart(w):
    ms = safeset.cold_start(w.tv)
    e2e.check(ms is not None, "the app did not start")
    time.sleep(8)
    w.back_to_menu()
    return "start %d ms" % ms


FEATURES = [("F01", "Rewind after 90 s of live TV", long_rewind), ("F02", "'New' category in Live TV", new_channels),
            ("F03", "Hide and show episode pictures", episode_pictures), ("F04", "TV guide", tv_guide),
            ("F05", "Restart", restart)]


def run_rounds(w, out, end, state):
    """Rounds of all steps until [end]; a step that started is finished, no new one begins after it."""
    # The new functions first, so a run that is stopped early has tried them. A09 and A10 (movie page) are left out: on
    # the stick an OK meant for a card landed on a button of that page ("My list").
    safeset.STEPS = FEATURES + [s for s in safeset.STEPS if s[0] not in ("A09", "A10")]
    n = 0
    while time.time() < end:
        n += 1
        sc.say("Round %d (%d minutes left)" % (n, max(0, (end - time.time()) // 60)))
        done, kept = {}, {k: list(v) for k, v in state.items()}

        def save():      # after every step: a run that is interrupted still has its result
            for ident, r in done.items():
                state[ident] = kept.get(ident, []) + [r]
            report(state, out, n)

        safeset.walk(w, done, out, "r%d" % n, sc.say, save, deadline=end)
        mb = sc.memory_mb(w.tv)
        if mb:
            state.setdefault("memory", []).append(mb)
        report(state, out, n)
    return n


def report(state, out, rounds):
    """Writes RESULT.md and returns its text."""
    rows, crashes, failures = [], 0, []
    for ident in sorted(k for k in state if k != "memory"):
        got = state[ident]
        count = lambda word: sum(r["result"] == word for r in got)
        rows.append("| %s %s | %d | %d | %d |" % (ident, got[0]["title"], count("PASS"), count("FAIL"), count("N/A") + count("SKIP")))
        crashes += sum(1 for r in got if r.get("log"))
        failures += ["- %s %s: %s" % (ident, got[0]["title"], safeset.redact(r["why"])[:200]) for r in got if r["result"] == "FAIL"]
    mem = state.get("memory", [])
    text = "\n".join(["# Test of the test app", "", "Rounds: %d. Crashes or 'not responding': %d." % (rounds, crashes),
                      "Memory after each round (MB): %s." % (", ".join("%d" % m for m in mem) or "not read"), "",
                      "| Step | ok | failed | not there |", "|---|---|---|---|"] + rows +
                     ["", "## Failures", ""] + (failures or ["none"]) +
                     ["", "A failure can also be a mistake of the test: look at the picture first.",
                      "Not tested: USB stick, full storage, own User-Agent, anything that changes settings.", ""])
    with open(os.path.join(out, "RESULT.md"), "w", encoding="utf-8") as f:
        f.write(text)
    return text


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--stick", default="10.0.0.150")
    ap.add_argument("--minutes", type=int, default=60)
    ap.add_argument("--out", default=os.path.join(os.path.expanduser("~"), "ipvio-test-result"))
    ap.add_argument("--adb")
    o = ap.parse_args(argv)
    os.makedirs(o.out, exist_ok=True)
    e2e.ADB = o.adb or shutil.which("adb") or os.path.join(sc.find_sdk(), "platform-tools", "adb.exe" if os.name == "nt" else "adb")
    serial = o.stick if ":" in o.stick else o.stick + ":5555"
    plain = e2e.Tv(serial, o.out, "127.0.0.1")
    dev = full_test.Device(plain, serial, o.out)
    dev.reverse = False
    dev.connect(minutes=10)
    if "package:" + PKG not in plain.sh("pm list packages " + PKG):
        sc.say("STOPPED: the test app is not on the stick. Install the test APK first.")
        return 2
    sc.EXTRA = sc.EXTRA + PICTURES + (NO_GUIDE, "New")
    tv = safeset.Guard(serial, o.out, PKG)
    tv.on_lost = plain.on_lost = dev.reconnect
    w = safeset.Walk(tv, sc.label_table(DICTS))
    try:
        dev.prepare()
        sdk = plain.sh("getprop ro.build.version.sdk").strip()
        tv.by_picture = sdk.isdigit() and int(sdk) < 26
        size = re.findall(r"(\d+)x(\d+)", plain.sh("wm size"))
        if size:
            w.size = tuple(int(x) for x in size[-1])
        plain.sh("am force-stop com.ipvio.stream")      # one stream at a time
        tv.launch()
        time.sleep(15)
        state = {}
        run_rounds(w, o.out, time.time() + o.minutes * 60, state)
        sc.say("DONE. Result: " + os.path.join(o.out, "RESULT.md"))
    finally:
        try:
            tv.stop()
            dev.restore()
        except (e2e.Fail, e2e.DeviceGone, OSError):
            sc.say("The stick could not be reached to put the volume and screen settings back. Start again when it is on.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
