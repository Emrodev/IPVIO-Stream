#!/usr/bin/env python3
"""T-611: unattended device test of two builds against the mock provider, on a Fire TV stick over adb.

Order: every scenario with the main build, every scenario with the audit build, the upgrade test (audit installed over
main), then speed with the two bench builds. Result: report.html and results.json in the output folder.
Normally started by run.ps1 (Windows). Python 3.8+, standard library only.

SAFETY: only com.ipvio.stream.test is installed, cleared or uninstalled. The normal app com.ipvio.stream is only stopped.
"""
import argparse, json, os, re, signal, socket, subprocess, sys, time, traceback

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import tv_e2e as e2e            # noqa: E402
import tv_e2e_scenarios         # noqa: E402,F401  (registers the scenarios)
import scenarios                # noqa: E402,F401  (and more of them)
import report                   # noqa: E402
import upgrade                  # noqa: E402
import speed                    # noqa: E402

PKG, NORMAL = e2e.PKG, "com.ipvio.stream"
BUILDS = ("main", "audit")
PORT = 8198
STEP_SECONDS = 600


def say(text):
    print(time.strftime("%H:%M:%S ") + text, flush=True)


class Device:
    """The stick: connection, settings that are changed for the run and put back, installing, network to the mock."""

    SETTINGS = (("system", "screen_off_timeout", "86400000"), ("global", "stay_on_while_plugged_in", "7"),
                ("secure", "screensaver_enabled", "0"), ("secure", "sleep_timeout", "86400000"))

    def __init__(self, tv, serial, out):
        self.tv, self.serial = tv, serial
        self.saved = os.path.join(out, "device-settings.json")
        self.network = serial.startswith("emulator-") is False and ":" in serial
        self.reverse = True

    def adb(self, *args, timeout=30):
        try:
            r = subprocess.run([e2e.ADB, *args], capture_output=True, timeout=timeout, stdin=subprocess.DEVNULL)
        except subprocess.TimeoutExpired:
            return ""
        return (r.stdout + r.stderr).decode("utf-8", "replace")

    def state(self):
        return self.adb("-s", self.serial, "get-state").strip()

    def connect(self, minutes=15):
        end, told = time.time() + minutes * 60, 0
        while True:
            if self.network:
                self.adb("connect", self.serial)
            state = self.adb("-s", self.serial, "get-state")
            if state.strip() == "device":
                return
            if time.time() > end:
                raise e2e.DeviceGone("no connection to the TV after %d minutes" % minutes)
            if time.time() - told > 30:
                told = time.time()
                if "unauthorized" in state or "authorizing" in state:
                    say("LOOK AT THE TV: tick 'Always allow from this computer' and choose ALLOW.")
                else:
                    say("Waiting for the TV. Is it on, and is ADB debugging switched on? (Settings > My Fire TV > Developer options)")
            time.sleep(5)
            if self.network and "offline" in state:
                self.adb("disconnect", self.serial)

    def reconnect(self):
        say("Connection to the TV lost, connecting again ...")
        if self.network:
            self.adb("disconnect", self.serial)
        self.connect()
        self.wire()
        say("Connected again.")

    def wire(self):
        """The mock on this computer as the device's own port: no firewall question, no address needed."""
        if self.reverse:
            self.adb("-s", self.serial, "reverse", "tcp:%d" % PORT, "tcp:%d" % PORT)

    def check_network(self, mock):
        """Keeps adb reverse when the device reaches the mock through it, else the computer's address in the network."""
        self.wire()
        probe = "(echo -e 'GET /c/ HTTP/1.0\\r\\n\\r'; sleep 2) | toybox nc 127.0.0.1 %d" % PORT
        if "mock portal" in self.tv.sh(probe, timeout=30):
            self.tv.host = "127.0.0.1"
            return "adb reverse"
        self.reverse, self.tv.host = False, "10.0.2.2" if self.serial.startswith("emulator-") else e2e.local_ip()
        say("adb reverse does not work; using the network. If Windows asks about the firewall, choose Allow.")
        return "network"

    # -- settings
    def prepare(self):
        if not os.path.exists(self.saved):   # after an abort the file still holds the real values
            old = {"%s/%s" % (n, k): self.tv.sh("settings get %s %s" % (n, k)).strip() for n, k, _ in self.SETTINGS}
            m = re.search(r"volume is (\d+)", self.volume("--get"))
            old["volume"] = m.group(1) if m else ""
            with open(self.saved, "w", encoding="utf-8") as f:
                json.dump(old, f)
        for n, k, v in self.SETTINGS:
            self.tv.sh("settings put %s %s %s" % (n, k, v))
        self.volume("--set 0")
        self.tv.sh("input keyevent KEYCODE_WAKEUP")

    def volume(self, what):
        out = self.tv.sh("cmd media_session volume --stream 3 %s 2>&1" % what)
        if "volume is" not in out and what == "--get" or "not found" in out or "Unknown" in out:
            out = self.tv.sh("media volume --stream 3 %s 2>&1" % what)
        return out

    def restore(self):
        if not os.path.exists(self.saved):
            return
        with open(self.saved, encoding="utf-8") as f:
            old = json.load(f)
        for n, k, _ in self.SETTINGS:
            v = old.get("%s/%s" % (n, k), "null")
            self.tv.sh("settings delete %s %s" % (n, k) if v in ("", "null") else "settings put %s %s %s" % (n, k, v))
        if old.get("volume"):
            self.volume("--set " + old["volume"])
        os.remove(self.saved)

    # -- the test app
    def installed(self):
        return any(l.strip() == "package:" + PKG for l in self.tv.sh("pm list packages " + PKG).splitlines())

    def install(self, apk, keep=False):
        """[keep]: over the installed app, its data stays. Else the TEST app is removed first."""
        if not keep and self.installed():
            self.tv.adb("uninstall", PKG, timeout=120)
        r = self.tv.adb("install", "-r", apk, timeout=600)
        e2e.check("Success" in r, "install of %s failed: %s" % (os.path.basename(apk), r.strip()[-200:]))
        # The app must not be able to install anything from within a test
        self.tv.sh("appops set %s REQUEST_INSTALL_PACKAGES deny" % PKG)

    def run_as(self, command, timeout=60):
        return self.tv.adb("exec-out", "run-as %s sh -c '%s'" % (PKG, command), timeout=timeout)

    def english(self):
        """The app's own language setting, written before its first start (debug build only: run-as)."""
        import base64
        xml = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"lang\">en</string>\n</map>\n"
        b = base64.b64encode(xml.encode()).decode()
        for name in ("ipvio_general", "ipvio_general_p1"):
            self.run_as("mkdir -p shared_prefs && echo %s | base64 -d > shared_prefs/%s.xml" % (b, name))
        e2e.check('name="lang">en<' in self.run_as("cat shared_prefs/ipvio_general.xml"), "the app language could not be set to English")

    def set_prefs(self, name, **values):
        """Writes settings of the test app into its file [name]; the app must be stopped or restarted after."""
        import base64
        import xml.etree.ElementTree as ET
        self.tv.stop()
        time.sleep(1)
        raw = self.run_as("cat shared_prefs/%s.xml 2>/dev/null" % name)
        try:
            root = ET.fromstring(raw.encode("utf-8"))
        except ET.ParseError:
            root = ET.Element("map")
        for k, v in values.items():
            for old in [e for e in root if e.get("name") == k]:
                root.remove(old)
            if isinstance(v, bool):
                ET.SubElement(root, "boolean", name=k, value="true" if v else "false")
            elif isinstance(v, int):
                ET.SubElement(root, "int", name=k, value=str(v))
            else:
                ET.SubElement(root, "string", name=k).text = v
        xml = b"<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n" + ET.tostring(root)
        self.run_as("mkdir -p shared_prefs && echo %s | base64 -d > shared_prefs/%s.xml" % (base64.b64encode(xml).decode(), name))

    def info(self):
        p = lambda k: self.tv.sh("getprop " + k).strip()
        fire = p("ro.build.version.name")
        return {"model": p("ro.product.model"), "android": p("ro.build.version.release"),
                "os": fire if "Fire" in fire else p("ro.build.display.id")}


