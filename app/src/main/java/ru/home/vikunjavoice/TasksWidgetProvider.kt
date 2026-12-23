package ru.home.vikunjavoice

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Виджет 2×2: ближайшие задачи из кэша + кнопка быстрой записи. */
class TasksWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        private val DUE_FMT = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale("ru"))

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, TasksWidgetProvider::class.java)
            )
            ids.forEach { id -> updateWidget(context, manager, id) }
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.tasks_widget)
            val cache = TasksCache(context)
            val tasks = cache.load()
                .filter { !it.done }
                .sortedBy { it.dueDate ?: "9999" }
                .take(3)
            views.setTextViewText(
                R.id.widget_title,
                cache.projectTitle().ifBlank { "Задачи" }
            )
            val slots = listOf(R.id.widget_task1, R.id.widget_task2, R.id.widget_task3)
            slots.forEachIndexed { i, slot ->
                val task = tasks.getOrNull(i)
                val text = if (task == null) {
                    if (i == 0 && tasks.isEmpty()) "Пока нет задач" else ""
                } else {
                    val due = task.dueDate?.let { iso ->
                        runCatching {
                            Instant.parse(iso)
                                .atZone(ZoneId.systemDefault())
                                .format(DUE_FMT)
                        }.getOrNull()
                    }
                    "• ${task.title}" + (due?.let { " · $it" } ?: "")
                }
                views.setTextViewText(slot, text)
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            val recordIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("start_listening", true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val recordPending = PendingIntent.getActivity(
                context,
                widgetId + 1000,
                recordIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_record, recordPending)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
