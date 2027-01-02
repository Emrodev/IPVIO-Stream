package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * T-745: recorded answers of running games, cut down to state, period, clock, status texts, scores and ids
 * (`resources/espn/live`, each file names its source and time). The rules of "Exciting now" are tested with them later.
 */
class SportLiveAnswersTest {
    private val files: List<File> =
        File(javaClass.getResource("/espn/live")!!.toURI()).listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }

    private fun league(source: JSONObject): SportData.League {
        val path = source.getString("url").substringAfter("/sports/").substringBefore("/scoreboard")
        return SportData.LEAGUES.first { it.path == path }
    }

    private fun objects(a: JSONArray) = (0 until a.length()).map { a.getJSONObject(it) }

    @Test fun `every recording names its source and is read by the parser of the app`() {
        assertTrue(files.isNotEmpty())
        for (f in files) {
            val json = JSONObject(f.readText())
            val source = json.getJSONObject("_source")
            assertTrue(f.name, source.getString("url").startsWith("https://site.api.espn.com/"))
            assertTrue(f.name, source.getString("recordedAt").endsWith("Z"))
            val events = objects(json.getJSONArray("events"))
            val games = SportData.parse(f.readText(), league(source)).associateBy { it.id }
            assertEquals(f.name, events.size, games.size)
            for (e in events) {
                val game = games.getValue(e.getString("id"))
                val status = e.getJSONObject("status")
                assertEquals(f.name, status.getInt("period"), game.period)
                assertEquals(f.name, status.optString("displayClock"), game.clock)
                assertEquals(f.name, status.getJSONObject("type").getString("name"), game.statusName)
                assertEquals(f.name, status.getJSONObject("type").getString("shortDetail"), game.detail)
            }
        }
    }

    @Test fun `every named situation belongs to a game that has started, with both scores`() {
        for (f in files) {
            val source = JSONObject(f.readText()).getJSONObject("_source")
            val games = SportData.parse(f.readText(), league(source)).associateBy { it.id }
            val situations = source.getJSONObject("situations")
            for (name in situations.keys()) {
                val ids = situations.getJSONArray(name)
                for (i in 0 until ids.length()) {
                    val game = games.getValue(ids.getString(i))
                    assertTrue("${f.name} $name", game.state != 0)
                    assertTrue("${f.name} $name", game.home.score != null && game.away.score != null)
                }
            }
        }
    }

    @Test fun `recordings hold no names`() {
        for (f in files) {
            val text = f.readText()
            for (key in listOf("displayName", "shortName", "fullName", "athlete", "abbreviation")) {
                assertTrue("${f.name} $key", "\"$key\"" !in text)
            }
        }
    }
}