class Results:
    """results.json, written after every step so that --resume can go on."""

    def __init__(self, out, resume):
        self.path = os.path.join(out, "results.json")
        self.data = {"device": {}, "scenarios": {b: {} for b in BUILDS}, "upgrade": None, "speed": {}, "smoke": None, "notes": []}
        if resume and os.path.exists(self.path):
            with open(self.path, encoding="utf-8") as f:
                self.data.update(json.load(f))

    def save(self):
        tmp = self.path + ".tmp"
        with open(tmp, "w", encoding="utf-8") as f:
            json.dump(self.data, f, indent=1)
        os.replace(tmp, self.path)
        report.write(self.data, os.path.dirname(self.path))


class Ctx(e2e.Run):
    """What a scenario gets: Run of tv_e2e plus the device and the build under test."""

    def __init__(self, tv, mock, dev, apks, out):
        super().__init__(tv, mock)
        self.dev, self.apks, self.out, self.build = dev, apks, out, None
        self.app_port = PORT
        self.after_clear = dev.english

    def apk(self, kind):
        return os.path.join(self.apks, "%s-%s.apk" % (self.build, kind))


def crash_excerpt(tv):
    """The log of a crash or ANR of the test app, or ""."""
    log = tv.adb("logcat", "-d", "-b", "crash", "-v", "time", timeout=60)
    if PKG in log:
        lines = log.splitlines()
        at = next(i for i, l in enumerate(lines) if PKG in l)
        return "\n".join(lines[max(0, at - 3):at + 40])
    log = tv.adb("logcat", "-d", "-b", "system", "-v", "time", timeout=60)
    anr = [i for i, l in enumerate(log.splitlines()) if "ANR in " + PKG in l]
    return "\n".join(log.splitlines()[anr[0]:anr[0] + 20]) if anr else ""


