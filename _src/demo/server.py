"""A made-up IPTV provider for screenshots of the real app: invented channels, films, series and guide, own pictures.
Usage: python3 server.py <folder with the renders *_l.png> <work folder> [port]      Needs Pillow, numpy, ffmpeg.
Playlist address on an emulator: http://10.0.2.2:<port>/get.php?username=demo&password=demo&type=m3u_plus&output=ts"""
import sys, os, json, time, random, subprocess, colorsys, html
from http.server import ThreadingHTTPServer, BaseHTTPRequestHandler
from urllib.parse import urlparse, parse_qs
from PIL import Image, ImageDraw, ImageFont, ImageEnhance, ImageOps, ImageFilter
R, W = sys.argv[1], sys.argv[2]; PORT = int(sys.argv[3]) if len(sys.argv) > 3 else 8181; HOST = f"http://10.0.2.2:{PORT}"
FONT = os.path.join(R, "outfit_bold.ttf"); os.makedirs(W, exist_ok=True)
# title, year, genre, picture, look (hue turn, saturation, brightness, mirrored, crop centre), rating, minutes, plot
M = [("Low Orbit", 2026, "Science Fiction", "orbit", (0, 1, 1, 0, .6), 8.1, 118, "A repair crew loses contact for eleven minutes. When the radio comes back, it is answering someone else."),
 ("The Long Sand", 2025, "Adventure", "dunes", (0, 1, 1, 0, .66), 7.8, 104, "One water bottle, one old map and a town that nobody has seen since the storm."),
 ("Night Harbor", 2024, "Thriller", "harbor", (0, 1, 1, 0, .5), 7.4, 96, "Every night at 2:40 the lights go out in one single building."),
 ("North Ridge", 2026, "Documentary", "ridge", (0, 1, 1, 0, .68), 8.4, 91, "Four climbers, one winter and the last wall without a name."),
 ("The Quiet Wood", 2023, "Mystery", "forest", (0, 1, 1, 0, .3), 7.1, 109, "The birds stopped singing on a Tuesday."),
 ("Last Tide", 2025, "Drama", "tide", (0, 1, 1, 0, .78), 7.6, 99, "Two sisters return to an island that is only there at low water."),
 ("Copper Moon", 2024, "Science Fiction", "orbit", (.5, 1.2, .9, 1, .4), 6.9, 112, "A mining town on the far side wakes up to a second sunrise."),
 ("Harvest of Snow", 2022, "Drama", "ridge", (.55, .7, .9, 1, .4), 7.3, 101, "A village waits for a train that is three winters late."),
 ("Neon Ferry", 2026, "Crime", "harbor", (.35, 1.3, 1, 1, .4), 7.7, 94, "The last ferry of the night always has one passenger too many."),
 ("Glass Desert", 2023, "Adventure", "dunes", (.55, .8, .85, 1, .5), 6.8, 107, "Lightning turned the sand to glass. Someone is collecting it."),
 ("Ember Forest", 2025, "Thriller", "forest", (.62, 1.5, .95, 1, .6), 7.0, 98, "A fire lookout sees smoke on a map where no forest is drawn."),
 ("Blue Hour", 2024, "Romance", "tide", (.6, .9, .8, 1, .3), 7.2, 103, "They only ever meet in the twenty minutes before dark."),
 ("Station Nine", 2021, "Science Fiction", "orbit", (.72, 1.1, .8, 0, .25), 7.5, 121, "Eight stations answer the roll call. The ninth was never built."),
 ("Red Summit", 2022, "Adventure", "ridge", (.42, 1.6, .8, 0, .6), 6.7, 115, "The mountain is open for one day every forty years."),
 ("City of Rain", 2025, "Crime", "harbor", (.85, .8, .75, 0, .6), 7.9, 110, "A detective who cannot forget a face meets one that changes."),
 ("Mint & Gold", 2023, "Comedy", "dunes", (.3, .9, 1.1, 0, .6), 6.6, 89, "Two rival ice cream trucks, one very hot town."),
 ("Fog Line", 2026, "Mystery", "forest", (.08, .3, 1.05, 1, .3), 7.4, 97, "Everyone in the valley remembers a different bridge."),
 ("Open Water", 2020, "Documentary", "tide", (.45, 1, 1, 0, .5), 8.0, 86, "Three thousand miles, one small boat and a very old radio.")]
