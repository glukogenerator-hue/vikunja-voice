package ru.home.vikunjavoice

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Задача, которую не удалось отправить из-за отсутствия сети. */
data class PendingTask(
    val projectId: Long,
    val title: String,
    val dueIso: String?,
)

/** Локальная очередь отложенных задач (SharedPreferences + JSON). */
class PendingQueue(context: Context) {
    private val sp = context.getSharedPreferences("vikunja_pending", Context.MODE_PRIVATE)

    fun all(): List<PendingTask> {
        val raw = sp.getString("items", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        PendingTask(
                            projectId = item.getLong("project_id"),
                            title = item.getString("title"),
                            dueIso = item.optString("due").takeIf { it.isNotBlank() && it != "null" },
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(items: List<PendingTask>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("project_id", item.projectId)
                    .put("title", item.title)
                    .put("due", item.dueIso ?: "")
            )
        }
        sp.edit().putString("items", array.toString()).apply()
    }

    fun add(task: PendingTask) {
        save(all() + task)
    }

    fun clear() {
        sp.edit().remove("items").apply()
    }
}
