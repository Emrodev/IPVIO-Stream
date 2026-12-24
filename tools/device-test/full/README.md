# Full device test (T-611)

Tests the released code (`main`) and the audit branch on a Fire TV stick, without anyone at the TV, and compares them.
The app talks to the test provider that runs on the PC; no real playlist or account is used.

## Start (Windows)

1. On the stick, once: Settings > My Fire TV > Developer options > **ADB debugging: on**. (No "Developer options"?
   Settings > My Fire TV > About, press OK seven times on the device name.) Note the address under About > Network.
2. PC and stick in the same network. Unpack the zip anywhere (not inside Program Files).
3. Double-click **START.cmd**, enter the stick's IP (kept for next time). On the TV, tick "Always allow from this
   computer" and choose **Allow**. Type `y`. Leave; do not use the stick meanwhile.

Or in PowerShell, inside the unpacked folder:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

The first start downloads adb (Google) and Python (NuGet) into `tools-win\`; nothing is installed on the PC.
After an abort: `START.cmd -Resume`. Only one part: `START.cmd --phases speed`.

**What happens to your TV:** only the test app (`com.ipvio.stream.test`) is installed, and its data is deleted.
Your normal IPVIO app is not touched, only closed. Volume 0 and screensaver off during the run, both put back at the end.

## The result

`results\run-...\report.html` opens at the end. The three lines at the top say it:

| Verdict in the table | Meaning |
|---|---|
| **WORSE** | works with `main`, fails with the audit build: do not merge before this is looked at |
| fixed | fails with `main`, works with the audit build |
| same | both behave alike |
| FAILS ON BOTH | broken in both, or the test itself does not fit this device: look at the screenshot |
| flaky | passed only at the second try |
| N/A | one build does not have the page, or the step could not run |

The report also lists what still has to be tested by hand.

## Contents of the zip

```
ipvio-device-test/
  START.cmd  run.ps1  README.md
  tools/device-test/tv_e2e.py  tv_e2e_scenarios.py
  tools/device-test/full/*.py
  docs/testing/mock/*.py
  media/      videos of the test provider (*.mp4, *.mkv, live_*.ts)
  apks/       main-debug.apk  audit-debug.apk  main-bench.apk  audit-bench.apk
```

Made with `sh tools/device-test/full/pack.sh <media folder> <apks folder>`. Both debug and bench APKs of one build run
must be signed with the same debug key, otherwise the upgrade test cannot install over the old app.
