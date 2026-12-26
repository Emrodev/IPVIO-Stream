"""The click-through preview of the home page: which screens it shows, in which order, and where one can click.

CLICK AREAS for the new screenshots go into AREAS below, one entry per screenshot number:
    (left, top, right, bottom, "number of the target screen", "label for screen readers")
in pixels of the 1920 x 1080 picture. To get the numbers, open the home page with #areas at the end of the address and
drag a rectangle over the picture: the line below the preview shows the entry to copy.
A screen without areas still works: clicking it (or "Next") goes on to the next screen.
Screens without a screenshot, and tabs without any screen, are left out."""

# Tabs above the preview and the screens behind each, in the order of "Next"
TABS = [
 ("home", ["01", "02"]), ("live", ["03"]), ("guide", ["04"]), ("player", ["05", "21", "22", "23"]),
 ("movies", ["06", "30", "07"]), ("series", ["08", "09"]), ("search", ["10"]), ("discover", ["12", "13"]),
 ("smart", ["14", "15"]), ("sports", ["16", "31", "32", "34", "35", "36", "37"]), ("boomer", ["18"]), ("downloads", ["19"]),
 ("settings", ["11", "20", "24", "25a", "25b", "25c", "26"]),
]

# The menu at the left of the app. Its entries move with their number, so there are four positions: the y of each entry.
_NAMES = {"01": "Home", "03": "Live TV", "06": "Movies", "08": "Series", "15": "Anime", "17": "Sports", "12": "Discover", "11": "Settings"}
def _side(**y):
    return [(12, v - 29, 68, v + 29, k[1:], _NAMES[k[1:]]) for k, v in y.items()]
_SHORT = _side(_01=118, _03=194, _06=270, _08=348, _17=424, _11=964)
_LONG = _side(_01=93, _03=155, _06=218, _08=281, _15=344, _17=470, _12=911, _11=974)
_MID = _side(_01=162, _03=224, _06=288, _08=350, _17=414, _12=854, _11=918)
_TOP = _side(_01=156, _03=233, _06=310, _08=387, _17=464, _12=850, _11=926)

AREAS = {
 "01": _SHORT + [(332, 846, 542, 1080, "09", "From")],
 "02": _SHORT,
 "03": _SHORT + [(468, 350, 1318, 446, "05", "90's Kids")],
 "04": [(410, 624, 1880, 706, "05", "90's Kids")],
 "05": [(96, 1004, 300, 1054, "03", "Left: channel list"), (302, 1004, 466, 1054, "04", "Right: TV guide")],
 "06": _TOP,
 "08": _SHORT + [(332, 626, 542, 938, "09", "From")],
 "11": _SHORT + [(500, 224, 824, 326, "26", "Profiles"), (500, 340, 824, 442, "20", "API keys"), (500, 688, 824, 790, "12", "Discover"),
        (836, 688, 1162, 790, "17", "Sports Hub"), (1174, 456, 1500, 558, "04", "Live TV & guide"), (1174, 572, 1500, 674, "18", "Simple Mode"), (1512, 340, 1838, 442, "24", "Design and color")],
 "12": _MID + [(904, 672, 1096, 748, "13", "Let's go")],
 "13": _TOP + [(160, 56, 384, 114, "12", "Change choice")],
 "15": _LONG,
 "17": _LONG,
 "18": [(82, 218, 610, 684, "05", "90's Kids")],
 "20": _LONG + [(160, 90, 214, 144, "11", "Back to the settings")],
 "24": [(40, 40, 1234, 712, "01", "Home"), (1280, 202, 1886, 294, "25a", "Style")],
 "25a": [(32, 10, 184, 72, "01", "Home"), (198, 10, 356, 72, "03", "Live TV"), (370, 10, 520, 72, "06", "Movies"), (536, 10, 682, 72, "08", "Series"),
         (694, 10, 844, 72, "15", "Anime"), (996, 10, 1150, 72, "17", "Sports")],
 "25b": _LONG,
 "25c": _LONG,
 "30": _TOP + [(940, 244, 1118, 512, "07", "Movie page"), (1414, 964, 1834, 1012, "07", "Down for details and playback")],
 "26": _LONG + [(700, 470, 940, 750, "01", "Main profile")],
}
