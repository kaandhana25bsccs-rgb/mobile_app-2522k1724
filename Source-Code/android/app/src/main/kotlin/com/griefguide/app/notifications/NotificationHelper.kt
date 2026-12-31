package com.griefguide.app.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.griefguide.app.data.local.ImportantDateEntity
import com.griefguide.app.utils.DateTimeUtils
import java.util.concurrent.TimeUnit

class NotificationHelper(private val context: Context) {

    private val workManager: WorkManager by lazy {
        WorkManager.getInstance(context.applicationContext)
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleReminder(date: ImportantDateEntity): Boolean {
        if (!date.reminderEnabled || !hasNotificationPermission()) {
            return false
        }

        val daysRemaining = DateTimeUtils.daysUntilNextOccurrence(
            dateMillis = date.dateMillis,
            repeatAnnually = date.repeatAnnually
        )
        if (daysRemaining < 0) {
            return false
        }

        val delayMillis = TimeUnit.DAYS.toMillis(daysRemaining)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_DATE_ID to date.id,
                    ReminderWorker.KEY_TITLE to date.title,
                    ReminderWorker.KEY_REPEAT_ANNUALLY to date.repeatAnnually
                )
            )
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(date.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
        return true
    }

    fun cancelReminder(dateId: Long) {
        if (dateId > 0L) {
            workManager.cancelUniqueWork(uniqueWorkName(dateId))
        }
    }

    private fun uniqueWorkName(dateId: Long): String = "important_date_reminder_$dateId"
}
