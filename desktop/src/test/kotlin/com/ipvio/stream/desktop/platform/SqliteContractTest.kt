package com.ipvio.stream.desktop.platform

import android.content.DesktopContext
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Android's database calls as the catalogue, the episode store and the smart categories use them. */
class SqliteContractTest {
    @get:Rule val dir = TemporaryFolder()
    private fun open(name: String = "a.db") = SQLiteDatabase.openOrCreateDatabase(File(dir.root, name), null)

    @Test fun rowsComeBackWithTheirTypes() = open().use { db ->
        db.execSQL("CREATE TABLE t(id INTEGER PRIMARY KEY, a TEXT, b BLOB, c REAL)")
        val s = db.compileStatement("INSERT INTO t(a,b,c) VALUES(?,?,?)")
        s.bindString(1, "ü"); s.bindBlob(2, byteArrayOf(1, 2)); s.bindNull(3)
        assertEquals(1L, s.executeInsert())
        db.execSQL("INSERT INTO t(a,c) VALUES(?,?)", arrayOf<Any?>(null, 2.5))
        db.rawQuery("SELECT a,b,c,id FROM t ORDER BY id", null).use { c ->
            assertEquals(2, c.count)
            assertTrue(c.moveToFirst())
            assertEquals("ü", c.getString(0)); assertArrayEquals(byteArrayOf(1, 2), c.getBlob(1)); assertTrue(c.isNull(2)); assertEquals(1L, c.getLong(3))
            assertTrue(c.moveToNext()); assertNull(c.getString(0)); assertEquals(2.5, c.getDouble(2), 0.0); assertEquals(2, c.getInt(3))
            assertFalse(c.moveToNext())
        }
    }

    @Test fun argumentsAreBound() = open().use { db ->
        db.execSQL("CREATE TABLE t(a TEXT)"); db.execSQL("INSERT INTO t VALUES('it''s')")
        assertTrue(db.rawQuery("SELECT a FROM t WHERE a=?", arrayOf("it's")).use { it.moveToFirst() })
        assertFalse(db.rawQuery("SELECT a FROM t WHERE a=?", arrayOf("x")).use { it.moveToFirst() })
    }

    @Test fun aTransactionWithoutSuccessIsUndone() = open().use { db ->
        db.execSQL("CREATE TABLE t(a)")
        db.beginTransaction(); try { db.execSQL("INSERT INTO t VALUES(1)") } finally { db.endTransaction() }
        db.beginTransaction(); try { db.execSQL("INSERT INTO t VALUES(2)"); db.setTransactionSuccessful() } finally { db.endTransaction() }
        db.rawQuery("SELECT a FROM t", null).use { it.moveToFirst(); assertEquals(1, it.count); assertEquals(2, it.getInt(0)) }
    }

    @Test fun aFailedInnerTransactionUndoesTheOuterOne() = open().use { db ->
        db.execSQL("CREATE TABLE t(a)")
        db.beginTransaction()
        db.execSQL("INSERT INTO t VALUES(1)")
        db.beginTransaction(); db.endTransaction()
        db.setTransactionSuccessful(); db.endTransaction()
        db.rawQuery("SELECT a FROM t", null).use { assertEquals(0, it.count) }
    }

    @Test fun anotherThreadWaitsForTheEndOfATransaction() = open().use { db ->
        db.execSQL("CREATE TABLE t(a)")
        var seen = -1
        db.beginTransaction()
        val th = Thread { seen = db.rawQuery("SELECT a FROM t", null).use { it.count } }.apply { start() }
        th.join(200); assertEquals(-1, seen)
        db.execSQL("INSERT INTO t VALUES(1)"); db.setTransactionSuccessful(); db.endTransaction()
        th.join(5_000); assertEquals(1, seen)
    }

    @Test fun badSqlThrowsAndroidsException() = open().use { db ->
        assertTrue(runCatching { db.execSQL("nonsense") }.exceptionOrNull() is SQLiteException)
    }

    @Test fun theFileCanBeDeletedAfterClose() {
        val f = File(dir.root, "a.db")
        open().use { it.execSQL("CREATE TABLE t(a)") }
        assertTrue(f.delete())   // fails on Windows while something still holds it
    }

    @Test fun theHelperCreatesAndUpgrades() {
        val f = File(dir.root, "h.db").absolutePath
        class H(v: Int, val log: MutableList<String>) : SQLiteOpenHelper(DesktopContext, f, null, v) {
            override fun onCreate(db: SQLiteDatabase) { log += "create"; db.execSQL("CREATE TABLE t(a)") }
            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { log += "up $oldVersion $newVersion" }
        }
        val log = ArrayList<String>()
        H(1, log).apply { writableDatabase.execSQL("INSERT INTO t VALUES(5)"); close() }
        H(1, log).apply { readableDatabase; close() }
        H(3, log).apply { assertTrue(readableDatabase.rawQuery("SELECT a FROM t", null).use { it.moveToFirst() }); close() }
        assertEquals(listOf("create", "up 1 3"), log)
    }
}
