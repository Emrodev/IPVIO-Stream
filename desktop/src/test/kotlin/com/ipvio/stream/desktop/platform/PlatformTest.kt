package com.ipvio.stream.desktop.platform

import android.net.Uri
import android.util.JsonReader
import android.view.KeyEvent
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.StringReader
import java.awt.event.KeyEvent as Awt

class PlatformTest {
    @get:Rule val dir = TemporaryFolder()

    @Test fun foldersOfWindows() {
        val env = mapOf("APPDATA" to "C:\\U\\Roaming", "LOCALAPPDATA" to "C:\\U\\Local")
        val (a, b) = DesktopPaths.roots(null, true, env::get, "C:\\U")
        assertEquals(File("C:\\U\\Roaming", "IPVIO Stream"), a); assertEquals(File("C:\\U\\Local", "IPVIO Stream"), b)
        assertEquals(File("x", "roaming") to File("x", "local"), DesktopPaths.roots("x", true, env::get, ""))
    }

    @Test fun aMoveReplacesTheTarget() {
        val a = dir.newFile("a").apply { writeText("new") }; val b = dir.newFile("b").apply { writeText("old") }
        assertTrue(FileMoves.renameTo(a, b))
        assertEquals("new", b.readText()); assertFalse(a.exists())
        assertFalse(FileMoves.renameTo(File(dir.root, "none"), b)); assertEquals("new", b.readText())
    }

    /** Shows why the build redirects `renameTo`: on Windows the plain call refuses an existing target. */
    @Test fun thePlainRenameOfThisSystem() {
        val a = dir.newFile("a"); val b = dir.newFile("b")
        println("File.renameTo over an existing file: " + a.renameTo(b) + " on " + System.getProperty("os.name"))
    }

    @Test fun jsonKeepsAndroidsRules() {
        val o = JSONObject("{\"b\":1,\"a\":null,\"n\":\"5\"}")
        assertEquals(listOf("b", "a", "n"), o.keys().asSequence().toList())
        assertEquals("null", o.optString("a")); assertTrue(o.isNull("a")); assertEquals(5, o.getInt("n")); assertEquals("", o.optString("x"))
        assertEquals("""{"b":1,"a":null,"n":"5"}""", o.toString())
        assertEquals("{\"u\":\"http:\\/\\/x\"}", JSONObject().put("u", "http://x").toString())
    }

    @Test fun theJsonReaderSkipsAndConverts() {
        val r = JsonReader(StringReader("""{"a":[1,"2",{"x":[true]}],"b":null,"c":"ä\n","d":1.5}"""))
        r.beginObject()
        assertEquals("a", r.nextName()); r.beginArray(); assertEquals(1, r.nextInt()); assertEquals(2, r.nextInt()); r.skipValue(); assertFalse(r.hasNext()); r.endArray()
        assertEquals("b", r.nextName()); r.nextNull()
        assertEquals("c", r.nextName()); assertEquals("ä\n", r.nextString())
        assertEquals("d", r.nextName()); assertEquals("1.5", r.nextString())
        r.endObject()
    }

    @Test fun theXmlReaderReadsAGuide() {
        val p = android.util.Xml.newPullParser()
        p.setInput("<!DOCTYPE tv SYSTEM \"xmltv.dtd\"><tv><programme start=\"1\"><title>A &amp; B</title></programme></tv>".byteInputStream(), "UTF-8")
        val seen = ArrayList<String?>()
        var e = p.eventType
        while (e != XmlPullParser.END_DOCUMENT) {
            if (e == XmlPullParser.START_TAG) { seen.add(p.name); if (p.name == "programme") seen.add(p.getAttributeValue(null, "start")); if (p.name == "title") seen.add(p.nextText()) }
            e = p.next()
        }
        assertEquals(listOf("tv", "programme", "1", "title", "A & B"), seen)
    }

    @Test fun addresses() {
        val u = Uri.parse("http://u:p@h.example:8080/a%20b/c.ts?x=1#f")
        assertEquals("http", u.scheme); assertEquals("h.example", u.host); assertEquals("c.ts", u.lastPathSegment)
        assertEquals("a%20b%2B~", Uri.encode("a b+~")); assertEquals("a b+", Uri.decode("a%20b+")); assertNull(Uri.parse("abc").scheme)
        val f = File(dir.root, "ü b.m3u")
        assertTrue(Uri.fromFile(f).toString().startsWith("file:///"))
        assertEquals(f.absoluteFile, Uri.fromFile(f).toFile())
    }

    @Test fun theLogHasNoLogins() {
        assertEquals("open http://h.example/… failed", AppLog.clean("open http://user:pw@h.example:80/live/user/pw/1.ts?token=1 failed"))
        assertFalse(AppLog.clean("http://h.example/get.php?username=a&password=b").contains("password"))
    }

    @Test fun keys() {
        assertEquals(KeyEvent.KEYCODE_DPAD_CENTER, KeyMap.droid(Awt.VK_ENTER)); assertEquals(KeyEvent.KEYCODE_BACK, KeyMap.droid(Awt.VK_ESCAPE))
        assertEquals(KeyEvent.KEYCODE_0 + 7, KeyMap.droid(Awt.VK_7)); assertEquals(KeyEvent.KEYCODE_UNKNOWN, KeyMap.droid(Awt.VK_F11))
        assertTrue(KeyMap.leaveToText(Awt.VK_LEFT)); assertFalse(KeyMap.leaveToText(Awt.VK_ESCAPE))
    }

    @Test fun theUiKeepsTheSizeOfATv() {
        assertEquals(2f, AppWindowSize.density(1920, 1080)); assertEquals(1f, AppWindowSize.density(960, 540)); assertEquals(4f, AppWindowSize.density(3840, 2160))
        assertEquals(2f, AppWindowSize.density(2560, 1080)); assertEquals(0.5f, AppWindowSize.density(100, 100))
    }

    @Test fun workWaitsForItsTime() {
        assertEquals(60_000L, WorkTimer.waitMs(0, 3_600_000, 5_000_000)); assertEquals(3_500_000L, WorkTimer.waitMs(4_900_000, 3_600_000, 5_000_000))
        assertEquals(60_000L, WorkTimer.waitMs(1_000, 3_600_000, 50_000_000)); assertEquals(60_000L, WorkTimer.waitMs(9_000_000, 3_600_000, 5_000_000))
    }

    @Test fun installTimes() {
        val f = File(dir.root, "install.txt")
        InstallTimes.read(f, 1, 100).let { assertEquals(100L, it.first); assertEquals(100L, it.updated) }
        InstallTimes.read(f, 1, 200).let { assertEquals(100L, it.first); assertEquals(100L, it.updated) }
        InstallTimes.read(f, 2, 300).let { assertEquals(100L, it.first); assertEquals(300L, it.updated) }
        InstallTimes.read(f, 2, 400).let { assertEquals(100L, it.first); assertEquals(300L, it.updated) }
    }

    @Test fun aRestartHandsItsTextsOver() {
        val i = AppLauncher.intentOf(listOf("--after=1", "--extra=note=a=b"))
        assertEquals("a=b", i.getStringExtra("note"))
    }
}
