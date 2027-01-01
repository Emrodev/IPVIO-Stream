package com.ipvio.stream

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.ipvio.stream.AskAiLogic.Service
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * T-760d: storage of the AI keys with the real [AskAi] and [Backup]. A computer has no Android keystore, so this is a device without one:
 * nothing may be stored. Storing and reading a key needs a device (or AskAiShotTest in docs/redesign/tools, with a stand-in).
 */
class AskAiKeysTest {
    @get:Rule val folder = TemporaryFolder()

    private class Prefs : SharedPreferences {
        val mem = HashMap<String, Any?>()
        override fun getAll(): MutableMap<String, *> = HashMap(mem)
        override fun getString(k: String, d: String?) = mem[k] as String? ?: d
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(k: String, d: MutableSet<String>?) = mem[k] as MutableSet<String>? ?: d
        override fun getInt(k: String, d: Int) = mem[k] as Int? ?: d
        override fun getLong(k: String, d: Long) = mem[k] as Long? ?: d
        override fun getFloat(k: String, d: Float) = mem[k] as Float? ?: d
        override fun getBoolean(k: String, d: Boolean) = mem[k] as Boolean? ?: d
        override fun contains(k: String) = k in mem
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun edit() = object : SharedPreferences.Editor {
            val put = HashMap<String, Any?>()
            val gone = HashSet<String>()
            override fun putString(k: String, v: String?) = apply { put[k] = v }
            override fun putStringSet(k: String, v: MutableSet<String>?) = apply { put[k] = v }
            override fun putInt(k: String, v: Int) = apply { put[k] = v }
            override fun putLong(k: String, v: Long) = apply { put[k] = v }
            override fun putFloat(k: String, v: Float) = apply { put[k] = v }
            override fun putBoolean(k: String, v: Boolean) = apply { put[k] = v }
            override fun remove(k: String) = apply { gone += k }
            override fun clear() = apply { gone += mem.keys }
            override fun apply() { gone.forEach { mem.remove(it) }; mem.putAll(put) }
            override fun commit(): Boolean { apply(); return true }
        }
    }

    private class Ctx(val dir: File) : ContextWrapper(null) {
        val files = HashMap<String, Prefs>()
        override fun getApplicationContext(): Context = this
        override fun getFilesDir(): File = dir
        override fun getExternalFilesDir(type: String?): File = dir
        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = files.getOrPut(name) { Prefs() }
        fun mem(name: String) = (getSharedPreferences(name, 0) as Prefs).mem
    }

    /** [AskAi] reads its file once per process. */
    private fun newProcess() {
        AskAi.javaClass.getDeclaredField("inited").apply { isAccessible = true }.setBoolean(AskAi, false)
        Profiles.javaClass.getDeclaredField("ready").apply { isAccessible = true }.setBoolean(Profiles, false)
        Profiles.list.clear()
    }

    @Before fun before() = newProcess()

    @After fun after() {
        val empty = Ctx(folder.newFolder())
        AskAiLogic.Service.entries.forEach { AskAi.clearKey(empty, it) }
        newProcess()
        AskAi.init(empty); Profiles.init(empty)
        newProcess()
    }

    @Test fun withoutAKeystoreNothingIsStored_andTheAppKnowsIt() {
        val c = Ctx(folder.newFolder())
        assertEquals(setOf(Service.CLAUDE, Service.GROQ), AskAi.saveKeys(c, mapOf(Service.CLAUDE to "secret1", Service.GROQ to "secret2")))
        assertEquals(setOf(Service.CLAUDE, Service.GROQ), AskAi.unsaved)
        assertTrue(c.mem("ipvio_askai").isEmpty())
        assertFalse(AskAi.ready)
        assertNull(AskAi.service)
        AskAi.clearKeys(c)
        assertTrue("the message goes with the key", AskAi.unsaved.isEmpty())
    }

    @Test fun choiceKeysAndNoticeAreRead_andDeletedPerService() {
        val c = Ctx(folder.newFolder())
        c.mem("ipvio_askai").putAll(mapOf("service" to "claude", "key_claude" to "v1:a:b", "key_groq" to "v1:c:d"))
        AskAi.init(c)
        assertTrue(AskAi.ready)
        assertFalse("no question before the notice", AskAi.agreed(c, Service.CLAUDE))
        AskAi.agree(c, Service.CLAUDE)
        assertTrue(AskAi.agreed(c, Service.CLAUDE))
        assertFalse("the notice names one service", AskAi.agreed(c, Service.GROQ))
        AskAi.clearKey(c, Service.CLAUDE)
        assertEquals(setOf(Service.GROQ), AskAi.withKey)
        assertFalse("another service does not take over", AskAi.ready)
        assertFalse("a new key asks again", AskAi.agreed(c, Service.CLAUDE))
        assertTrue("key_groq" in c.mem("ipvio_askai"))
        AskAi.clearKeys(c)
        assertEquals(mapOf<String, Any?>("service" to "claude"), c.mem("ipvio_askai"))
    }

    /** The key of a service the app does not offer any more goes with "Remove keys". */
    @Test fun clearKeysReachesEveryService() {
        val c = Ctx(folder.newFolder())
        c.mem("ipvio_askai").putAll(Service.entries.associate { "key_" + it.id to "v1:a:b" })
        AskAi.clearKeys(c)
        assertTrue(c.mem("ipvio_askai").isEmpty())
    }

    @Test fun noBackupCarriesTheAiKeys() {
        val c = Ctx(folder.newFolder())
        Profiles.init(c)
        c.mem("ipvio_askai").putAll(mapOf("service" to "claude", "key_claude" to "MARK-askai", "model_claude" to "MARK-model"))
        c.mem("ipvio_general")["text"] = "here"
        val texts = listOf(Backup.exportText(c, false), Backup.exportText(c, true, "password"), Backup.exportSync(c, "password"), Backup.exportSync(c, null))
        assertNotNull(texts[0])
        assertTrue(texts[0]!!.contains("here"))
        texts.filterNotNull().forEach { assertFalse(it.contains("askai") || it.contains("MARK")) }
    }

    /** `ipvio_keys` travels in the encrypted part of a sync. Everything that writes it knows the four old names only. */
    @Test fun theSharedKeyFileHasNoPlaceForAnAiKey() {
        val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
        val written = Regex("""putString\("(\w+)"""").findAll(File(dir, "Config.kt").readText().substringBefore("object KeyCheck")).map { it.groupValues[1] }.toSet()
        assertEquals(setOf("tmdb", "omdb", "opensubtitles", "subdl"), written)
        val ai = listOf("AskAi.kt", "AskAiKeys.kt", "AskAiLogic.kt", "AskUi.kt").joinToString("") { File(dir, it).readText() }
        assertFalse(ai.contains("Config.save") || ai.contains("getSharedPreferences(\"ipvio_keys\""))
    }
}
