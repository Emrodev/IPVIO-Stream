package com.ipvio.stream

import android.database.Cursor
import android.database.CursorWindow
import android.database.sqlite.SQLiteCursor
import android.database.sqlite.SQLiteDatabase
import android.os.Build

/** T-134: large reads of the playlist database with one large cursor window ([CatalogCursorLogic]). */
internal object CatalogCursor {
    /**
     * [SQLiteDatabase.rawQuery] whose cursor gets a window of [CatalogCursorLogic.windowBytes] before the first row is read.
     * If that window cannot be created, the cursor keeps Android's default window (same rows, slower).
     */
    fun query(db: SQLiteDatabase, sql: String, args: Array<String>?): Cursor {
        val c = db.rawQuery(sql, args)
        val size = CatalogCursorLogic.windowBytes(Build.VERSION.SDK_INT)
        if (size > 0 && c is SQLiteCursor && Build.VERSION.SDK_INT >= CatalogCursorLogic.MIN_SDK) {
            try {
                c.setWindow(CursorWindow(null, size))
            } catch (e: Exception) {
                // keep the default window
            }
        }
        return c
    }
}
