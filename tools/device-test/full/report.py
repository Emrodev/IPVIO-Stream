"""report.html of full_test.py: one file that can be read offline (screenshots inside), no addresses or serial numbers."""
import base64, html, os, re

ORDER = ("WORSE", "FAILS ON BOTH", "flaky", "N/A", "fixed", "same")
STYLE = """body{font-family:Segoe UI,system-ui,sans-serif;margin:24px;max-width:1100px;color:#111}
table{border-collapse:collapse;width:100%;margin:8px 0 24px}td,th{border:1px solid #ccc;padding:6px 8px;text-align:left;vertical-align:top;font-size:14px}
.WORSE,.FAIL{background:#ffd9d9}.BOTH{background:#ffe9d0}.flaky{background:#fff6c2}.fixed{background:#d8f5d8}.PASS{background:#eefaee}
pre{background:#f4f4f4;padding:10px;overflow:auto;font-size:12px}img{max-width:100%;border:1px solid #ccc}
.verdict{font-size:18px;border:2px solid #333;padding:12px 16px;border-radius:8px}"""

BY_HAND = ["Your real provider and a real portal", "Google Drive backup and upload, Trakt, MDBList", "Two devices with live sync",
           "Pulling the plug while saving (the test only ends the app process)", "A release build signed with the release key over your installed app",
           "Sound and picture quality, smoothness as you see it", "USB stick (move downloads), voice search, phone 'Play'",
           "Sports Hub with real games, reminders that are due, multi view"]


def verdict(main, audit):
    m, a = (main or {}).get("result"), (audit or {}).get("result")
    if not m or not a:
        return "N/A"
    if "flaky" in (m, a) and "FAIL" not in (m, a):
        return "flaky"
    if a == "FAIL":
        return "WORSE" if m in ("PASS", "flaky") else "FAILS ON BOTH"
    if a == "PASS" and m == "FAIL":
        return "fixed"
    if "N/A" in (m, a) or "SKIP" in (m, a):
        return "N/A"
    return "same"


def rows(data):
    s = data["scenarios"]
    ids = list(s["main"]) + [i for i in s["audit"] if i not in s["main"]]
    out = [(i, (s["audit"].get(i) or s["main"].get(i))["title"], s["main"].get(i), s["audit"].get(i),
            verdict(s["main"].get(i), s["audit"].get(i))) for i in ids]
    return sorted(out, key=lambda r: (ORDER.index(r[4]), r[0]))


def summary(data):
    """The verdict in three lines."""
    table = rows(data)
    count = lambda v: sum(r[4] == v for r in table)
    worse = [r[0] for r in table if r[4] == "WORSE"]
    up = data.get("upgrade")
    bad = [c["name"] for c in (up or {}).get("checks", []) if c["result"] == "FAIL"]
    stored = [n for n in bad if "gone" in n or "installs" in n or "crash" in n or "starts" in n]
    upgrade_line = ("Upgrade from main to audit: not tested." if not up else
                    "Upgrade from main to audit: everything is still there." if up["ok"] else
                    "Upgrade from main to audit: SOMETHING IS LOST OR BROKEN (see below)." if stored else
                    "Upgrade from main to audit: stored data is complete, but %d screen check(s) failed (see below)." % len(bad))
    if not table:
        first = "No scenario was run."
    elif worse:
        first = "NOT READY: the audit build is worse than main in %d scenario(s): %s." % (len(worse), ", ".join(worse))
    else:
        first = "No scenario is worse with the audit build than with main."
    second = "%d scenarios: %d same, %d fixed, %d worse, %d failing on both, %d flaky, %d not comparable." % (
        len(table), count("same"), count("fixed"), count("WORSE"), count("FAILS ON BOTH"), count("flaky"), count("N/A"))
    return [first, upgrade_line, second]


def clean(text):
    """No addresses in the report."""
    return re.sub(r"\b\d{1,3}(\.\d{1,3}){3}\b", "x.x.x.x", text or "")


