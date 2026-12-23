package ru.home.vikunjavoice

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/** Кнопки в уведомлении напоминания: «Выполнено» и «Отложить». */
class TaskActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val due = intent.getStringExtra(EXTRA_DUE).orEmpty()
        if (taskId <= 0) return

        context.getSystemService(NotificationManager::class.java)?.cancel(taskId.toInt())

        when (intent.action) {
            ACTION_DONE -> {
                val data = Data.Builder().putLong(EXTRA_TASK_ID, taskId).build()
                WorkManager.getInstance(context).enqueue(
                    OneTimeWorkRequestBuilder<TaskActionWorker>().setInputData(data).build()
                )
            }

            ACTION_SNOOZE -> {
                NotifiedStore(context).snooze(taskId, due, System.currentTimeMillis() + 60 * 60 * 1000L)
            }
        }
    }

    companion object {
        const val ACTION_DONE = "ru.home.vikunjavoice.ACTION_DONE"
        const val ACTION_SNOOZE = "ru.home.vikunjavoice.ACTION_SNOOZE"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_DUE = "due"
    }
}
