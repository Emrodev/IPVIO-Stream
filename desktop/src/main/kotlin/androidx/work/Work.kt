package androidx.work

import android.content.Context
import com.ipvio.stream.desktop.platform.WorkTimer
import java.util.concurrent.TimeUnit

/**
 * Regular background work while the app runs (T-486): a timer instead of Android's WorkManager. Nothing starts when the app is
 * closed. The time of the last run is stored, so work that became due in the meantime runs soon after the next start.
 */
class WorkerParameters(val inputData: Data, val runAttemptCount: Int = 0)

abstract class ListenableWorker(val applicationContext: Context, params: WorkerParameters) {
    val inputData: Data = params.inputData
    /** 0 on the first try, then 1, 2 … after each "retry". */
    val runAttemptCount: Int = params.runAttemptCount
    sealed class Result {
        internal data object Success : Result()
        internal data object Retry : Result()
        internal data object Failure : Result()
        companion object {
            fun success(): Result = Success
            fun retry(): Result = Retry
            fun failure(): Result = Failure
        }
    }
}

abstract class CoroutineWorker(c: Context, p: WorkerParameters) : ListenableWorker(c, p) { abstract suspend fun doWork(): Result }

class Data internal constructor(internal val m: Map<String, String>) {
    fun getString(k: String): String? = m[k]
    class Builder { private val m = LinkedHashMap<String, String>(); fun putString(k: String, v: String?) = apply { if (v != null) m[k] = v }; fun build() = Data(m) }
}

enum class NetworkType { NOT_REQUIRED, CONNECTED, UNMETERED }
class Constraints internal constructor(internal val net: NetworkType) {
    class Builder { private var n = NetworkType.NOT_REQUIRED; fun setRequiredNetworkType(t: NetworkType) = apply { n = t }; fun build() = Constraints(n) }
}
enum class ExistingPeriodicWorkPolicy { KEEP, UPDATE, REPLACE, CANCEL_AND_REENQUEUE }
enum class ExistingWorkPolicy { KEEP, REPLACE }

class WorkSpec(val worker: Class<out CoroutineWorker>, val everyMs: Long, val net: NetworkType, val input: Data)
class PeriodicWorkRequest internal constructor(internal val spec: WorkSpec)
class OneTimeWorkRequest internal constructor(internal val spec: WorkSpec)

class PeriodicWorkRequestBuilderScope(private val w: Class<out CoroutineWorker>, private val every: Long) {
    private var net = NetworkType.NOT_REQUIRED; private var input = Data(emptyMap())
    fun setConstraints(c: Constraints) = apply { net = c.net }
    fun setInputData(d: Data) = apply { input = d }
    fun build() = PeriodicWorkRequest(WorkSpec(w, every, net, input))
}
class OneTimeWorkRequestBuilderScope(private val w: Class<out CoroutineWorker>) {
    private var net = NetworkType.NOT_REQUIRED; private var input = Data(emptyMap())
    fun setConstraints(c: Constraints) = apply { net = c.net }
    fun setInputData(d: Data) = apply { input = d }
    fun build() = OneTimeWorkRequest(WorkSpec(w, 0, net, input))
}

inline fun <reified W : CoroutineWorker> PeriodicWorkRequestBuilder(every: Long, unit: TimeUnit) = PeriodicWorkRequestBuilderScope(W::class.java, unit.toMillis(every))
inline fun <reified W : CoroutineWorker> OneTimeWorkRequestBuilder() = OneTimeWorkRequestBuilderScope(W::class.java)

class WorkManager private constructor() {
    fun enqueueUniquePeriodicWork(name: String, p: ExistingPeriodicWorkPolicy, r: PeriodicWorkRequest) { WorkTimer.periodic(name, r.spec, keep = p == ExistingPeriodicWorkPolicy.KEEP) }
    fun enqueueUniqueWork(name: String, p: ExistingWorkPolicy, r: OneTimeWorkRequest) { WorkTimer.once(name, r.spec, keep = p == ExistingWorkPolicy.KEEP) }
    fun cancelUniqueWork(name: String) { WorkTimer.cancel(name) }
    companion object { private val one = WorkManager(); @Suppress("UNUSED_PARAMETER") fun getInstance(c: Context): WorkManager = one }
}
