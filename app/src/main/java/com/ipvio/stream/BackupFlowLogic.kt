package com.ipvio.stream

/**
 * T-376: rules of the backup and restore flow (Settings > Backup and the first start), without Android imports so JVM
 * tests can cover them. Texts are German source texts (translation keys, see DictT376).
 */
object BackupFlowLogic {
    /** Subtitle of the Backup tile in the Settings overview. */
    const val TILE_SUB = "Google Drive, Handy, Datei"

    /** The three ways of the Backup page (T-376b), in tab order. */
    enum class Way { DRIVE, PHONE, FILE }

    const val TAB_DRIVE = "Google Drive"
    const val TAB_PHONE = "Handy (WLAN)"
    const val TAB_FILE = "Datei"

    /** Ways that are offered: Google Drive only when the build has a Google client (otherwise the tab is left out). */
    fun ways(driveAvailable: Boolean): List<Way> =
        if (driveAvailable) listOf(Way.DRIVE, Way.PHONE, Way.FILE) else listOf(Way.PHONE, Way.FILE)

    /** Tab labels (German keys) for [ways]. */
    fun tabNames(driveAvailable: Boolean): List<String> = ways(driveAvailable).map {
        when (it) { Way.DRIVE -> TAB_DRIVE; Way.PHONE -> TAB_PHONE; Way.FILE -> TAB_FILE }
    }

    const val DRIVE_WITH_PLAYLISTS = "Playlists und Zugangsdaten: enthalten (verschlüsselt)."
    const val DRIVE_WITHOUT_PLAYLISTS = "Playlists und Zugangsdaten: nicht enthalten. Mit einem Sync-Passwort werden sie verschlüsselt mitgesichert."

    /** One line on the Drive tab: what "Back up now" puts into the backup. */
    fun driveStatusLine(hasValidPassword: Boolean): String = if (hasValidPassword) DRIVE_WITH_PLAYLISTS else DRIVE_WITHOUT_PLAYLISTS

    /** What "Back up now" does: upload with playlists at once, or ask once for the password (decision Q3 a). */
    enum class BackupNow { WITH_PLAYLISTS, ASK }

    fun backupNow(passwordInFieldValid: Boolean): BackupNow = if (passwordInFieldValid) BackupNow.WITH_PLAYLISTS else BackupNow.ASK

    /** Does the restore card of a Drive backup show its own password field (F4)? */
    fun restoreNeedsPassword(hasSecure: Boolean, knownPasswordValid: Boolean, wrongOnce: Boolean): Boolean =
        hasSecure && (!knownPasswordValid || wrongOnce)

    /** The password a restore uses: the saved one while it works, otherwise what was typed in the card. */
    fun restorePassword(known: String, entered: String, wrongOnce: Boolean): String =
        if (SyncLogic.validPassphrase(known) && !wrongOnce) known else entered

    /** Playlists can be restored when the backup has none that are encrypted, or the password is long enough. */
    fun restoreCanProceed(hasSecure: Boolean, playlistsChosen: Boolean, password: String): Boolean =
        !(playlistsChosen && hasSecure && !SyncLogic.validPassphrase(password))
}