def attempt(ctx, f, shot):
    """One try of a scenario: (result, note, crash log)."""
    tv = ctx.tv
    tv.deadline = None
    tv.stop()
    ctx.mock.fault()
    tv.adb("logcat", "-c")
    tv.system_dialogs = []
    tv.limit(STEP_SECONDS)
    result, why = "PASS", ""
    try:
        tv.home()
        why = f(ctx) or ""
    except e2e.Skip as e:
        result, why = "SKIP", str(e)
    except e2e.Missing as e:
        result, why = ("N/A" if ctx.build == "main" else "FAIL"), "not in this build: %s" % e
    except (e2e.Fail, subprocess.TimeoutExpired, OSError) as e:
        result, why = "FAIL", str(e)
    except e2e.DeviceGone:
        raise
    except Exception as e:   # a mistake in the test itself must not end a run of hours
        traceback.print_exc()
        result, why = "FAIL", "error in the test script: %r" % e
    tv.deadline = None
    log = crash_excerpt(tv)
    if log or tv.system_dialogs:
        result, why = "FAIL", (("crash or ANR: " + (tv.system_dialogs[0] if tv.system_dialogs else "see log")) + ". " + why).strip()
    if result == "FAIL":
        try:
            tv.shot(shot)
        except e2e.Fail:
            pass
    return result, why, log


def run_scenarios(ctx, results, build, only, deadline):
    ctx.build = build
    done = results.data["scenarios"][build]
    todo = [s for s in e2e.SCENARIOS if s[0] not in done and (not only or s[0] in only)]
    if not todo:
        return
    say("Scenarios with the %s build (%d)" % (build, len(todo)))
    ctx.source = None
    ctx.dev.install(ctx.apk("debug"))
    order = {"xtream": 0, "m3u": 1, "stalker": 2, "portal": 3}
    for ident, title, source, f in sorted(todo, key=lambda s: order[s[2]]):
        if time.time() > deadline:
            results.data["notes"].append("Total time limit reached; not run with %s: from %s on." % (build, ident))
            return
        if source == "portal" and not ctx.mock.big_portal():
            continue
        if ctx.source != source:
            try:
                ctx.tv.limit(2 * STEP_SECONDS)
                ctx.mock.fault()
                ctx.setup(source)
            except (e2e.Fail, OSError) as e:
                ctx.tv.deadline = None
                ctx.tv.shot("%s-setup-%s" % (build, source))
                done[ident] = {"title": title, "result": "FAIL", "why": "setting up the %s playlist: %s" % (source, e),
                               "shot": "%s-setup-%s.png" % (build, source)}
                results.save()
                say("FAIL %s: set up %s: %s" % (ident, source, e))
                continue
        t0 = time.time()
        shot = "%s-%s" % (build, ident)
        result, why, log = attempt(ctx, f, shot)
        if result == "FAIL":
            say("  %s failed once (%s); trying again" % (ident, why[:120]))
            again, why2, log2 = attempt(ctx, f, shot + "-2")
            if again == "PASS":
                result, why = "flaky", "first try: " + why
            else:
                why, log = why2 or why, log2 or log
                shot += "-2"
        done[ident] = {"title": title, "result": result, "why": why, "log": log, "seconds": round(time.time() - t0),
                       "shot": shot + ".png" if os.path.exists(os.path.join(ctx.out, shot + ".png")) else ""}
        results.save()
        say("%-5s %-3s %4.0f s  %s%s" % (result, ident, time.time() - t0, title, "  -- " + why[:160] if why else ""))


def keep_awake_pc():
    if os.name == "nt":
        import ctypes
        ctypes.windll.kernel32.SetThreadExecutionState(0x80000001)   # system stays awake while this process lives


