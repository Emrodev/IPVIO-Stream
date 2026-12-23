"""The click-through preview of the home page: which screens it shows, in which order, and where one can click.

CLICK AREAS for the new screenshots go into AREAS below, one entry per screenshot number:
    (left, top, right, bottom, "number of the target screen", "label for screen readers")
in pixels of the 1920 x 1080 picture. To get the numbers, open the home page with #areas at the end of the address and
drag a rectangle over the picture: the line below the preview shows the entry to copy.
A screen without areas still works: clicking it (or "Next") goes on to the next screen.
Areas are only used once the real screenshot is imported; placeholders have none."""

# Tabs above the preview and the screens behind each, in the order of "Next"
TABS = [
 ("home", ["01", "02"]), ("live", ["03"]), ("guide", ["04"]), ("player", ["05", "21", "22", "23"]),
 ("movies", ["06", "07"]), ("series", ["08", "09"]), ("search", ["10"]), ("discover", ["12", "13"]),
 ("smart", ["14", "15"]), ("sports", ["16", "17"]), ("boomer", ["18"]), ("downloads", ["19"]),
 ("settings", ["11", "20", "24", "25a", "25b", "25c", "26"]),
]

# The menu at the left of the app, the same on several screens. Fill in once, for example:
#   SIDE = [(18, 120, 88, 185, "01", "Home"), (18, 198, 88, 262, "03", "Live TV")]
SIDE = []
WITH_SIDE = {"01", "02", "03", "06", "08", "10", "11", "14", "15", "16", "19"}

AREAS = {
 # "01": [(152, 642, 379, 702, "05", "Watch now")],
}

# Areas that fit the temporary pictures of the old design (img/app). Remove together with those pictures.
_MENU = [(18, 120, 88, 185, "01", "Home"), (18, 198, 88, 262, "03", "Live TV"), (18, 275, 88, 339, "06", "Movies"),
         (18, 352, 88, 416, "08", "Series"), (18, 737, 88, 801, "11", "Settings")]
_SEARCH = (150, 16, 550, 76, "10", "Search")
_CHANNELS = ("Lumo One", "Lumo Two", "Brightside", "Harbor TV")
OLD = {
 "01": _MENU + [_SEARCH, (152, 642, 379, 702, "05", "Watch now"), (900, 1012, 1110, 1080, "02", "Scroll down")],
 "02": _MENU + [(900, 0, 1110, 60, "01", "Scroll up")],
 "03": _MENU + [(148, 116, 550, 188, "04", "TV guide")] + [(565, 36 + i * 180, 1140, 201 + i * 180, "05", n) for i, n in enumerate(_CHANNELS)],
 "04": [(425, 517 + i * 92, 1865, 598 + i * 92, "05", n) for i, n in enumerate(_CHANNELS)],
 "05": [(1374, 985, 1615, 1040, "04", "Right: TV guide"), (96, 60, 1700, 660, "03", "Back to the channel list")],
 "06": _MENU + [_SEARCH, (136, 626, 340, 931, "07", "Low Orbit")],
 "07": [],
 "08": _MENU + [_SEARCH, (136, 626, 340, 931, "09", "Signal Lost")],
 "09": [],
 "10": [(772, 357, 940, 420, "07", "Details")],
 "11": _MENU + [(1520, 512, 1838, 610, "24", "Design and color")],
 "24": [(188, 85, 245, 145, "11", "Back to the settings")],
}
