"""Scenarios of tv_e2e.py. Each gets a fresh app process on Home and a provider without faults, and returns a short note."""
import sys, time

e2e = sys.modules["__main__"] if hasattr(sys.modules["__main__"], "scenario") else __import__("tv_e2e")
scenario, check, Skip = e2e.scenario, e2e.check, e2e.Skip
CHOICES = r"^Try again$"


def play_movie(r, query="night guardian", title="Night Guardian Returns"):
    r.tv.search(query, title)
    r.tv.wait(r"^(Play|Resume.*|Play again)$", 20)
    time.sleep(1)
    r.tv.key("DPAD_CENTER")   # the page opens with the focus on Play


@scenario("P1", "Movie plays and resumes after the app was closed")
def movie_resumes(r):
    r.mock.fault(vod_long=True)
    play_movie(r)
    check(r.tv.plays(), "the movie does not play")
    time.sleep(45)   # a place is kept from 30 s on, looked at every 5 s
    r.tv.home()
    r.tv.reach(r"^Continue watching")
    r.tv.reach(r"^Night Guardian Returns", "DPAD_DOWN", 3)
    return "in Continue watching after a restart"


@scenario("P2", "A movie that stalls for good offers a way out")
def stalled_movie(r):
    r.mock.fault(vod_dead_after_kb=3000)
    play_movie(r, "lego night", "Lego Night Guardian")   # not the movie of P1: that one resumes behind the dead place
    check(r.tv.plays(), "the movie does not start")
    r.tv.wait(CHOICES, 180, "no choice on screen 3 minutes after the stream stalled for good")
    time.sleep(1)
    r.tv.shot("P2-choices")
    r.mock.fault()
    r.tv.key("DPAD_CENTER")
    r.tv.gone(CHOICES, 10)
    check(r.tv.plays(30), "Try again does not play the movie although the provider works again")
    return "Try again continued the movie"


@scenario("P3", "A dead channel says so and Back leads out")
def dead_channel(r):
    r.tv.search("dead link 404", "DEAD LINK 404")
    r.tv.wait(CHOICES, 60)
    check(not r.tv.sounding(), "something still plays")
    time.sleep(6)   # the channel bar closes first; until then Back closes the bar
    r.tv.shot("P3-choices")
    r.tv.key("BACK", pause=2)
    r.tv.wait(r"^Search", 10)


@scenario("P4", "A provider that refuses the VLC identifier for streams still plays (#478)")
def refused_identifier(r):
    r.mock.fault(refuse_ua="VLC/")
    r.tv.search("sport arena", "SPORT ARENA 1 HD")
    live = r.tv.plays(45)
    r.tv.shot("P4-live")
    r.tv.home()
    play_movie(r)
    movie = r.tv.plays(30)
    check(live and movie, "live plays: %s, movie plays: %s" % (live, movie))


@scenario("P5", "A provider that accepts only the VLC identifier still plays")
def only_vlc(r):
    r.mock.fault(require_ua="VLC/")
    m = r.mock.mark()
    r.tv.search("sport arena", "SPORT ARENA 1 HD")
    check(r.tv.plays(30), "the channel does not play")
    check("Dalvik" not in r.mock.since(m), "a stream was asked with another identifier although VLC works")


@scenario("S1", "A channel without an address does not show the old channel under its name", "stalker")
def refused_channel(r):
    r.mock.fault(stalker_link_fail="/ch/%d_" % channel_id("SPORT ARENA 2 FHD"))
    r.tv.search("sport arena", "SPORT ARENA 1 HD")
    check(r.tv.plays(40), "the first channel does not play")
    m = r.mock.mark()
    for _ in range(12):
        r.tv.key("CHANNEL_UP", pause=4)
        if "LINK REFUSED" in r.mock.since(m):
            break
    else:
        raise Skip("the refused channel was not reached with the channel keys")
    r.tv.wait(r"portal", 40)
    time.sleep(5)
    check(not r.tv.sounding(), "the old channel still plays under the name of the refused one")


@scenario("F1", "A series that is not loaded yet shows no '0 seasons'")
def unknown_seasons(r):
    r.tv.type_search("specials")
    r.tv.wait(r"^Specials Included$", 25)
    time.sleep(3)
    bad = [t for t in r.tv.labels() if t.startswith("0 seasons") or t == "1 season \u00b7 1 episode"]
    check(not bad, "shown: " + ", ".join(bad))


@scenario("F2", "Search shows the exact title first, also when the portal finds it later", "portal")
def exact_title_first(r):
    r.tv.type_search("crimson skye")
    end = time.time() + 90
    while True:
        cards = [n for n in r.tv.nodes() if n.text.startswith("Crimson") and n.box[0] > 680 and n.box[1] > 700]
        if cards and "Skye" in min(cards, key=lambda n: (n.box[1] // 60, n.box[0])).text:
            return "first card: Crimson Skye"
        check(time.time() < end, "first cards: " + ", ".join(n.text for n in cards[:4]))
        time.sleep(3)


def channel_id(name):
    sys.path.insert(0, e2e.MOCK)
    import mockdata
    c = next((c for c in mockdata.build()[0] if c.name == name), None)
    check(c, "the mock has no channel " + name)
    return c.id


@scenario("F3", "A title found by the portal search stays in Continue watching after a restart", "portal")
def found_title_stays(r):
    r.mock.fault(vod_long=True)
    r.tv.search("velvet quarry", "Velvet Quarry")
    r.tv.wait(r"^(Play|Resume.*|Play again)$", 30)
    time.sleep(1)
    r.tv.key("DPAD_CENTER")
    check(r.tv.plays(40), "the movie does not play")
    time.sleep(45)   # a place is kept from 30 s on, looked at every 5 s
    r.tv.home()
    r.tv.reach(r"^Continue watching")
    r.tv.reach(r"^Velvet Quarry", "DPAD_DOWN", 3)
    return "in Continue watching after a restart"