S = [("Signal Lost", 2025, "Science Fiction", "orbit", (.12, 1.2, .9, 1, .6), 8.3), ("Harbor Lights", 2024, "Crime", "harbor", (.1, 1, 1, 1, .6), 7.9), ("The Valley", 2023, "Drama", "forest", (.9, .9, 1, 0, .7), 7.5), ("High Camp", 2026, "Adventure", "ridge", (.9, .8, 1, 1, .6), 7.7),
 ("Salt & Stone", 2022, "Mystery", "tide", (.92, 1.2, .9, 1, .7), 8.0), ("Dune Patrol", 2025, "Comedy", "dunes", (.04, 1.2, 1.1, 1, .6), 7.0), ("Second Moon", 2024, "Fantasy", "orbit", (.62, 1.2, 1, 0, .7), 7.6), ("Night Shift", 2026, "Thriller", "harbor", (.6, 1.1, .8, 0, .4), 7.8)]
C = [("Lumo One", "General", (46, 160, 130)), ("Lumo Two", "General", (60, 110, 220)), ("Brightside", "General", (240, 140, 40)), ("Harbor TV", "General", (30, 120, 170)), ("Lumo News", "News", (200, 45, 60)), ("Daily Brief", "News", (70, 80, 110)),
 ("Midnight Cinema", "Movies", (110, 60, 190)), ("Cinder", "Movies", (220, 80, 30)), ("Reel House", "Movies", (170, 40, 90)), ("Atlas Docs", "Documentary", (40, 130, 80)), ("Orbit Science", "Documentary", (30, 90, 160)), ("Wild Fjord", "Documentary", (20, 130, 140)),
 ("Kite Kids", "Kids", (240, 100, 140)), ("Tempo Music", "Music", (150, 60, 210)), ("Saffron Kitchen", "Lifestyle", (225, 160, 30)), ("Pedal Peak", "Sports", (50, 150, 60)), ("Goalline 1", "Sports", (20, 100, 60)), ("Goalline 2", "Sports", (20, 70, 120))]
P = {"General": ["Open Table", "Market Street", "The Big Quiz", "Evening Magazine", "Harbor Lights", "Late Talk", "City Stories", "Home Again"], "News": ["News at the Hour", "World Report", "Business Today", "Weather and Travel", "Night Edition", "The Interview"],
 "Movies": [m[0] for m in M[:12]], "Documentary": ["Deep Water", "Summit Diaries", "How Bridges Work", "Night Sky", "Forest Year", "Lost Railways"], "Kids": ["Captain Pebble", "The Tiny Train", "Paper Planets", "Moss and Milo"], "Music": ["Top 20", "Acoustic Hour", "Jazz After Dark", "Festival Live"],
 "Lifestyle": ["Five Ingredients", "Bread Basics", "Garden Table", "Street Food Tour"], "Sports": ["Match Day Live", "The Studio", "Mountain Stage 4", "Classic Finals", "Half Time", "Trail Run Highlights"]}
