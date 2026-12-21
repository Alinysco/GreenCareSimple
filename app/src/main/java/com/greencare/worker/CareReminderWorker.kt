package com.greencare.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.greencare.util.NotificationHelper

/**
 * Tâche WorkManager qui affiche la notification d'entretien avec vibration.
 */
class CareReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val scheduleId = inputData.getLong(KEY_SCHEDULE_ID, 3000L)
        val plantName = inputData.getString(KEY_PLANT_NAME) ?: "Ma plante"
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: "Entretien prévu"

        NotificationHelper.showCareReminderNotification(
            context = applicationContext,
            notificationId = scheduleId.toInt(),
            title = "Rappel GreenCare • $plantName",
            body = taskTitle
        )
        return Result.success()
    }

    companion object {
        const val KEY_SCHEDULE_ID = "schedule_id"
        const val KEY_PLANT_NAME = "plant_name"
        const val KEY_TASK_TITLE = "task_title"
    }
}