def main():
    root = os.path.dirname(os.path.dirname(os.path.dirname(HERE)))
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--device", required=True, help="IP address of the stick (or an adb serial)")
    ap.add_argument("--adb", default="adb")
    ap.add_argument("--apks", default=os.path.join(root, "apks"))
    ap.add_argument("--media", default=os.path.join(root, "media"))
    ap.add_argument("--out", default=os.path.join(root, "results"))
    ap.add_argument("--resume", action="store_true", help="go on with the last run in --out")
    ap.add_argument("--phases", default="scenarios,upgrade,speed")
    ap.add_argument("--only", help="scenario ids, comma separated")
    ap.add_argument("--max-hours", type=float, default=7)
    ap.add_argument("--yes", action="store_true", help="do not ask before starting")
    o = ap.parse_args()
    for s in (sys.stdout, sys.stderr):
        if hasattr(s, "reconfigure"):
            s.reconfigure(errors="replace")

    apks = {"%s-%s.apk" % (b, k) for b in BUILDS for k in ("debug", "bench")}
    missing = sorted(a for a in apks if not os.path.exists(os.path.join(o.apks, a)))
    if missing:
        say("Missing in %s: %s" % (o.apks, ", ".join(missing)))
        return 2
    runs = sorted(d for d in os.listdir(o.out) if d.startswith("run-")) if os.path.isdir(o.out) else []
    out = os.path.join(o.out, runs[-1] if o.resume and runs else time.strftime("run-%Y%m%d-%H%M%S"))
    os.makedirs(out, exist_ok=True)

    e2e.ADB = o.adb
    serial = o.device
    if re.match(r"^\d+\.\d+\.\d+\.\d+$", serial):
        serial += ":5555"
    tv = e2e.Tv(serial, out, "127.0.0.1")
    dev = Device(tv, serial, o.out)
    say("Connecting to the TV ...")
    dev.connect()
    tv.on_lost = dev.reconnect
    info = dev.info()
    sdk = tv.sh("getprop ro.build.version.sdk").strip()
    tv.by_picture = tv.by_picture or (sdk.isdigit() and int(sdk) < 26)
    say("Connected: %s, Android %s" % (info["model"], info["android"]))

    if not o.yes:
        print()
        print("The test runs for hours without you. Do not use the TV or its remote meanwhile.")
        print("It installs the TEST app (%s). Your normal IPVIO app is not touched, only closed." % PKG)
        if dev.installed():
            print("A test app is already on the TV: ITS DATA WILL BE DELETED.")
        print("The volume is set to 0 and the screensaver is off during the test; both are put back at the end.")
        if input("Type y and press Enter to start: ").strip().lower() not in ("y", "yes", "j"):
            say("Nothing was changed.")
            return 1

    keep_awake_pc()
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))
    results = Results(out, o.resume)
    results.data["device"] = info
    mock = e2e.Mock(os.path.join(o.out, "mock"), PORT, o.media)
    ctx = Ctx(tv, mock, dev, o.apks, out)
    deadline = time.time() + o.max_hours * 3600
    only = set(o.only.split(",")) if o.only else None
    phases = o.phases.split(",")
    mock.start()   # before anything on the TV changes: a second run (port in use) must stop here
    try:
        dev.prepare()
        tv.sh("am force-stop " + NORMAL)
        tv.sh("logcat -G 8M")
        results.data["network"] = dev.check_network(mock)
        t0 = time.time()
        tv.nodes()
        tv.slow = max(1.0, (time.time() - t0) / 2)
        if tv.slow > 1:
            say("This device reads the screen slowly; time limits are %.1f times longer." % tv.slow)
        steps = []
        if "scenarios" in phases:
            steps += [("scenarios " + b, lambda b=b: run_scenarios(ctx, results, b, only, deadline)) for b in BUILDS]
        if "upgrade" in phases:
            steps.append(("upgrade test", lambda: upgrade.run(ctx, results, say)))
        if "speed" in phases:
            steps.append(("speed", lambda: speed.run(ctx, results, say, deadline)))
        for name, step in steps:
            if time.time() > deadline:
                results.data["notes"].append("Total time limit reached before: " + name)
                continue
            try:
                step()
            except e2e.DeviceGone:
                raise
            except Exception as e:
                traceback.print_exc()
                results.data["notes"].append("%s stopped: %s" % (name, e))
            results.save()
    except e2e.DeviceGone as e:
        say("The TV is gone: %s. Start again with -Resume to go on." % e)
        results.data["notes"].append("Aborted: the connection to the TV was lost. Start with -Resume to go on.")
    except KeyboardInterrupt:
        say("Stopped by you. Start again with -Resume to go on.")
        results.data["notes"].append("Stopped by hand before the end.")
    finally:
        tv.on_lost, tv.deadline = None, None
        for step in (tv.stop, dev.restore, lambda: tv.sh("appops set %s REQUEST_INSTALL_PACKAGES default" % PKG),
                     lambda: tv.adb("reverse", "--remove-all"), lambda: tv.adb("forward", "--remove-all"), mock.stop):
            try:
                step()
            except Exception as e:
                say("clean-up: %s" % e)
        results.save()
    say("Report: " + os.path.join(out, "report.html"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
