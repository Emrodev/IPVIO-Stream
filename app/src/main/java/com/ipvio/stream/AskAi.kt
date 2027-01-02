package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * T-760c: asks the AI service the user has chosen, with the user's own key. Logic and limits in [AskAiLogic].
 *
 * Service, models and one key per service are stored device-wide in their own file "ipvio_askai", the keys encrypted with [Secrets].
 * Like "ipvio_mdblist" it is not in the backup list. Without a keystore no key is stored. Off until a key is saved.
 *
 * Nothing is thrown except the cancellation of the caller. Keys, questions and answers never go into logs: [Diag] lines carry
 * the service, the kind of error and the HTTP status only.
 */
object AskAi {
    private const val PREFS = "ipvio_askai"
    private const val SERVICE = "service"
    private const val KEY = "key_"
    private const val MODEL = "model_"
    /** T-760d: the user agreed to what is sent to this service ([agreed]). */
    private const val NOTICE = "notice_"

    private var chosen by mutableStateOf<AskAiLogic.Service?>(null)
    /** The service that answers; null = none chosen (or it is not offered any more), so the AI is off. */
    val service: AskAiLogic.Service? get() = AskAiLogic.active(chosen)
    /** Services with a stored key, also those the app does not offer any more. */
    var withKey by mutableStateOf<Set<AskAiLogic.Service>>(emptySet())
        private set
    /** T-760d: services whose last key could not be stored, because the device cannot encrypt it. */
    var unsaved by mutableStateOf<Set<AskAiLogic.Service>>(emptySet())
        private set
    /** True when a question can be sent. */
    val ready: Boolean get() = service?.let { it in withKey } == true

    @Volatile private var inited = false

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Reads the choice and which keys exist (no decryption). Cheap after the first call. */
    fun init(c: Context) {
        if (inited) return
        synchronized(this) {   // keys from the phone are stored on their own thread
            if (inited) return
            val p = prefs(c)
            chosen = AskAiLogic.Service.of(p.getString(SERVICE, null))
            withKey = AskAiLogic.Service.entries.filter { !p.getString(KEY + it.id, null).isNullOrEmpty() }.toSet()
            inited = true
        }
    }

    @Synchronized
    fun choose(c: Context, s: AskAiLogic.Service) {
        init(c)
        prefs(c).edit().putString(SERVICE, s.id).apply()
        chosen = s
    }

    /**
     * Stores the key of [s] encrypted. Returns false when the device cannot encrypt it (then nothing is stored). An empty key
     * removes it. The first key also chooses its service ([AskAiLogic.keyChooses]).
     */
    @Synchronized
    fun saveKey(c: Context, s: AskAiLogic.Service, raw: String): Boolean {
        init(c)
        val k = AskAiLogic.cleanKey(raw)
        if (k.isEmpty()) { clearKey(c, s); return true }
        val enc = Secrets.encrypt(k)
        if (enc == null || !prefs(c).edit().putString(KEY + s.id, enc).commit()) { unsaved = unsaved + s; return false }
        val choose = AskAiLogic.keyChooses(service, withKey)
        withKey = withKey + s
        unsaved = unsaved - s
        if (choose) choose(c, s)
        return true
    }

    /** Stores several keys; returns the services whose key could not be stored ([unsaved]). */
    @Synchronized
    fun saveKeys(c: Context, keys: Map<AskAiLogic.Service, String>): Set<AskAiLogic.Service> {
        init(c)
        return AskAiLogic.saveOrder(keys.keys, service).filterNot { saveKey(c, it, keys.getValue(it)) }.toSet()
    }

    /** Removes the key of [s] only; with a new key the app asks again before the first question ([agreed]). */
    @Synchronized
    fun clearKey(c: Context, s: AskAiLogic.Service) {
        init(c)
        prefs(c).edit().remove(KEY + s.id).remove(NOTICE + s.id).commit()
        withKey = withKey - s
        unsaved = unsaved - s
    }

    /** Removes every key, also of a service that is not offered any more. */
    fun clearKeys(c: Context) { init(c); AskAiLogic.Service.entries.filter { it in withKey || it in unsaved }.forEach { clearKey(c, it) } }

