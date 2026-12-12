package com.godelin.browser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedPage(val title: String, val url: String, val savedAt: Long = System.currentTimeMillis())

object BrowserLibrary {
    private const val PREFS = "godelin_browser_library"
    private const val BOOKMARKS = "bookmarks"
    private const val HISTORY = "history"
    private const val CLOSED = "recently_closed"
    private const val GROUPS = "tab_groups"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun read(context: Context, key: String): MutableList<SavedPage> {
        val raw = prefs(context).getString(key, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            MutableList(array.length()) { i ->
                val item = array.getJSONObject(i)
                SavedPage(item.optString("title"), item.optString("url"), item.optLong("savedAt"))
            }
        }.getOrDefault(mutableListOf())
    }

    private fun write(context: Context, key: String, pages: List<SavedPage>) {
        val array = JSONArray()
        pages.forEach { page ->
            array.put(JSONObject().put("title", page.title).put("url", page.url).put("savedAt", page.savedAt))
        }
        prefs(context).edit().putString(key, array.toString()).apply()
    }

    fun bookmarks(context: Context) = read(context, BOOKMARKS)
    fun history(context: Context) = read(context, HISTORY)
    fun recentlyClosed(context: Context) = read(context, CLOSED)

    fun addBookmark(context: Context, page: SavedPage) {
        val pages = read(context, BOOKMARKS)
        if (pages.none { it.url == page.url }) pages.add(0, page)
        write(context, BOOKMARKS, pages)
    }

    fun removeBookmark(context: Context, url: String) {
        write(context, BOOKMARKS, read(context, BOOKMARKS).filterNot { it.url == url })
    }

    fun addHistory(context: Context, page: SavedPage) {
        if (page.url.isBlank()) return
        val pages = read(context, HISTORY)
        pages.removeAll { it.url == page.url }
        pages.add(0, page)
        write(context, HISTORY, pages.take(500))
    }

    fun addRecentlyClosed(context: Context, page: SavedPage) {
        if (page.url.isBlank()) return
        val pages = read(context, CLOSED)
        pages.add(0, page)
        write(context, CLOSED, pages.take(30))
    }

    fun clearHistory(context: Context) = write(context, HISTORY, emptyList())
    fun clearRecentlyClosed(context: Context) = write(context, CLOSED, emptyList())
}
