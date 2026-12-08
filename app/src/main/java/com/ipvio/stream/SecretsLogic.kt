package com.ipvio.stream

/**
 * #112: decides what [Secrets] does with its Keystore key (pure, no Android).
 *
 * A key is only created when the alias does not exist at all. If the alias exists but the key cannot be read right now
 * (seen on some boxes after a restart), a new key under the same alias would replace the old one for good, and every
 * saved login would become unreadable even when the old key works again later.
 */
object SecretsLogic {
    enum class KeyAction { USE, GENERATE, UNAVAILABLE }

    fun keyAction(keyReadable: Boolean, aliasExists: Boolean): KeyAction = when {
        keyReadable -> KeyAction.USE
        aliasExists -> KeyAction.UNAVAILABLE
        else -> KeyAction.GENERATE
    }

    /**
     * T-156 step 1: one diagnostics line that tells the three failure cases apart (alias lost, key not readable now, key
     * readable but the value does not fit). Only yes/no values and the exception class name; no key material, no text of
     * the value. [aliasExists] and [keyReadable] are null while unknown (the key was not looked at yet).
     */
    fun stateLine(aliasExists: Boolean?, keyReadable: Boolean?, keyError: String?, decryptError: String?): String {
        fun yn(b: Boolean?) = when (b) { true -> "yes"; false -> "no"; null -> "unknown" }
        val sb = StringBuilder("Key store: alias ").append(yn(aliasExists)).append(", key readable ").append(yn(keyReadable))
        if (!keyError.isNullOrBlank()) sb.append(", key error ").append(clean(keyError))
        if (!decryptError.isNullOrBlank()) sb.append(", decrypt error ").append(clean(decryptError))
        return sb.toString()
    }

    private fun clean(name: String): String = name.filter { it.isLetterOrDigit() || it == '_' || it == '.' }.take(60)
}
