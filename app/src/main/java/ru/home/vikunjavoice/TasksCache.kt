package ru.home.vikunjavoice

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Кэш последних загруженных задач для виджета 2×2. */
class TasksCache(context: Context) {
    private val sp = context.getSharedPreferences("vikunja_tasks_cache", Context.MODE_PRIVATE)

    fun save(projectTitle: String, tasks: List<VikunjaTask>) {
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("done", task.done)
                    .put("due", task.dueDate ?: "")
            )
        }
        sp.edit()
            .putString("project", projectTitle)
            .putString("tasks", array.toString())
            .apply()
    }

    fun load(): List<VikunjaTask> {
        val raw = sp.getString("tasks", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val due = item.optString("due").takeIf { it.isNotBlank() }
                    add(
                        VikunjaTask(
                            id = item.getLong("id"),
                            title = item.optString("title"),
                            done = item.optBoolean("done"),
                            dueDate = due,
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun projectTitle(): String = sp.getString("project", "").orEmpty()
}
