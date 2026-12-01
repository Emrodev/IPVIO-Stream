package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Device sync over Google Drive (W-010, based on the Drive backup of 1.1). Optional.
 *
 * Sign-in like on other TV apps: the TV shows a code, the user confirms it on the phone (google.com/device);
 * this also works on Fire TV without Google services. Storage is the folder "NexoTV Sync" in the user's Drive
 * (scope drive.file limits access to files created by or shared with the app; the hidden app folder
 * "drive.appdata" is refused by Google in the TV sign-in with "invalid_scope"). Every device writes only its own file
 * (see [DriveLogic.fileName]), so no device overwrites another one. Restoring is always a manual step in the UI.
 *
 * Needs an own OAuth client (type "TVs and Limited Input devices") in secrets.properties, see docs/GOOGLE_DRIVE.md.
 * A build without OAuth configuration shows a setup message in Backup.
 */
object DriveSync {
    private const val SCOPE = "https://www.googleapis.com/auth/drive.file"
    private const val PREFS = "ipvio_drive"
    private const val FILES = "https://www.googleapis.com/drive/v3/files"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"
    private const val AUTOMATIC = "automatic_backup"
    private const val INCLUDE_PLAYLISTS = "backup_with_playlists"
    private const val PENDING_SLOT = "automatic_backup_pending_slot"
    private const val MAX_BACKUP_BYTES = 4 * 1024 * 1024
    private val client = Net.withTimeouts(15, 60)
    private val JSON = "application/json; charset=UTF-8".toMediaType()
    private val automaticBackupLock = Mutex()

    val clientId: String get() = BuildConfig.GOOGLE_CLIENT_ID.trim()
    private val secret: String get() = BuildConfig.GOOGLE_CLIENT_SECRET.trim()

    fun available(): Boolean = clientId.isNotEmpty() && secret.isNotEmpty()

    var connected by mutableStateOf(false)
        private set
    /** Time of this device's last upload (ms), 0 = never. */
    var lastBackup by mutableLongStateOf(0L)
        private set

    private var access: String? = null
    private var accessUntil = 0L

    /** Why a Drive call failed; the UI shows a translated text for it. */
    enum class Reason { NOT_CONNECTED, NETWORK, GOOGLE, NOT_FOUND, TOO_BIG }

    /** [detail] = Google's error name or the exception class, shown to help with support. */
    class DriveException(val reason: Reason, val code: Int = 0, val detail: String = "") : Exception("Drive: $reason $code $detail")

    /** Google's error name of the last failed sign-in (empty = none). */
    var lastError: String = ""
        private set

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun init(c: Context) {
        connected = refreshToken(c) != null
        lastBackup = prefs(c).getLong("last", 0L)
    }

    private fun refreshToken(c: Context): String? = prefs(c).getString("rt", null)?.let { Secrets.decrypt(it) }

    class DeviceCode(val device: String, val user: String, val url: String, val interval: Int, val expiresAt: Long)

    /** Form POST to Google; the answer is always JSON (also for errors), anything else is a Google error. */
    private fun post(url: String, form: Map<String, String>): JSONObject {
        val b = FormBody.Builder()
        for ((k, v) in form) b.add(k, v)
        return client.newCall(Request.Builder().url(url).post(b.build()).build()).execute().use { r ->
            runCatching { JSONObject(r.body?.string().orEmpty()) }.getOrNull()
                ?: throw DriveException(Reason.GOOGLE, r.code, "no JSON")
        }
    }

    private fun <T> net(block: () -> T): T = try {
        block()
    } catch (e: DriveException) {
        throw e
    } catch (e: java.io.IOException) {
        throw DriveException(Reason.NETWORK, 0, e.javaClass.simpleName)
    }