ABOUT = {"City Stories": "Six people, one tram line and a city that never quite goes to sleep.", "Evening Magazine": "The stories of the day, a guest in the studio and the weather for tomorrow.", "The Big Quiz": "Three teams, sixty seconds and one question that nobody saw coming.", "Open Table": "Strangers cook together and find out what they have in common.", "Late Talk": "One host, two chairs and no script.", "Market Street": "A new day at the oldest market in town.", "Home Again": "After ten years abroad, a family starts over.", "Harbor Lights": "The harbour police follow a boat that does not exist.", "Match Day Live": "Line-ups, kick-off and every goal as it happens.", "Night Sky": "What you can see tonight without a telescope."}
GROUP = {"Mystery": "Thriller", "Crime": "Thriller", "Romance": "Drama", "Comedy": "Drama", "Fantasy": "Science Fiction"}   # fuller rows
cat = lambda g: GROUP.get(g, g)
CATS = lambda rows, i: {g: str(k + 1) for k, g in enumerate(dict.fromkeys(cat(r[i]) for r in rows))}
base = {n: Image.open(f"{R}/{n}_l.png").convert("RGB") for n in ("orbit", "dunes", "harbor", "ridge", "forest", "tide")}
def look(n, l):
    h, s, b, mir, _ = l; i = base[n]
    if mir: i = ImageOps.mirror(i)
    if h: a, sa, v = i.convert("HSV").split(); i = Image.merge("HSV", (a.point(lambda x: int(x + h * 255) % 256), sa, v)).convert("RGB")
    return ImageEnhance.Brightness(ImageEnhance.Color(i).enhance(s)).enhance(b)
def make():
    for k, rows in (("m", M), ("s", S)):
        for i, r in enumerate(rows):
            if os.path.exists(f"{W}/{k}{i+1}p.jpg"): continue
            b = look(r[3], r[4]); b.save(f"{W}/{k}{i+1}b.jpg", quality=88)
            w = 480; x = int((1280 - w) * r[4][4]); p = b.crop((x, 0, x + w, 720)).resize((500, 750), Image.LANCZOS)
            sh = Image.new("L", (1, 750)); [sh.putpixel((0, y), int(max(0, (y - 380) / 370) ** 1.1 * 215)) for y in range(750)]
            p.paste((4, 7, 13), (0, 0), sh.resize((500, 750))); d = ImageDraw.Draw(p); size = 74; words = r[0].upper().split(); lines = []
            for q in words:
                if lines and len(lines[-1]) + len(q) < 9: lines[-1] += " " + q
                else: lines.append(q)
            f = ImageFont.truetype(FONT, size)
            while max(d.textlength(q, f) for q in lines) > 430: size -= 2; f = ImageFont.truetype(FONT, size)
            y = 700 - len(lines) * size
            for q in lines: d.text((250, y), q, "white", f, anchor="ma"); y += size
            p.save(f"{W}/{k}{i+1}p.jpg", quality=88)
    for i, (n, g, c) in enumerate(C):
        im = Image.new("RGBA", (400, 240), (0, 0, 0, 0)); d = ImageDraw.Draw(im); d.rounded_rectangle((10, 30, 390, 210), 44, c); w = n.split(); f = ImageFont.truetype(FONT, 66)
        while max(d.textlength(q, f) for q in w) > 330: f = ImageFont.truetype(FONT, f.size - 2)
        for k, q in enumerate(w): d.text((200, 120 + (k - (len(w) - 1) / 2) * f.size * .98), q, "white", f, anchor="mm")
        im.save(f"{W}/c{i+1}.png")
LIVE = ["s2", "m6", "m15", "s2", "m4", "m13", "m3", "m9", "m12", "m18", "m1", "m10", "s7", "m7", "m16", "s4", "s3", "m8"]   # picture of each channel
def video(pic):   # a still picture, so that the player has something to show
    f = f"{W}/{pic}.ts"
    if not os.path.exists(f): subprocess.run(["ffmpeg", "-v", "error", "-y", "-loop", "1", "-i", f"{W}/{pic}b.jpg", "-f", "lavfi", "-i", "anullsrc=r=48000:cl=stereo", "-t", "300", "-r", "2", "-vf", "scale=1280:720", "-c:v", "libx264", "-profile:v", "baseline", "-preset", "ultrafast", "-crf", "27", "-g", "4", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "64k", "-shortest", "-f", "mpegts", f + ".tmp"], check=True); os.replace(f + ".tmp", f)
    return open(f, "rb").read()
