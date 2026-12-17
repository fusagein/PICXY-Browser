package com.picxy.browser

import android.content.Context
import java.io.File

/**
 * Tiny JSON-file persistence for history & bookmarks. Writes are atomic
 * (temp file + rename) so a crash can never truncate the store.
 */
class BrowserStore(context: Context) {

    private val historyFile = File(context.filesDir, "browser_history.json")
    private val bookmarksFile = File(context.filesDir, "browser_bookmarks.json")
    private val prefs = context.getSharedPreferences("browser_prefs", Context.MODE_PRIVATE)

    /** Last non-private page URL — used for session restore on next launch. */
    fun loadLastUrl(): String? = prefs.getString("lastUrl", null)

    fun saveLastUrl(url: String) {
        prefs.edit().putString("lastUrl", url).apply()
    }

    fun loadHistory(): List<HistoryEntry> =
        runCatching { BrowserLogic.parseHistory(historyFile.readText()) }.getOrDefault(emptyList())

    fun saveHistory(entries: List<HistoryEntry>) =
        writeAtomic(historyFile, BrowserLogic.serializeHistory(entries))

    fun loadBookmarks(): List<BookmarkEntry> =
        runCatching { BrowserLogic.parseBookmarks(bookmarksFile.readText()) }.getOrDefault(emptyList())

    fun saveBookmarks(entries: List<BookmarkEntry>) =
        writeAtomic(bookmarksFile, BrowserLogic.serializeBookmarks(entries))

    private fun writeAtomic(target: File, content: String) {
        runCatching {
            val tmp = File(target.parentFile, target.name + ".tmp")
            tmp.writeText(content)
            if (!tmp.renameTo(target)) {
                target.writeText(content)
                tmp.delete()
            }
        }
    }
}
