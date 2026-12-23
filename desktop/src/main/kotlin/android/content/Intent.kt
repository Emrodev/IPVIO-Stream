package android.content

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Parcelable

/** What to open. Values are plain objects in memory; nothing leaves the process except a web address or the restart of the app. */
open class Intent() : Parcelable {
    var action: String? = null
    var data: Uri? = null
    var type: String? = null
    var flags: Int = 0
    var component: Class<*>? = null
    private val map = LinkedHashMap<String, Any?>()

    constructor(action: String) : this() { this.action = action }
    constructor(action: String, uri: Uri?) : this() { this.action = action; data = uri }
    @Suppress("UNUSED_PARAMETER")
    constructor(c: Context, target: Class<*>) : this() { component = target }

    val extras: Bundle? get() = if (map.isEmpty()) null else Bundle(map)

    fun addFlags(f: Int): Intent { flags = flags or f; return this }
    fun setDataAndType(uri: Uri?, type: String?): Intent { data = uri; this.type = type; return this }
    fun setClassName(pkg: String, cls: String): Intent { component = runCatching { Class.forName(cls) }.getOrNull(); return this }

    fun putExtra(k: String, v: Any?): Intent { map[k] = v; return this }
    fun removeExtra(k: String) { map.remove(k) }
    fun hasExtra(k: String): Boolean = map.containsKey(k)
    fun getStringExtra(k: String): String? = map[k] as? String
    fun getIntExtra(k: String, d: Int): Int = map[k] as? Int ?: d
    fun getLongExtra(k: String, d: Long): Long = map[k] as? Long ?: d
    fun getBooleanExtra(k: String, d: Boolean): Boolean = map[k] as? Boolean ?: d
    @Suppress("UNCHECKED_CAST")
    fun <T : Parcelable> getParcelableExtra(k: String): T? = map[k] as T?
    @Suppress("UNCHECKED_CAST")
    fun getStringArrayListExtra(k: String): ArrayList<String>? = map[k] as? ArrayList<String>

    /** Only the app itself and the browser answer intents here. */
    @Suppress("UNUSED_PARAMETER")
    fun resolveActivity(pm: PackageManager): ComponentName? = component?.let { ComponentName(it.name) }

    companion object {
        const val ACTION_VIEW = "android.intent.action.VIEW"
        const val ACTION_SEND = "android.intent.action.SEND"
        const val ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED"
        const val FLAG_ACTIVITY_NEW_TASK = 0x10000000
        const val FLAG_ACTIVITY_CLEAR_TOP = 0x04000000
        const val FLAG_ACTIVITY_CLEAR_TASK = 0x00008000
        const val FLAG_ACTIVITY_SINGLE_TOP = 0x20000000
        const val FLAG_ACTIVITY_NO_USER_ACTION = 0x00040000
        const val FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY = 0x00100000
        const val FLAG_GRANT_READ_URI_PERMISSION = 1

        /** Windows chooses the program itself, so the chooser is the intent. */
        @Suppress("UNUSED_PARAMETER")
        fun createChooser(target: Intent, title: CharSequence?): Intent = target
    }
}
