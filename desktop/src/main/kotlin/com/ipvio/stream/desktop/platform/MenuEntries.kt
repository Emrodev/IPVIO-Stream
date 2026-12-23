@file:JvmName("MenuEntries")
package com.ipvio.stream.desktop.platform

import android.content.Context
import androidx.compose.runtime.Composable

/*
 * Entries that lead nowhere on Windows yet are hidden. The build sends the calls of the shared Sidebar.kt and BoomerSettings.kt
 * here (class RedirectCalls), so the user's own menu setting, which also travels in backups, is not touched.
 */

/** In place of the row "Automatic start" of Boomer Mode, which is about a permission of Android TV: nothing. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AutoStartRow(ctx: Context) { }
