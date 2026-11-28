package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneEditLogicTest {
    private val valid = "code=1234&i=2&name=Mein+Server&url=http%3A%2F%2Fserver.tld%2Fplaylist.m3u&mode=1" +
        "&b=http%3A%2F%2Fbackup.tld%3A8080&b="

    @Test
    fun parsesValidSaveRequest() {
        val s = PhoneEditLogic.parseSave(valid)
        assertNotNull(s)
        assertEquals(2, s!!.index)
        assertEquals("Mein Server", s.name)
        assertEquals(1, s.mode)
        assertEquals(1, s.backups.size)
    }

    @Test
    fun emptyBackupFieldsAreIgnored() {
        val s = PhoneEditLogic.parseSave("i=0&name=A&url=http%3A%2F%2Fa.tld%2Fp&mode=0&b=&b=")
        assertNotNull(s)
        assertTrue(s!!.backups.isEmpty())
    }

    @Test
    fun rejectsMissingName() {
        assertNull(PhoneEditLogic.parseSave("i=0&name=&url=http%3A%2F%2Fa.tld%2Fp&mode=0"))
    }

    @Test
    fun rejectsContentModeOutOfRange() {
        assertNull(PhoneEditLogic.parseSave("i=0&name=A&url=http%3A%2F%2Fa.tld%2Fp&mode=3"))
        assertNull(PhoneEditLogic.parseSave("i=0&name=A&url=http%3A%2F%2Fa.tld%2Fp&mode=-1"))
    }

    @Test
    fun rejectsAddressWithoutHttp() {
        assertNull(PhoneEditLogic.parseSave("i=0&name=A&url=ftp%3A%2F%2Fa.tld%2Fp&mode=0"))
        assertNull(PhoneEditLogic.parseSave("i=0&name=A&url=&mode=0"))
    }

    @Test
    fun rejectsInvalidBackupServer() {
        assertNull(PhoneEditLogic.parseSave("i=0&name=A&url=http%3A%2F%2Fa.tld%2Fp&mode=0&b=not+a+server"))
    }

    @Test
    fun rejectsMissingIndex() {
        assertNull(PhoneEditLogic.parseSave("name=A&url=http%3A%2F%2Fa.tld%2Fp&mode=0"))
    }

    @Test
    fun readsCodeField() {
        assertEquals("1234", PhoneEditLogic.field(valid, "code"))
        assertEquals("", PhoneEditLogic.field("i=0", "code"))
    }

    @Test
    fun editPageEscapesNamesAndKeepsCode() {
        val row = PhoneEditLogic.Row(0, "<b>x</b>", "http://a.tld/p", 0, emptyList(), false)
        val html = PhoneEditLogic.editPage(listOf(row), "4321", listOf("All", "Live only", "Movies only"))
        assertFalse(html.contains("<b>x</b>"))
        assertTrue(html.contains("&lt;b&gt;x&lt;/b&gt;"))
        assertTrue(html.contains("name=\"code\" value=\"4321\""))
    }

    @Test
    fun backupFieldsOnlyForXtreamPlaylists() {
        val m3u = PhoneEditLogic.Row(0, "A", "http://a.tld/p", 0, emptyList(), false)
        assertFalse(PhoneEditLogic.editPage(listOf(m3u), "1", listOf("a", "b", "c")).contains("Backup servers"))
        val xt = m3u.copy(xtream = true)
        assertTrue(PhoneEditLogic.editPage(listOf(xt), "1", listOf("a", "b", "c")).contains("Backup servers"))
    }
}
