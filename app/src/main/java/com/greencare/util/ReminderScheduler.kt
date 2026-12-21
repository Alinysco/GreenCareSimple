package com.greencare.util

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.greencare.worker.CareReminderWorker
import java.util.concurrent.TimeUnit

/** Planifie ou annule les rappels d'entretien avec WorkManager. */
object ReminderScheduler {

    fun schedule(
        context: Context,
        scheduleId: Long,
        plantName: String,
        taskTitle: String,
        scheduledDate: Long,
        enabled: Boolean
    ) {
        val delay = scheduledDate - System.currentTimeMillis()
        if (!enabled || delay <= 0L) {
            cancelReminder(context, scheduleId)
            return
        }

        val request = OneTimeWorkRequestBuilder<CareReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    CareReminderWorker.KEY_SCHEDULE_ID to scheduleId,
                    CareReminderWorker.KEY_PLANT_NAME to plantName,
                    CareReminderWorker.KEY_TASK_TITLE to taskTitle
                )
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "care_reminder_$scheduleId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelReminder(context: Context, scheduleId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("care_reminder_$scheduleId")
    }

    /** Déclenche immédiatement un rappel de test (notification + vibration). */
    fun triggerImmediateTestReminder(
        context: Context,
        plantName: String,
        taskTitle: String
    ): Boolean {
        return NotificationHelper.showCareReminderNotification(
            context = context,
            notificationId = 3999,
            title = "Rappel d'entretien • $plantName",
            body = "$taskTitle — N'oubliez pas d'entretenir votre plante."
        )
    }
}
