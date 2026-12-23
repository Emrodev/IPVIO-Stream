package android.database

open class SQLException(message: String?, cause: Throwable? = null) : RuntimeException(message, cause)