def play(path):
    n = int(os.path.splitext(os.path.basename(path))[0])
    if "/live/" in path or n < 1000: return video(LIVE[(n - 1) % 18])
    return video(f"m{n-1000}") if n < 2000 else video(f"s{(n-300000)//100+1}")
make()
T0 = int(time.time()) // 1800 * 1800
def guide():
    o = ['<?xml version="1.0" encoding="UTF-8"?><tv>']
    for i, c in enumerate(C): o.append(f'<channel id="c{i+1}"><display-name>{html.escape(c[0])}</display-name></channel>')
    ts = lambda t: time.strftime("%Y%m%d%H%M%S +0000", time.gmtime(t))
    for i, c in enumerate(C):
        q = random.Random(i); t = T0 - 8 * 3600 - q.choice([0, 900, 1800]); k = q.randrange(9)
        while t < T0 + 36 * 3600:
            d = q.choice([5400, 6600, 7200]) if c[1] == "Movies" else q.choice([1800, 1800, 2700, 3600, 5400]); n = P[c[1]][k % len(P[c[1]])]; k += 1
            pl = next((m[7] for m in M if m[0] == n), "")
            o.append(f'<programme start="{ts(t)}" stop="{ts(t+d)}" channel="c{i+1}"><title>{html.escape(n)}</title><desc>{html.escape(pl or ABOUT.get(n, "New episode."))}</desc></programme>'); t += d
    return "".join(o) + "</tv>"
mc, sc, lc = CATS(M, 2), CATS(S, 2), CATS(C, 1)
def api(q):
    a = q.get("action", [""])[0]; now = int(time.time())
    if a == "get_live_categories": return [dict(category_id=v, category_name=k, parent_id=0) for k, v in lc.items()]
    if a == "get_vod_categories": return [dict(category_id=v, category_name=k, parent_id=0) for k, v in mc.items()]
    if a == "get_series_categories": return [dict(category_id=v, category_name=k, parent_id=0) for k, v in sc.items()]
    if a == "get_live_streams": return [dict(num=i+1, name=c[0], stream_type="live", stream_id=i+1, stream_icon=f"{HOST}/i/c{i+1}.png", epg_channel_id=f"c{i+1}", category_id=lc[c[1]], tv_archive=1, tv_archive_duration=3) for i, c in enumerate(C)]
    if a == "get_vod_streams": return [dict(num=i+1, name=m[0], year=str(m[1]), stream_type="movie", stream_id=1001+i, stream_icon=f"{HOST}/i/m{i+1}p.jpg", rating=str(m[5]), added=str(now-i*40000), category_id=mc[cat(m[2])], container_extension="ts") for i, m in enumerate(M)]
    if a == "get_series": return [dict(num=i+1, name=s[0], series_id=2001+i, cover=f"{HOST}/i/s{i+1}p.jpg", backdrop_path=[f"{HOST}/i/s{i+1}b.jpg"], plot="Every answer in this town opens another door.", genre=s[2], rating=str(s[5]), releaseDate=f"{s[1]}-03-01", last_modified=str(now-i*50000), category_id=sc[cat(s[2])]) for i, s in enumerate(S)]
    if a == "get_vod_info":
        i = int(q.get("vod_id", ["1001"])[0]) - 1001; m = M[i]
        return dict(info=dict(name=m[0], plot=m[7], genre=m[2], rating=str(m[5]), releasedate=f"{m[1]}-05-12", duration_secs=m[6]*60, movie_image=f"{HOST}/i/m{i+1}p.jpg", cover_big=f"{HOST}/i/m{i+1}p.jpg", backdrop_path=[f"{HOST}/i/m{i+1}b.jpg"]), movie_data=dict(stream_id=1001+i, name=m[0], container_extension="ts"))
    if a == "get_series_info":
        i = int(q.get("series_id", ["2001"])[0]) - 2001; s = S[i]; names = ["The First Night", "Low Water", "A Door in the Wall", "Static", "What the Map Forgot", "Home"]
        ep = lambda z, e: dict(id=str(300000+i*100+z*10+e), episode_num=e, title=f"{s[0]} - S{z:02d}E{e:02d} - {names[e-1]}", container_extension="ts", season=z, info=dict(duration_secs=2700+e*60, plot="Nobody expected the phone to ring twice.", movie_image=f"{HOST}/i/{'ms'[e%2]}{(i*3+z*2+e)%8+1}b.jpg"))
        return dict(seasons=[dict(season_number=z, name=f"Season {z}", episode_count=6) for z in (1, 2)], info=dict(name=s[0], cover=f"{HOST}/i/s{i+1}p.jpg", plot="Every answer in this town opens another door.", genre=s[2], rating=str(s[5]), releaseDate=f"{s[1]}-03-01", backdrop_path=[f"{HOST}/i/s{i+1}b.jpg"]), episodes={str(z): [ep(z, e) for e in range(1, 7)] for z in (1, 2)})
    if a in ("get_short_epg", "get_simple_data_table"): return dict(epg_listings=[])
    return dict(user_info=dict(username="demo", password="demo", auth=1, status="Active", exp_date=str(now+300*86400), max_connections="3", active_cons="0", allowed_output_formats=["ts"]), server_info=dict(url="10.0.2.2", port=str(PORT), server_protocol="http", timezone="UTC", timestamp_now=now))
