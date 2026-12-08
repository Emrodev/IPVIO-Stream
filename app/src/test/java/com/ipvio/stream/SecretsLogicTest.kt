package com.ipvio.stream

import com.ipvio.stream.SecretsLogic.KeyAction
import org.junit.Assert.assertEquals
import org.junit.Test

/** #112: a Keystore key is never replaced while its alias still exists (pure, no Android). */
class SecretsLogicTest {

    @Test
    fun readableKey_isUsed() {
        assertEquals(KeyAction.USE, SecretsLogic.keyAction(keyReadable = true, aliasExists = true))
    }

    @Test
    fun missingAlias_generatesNewKey() {
        assertEquals(KeyAction.GENERATE, SecretsLogic.keyAction(keyReadable = false, aliasExists = false))
    }

    @Test
    fun existingAliasWithUnreadableKey_isNeverReplaced() {
        assertEquals(KeyAction.UNAVAILABLE, SecretsLogic.keyAction(keyReadable = false, aliasExists = true))
    }

    @Test
    fun stateLine_tellsTheThreeFailureCasesApart() {
        assertEquals("Key store: alias no, key readable no", SecretsLogic.stateLine(false, false, null, null))
        assertEquals("Key store: alias yes, key readable no, key error UnrecoverableKeyException",
            SecretsLogic.stateLine(true, false, "UnrecoverableKeyException", null))
        assertEquals("Key store: alias yes, key readable yes, decrypt error AEADBadTagException",
            SecretsLogic.stateLine(true, true, null, "AEADBadTagException"))
        assertEquals("Key store: alias unknown, key readable unknown", SecretsLogic.stateLine(null, null, null, null))
    }

    @Test
    fun stateLine_keepsOnlyClassNameCharacters() {
        assertEquals("Key store: alias yes, key readable no, key error abc",
            SecretsLogic.stateLine(true, false, "a b=\"c\"!", null))
    }
}