    /** Step 1: get the code the user enters on the phone at the shown address. */
    suspend fun start(): Result<DeviceCode> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                val o = post("https://oauth2.googleapis.com/device/code", mapOf("client_id" to clientId, "scope" to SCOPE))
                val user = o.optString("user_code").ifBlank {
                    throw DriveException(Reason.GOOGLE, 0, o.optString("error").ifBlank { "no code" })
                }
                DeviceCode(
                    o.optString("device_code"), user, o.optString("verification_url").ifBlank { "https://www.google.com/device" },
                    o.optInt("interval", 5).coerceIn(2, 30), System.currentTimeMillis() + o.optLong("expires_in", 900) * 1000
                )
            }
        }
    }

    enum class SignIn { CONNECTED, DENIED, EXPIRED, FAILED }

    /** Step 2: wait until the user has agreed on the phone. Cancelling the coroutine stops the waiting. */
    suspend fun poll(c: Context, d: DeviceCode): SignIn = withContext(Dispatchers.IO) {
        var wait = d.interval * 1000L
        lastError = ""
        while (System.currentTimeMillis() < d.expiresAt) {
            delay(wait)
            val o = runCatching {
                post("https://oauth2.googleapis.com/token", mapOf(
                    "client_id" to clientId, "client_secret" to secret, "device_code" to d.device,
                    "grant_type" to "urn:ietf:params:oauth:grant-type:device_code"
                ))
            }.getOrNull() ?: continue
            val err = o.optString("error")
            if (err.isEmpty()) {
                val rt = o.optString("refresh_token").ifBlank { lastError = "no refresh_token"; return@withContext SignIn.FAILED }
                val enc = Secrets.encrypt(rt) ?: run { lastError = "keystore"; return@withContext SignIn.FAILED }
                prefs(c).edit().putString("rt", enc).apply()
                access = o.optString("access_token")
                accessUntil = System.currentTimeMillis() + (o.optLong("expires_in", 3600) - 120) * 1000
                connected = true
                return@withContext SignIn.CONNECTED
            }
            when (DriveLogic.pollAnswer(err)) {
                DriveLogic.Poll.WAIT -> {}
                DriveLogic.Poll.SLOWER -> wait += 5000
                DriveLogic.Poll.DENIED -> return@withContext SignIn.DENIED
                DriveLogic.Poll.EXPIRED -> return@withContext SignIn.EXPIRED
                DriveLogic.Poll.FAILED -> { lastError = err; return@withContext SignIn.FAILED }
            }
        }
        SignIn.EXPIRED
    }

    private fun token(c: Context): String {
        access?.let { if (System.currentTimeMillis() < accessUntil) return it }
        val rt = refreshToken(c) ?: throw DriveException(Reason.NOT_CONNECTED)
        val o = post("https://oauth2.googleapis.com/token", mapOf(
            "client_id" to clientId, "client_secret" to secret, "refresh_token" to rt, "grant_type" to "refresh_token"
        ))
        // Access was withdrawn in the Google account: forget the sign-in
        if (o.optString("error") == "invalid_grant") { disconnect(c); throw DriveException(Reason.NOT_CONNECTED) }
        val t = o.optString("access_token").ifBlank { throw DriveException(Reason.GOOGLE, 0, o.optString("error").ifBlank { "no token" }) }
        access = t
        accessUntil = System.currentTimeMillis() + (o.optLong("expires_in", 3600) - 120) * 1000
        return t
    }

    private fun get(t: String, url: String): String = client.newCall(
        Request.Builder().url(url).header("Authorization", "Bearer $t").build()
    ).execute().use { r ->
        if (r.code == 404) throw DriveException(Reason.NOT_FOUND)
        if (!r.isSuccessful) throw DriveException(Reason.GOOGLE, r.code)
        r.body?.string().orEmpty()
    }

    private data class DriveFolder(val id: String, val name: String)

    private fun listFiles(t: String, query: String, fields: String, order: String): List<JSONObject> = buildList {
        val url = FILES.toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .addQueryParameter("orderBy", order)
            .addQueryParameter("pageSize", "100")
            .addQueryParameter("fields", "nextPageToken,files($fields)")
            .build()
        var page: String? = null
        do {
            val pageUrl = page?.let { url.newBuilder().addQueryParameter("pageToken", it).build() } ?: url
            val result = JSONObject(get(t, pageUrl.toString()))
            val files = result.optJSONArray("files")
            if (files != null) for (index in 0 until files.length()) files.optJSONObject(index)?.let(::add)
            page = result.optString("nextPageToken").ifBlank { null }
        } while (page != null)
    }

    private fun folders(t: String): List<DriveFolder> =
        listFiles(t, DriveLogic.folderQuery(), "id,name", "createdTime").mapNotNull { folder ->
            val id = folder.optString("id").takeIf(DriveLogic::validDriveId) ?: return@mapNotNull null
            DriveFolder(id, folder.optString("name"))
        }

    /** Renaming the old folder preserves its ID and all of its backups. */
    @Synchronized
    private fun writableFolder(t: String): String {
        val folders = folders(t)
        folders.firstOrNull { it.name == DriveLogic.FOLDER_NAME }?.let { return it.id }
        val legacy = folders.firstOrNull { it.name == DriveLogic.LEGACY_FOLDER_NAME }
        if (legacy != null) {
            val meta = JSONObject().put("name", DriveLogic.FOLDER_NAME)
            val req = Request.Builder().url("$FILES/${legacy.id}?fields=id").header("Authorization", "Bearer $t")
                .patch(meta.toString().toRequestBody(JSON)).build()
            client.newCall(req).execute().use { r ->
                // Google can deny renaming a shared folder while still allowing access to its files.
                if (!r.isSuccessful && r.code != 403) throw DriveException(Reason.GOOGLE, r.code, "folder rename")
            }
            return legacy.id
        }
        val meta = JSONObject().put("name", DriveLogic.FOLDER_NAME).put("mimeType", DriveLogic.FOLDER_MIME)
        val req = Request.Builder().url("$FILES?fields=id").header("Authorization", "Bearer $t")
            .post(meta.toString().toRequestBody(JSON)).build()
        val id = client.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw DriveException(Reason.GOOGLE, r.code, "folder")
            JSONObject(r.body?.string().orEmpty()).optString("id")
        }
        if (!DriveLogic.validDriveId(id)) throw DriveException(Reason.GOOGLE, 0, "folder id")
        return id
    }

    /** A sync file in Drive. [deviceId] null = file without a device id in its name. */
    class Remote(val id: String, val deviceId: String?, val deviceName: String?, val modified: Long, val size: Long,
                 val automatic: Boolean = false) {
        fun isThisDevice(c: Context) = deviceId != null && deviceId == Backup.deviceId(c)
    }

    /** All sync files, newest first. */
    suspend fun list(c: Context): Result<List<Remote>> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                val t = token(c)
                val dirs = folders(t).map(DriveFolder::id)
                if (dirs.isEmpty()) return@net emptyList<Remote>()
                listFiles(t, DriveLogic.listQuery(dirs), "id,name,modifiedTime,size,appProperties", "modifiedTime desc").mapNotNull { f ->
                    val name = f.optString("name")
                    val automatic = DriveLogic.automaticFileOf(name)
                    val deviceId = automatic?.deviceId ?: DriveLogic.deviceIdOf(name)?.takeIf { DriveLogic.isSyncFile(name) }
                        ?: return@mapNotNull null
                    val id = f.optString("id").takeIf(DriveLogic::validDriveId) ?: return@mapNotNull null
                    val props = f.optJSONObject("appProperties")
                    Remote(
                        id, deviceId, props?.optString("deviceName")?.ifBlank { null },
                        DriveLogic.parseTime(f.optString("modifiedTime")), f.optString("size").toLongOrNull() ?: 0L,
                        automatic != null
                    )
                }
            }
        }
    }

    /** Uploads this device's sync file (replaces only this device's previous upload). */
    suspend fun upload(c: Context, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                val devId = Backup.deviceId(c)
                put(c, DriveLogic.fileName(devId), { dir -> DriveLogic.fileQuery(dir, devId) }, text)
                recordBackup(c)
            }
        }
    }

    private fun recordBackup(c: Context, automatic: Boolean = false) {
        val now = System.currentTimeMillis()
        prefs(c).edit().putLong("last", now).apply {
            if (automatic) remove(PENDING_SLOT)
        }.apply()
        lastBackup = now
    }

    /** Each device replaces its oldest automatic copy in place only after all seven slots are in use. */
    suspend fun uploadAutomatic(c: Context, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        automaticBackupLock.withLock {
            runCatching {
                if (!automaticEnabled(c)) return@runCatching
                if (text.length > MAX_BACKUP_BYTES || text.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_BYTES) {
                    throw DriveException(Reason.TOO_BIG)
                }
                net {
                    val t = token(c)
                    val deviceId = Backup.deviceId(c)
                    val folderId = writableFolder(t)
                    val files = listFiles(t, DriveLogic.automaticListQuery(folderId, deviceId), "id,name", "modifiedTime,name")
                    val slots = LinkedHashMap<Int, String>()
                    for (file in files) {
                        val backup = DriveLogic.automaticFileOf(file.optString("name")) ?: continue
                        val id = file.optString("id")
                        if (backup.deviceId == deviceId && DriveLogic.validDriveId(id)) slots.putIfAbsent(backup.slot, id)
                    }
                    val p = prefs(c)
                    val pending = p.getInt(PENDING_SLOT, -1)
                    val slot = if (pending in 0 until DriveLogic.AUTOMATIC_BACKUP_COUNT) pending else {
                        DriveLogic.nextAutomaticSlot(slots.keys.toList()).also {
                            check(p.edit().putInt(PENDING_SLOT, it).commit()) { "Could not record the automatic backup slot" }
                        }
                    }
                    val name = DriveLogic.automaticFileName(deviceId, slot)
                    writeFile(t, deviceId, name, folderId, slots[slot], text)
                    recordBackup(c, automatic = true)
                }
            }
        }
    }

    /** Drive id of this device's live file, so later uploads need one request less. */
    @Volatile private var liveFileId: String? = null

    /** Writes [text] into the file [name] in the app folder: replaces it if it exists, otherwise creates it. Returns its id. */
    private fun put(c: Context, name: String, query: (String) -> String, text: String, knownId: String? = null): String {
        val t = token(c)
        val devId = Backup.deviceId(c)
        val dir = if (knownId == null) writableFolder(t) else null
        val existing = dir?.let { folderId ->
            val q = URLEncoder.encode(query(folderId), "UTF-8")
            JSONObject(get(t, "$FILES?q=$q&fields=files(id)"))
                .optJSONArray("files")?.optJSONObject(0)?.optString("id")?.ifBlank { null }
        } ?: knownId
        return writeFile(t, devId, name, dir, existing, text)
    }

    private fun writeFile(t: String, deviceId: String, name: String, dir: String?, existing: String?, text: String): String {
        val props = JSONObject().put("deviceId", deviceId).put("deviceName", Backup.deviceName())
        val meta = JSONObject().put("appProperties", props)
        if (existing == null) meta.put("name", name).put("parents", JSONArray().put(dir))
        val body = MultipartBody.Builder().setType("multipart/related".toMediaType())
            .addPart(meta.toString().toRequestBody(JSON))
            .addPart(text.toRequestBody(JSON))
            .build()
        val req = Request.Builder().header("Authorization", "Bearer $t").let {
            if (existing != null) it.url("$UPLOAD/$existing?uploadType=multipart&fields=id").patch(body)
            else it.url("$UPLOAD?uploadType=multipart&fields=id").post(body)
        }.build()
        return client.newCall(req).execute().use { r ->
            // The remembered id may be stale (file deleted in Drive): the caller tries again without it
            if (r.code == 404 && dir == null) throw DriveException(Reason.NOT_FOUND)
            if (!r.isSuccessful) throw DriveException(Reason.GOOGLE, r.code)
            runCatching { JSONObject(r.body?.string().orEmpty()).optString("id") }.getOrNull()?.takeIf { DriveLogic.validDriveId(it) }
                ?: existing ?: ""
        }
    }

    /** Live sync (W-010b): uploads this device's live file. */
    suspend fun uploadLive(c: Context, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                val devId = Backup.deviceId(c)
                val name = DriveLogic.liveFileName(devId)
                val q = { dir: String -> DriveLogic.liveFileQuery(dir, devId) }
                val id = try {
                    put(c, name, q, text, liveFileId)
                } catch (e: DriveException) {
                    if (e.reason != Reason.NOT_FOUND || liveFileId == null) throw e
                    liveFileId = null
                    put(c, name, q, text)
                }
                if (DriveLogic.validDriveId(id)) liveFileId = id
            }
        }
    }

    /** Live sync (W-010b): the live files of all devices (this one included), with their change times. */
    suspend fun listLive(c: Context): Result<List<Remote>> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                val t = token(c)
                val dirs = folders(t).map(DriveFolder::id)
                if (dirs.isEmpty()) return@net emptyList<Remote>()
                listFiles(t, DriveLogic.liveListQuery(dirs), "id,name,modifiedTime,size,appProperties", "modifiedTime desc").mapNotNull { f ->
                    val dev = DriveLogic.liveDeviceIdOf(f.optString("name")) ?: return@mapNotNull null
                    val id = f.optString("id").takeIf { DriveLogic.validDriveId(it) } ?: return@mapNotNull null
                    Remote(
                        id, dev, f.optJSONObject("appProperties")?.optString("deviceName")?.ifBlank { null },
                        DriveLogic.parseTime(f.optString("modifiedTime")), f.optString("size").toLongOrNull() ?: 0L
                    )
                }.distinctBy { it.deviceId }
            }
        }
    }

    /** Downloads one sync file as text. */
    suspend fun download(c: Context, r: Remote): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            net {
                if (r.size > MAX_BACKUP_BYTES) throw DriveException(Reason.TOO_BIG)
                val text = get(token(c), "$FILES/${URLEncoder.encode(r.id, "UTF-8")}?alt=media")
                if (text.length > MAX_BACKUP_BYTES) throw DriveException(Reason.TOO_BIG)
                text
            }
        }
    }

    /** Sync passphrase, remembered on this device (encrypted with the device key; not stored without a keystore). */
    fun passphrase(c: Context): String? = prefs(c).getString("pp", null)?.let { Secrets.decrypt(it) }

    fun automaticEnabled(c: Context): Boolean =
        available() && prefs(c).run { contains("rt") && getBoolean(AUTOMATIC, false) }

    fun setAutomaticEnabled(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean(AUTOMATIC, enabled).apply()
    }

    fun includePlaylists(c: Context): Boolean = prefs(c).run { getBoolean(INCLUDE_PLAYLISTS, contains("pp")) }

    fun setIncludePlaylists(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean(INCLUDE_PLAYLISTS, enabled).apply()
    }

    fun savePassphrase(c: Context, p: String) {
        if (!SyncLogic.validPassphrase(p)) return
        val enc = Secrets.encrypt(p) ?: return
        prefs(c).edit().putString("pp", enc).apply()
    }

    /** Forgets the sign-in and the remembered passphrase on this device (the files in Drive stay). */
    fun disconnect(c: Context) {
        prefs(c).edit().remove("rt").remove("pp").remove(AUTOMATIC).remove(INCLUDE_PLAYLISTS).remove(PENDING_SLOT).apply()
        access = null
        accessUntil = 0L
        liveFileId = null
        connected = false
    }
}