def m3u():
    o = [f'#EXTM3U url-tvg="{HOST}/xmltv.php?username=demo&password=demo"']
    for i, c in enumerate(C): o.append(f'#EXTINF:-1 tvg-id="c{i+1}" tvg-logo="{HOST}/i/c{i+1}.png" group-title="{c[1]}",{c[0]}\n{HOST}/live/demo/demo/{i+1}.ts')
    for i, m in enumerate(M): o.append(f'#EXTINF:-1 tvg-logo="{HOST}/i/m{i+1}p.jpg" group-title="{cat(m[2])}",{m[0]} ({m[1]})\n{HOST}/movie/demo/demo/{1001+i}.ts')
    return "\n".join(o)
class H(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"
    def do_HEAD(self): self.do_GET()
    def do_GET(self):
        u = urlparse(self.path); q = parse_qs(u.query); p = u.path; t = "application/json"
        if p == "/player_api.php": b = json.dumps(api(q)).encode()
        elif p == "/get.php": b, t = m3u().encode(), "audio/x-mpegurl"
        elif p == "/xmltv.php": b, t = guide().encode(), "text/xml"
        elif p.startswith("/i/") and os.path.exists(f"{W}/{os.path.basename(p)}"): b, t = open(f"{W}/{os.path.basename(p)}", "rb").read(), "image/png" if p.endswith("png") else "image/jpeg"
        elif p.startswith(("/live/", "/movie/", "/series/")) or p.startswith("/demo/"): b, t = play(p), "video/mp2t"
        else: self.send_response(404); self.send_header("Content-Length", "0"); self.end_headers(); return
        n = len(b); r = self.headers.get("Range")
        if r: s = int(r.split("=")[1].split("-")[0]); b = b[s:]; self.send_response(206); self.send_header("Content-Range", f"bytes {s}-{n-1}/{n}")
        else: self.send_response(200)
        self.send_header("Content-Type", t); self.send_header("Accept-Ranges", "bytes"); self.send_header("Content-Length", str(len(b))); self.end_headers()
        if self.command == "GET":
            try: self.wfile.write(b)
            except OSError: pass
print("ready", flush=True); ThreadingHTTPServer(("127.0.0.1", PORT), H).serve_forever()
