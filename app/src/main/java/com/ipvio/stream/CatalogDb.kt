package com.ipvio.stream

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

/**
 * T-108: internal switch of the playlist database (ADR 0007). Until T-108f nothing reads the database, so users see no change.
 *
 * T-108b: the database is written next to the old cache only in the test build (debug build, own app id and own data, see
 * `app/build.gradle.kts`), so the writer can be tested on a device. Release builds never write it.
 */
object CatalogSwitch {
    /** Set to false to stop the test build from writing the database. */
    private const val WRITE_IN_TEST_BUILD = true

    /** The parser also writes `pl_<key>.db` while loading. */
    val write: Boolean get() = BuildConfig.DEBUG && WRITE_IN_TEST_BUILD

    /** Screens read titles from the database. Off until T-108f. */
    const val READ = false

    /**
     * T-108e (E1): the Browse screen pages from the database in the test build only (it is the only build that writes the
     * file). Set to false to put the test build's Browse back on the old path. Release builds never read the database.
     */
    private const val BROWSE_IN_TEST_BUILD = true

    val browse: Boolean get() = write && BROWSE_IN_TEST_BUILD
}

/**
 * T-108b: the playlist database of one playlist (`pl_<key>.db` in the app's files, same key as `pl_<key>.bin`). It is a
 * rebuildable cache of the provider's list, not user data: not in the backup, rebuilt on a schema change. Schema and SQL
 * in [CatalogLogic].
 *
 * [forWrite] = opened by [CatalogWriter] on a new temporary file: no journal and no waiting for the disk while writing
 * (the file is only renamed into place after it is complete and flushed, so a crash leaves the previous database in use).
 */
class CatalogDb(c: Context, file: File, private val forWrite: Boolean) :
    SQLiteOpenHelper(c.applicationContext, file.absolutePath, null, CatalogLogic.SCHEMA_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        if (!forWrite) return
        // PRAGMA journal_mode returns a row, so it goes through rawQuery
        db.rawQuery("PRAGMA journal_mode=OFF", null).use { it.moveToFirst() }
        db.execSQL("PRAGMA synchronous=OFF")
    }

    override fun onCreate(db: SQLiteDatabase) {
        for (s in CatalogLogic.TABLES) db.execSQL(s)
    }

    /** A cache: an older or newer schema is dropped and the playlist is written again at the next load. */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = recreate(db)

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = recreate(db)

    private fun recreate(db: SQLiteDatabase) {
        for (s in CatalogLogic.DROP) db.execSQL(s)
        onCreate(db)
    }

    companion object {
        /** Database file of a playlist ([PlaylistStore.key] of its address). */
        fun file(c: Context, key: Int): File = File(c.filesDir, "pl_$key.db")

        /** Temporary file the writer builds; deleted by the stale-file clean-up of [PlaylistStore] after two days. */
        fun tmpFile(c: Context, key: Int): File = File(c.filesDir, "pl_$key.db.tmp")

        /** The database file and the files SQLite can leave next to it. */
        fun filesOf(f: File): List<File> = listOf(f, File(f.path + "-journal"), File(f.path + "-wal"), File(f.path + "-shm"))
    }
}
