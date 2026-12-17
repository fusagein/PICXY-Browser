package com.picxy.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserLogicTest {

    @Test
    fun normalizeInput_searchVsUrlVsScheme() {
        assertEquals(BrowserLogic.HOME_URL, BrowserLogic.normalizeInput("   "))
        assertTrue(BrowserLogic.normalizeInput("picxy suite").startsWith("${BrowserLogic.HOME_URL}/?q="))
        assertTrue(BrowserLogic.normalizeInput("picxy suite").contains("picxy+suite"))
        assertEquals("https://github.com", BrowserLogic.normalizeInput("github.com"))
        assertEquals("http://example.com", BrowserLogic.normalizeInput("http://example.com"))
    }

    @Test
    fun pushHistory_dedupesMovesToFrontAndCaps() {
        val a = HistoryEntry("https://a", "A", 1)
        val b = HistoryEntry("https://b", "B", 2)
        val c = HistoryEntry("https://c", "C", 3)
        var list = listOf(b, a)
        list = BrowserLogic.pushHistory(list, c)
        assertEquals(listOf(c, b, a), list)
        // same URL again → moves to front, no duplicate
        list = BrowserLogic.pushHistory(list, HistoryEntry("https://a", "A2", 4))
        assertEquals(3, list.size)
        assertEquals("https://a", list.first().url)
        assertEquals("A2", list.first().title)
        // blank url ignored
        assertEquals(list, BrowserLogic.pushHistory(list, HistoryEntry("", "x", 5)))
        // cap
        val many = (1..10).map { HistoryEntry("u$it", "t$it", it.toLong()) }
        val capped = BrowserLogic.pushHistory(many, HistoryEntry("new", "n", 99), maxEntries = 5)
        assertEquals(5, capped.size)
        assertEquals("new", capped.first().url)
    }

    @Test
    fun historyJson_roundTrips() {
        val entries = listOf(
            HistoryEntry("https://a", "A", 100),
            HistoryEntry("https://b", "B", 200)
        )
        val parsed = BrowserLogic.parseHistory(BrowserLogic.serializeHistory(entries))
        assertEquals(entries, parsed)
        assertEquals(emptyList<HistoryEntry>(), BrowserLogic.parseHistory("not json"))
        assertEquals(emptyList<HistoryEntry>(), BrowserLogic.parseHistory(""))
    }

    @Test
    fun bookmarks_toggleAndJsonRoundTrip() {
        var marks = listOf(BookmarkEntry("https://home", "Home"))
        marks = BrowserLogic.toggleBookmark(marks, BookmarkEntry("https://gh", "GitHub"))
        assertTrue(BrowserLogic.isBookmarked(marks, "https://gh"))
        marks = BrowserLogic.toggleBookmark(marks, BookmarkEntry("https://gh", "GitHub"))
        assertFalse(BrowserLogic.isBookmarked(marks, "https://gh"))
        val parsed = BrowserLogic.parseBookmarks(BrowserLogic.serializeBookmarks(marks))
        assertEquals(marks, parsed)
    }

    @Test
    fun formatHistoryTime_hasStablePattern() {
        val s = BrowserLogic.formatHistoryTime(0L)
        assertTrue(Regex("""\w{3} \d{1,2}, \d{4} · \d{2}:\d{2}""").matches(s))
    }
}
