"""The click-through preview of the home page: real screenshots of the app (_src/static/img/app/<name>.webp, 1920 x 1080)
with made-up titles from _src/demo/server.py. Each click area: (left, top, right, bottom, target screen, label)."""
SIDE = [(18, 120, 88, 185, "home", "Home"), (18, 198, 88, 262, "live", "Live TV"), (18, 275, 88, 339, "movies", "Movies"), (18, 352, 88, 416, "series", "Series"),
        (18, 506, 88, 570, "fav", "Favorites"), (18, 737, 88, 801, "settings", "Settings"), (18, 991, 88, 1055, "phone", "Phone search")]
BOX = [(150, 16, 550, 76, "search", "Search")]   # shorter field on pages with filters
TOP = [(150, 16, 692, 76, "search", "Search")]
SCREENS = {}
def add(name, spots=(), side=True): SCREENS[name] = dict(s=list(spots) + (SIDE if side else []))
posters = lambda y, names: [(136 + round(i * 221.5), y, 340 + round(i * 221.5), y + 305, n, l) for i, (n, l) in enumerate(names)]
FOUR = [("low", "Low Orbit"), ("sand", "The Long Sand"), ("harbor", "Night Harbor"), ("ridge", "North Ridge")]
LIVEMENU = [(148, 116, 550, 188, "guide", "TV guide"), (148, 525, 550, 590, "live_all", "All channels")]
CARDS = [(136 + i * 406, 847, 522 + i * 406, 993, "play_ctl", n) for i, n in enumerate(("Lumo One", "Lumo Two", "Brightside", "Harbor TV"))]
DOWN = lambda to: (900, 1012, 1110, 1080, to, "Scroll down")
UP = lambda to: (900, 0, 1110, 60, to, "Scroll up")
CHANNELS = ("Lumo One", "Lumo Two", "Brightside", "Harbor TV", "Lumo News")
add("home", TOP + [(152, 642, 379, 702, "play_ctl", "Watch now"), (1750, 770, 1890, 815, "live", "Show all live channels"), DOWN("home2")] + CARDS)
add("home2", [UP("home")] + [(a, b - 318, c, d - 318, t, l) for a, b, c, d, t, l in CARDS] + [(a, b, c, 1080, t, l) for a, b, c, d, t, l in posters(815, FOUR)])
add("live", LIVEMENU + [(580, 125, 1022, 410, "play_ctl", "Lumo One")] + [(580 + i * 469, 540, min(1880, 1022 + i * 469), 825, "play_ctl", n) for i, n in enumerate(("Pedal Peak", "Goalline 1", "Goalline 2"))])
add("live_all", LIVEMENU[:1] + [(148, 38, 550, 105, "live", "Live TV start")] + [(565, 36 + i * 180, 1140, 201 + i * 180, "play_ctl", n) for i, n in enumerate(CHANNELS)])
add("guide", [(425, 517 + i * 92, 1865, 598 + i * 92, "play_ctl", n) for i, n in enumerate(CHANNELS)], side=False)
add("play", [(0, 0, 1920, 1080, "play_ctl", "Show the controls")], side=False)
add("play_ctl", [(96, 700, 1540, 930, "guide", "Programme"), (1105, 985, 1368, 1040, "play_list", "Left: channel list"), (1374, 985, 1615, 1040, "guide", "Right: TV guide"), (96, 60, 1700, 660, "play", "Hide the controls")], side=False)
add("play_list", [(28, 205 + i * 122, 704, 315 + i * 122, "play_ctl", n) for i, n in enumerate(CHANNELS[:4])], side=False)
add("movies", BOX + posters(626, FOUR) + [DOWN("movies2")])
add("movies2", [UP("movies")] + posters(468, FOUR))
for n, l in FOUR:
    add(n, [(48, 497, 186, 548, n + "_play", "Play")], side=False)
    add(n + "_play", [(0, 0, 1920, 1080, n, "Stop the film")], side=False)
add("series", BOX + posters(626, [("signal", "Signal Lost")]))
add("signal", [(48, 382, 170, 436, "signal_play", "Play"), (1366, 390, 1574, 438, "signal_play", "Watch now")], side=False)
add("signal_play", [(0, 0, 1920, 1080, "signal", "Stop the episode")], side=False)
add("fav", BOX + posters(164, FOUR[:1]))
add("search", [(144, 294, 671, 347, "low", "Low Orbit"), (144, 356, 671, 409, "play_ctl", "Orbit Science"), (772, 357, 940, 420, "low", "Details"), (772, 632, 940, 884, "low", "Low Orbit")])
add("settings", [(1520, 512, 1838, 610, "design", "Design and color"), (854, 512, 1172, 610, "playlists", "Playlists"), (1520, 400, 1838, 498, "view", "View"), (1186, 512, 1504, 610, "subs", "Audio & subtitles"), (1186, 734, 1504, 832, "boomer", "Boomer Mode")])
for n in ("design", "playlists", "view", "subs", "boomer"): add(n, [(188, 85, 245, 145, "settings", "Back to the settings")])
add("phone", [(885, 945, 1035, 1020, "home", "Close")], side=False)
for n, t in dict(home2="home", live_all="live", play="play_ctl", play_list="play_ctl", movies2="movies", low="movies", sand="movies", harbor="movies", ridge="movies", low_play="movies", sand_play="movies", harbor_play="movies", ridge_play="movies", signal="series", signal_play="series", design="settings", playlists="settings", view="settings", subs="settings", boomer="settings").items(): SCREENS[n]["t"] = t   # tab above the preview