    /** The key in plain text for its input field ("" = none or not readable). Uses the keystore: call on IO. Never logged. */
    internal fun currentKey(c: Context, s: AskAiLogic.Service): String { init(c); return if (s in withKey) key(c, s) else "" }

    /** Whether the user agreed to what a question sends to [s]. */
    fun agreed(c: Context, s: AskAiLogic.Service): Boolean = prefs(c).getBoolean(NOTICE + s.id, false)
    fun agree(c: Context, s: AskAiLogic.Service) = prefs(c).edit().putBoolean(NOTICE + s.id, true).apply()

    /** The model that is used for [s]: the typed one or the default. */
    fun model(c: Context, s: AskAiLogic.Service): String = AskAiLogic.model(s, prefs(c).getString(MODEL + s.id, null))

    /** Stores the model of [s]; an empty or unusable text or the default itself goes back to the default, also after an update. */
    fun saveModel(c: Context, s: AskAiLogic.Service, raw: String) {
        val m = AskAiLogic.model(s, raw)
        prefs(c).edit().apply { if (m == s.defaultModel) remove(MODEL + s.id) else putString(MODEL + s.id, m) }.apply()
    }

    private fun key(c: Context, s: AskAiLogic.Service): String =
        prefs(c).getString(KEY + s.id, null)?.takeIf { it.isNotEmpty() }?.let { Secrets.decrypt(it) }.orEmpty()

    /** One question, at most one request. [sections] best first; without any nothing is sent. [lang] = code of the app language. */
    suspend fun ask(c: Context, question: String, sections: List<AskAiLogic.Section>, lang: String): AskAiLogic.Result = withContext(Dispatchers.IO) {
        init(c)
        val s = service ?: return@withContext AskAiLogic.Failed(AskAiLogic.Error.NO_KEY)
        send(client, s, AskAiLogic.call(s, key(c, s), model(c, s), question, sections, lang))
    }

    /**
     * Tries a key and a model with one real, short request (it counts against the quota). [rawKey] empty = the stored key.
     * Stores nothing. null = it works.
     */
    suspend fun check(c: Context, s: AskAiLogic.Service, rawKey: String, rawModel: String): AskAiLogic.Error? = withContext(Dispatchers.IO) {
        val k = AskAiLogic.cleanKey(rawKey).ifEmpty { key(c, s) }
        val test = listOf(AskAiLogic.Section("Test", "The word for the connection test is: ready."))
        val r = send(client, s, AskAiLogic.call(s, k, rawModel, "What is the word for the connection test?", test, "en"))
        (r as? AskAiLogic.Failed)?.error
    }

    /**
     * Derived from [Net.base], so the VPN kill switch and the own DNS apply. Redirects are not followed: the key goes to the fixed
     * address of the service only.
     */
    internal val client: OkHttpClient by lazy {
        Net.base.newBuilder().readTimeout(60, TimeUnit.SECONDS).callTimeout(75, TimeUnit.SECONDS)
            .followRedirects(false).followSslRedirects(false).build()
    }

    /** More than any answer within the length limits needs. */
    private const val MAX_BODY = 256 * 1024L

    /** Sends a prepared request once and reads the answer. Blocking; ends with the coroutine. */
    internal suspend fun send(client: OkHttpClient, s: AskAiLogic.Service, prepared: AskAiLogic.Prepared): AskAiLogic.Result {
        val call = when (prepared) {
            is AskAiLogic.Refused -> return AskAiLogic.Failed(prepared.error)
            is AskAiLogic.Ready -> prepared.call
        }
        var code = 0
        val result = try {
            val request = Request.Builder().url(call.url)
                .header("User-Agent", "IPVIO Stream/" + BuildConfig.VERSION_NAME)
                .apply { call.headers.forEach { (name, value) -> header(name, value) } }
                .post(call.body.toByteArray().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).readCancellable { r ->
                code = r.code
                AskAiLogic.result(s, r.code, r.peekBody(MAX_BODY).string())
            }
        } catch (e: IOException) {
            // The text of the exception stays out of the log
            AskAiLogic.Failed(AskAiLogic.Error.NO_NETWORK)
        }
        if (result is AskAiLogic.Failed) Diag.note(AskAiLogic.logLine(s, result.error, code))
        return result
    }
}
