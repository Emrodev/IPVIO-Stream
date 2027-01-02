package com.ipvio.stream

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-801, T-802: profile pictures and Kids profiles in the live sync. Two simulated devices with their own stored files. */
class ProfileSyncAreasTest {
    private val cats = setOf(ExtSyncLogic.Category.PROFILES)
    private val kidsKey = "@kids/x.kids"

    private class Device {
        val store = HashMap<String, MutableMap<String, Any?>>()
        var bases: Map<String, LiveSyncLogic.Log> = emptyMap()
        var published: Map<String, LiveSyncLogic.Log> = emptyMap()

        fun put(key: String, v: Any?, file: String = "ipvio_profiles") {
            val f = store.getOrPut(file) { LinkedHashMap() }
            if (v == null) f.remove(key) else f[key] = v
        }

        fun get(key: String, file: String = "ipvio_profiles"): Any? = store[file]?.get(key)

        var kids: List<ExtSyncLogic.KidsProfile>
            get() = ExtSyncLogic.kidsList(get("list", "@kids") as? String)
            set(v) = put("list", ExtSyncLogic.kidsJson(v), "@kids")

        /** Free places for a Kids profile; 0 = full, or the main profile has no PIN. */
        var room: Int
            get() = get("room", "@kids") as? Int ?: 0
            set(v) = put("room", v, "@kids")

        private fun run(cats: Set<ExtSyncLogic.Category>, from: List<Device>, now: Long, merge: Boolean): ExtSyncLogic.Plan {
            // Through JSON, as in the live file
            val others = from.map { ExtSyncLogic.logsFromJson(JSONObject(ExtSyncLogic.logsToJson(it.published).toString())) }
            val x = ExtSyncLogic.instances(cats, listOf(0), true)
            val plan = ExtSyncLogic.plan(ExtSyncLogic.Files { store[it].orEmpty() }, x, bases, others, now, merge)
            bases = bases + plan.bases
            published = published + plan.published
            return plan
        }

        /** While the app runs: only record and publish. */
        fun record(cats: Set<ExtSyncLogic.Category>, now: Long, vararg from: Device) = run(cats, from.toList(), now, false)

        /** The start of the app: merge and write. */
        fun start(cats: Set<ExtSyncLogic.Category>, now: Long, vararg from: Device): ExtSyncLogic.Plan {
            val plan = run(cats, from.toList(), now, true)
            for ((file, values) in plan.writes) for ((k, v) in values) put(k, v, file)
            return plan
        }
    }

    private fun two(pic: String? = null) = Device().apply { put("ids", "0,1"); put("name_1", "Kim"); put("pic_1", pic) }

    private fun kid(uid: String, name: String = "Kids", age: Int = 6, live: List<String> = emptyList()) =
        ExtSyncLogic.KidsProfile(uid, name, 3, age, false, live)

    private fun device(room: Int = 4, vararg kids: ExtSyncLogic.KidsProfile) = Device().also { it.room = room; it.kids = kids.toList() }

    @Test fun thePictureTravelsWithTheName() {
        val a = two(pic = "3")
        val b = Device().apply { put("ids", "0") }
        a.record(cats, 100)
        b.record(cats, 200, a)
        b.start(cats, 200, a)
        assertEquals("Kim", b.get("name_1"))
        assertEquals("3", b.get("pic_1"))
        // The names are still plain names, so a version without the pictures reads them as before
        assertEquals("Kim", a.published.getValue("ipvio_profiles/x.profiles").items.getValue("1").value)
    }

    @Test fun aDeviceWithoutAPictureDoesNotTakeOneAway() {
        val a = two()
        val b = two(pic = "5")
        a.record(cats, 100)
        b.record(cats, 200, a)
        b.start(cats, 200, a)
        a.record(cats, 300, b)
        a.start(cats, 300, b)
        assertEquals("5", a.get("pic_1"))
        assertEquals("5", b.get("pic_1"))
    }

    @Test fun choosingTheLetterTravelsToo() {
        val a = two(pic = "3")
        val b = two()
        a.record(cats, 100)
        b.start(cats, 200, a)
        a.put("pic_1", "0")
        a.record(cats, 300, b)
        b.start(cats, 400, a)
        assertEquals("0", b.get("pic_1"))
    }

    @Test fun aKidsProfileArrivesWithItsLimitsAndALaterChangeFollows() {
        val a = device(4, kid("aaa", age = 12, live = listOf("7", "9")))
        val b = device()
        a.record(cats, 100)
        b.record(cats, 200, a)
        b.start(cats, 200, a)
        assertEquals(listOf(kid("aaa", age = 12, live = listOf("7", "9"))), b.kids)
        assertTrue(b.start(cats, 300, a).writes.isEmpty())
        a.kids = listOf(kid("aaa", age = 6, live = listOf("7")))
        a.record(cats, 400, b)
        b.start(cats, 500, a)
        assertEquals(listOf(kid("aaa", age = 6, live = listOf("7"))), b.kids)
    }

    @Test fun aKidsProfileStaysOutOfTheNamesAndPictures() {
        val a = two().apply { put("kids", "1"); put("pic_1", "4"); room = 3; kids = listOf(kid("aaa", "Kim")) }
        a.record(cats, 100)
        assertEquals(setOf("0"), a.published.getValue("ipvio_profiles/x.profiles").items.keys)
        assertTrue(a.published.getValue("ipvio_profiles/x.profilepics").items.isEmpty())
        assertEquals(setOf("aaa"), a.published.getValue(kidsKey).items.keys)
    }

