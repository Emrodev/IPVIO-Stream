package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.coroutines.cancellation.CancellationException

data class UpdateInfo(
    val code: Long, val name: String, val apkUrl: String, val notes: String,
    val sha256: String = "", val minSupportedCode: Long = 0L, val mandatory: Boolean = false
)

/**
 * Desktop version of `AppUpdate.kt`. The update file of the project describes the Android APK, so it is not asked here. The
 * Windows updater (W4) puts itself into [source] and [installer]; until then the app never claims to be up to date: a check by
 * hand says that this build has no updater, and nothing is checked in the background. Preference names and keys are the same.
 */
object AppUpdate {
    const val DEFAULT_URL = "https://api.github.com/repos/Emrodev/IPVIO-Stream/releases/latest"

    /** Asks for a newer version, null = this one is current. Throws when the question cannot be answered. */
    @Volatile var source: (suspend (Context) -> UpdateInfo?)? = null
    /** Downloads, checks and installs; reports each step as text. */
    @Volatile var installer: (suspend (Context, UpdateInfo, (String) -> Unit) -> Unit)? = null

    var available by mutableStateOf<UpdateInfo?>(null)
        private set
    var promptDismissed by mutableStateOf(false)
    var playbackActive by mutableStateOf(false)

    private fun prefs(c: Context) = c.getSharedPreferences("ipvio_upd", Context.MODE_PRIVATE)
    fun url(c: Context) = prefs(c).getString("url", "").orEmpty().ifBlank { DEFAULT_URL }
    fun setUrl(c: Context, v: String) = prefs(c).edit().putString("url", v.trim()).apply()
    fun auto(c: Context) = prefs(c).getBoolean("auto", true)
    fun setAuto(c: Context, on: Boolean) = prefs(c).edit().putBoolean("auto", on).apply()
    /** Without an updater the first-start card has nothing to show and counts as seen. */
    fun firstCardSeen(c: Context) = source == null || prefs(c).getBoolean("first_card_seen", false)
    fun markFirstCardSeen(c: Context) { if (source != null) prefs(c).edit().putBoolean("first_card_seen", true).apply() }

    @Suppress("UNUSED_PARAMETER") fun currentCode(c: Context): Long = BuildConfig.VERSION_CODE.toLong()
    @Suppress("UNUSED_PARAMETER") fun currentName(c: Context): String = BuildConfig.VERSION_NAME

    suspend fun check(c: Context): Result<UpdateInfo?> {
        val ask = source ?: return Result.failure(IllegalStateException("This Windows build has no updater yet."))
        return try {
            Result.success(ask(c).also { available = it; prefs(c).edit().putLong("last", System.currentTimeMillis()).apply() })
        } catch (e: CancellationException) { throw e } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun autoCheck(c: Context) {
        if (source != null && auto(c) && UpdateLogic.due(prefs(c).getLong("last", 0L), System.currentTimeMillis())) check(c)
    }

    suspend fun startCheck(c: Context) {
        if (source == null || !auto(c)) return
        val now = System.currentTimeMillis()
        val last = prefs(c).getLong("last_start", 0L)
        if (now >= last && now - last < 10 * 60_000L) return
        prefs(c).edit().putLong("last_start", now).apply()
        check(c)
    }

    suspend fun downloadAndInstall(c: Context, u: UpdateInfo, status: (String) -> Unit) {
        val run = installer ?: return status("This Windows build has no updater yet.")
        run(c, u, status)
    }

    fun isRequired(c: Context, u: UpdateInfo): Boolean = UpdateLogic.isRequired(currentCode(c), u.minSupportedCode, u.mandatory)
}
