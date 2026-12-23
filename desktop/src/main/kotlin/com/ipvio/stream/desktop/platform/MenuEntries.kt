@file:JvmName("MenuEntries")
package com.ipvio.stream.desktop.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ipvio.stream.MenuLogic

/*
 * Entries that lead nowhere on Windows yet are hidden. The build sends the calls of the shared Sidebar.kt and BoomerSettings.kt
 * here (class RedirectCalls), so the user's own menu setting, which also travels in backups, is not touched.
 */

/** In place of [MenuLogic.visible]: without the downloads. */
fun visible(logic: MenuLogic, order: List<Int>, hidden: List<Int>): List<Int> = logic.visible(order, hidden) - MenuLogic.DOWNLOADS

/** In place of the "Phone search" entry (phone remote): nothing. Same parameters as in Sidebar.kt. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun PhoneSearchItem(expanded: Boolean, modifier: Modifier, horizontal: Boolean = false, itemH: Float = 56f) { }

/** In place of the row "Automatic start" of Boomer Mode, which is about a permission of Android TV: nothing. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AutoStartRow(ctx: Context) { }
