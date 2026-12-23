package ru.home.vikunjavoice

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters

/** Отправляет отложенные задачи, когда появилась сеть. */
class PendingUploadWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = Prefs(applicationContext)
        if (prefs.serverUrl.isBlank() || prefs.token.isBlank()) return Result.success()
        val queue = PendingQueue(applicationContext)
        val items = queue.all()
        if (items.isEmpty()) return Result.success()

        val api = VikunjaApi(prefs.serverUrl, prefs.token)
        val remaining = mutableListOf<PendingTask>()
        var networkError = false
        for (task in items) {
            try {
                api.createTask(task.projectId, task.title, task.dueIso)
            } catch (e: ApiException) {
                // Сервер ответил, но отклонил — повторять бессмысленно, теряем только запись.
            } catch (e: Exception) {
                remaining.add(task)
                networkError = true
            }
        }
        queue.save(remaining)
        return when {
            remaining.isEmpty() -> Result.success()
            networkError && runAttemptCount < 5 -> Result.retry()
            else -> Result.success()
        }
    }

    companion object {
        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<PendingUploadWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("pending-upload", ExistingWorkPolicy.REPLACE, request)
        }
    }
}
