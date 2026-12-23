package ru.home.vikunjavoice

import android.content.Context

/** Помнит, о каких задачах уже уведомляли (ключ — id + срок), и умеет «отложить» на время. */
class NotifiedStore(context: Context) {
    private val sp = context.getSharedPreferences("vikunja_notified", Context.MODE_PRIVATE)

    fun isNotified(taskId: Long, due: String): Boolean =
        sp.getStringSet("keys", emptySet()).orEmpty().contains(key(taskId, due))

    fun mark(taskId: Long, due: String) {
        val keys = sp.getStringSet("keys", emptySet()).orEmpty().toMutableSet()
        keys.add(key(taskId, due))
        // держим только последние 300 записей
        val trimmed = keys.toList().takeLast(300).toSet()
        sp.edit().putStringSet("keys", trimmed).apply()
    }

    /** До какого момента (epoch ms) задача отложена. 0 — не отложена. */
    fun snoozeUntil(taskId: Long, due: String): Long =
        sp.getLong("snooze_" + key(taskId, due), 0L)

    /** Отложить: убрать из уведомлённых и не беспокоить до [until]. */
    fun snooze(taskId: Long, due: String, until: Long) {
        val keys = sp.getStringSet("keys", emptySet()).orEmpty().toMutableSet()
        keys.remove(key(taskId, due))
        sp.edit()
            .putStringSet("keys", keys)
            .putLong("snooze_" + key(taskId, due), until)
            .apply()
    }

    fun clearSnooze(taskId: Long, due: String) {
        sp.edit().remove("snooze_" + key(taskId, due)).apply()
    }

    private fun key(taskId: Long, due: String) = "$taskId@$due"
}
