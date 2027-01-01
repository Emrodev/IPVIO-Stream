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

    /** The service that answers; null = none chosen, so the AI is off. */
    var service by mutableStateOf<AskAiLogic.Service?>(null)
        private set
    /** Services with a stored key. */
    var withKey by mutableStateOf<Set<AskAiLogic.Service>>(emptySet())
        private set
    /** True when a question can be sent. */
    val ready: Boolean get() = service?.let { it in withKey } == true

    @Volatile private var inited = false

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Reads the choice and which keys exist (no decryption). Cheap after the first call. */
    fun init(c: Context) {
        if (inited) return
        inited = true
        val p = prefs(c)
        service = AskAiLogic.Service.of(p.getString(SERVICE, null))
        withKey = AskAiLogic.Service.entries.filter { !p.getString(KEY + it.id, null).isNullOrEmpty() }.toSet()
    }

    fun choose(c: Context, s: AskAiLogic.Service) {
        init(c)
        prefs(c).edit().putString(SERVICE, s.id).apply()
        service = s
    }

    /**
     * Stores the key of [s] encrypted. Returns false when the device cannot encrypt it (then nothing is stored). An empty key
     * removes it. The first key also chooses its service.
     */
    fun saveKey(c: Context, s: AskAiLogic.Service, raw: String): Boolean {
        init(c)
        val k = AskAiLogic.cleanKey(raw)
        if (k.isEmpty()) { clearKey(c, s); return true }
        val enc = Secrets.encrypt(k) ?: return false
        if (!prefs(c).edit().putString(KEY + s.id, enc).commit()) return false
        withKey = withKey + s
        if (service == null) choose(c, s)
        return true
    }

    /** Removes the key of [s] only. */
    fun clearKey(c: Context, s: AskAiLogic.Service) {
        init(c)
        prefs(c).edit().remove(KEY + s.id).commit()
        withKey = withKey - s
    }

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
