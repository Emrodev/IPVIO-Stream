package android.database.sqlite

import android.content.Context
import android.database.Cursor
import android.database.SQLException
import org.sqlite.SQLiteConfig
import java.io.Closeable
import java.io.File
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

open class SQLiteException(message: String?, cause: Throwable? = null) : SQLException(message, cause)
class SQLiteCantOpenDatabaseException(message: String?, cause: Throwable? = null) : SQLiteException(message, cause)

internal inline fun <T> sql(block: () -> T): T = try { block() } catch (e: java.sql.SQLException) { throw SQLiteException(e.message, e) }

/**
 * Android's SQLite calls on JDBC. One connection per database. As on Android a transaction belongs to the thread that began
 * it; other threads wait until it ends, so nobody writes into, or reads out of, a half finished transaction.
 */
class SQLiteDatabase private constructor(val path: String, private val c: Connection, val isReadOnly: Boolean) : Closeable {
    internal val lock = ReentrantLock(true)
    private var depth = 0
    private var allOk = true
    private val levelOk = ArrayList<Boolean>()

    val isOpen: Boolean get() = !c.isClosed

    var version: Int
        get() = lock.withLock { sql { c.createStatement().use { s -> s.executeQuery("PRAGMA user_version").use { it.next(); it.getInt(1) } } } }
        set(v) = execSQL("PRAGMA user_version = $v")

    fun inTransaction(): Boolean = lock.isHeldByCurrentThread && depth > 0

    fun beginTransaction() {
        lock.lock()
        try {
            if (depth == 0) { sql { c.createStatement().use { it.execute("BEGIN EXCLUSIVE") } }; allOk = true; levelOk.clear() }
            depth++; levelOk.add(false)
        } catch (e: Throwable) { lock.unlock(); throw e }
    }

    fun setTransactionSuccessful() {
        check(inTransaction()) { "no transaction" }
        levelOk[levelOk.lastIndex] = true
    }

    /** Writes everything when every level was marked as successful, otherwise nothing. */
    fun endTransaction() {
        check(inTransaction()) { "no transaction" }
        try {
            if (!levelOk.removeLast()) allOk = false
            depth--
            if (depth == 0) sql { c.createStatement().use { it.execute(if (allOk) "COMMIT" else "ROLLBACK") } }
        } finally {
            lock.unlock()
        }
    }

    fun execSQL(q: String) = lock.withLock { sql { c.createStatement().use { it.execute(q); Unit } } }

    fun execSQL(q: String, args: Array<out Any?>) = lock.withLock {
        sql { c.prepareStatement(q).use { s -> args.forEachIndexed { i, a -> bind(s, i + 1, a) }; s.execute(); Unit } }
    }

    fun compileStatement(q: String): SQLiteStatement = lock.withLock { SQLiteStatement(this, sql { c.prepareStatement(q) }) }

    /** Arguments are bound as text, as on Android. */
    fun rawQuery(q: String, args: Array<out String?>?): Cursor = lock.withLock {
        sql {
            val s = c.prepareStatement(q)
            try {
                args?.forEachIndexed { i, a -> if (a == null) s.setNull(i + 1, java.sql.Types.NULL) else s.setString(i + 1, a) }
                ResultCursor(this, s, if (s.execute()) s.resultSet else null)
            } catch (e: Throwable) { runCatching { s.close() }; throw e }
        }
    }

    override fun close() { lock.withLock { runCatching { c.close() } } }

    interface CursorFactory

    companion object {
        const val OPEN_READWRITE = 0
        const val OPEN_READONLY = 1
        const val NO_LOCALIZED_COLLATORS = 16
        const val CREATE_IF_NECESSARY = 0x10000000

        @Suppress("UNUSED_PARAMETER")
        fun openDatabase(path: String, factory: CursorFactory?, flags: Int): SQLiteDatabase {
            val readOnly = flags and OPEN_READONLY != 0
            if (flags and CREATE_IF_NECESSARY == 0 && !File(path).isFile) throw SQLiteCantOpenDatabaseException("no such file")
            val cfg = SQLiteConfig().apply { setReadOnly(readOnly); busyTimeout = 2500 }
            val c = try { cfg.createConnection("jdbc:sqlite:$path") } catch (e: java.sql.SQLException) { throw SQLiteCantOpenDatabaseException(e.message, e) }
            return SQLiteDatabase(path, c, readOnly)
        }

        fun openOrCreateDatabase(file: File, factory: CursorFactory?): SQLiteDatabase = openDatabase(file.path, factory, CREATE_IF_NECESSARY)

        internal fun bind(s: PreparedStatement, i: Int, a: Any?) = when (a) {
            null -> s.setNull(i, java.sql.Types.NULL)
            is ByteArray -> s.setBytes(i, a)
            is Float, is Double -> s.setDouble(i, (a as Number).toDouble())
            is Number -> s.setLong(i, a.toLong())
            is Boolean -> s.setLong(i, if (a) 1 else 0)
            else -> s.setString(i, a.toString())
        }
    }
}

