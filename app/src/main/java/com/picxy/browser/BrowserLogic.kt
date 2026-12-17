package com.picxy.browser

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HistoryEntry(val url: String, val title: String, val ts: Long)
data class BookmarkEntry(val url: String, val title: String)

/**
 * Pure browser logic — URL normalization, history/bookmark capping and JSON codecs.
 * No Android dependencies (unit-testable on JVM).
 */
object BrowserLogic {

    const val HOME_URL = "https://duckduckgo.com"
    const val MAX_HISTORY = 500

    /** Typed text → URL: search phrase when no dot/scheme, otherwise a proper https URL. */
    fun normalizeInput(raw: String): String {
        val t = raw.trim()
        if (t.isEmpty()) return HOME_URL
        if (t.contains(" ") || (!t.contains(".") && !t.contains("://"))) {
            return "$HOME_URL/?q=" + URLEncoder.encode(t, "UTF-8")
        }
        return if (t.contains("://")) t else "https://$t"
    }

    /**
     * New history with the URL moved to the front (dedupe), capped at [maxEntries].
     */
    fun pushHistory(existing: List<HistoryEntry>, entry: HistoryEntry, maxEntries: Int = MAX_HISTORY): List<HistoryEntry> {
        if (entry.url.isBlank()) return existing
        val rest = existing.filterNot { it.url == entry.url }
        return (listOf(entry) + rest).take(maxEntries.coerceAtLeast(1))
    }

    fun serializeHistory(entries: List<HistoryEntry>): String {
        val arr = JSONArray()
        for (e in entries) {
            arr.put(JSONObject().apply {
                put("url", e.url)
                put("title", e.title)
                put("ts", e.ts)
            })
        }
        return arr.toString()
    }

    fun parseHistory(raw: String): List<HistoryEntry> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val url = o.optString("url")
            if (url.isBlank()) null
            else HistoryEntry(url, o.optString("title", url), o.optLong("ts"))
        }
    }.getOrDefault(emptyList())

    /** Add bookmark if absent, remove if present — returns the new list. */
    fun toggleBookmark(existing: List<BookmarkEntry>, entry: BookmarkEntry): List<BookmarkEntry> =
        if (existing.any { it.url == entry.url }) existing.filterNot { it.url == entry.url }
        else existing + entry

    fun isBookmarked(existing: List<BookmarkEntry>, url: String): Boolean = existing.any { it.url == url }

    fun serializeBookmarks(entries: List<BookmarkEntry>): String {
        val arr = JSONArray()
        for (e in entries) {
            arr.put(JSONObject().apply {
                put("url", e.url)
                put("title", e.title)
            })
        }
        return arr.toString()
    }

    fun parseBookmarks(raw: String): List<BookmarkEntry> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val url = o.optString("url")
            if (url.isBlank()) null else BookmarkEntry(url, o.optString("title", url))
        }
    }.getOrDefault(emptyList())

    /** Epoch-ms → "Dec 17, 2026 · 18:30" for history rows. */
    fun formatHistoryTime(ts: Long): String =
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(ts))
}
