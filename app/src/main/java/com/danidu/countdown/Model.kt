package com.danidu.countdown

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CountdownItem(val id: Long, val title: String, val targetMillis: Long)

data class Remaining(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val done: Boolean,
)

fun remainingOf(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): Remaining {
    val diff = targetMillis - nowMillis
    if (diff <= 0) return Remaining(0, 0, 0, 0, true)
    val total = diff / 1000
    return Remaining(
        days = total / 86400,
        hours = (total % 86400) / 3600,
        minutes = (total % 3600) / 60,
        seconds = total % 60,
        done = false,
    )
}

fun formatTarget(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy · HH:mm", Locale.getDefault()))

object Store {
    private const val PREFS = "countdown_prefs"
    private const val KEY_ITEMS = "items"

    private fun prefs(c: Context) =
        c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(c: Context): List<CountdownItem> {
        val raw = prefs(c).getString(KEY_ITEMS, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                CountdownItem(o.getLong("id"), o.getString("title"), o.getLong("t"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(c: Context, items: List<CountdownItem>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("t", it.targetMillis))
        }
        prefs(c).edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    fun add(c: Context, title: String, targetMillis: Long): CountdownItem {
        val item = CountdownItem(System.currentTimeMillis(), title, targetMillis)
        save(c, load(c) + item)
        return item
    }

    fun update(c: Context, id: Long, title: String, targetMillis: Long) {
        save(c, load(c).map { if (it.id == id) it.copy(title = title, targetMillis = targetMillis) else it })
    }

    fun remove(c: Context, id: Long) {
        save(c, load(c).filter { it.id != id })
    }

    // widgetId -> countdown id
    fun setWidget(c: Context, widgetId: Int, itemId: Long) {
        prefs(c).edit().putLong("w_$widgetId", itemId).apply()
    }

    fun getWidget(c: Context, widgetId: Int): Long = prefs(c).getLong("w_$widgetId", -1L)

    fun removeWidget(c: Context, widgetId: Int) {
        prefs(c).edit().remove("w_$widgetId").apply()
    }

    // "Add to home screen" from the app remembers which countdown was chosen,
    // so the widget picker can skip asking again.
    fun setPending(c: Context, itemId: Long) {
        prefs(c).edit()
            .putLong("pending_id", itemId)
            .putLong("pending_at", System.currentTimeMillis())
            .apply()
    }

    fun takePending(c: Context): Long? {
        val p = prefs(c)
        val id = p.getLong("pending_id", -1L)
        val at = p.getLong("pending_at", 0L)
        p.edit().remove("pending_id").remove("pending_at").apply()
        return if (id != -1L && System.currentTimeMillis() - at < 3 * 60_000L) id else null
    }
}