class SQLiteStatement internal constructor(private val db: SQLiteDatabase, private val s: PreparedStatement) : Closeable {
    fun bindLong(i: Int, v: Long) = db.lock.withLock { sql { s.setLong(i, v) } }
    fun bindString(i: Int, v: String) = db.lock.withLock { sql { s.setString(i, v) } }
    fun bindBlob(i: Int, v: ByteArray) = db.lock.withLock { sql { s.setBytes(i, v) } }
    fun bindNull(i: Int) = db.lock.withLock { sql { s.setNull(i, java.sql.Types.NULL) } }
    fun clearBindings() = db.lock.withLock { sql { s.clearParameters() } }
    fun execute() = db.lock.withLock { sql { s.execute(); Unit } }
    fun executeUpdateDelete(): Int = db.lock.withLock { sql { s.executeUpdate() } }

    /** Row id of the new row, -1 when nothing was inserted. */
    fun executeInsert(): Long = db.lock.withLock {
        sql {
            if (s.executeUpdate() <= 0) -1L
            else s.connection.createStatement().use { q -> q.executeQuery("SELECT last_insert_rowid()").use { it.next(); it.getLong(1) } }
        }
    }

    override fun close() { db.lock.withLock { runCatching { s.close() } } }
}

/** Reads row by row; only [count] has to read all rows, which then stay in memory. */
private class ResultCursor(private val db: SQLiteDatabase, private val s: PreparedStatement, private var rs: ResultSet?) : Cursor {
    private val cols = rs?.metaData?.columnCount ?: 0
    private var pos = -1
    private var done = rs == null
    private var row: Array<Any?>? = null
    /** Rows read ahead by [count]; index 0 is row [aheadFrom]. */
    private var ahead: ArrayList<Array<Any?>>? = null
    private var aheadFrom = 0

    private fun fetch(): Array<Any?>? {
        val r = rs ?: return null
        return if (!r.next()) { done = true; r.close(); rs = null; null } else Array(cols) { r.getObject(it + 1) }
    }

    override fun getPosition(): Int = pos

    override fun getCount(): Int = counted
    private val counted: Int
        get() = db.lock.withLock {
            sql {
                val a = ahead ?: ArrayList<Array<Any?>>().also { ahead = it; aheadFrom = pos + 1 }
                while (!done) fetch()?.let { a.add(it) }
                aheadFrom + a.size
            }
        }

    override fun moveToNext(): Boolean = db.lock.withLock {
        sql {
            val a = ahead
            val r = if (a != null) a.getOrNull(pos + 1 - aheadFrom) else fetch()
            if (r != null || row != null || pos < 0) pos++
            row = r
            r != null
        }
    }

    override fun moveToFirst(): Boolean = when {
        pos < 0 -> moveToNext()
        pos == 0 -> row != null
        else -> throw IllegalStateException("this cursor only goes forward")
    }

    private fun at(i: Int): Any? = (row ?: throw IndexOutOfBoundsException("no row at $pos"))[i]
    override fun isNull(i: Int): Boolean = at(i) == null
    override fun getString(i: Int): String? = when (val v = at(i)) { null -> null; is ByteArray -> throw SQLiteException("blob read as text"); else -> v.toString() }
    override fun getLong(i: Int): Long = when (val v = at(i)) { is Number -> v.toLong(); is String -> lead(v); else -> 0L }
    override fun getInt(i: Int): Int = getLong(i).toInt()
    override fun getDouble(i: Int): Double = when (val v = at(i)) { is Number -> v.toDouble(); is String -> v.toDoubleOrNull() ?: 0.0; else -> 0.0 }
    override fun getBlob(i: Int): ByteArray? = when (val v = at(i)) { null -> null; is ByteArray -> v; else -> v.toString().toByteArray() }
    /** SQLite reads the digits at the start of a text as its number. */
    private fun lead(v: String): Long = Regex("^\\s*[+-]?\\d+").find(v)?.value?.trim()?.toLongOrNull() ?: 0L

    override fun close() { db.lock.withLock { runCatching { rs?.close() }; runCatching { s.close() }; rs = null; done = true } }
}

/** Opens the file on first use and calls [onCreate], [onUpgrade] or [onDowngrade] by the stored version, in one transaction. */
abstract class SQLiteOpenHelper(private val c: Context, private val name: String?, private val factory: SQLiteDatabase.CursorFactory?, private val version: Int) : Closeable {
    private var db: SQLiteDatabase? = null

    val writableDatabase: SQLiteDatabase get() = open()
    val readableDatabase: SQLiteDatabase get() = open()

    @Synchronized
    private fun open(): SQLiteDatabase {
        db?.let { if (it.isOpen) return it }
        val f = File(name!!).let { if (it.isAbsolute) it else File(File(c.filesDir.parentFile, "databases"), name) }
        f.parentFile?.mkdirs()
        val d = SQLiteDatabase.openOrCreateDatabase(f, factory)
        try {
            onConfigure(d)
            val old = d.version
            if (old != version) {
                d.beginTransaction()
                try {
                    when { old == 0 -> onCreate(d); old < version -> onUpgrade(d, old, version); else -> onDowngrade(d, old, version) }
                    d.version = version
                    d.setTransactionSuccessful()
                } finally { d.endTransaction() }
            }
            onOpen(d)
        } catch (e: Throwable) { d.close(); throw e }
        db = d
        return d
    }

    open fun onConfigure(db: SQLiteDatabase) = Unit
    abstract fun onCreate(db: SQLiteDatabase)
    abstract fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int)
    open fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int): Unit = throw SQLiteException("Can't downgrade database from version $oldVersion to $newVersion")
    open fun onOpen(db: SQLiteDatabase) = Unit

    @Synchronized override fun close() { db?.close(); db = null }
}
