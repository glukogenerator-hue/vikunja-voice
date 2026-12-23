package ru.home.vikunjavoice

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/** Отмечает задачу выполненной по кнопке из уведомления. */
class TaskActionWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong("task_id", -1L)
        if (taskId <= 0) return Result.success()
        val prefs = Prefs(applicationContext)
        return try {
            VikunjaApi(prefs.serverUrl, prefs.token).setDone(taskId, true)
            Result.success()
        } catch (e: ApiException) {
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}