def esc(text):
    return html.escape(clean(str(text)))


def image(folder, name):
    p = os.path.join(folder, name or "")
    if not name or not os.path.isfile(p):
        return ""
    with open(p, "rb") as f:
        return '<img src="data:image/png;base64,%s">' % base64.b64encode(f.read()).decode()


def write(data, folder):
    d = data.get("device") or {}
    out = ['<!doctype html><html><head><meta charset="utf-8"><title>IPVIO device test</title><style>%s</style></head><body>' % STYLE,
           "<h1>IPVIO Stream: device test, main against audit</h1>",
           '<div class="verdict">%s</div>' % "<br>".join(esc(l) for l in summary(data)),
           "<p>Device: %s, Android %s, %s. Network to the test provider: %s.</p>" % (
               esc(d.get("model", "?")), esc(d.get("android", "?")), html.escape(str(d.get("os", ""))), esc(data.get("network", "?")))]
    out += ["<p><b>%s</b></p>" % esc(n) for n in data.get("notes", [])]

    out.append("<h2>Scenarios</h2><table><tr><th>Id</th><th>What</th><th>main</th><th>audit</th><th>Verdict</th><th>Note</th></tr>")
    for ident, title, m, a, v in rows(data):
        note = "".join("<div>%s: %s</div>" % (b, esc(r["why"])) for b, r in (("main", m), ("audit", a)) if r and r.get("why"))
        cell = lambda r: '<td class="%s">%s</td>' % (r["result"], r["result"]) if r else "<td>-</td>"
        out.append('<tr><td>%s</td><td>%s</td>%s%s<td class="%s">%s</td><td>%s</td></tr>' % (
            ident, esc(title), cell(m), cell(a), v.split()[-1], v, note))
    out.append("</table>")

    up = data.get("upgrade")
    if up:
        out.append("<h2>Upgrade test</h2><table><tr><th>Check</th><th>Result</th><th>Note</th></tr>")
        out += ['<tr><td>%s</td><td class="%s">%s</td><td>%s</td></tr>' % (esc(c["name"]), c["result"], c["result"], esc(c.get("why", ""))) for c in up["checks"]]
        out.append("</table>" + "".join(image(folder, s) for s in up.get("shots", [])))

    sp = data.get("speed") or {}
    if sp.get("rows"):
        out.append("<h2>Speed (bench builds, median)</h2><table><tr><th>Measure</th><th>main</th><th>audit</th><th>Difference</th><th>Runs</th></tr>")
        out += ["<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>" % tuple(esc(x) for x in r) for r in sp["rows"]]
        out.append("</table><p>Differences under about 10 % are within the noise of a TV stick.</p>")
    smoke = data.get("smoke")
    if smoke:
        out.append("<h2>Short test of the optimised audit build (bench)</h2><table>")
        out += ['<tr><td>%s</td><td class="%s">%s</td><td>%s</td></tr>' % (esc(c["name"]), c["result"], c["result"], esc(c.get("why", ""))) for c in smoke]
        out.append("</table>")

    bad = [(b, i, r) for b in ("audit", "main") for i, r in data["scenarios"][b].items() if r["result"] == "FAIL"]
    if bad:
        out.append("<h2>Screenshots and logs of failures</h2>")
        for build, ident, r in bad:
            out.append("<h3>%s, %s build: %s</h3><p>%s</p>%s" % (ident, build, esc(r["title"]), esc(r["why"]), image(folder, r.get("shot"))))
            if r.get("log"):
                out.append("<pre>%s</pre>" % esc(r["log"]))
    out.append("<h2>Still to test by hand</h2><ul>%s</ul></body></html>" % "".join("<li>%s</li>" % esc(x) for x in BY_HAND))
    with open(os.path.join(folder, "report.html"), "w", encoding="utf-8") as f:
        f.write("\n".join(out))