    @Test fun withoutAPinOrAPlaceNothingArrivesAndItArrivesLater() {
        val a = device(4, kid("aaa"))
        val b = device(room = 0)
        a.record(cats, 100)
        assertTrue(b.record(cats, 200, a).writes.isEmpty())   // nothing waits for a restart
        b.start(cats, 200, a)
        assertTrue(b.kids.isEmpty())
        val others = listOf(a.published)
        val list = b.get("list", "@kids") as String
        assertEquals(ExtSyncLogic.KidsWait.PIN, ExtSyncLogic.kidsWaiting(list, others, emptySet(), hasPin = false, room = 4))
        assertEquals(ExtSyncLogic.KidsWait.ROOM, ExtSyncLogic.kidsWaiting(list, others, emptySet(), hasPin = true, room = 0))
        assertEquals(ExtSyncLogic.KidsWait.NONE, ExtSyncLogic.kidsWaiting(list, others, setOf("aaa"), hasPin = true, room = 0))
        b.room = 4   // a PIN was set
        b.record(cats, 300, a)
        b.start(cats, 300, a)
        assertEquals(listOf("aaa"), b.kids.map { it.uid })
    }

    @Test fun twoProfilesWithTheSameNameBecomeOne() {
        val a = device(3, kid("aaa", age = 6))
        val b = device(3, kid("bbb", age = 12))
        a.record(cats, 100)
        b.record(cats, 200, a)
        a.record(cats, 300, b)
        a.start(cats, 300, b)
        b.start(cats, 400, a)
        a.record(cats, 500, b)
        a.start(cats, 500, b)
        assertEquals(listOf("aaa"), a.kids.map { it.uid })
        assertEquals(listOf("aaa"), b.kids.map { it.uid })
        assertEquals("bbb", b.kids.single().was)   // the profile that is stored here under the old uid
        assertEquals(6, b.kids.single().age)
    }

    /** Every device records and then starts, [rounds] times. */
    private fun rounds(devices: List<Device>, from: Long, rounds: Int = 3) {
        var now = from
        repeat(rounds) {
            for (d in devices) {
                val others = devices.filter { it !== d }.toTypedArray()
                d.record(cats, ++now, *others)
                d.start(cats, ++now, *others)
            }
        }
    }

    private fun assertOneEverywhere(uid: String, devices: List<Device>) {
        for (d in devices) assertEquals(listOf(uid), d.kids.map { it.uid })
        for (d in devices) {
            val others = devices.filter { it !== d }.toTypedArray()
            assertTrue(d.start(cats, 10_000, *others).writes.isEmpty())
        }
    }

    @Test fun threeDevicesWithTheSameNameEndWithOneProfile() {
        val all = listOf(device(3, kid("bbb")), device(3, kid("aaa")), device(3, kid("ccc")))
        rounds(all, 0)
        assertOneEverywhere("aaa", all)
    }

    @Test fun aThirdDeviceJoiningLaterAddsNoSecondProfile() {
        for (late in listOf("aaa", "ccc")) {
            val a = device(3, kid("bbb"))
            val b = device(3)
            rounds(listOf(a, b), 0)
            val c = device(3, kid(late))
            rounds(listOf(a, b, c), 100)
            assertOneEverywhere(minOf(late, "bbb"), listOf(a, b, c))
        }
    }

    @Test fun aSecondKidsProfileWithTheSameNameIsKept() {
        val a = device(3, kid("aaa"))
        val b = device(4)
        a.record(cats, 100)
        b.start(cats, 200, a)
        a.kids = a.kids + kid("ccc", age = 12)
        a.record(cats, 300, b)
        b.record(cats, 400, a)
        b.start(cats, 400, a)
        assertEquals(listOf("aaa", "ccc"), b.kids.map { it.uid })
    }

    @Test fun aRemovedKidsProfileStaysRemovedHereAndNowhereElse() {
        val a = device(3, kid("aaa"))
        val b = device(4)
        a.record(cats, 100)
        b.start(cats, 200, a)
        b.kids = emptyList()
        b.record(cats, 300, a)
        b.start(cats, 400, a)
        assertTrue(b.kids.isEmpty())
        a.start(cats, 500, b)
        assertEquals(listOf("aaa"), a.kids.map { it.uid })
    }

    @Test fun aRestoreWithoutTheProfileDoesNotBlockIt() {
        val a = device(3, kid("aaa"))
        val b = device(4)
        a.record(cats, 100)
        b.start(cats, 200, a)
        b.bases = ExtSyncLogic.basesAfterRestore(b.bases, mapOf("ipvio_profiles" to mapOf("ids" to "0")))
        b.kids = emptyList()
        b.record(cats, 300, a)
        b.start(cats, 300, a)
        assertEquals(listOf("aaa"), b.kids.map { it.uid })
    }

    @Test fun anUnreadableOrUnknownValueIsHandledCarefully() {
        val bad = device(4)
        bad.published = mapOf(kidsKey to LiveSyncLogic.Log(linkedMapOf("x" to LiveSyncLogic.Rec(5, "not json")), emptyMap()))
        val b = device(4)
        b.start(cats, 10, bad)
        assertTrue(b.kids.isEmpty())
        // An age of a newer version is rounded down, never up
        val newer = device(4)
        newer.published = mapOf(kidsKey to LiveSyncLogic.Log(linkedMapOf("y" to LiveSyncLogic.Rec(5, """["Kids",0,13,false,[]]""")), emptyMap()))
        b.start(cats, 20, newer)
        assertEquals(12, b.kids.single().age)
        assertNull(b.kids.single().was)
    }
}
