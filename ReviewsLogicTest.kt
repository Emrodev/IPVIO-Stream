package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewsLogicTest {
    @Test fun parse_readsAuthorRatingDate_andSkipsEmptyOnes() {
        val body = """{"results":[
            {"author":"Ann","created_at":"2024-05-02T10:00:00Z","content":"Great","author_details":{"rating":8.0},"url":"http://r/1"},
            {"author":"Bob","created_at":"2025-01-09T10:00:00Z","content":"   ","author_details":{}},
            {"author":"Cid","created_at":"2026-02-03T10:00:00Z","content":"Newer","author_details":{}}]}"""
        val r = ReviewsLogic.parse(body)
        assertEquals(listOf("Cid", "Ann"), r.map { it.author })   // newest first
        assertEquals(8.0, r[1].rating!!, 0.001)
        assertEquals("2024-05-02", r[1].date)
    }

    @Test fun clean_dropsMarkdownAndHtml() {
        assertEquals("Great movie!\nSee here now.\n\nEnd.",
            ReviewsLogic.clean("**Great** movie!\r\nSee [here](http://x) <b>now</b>.\n\n\n\nEnd."))
    }

    @Test fun short_cutsAtAWordBoundary() {
        val t = "word ".repeat(400)
        val cut = ReviewsLogic.short(t)
        assertTrue(cut.length.toString(), cut.length <= ReviewsLogic.SHORT + 2)
        assertTrue(cut, cut.endsWith(" …"))
        // Short texts are returned unchanged
        val shortText = "A short review."
        assertEquals(shortText, ReviewsLogic.short(shortText))
    }
}
