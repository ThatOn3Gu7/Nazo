package quiz.thaton3app.nazo.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object UpdateScheduler {
    private const val UNIQUE_WORK = "nazo_update_check"

    private val networkConstraint = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Applies the complete saved cadence. Periodic work is intentionally
     * inexact: Android may defer it for battery, Doze, or network availability,
     * but WorkManager keeps the selected repeat interval as its target.
     */
    fun apply(context: Context, schedule: UpdateSchedule) {
        val workManager = WorkManager.getInstance(context)
        when (schedule.frequency) {
            UpdateFrequency.EVERY_LAUNCH -> {
                workManager.cancelUniqueWork(UNIQUE_WORK)
                workManager.enqueueUniqueWork(
                    UNIQUE_WORK,
                    ExistingWorkPolicy.KEEP,
                    OneTimeWorkRequestBuilder<UpdateCheckWorker>()
                        .setConstraints(networkConstraint)
                        .build()
                )
            }
            UpdateFrequency.WEEKLY,
            UpdateFrequency.BI_WEEKLY,
            UpdateFrequency.CUSTOM -> {
                val intervalMinutes = requireNotNull(schedule.repeatIntervalMinutes)
                workManager.enqueueUniquePeriodicWork(
                    UNIQUE_WORK,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    PeriodicWorkRequestBuilder<UpdateCheckWorker>(intervalMinutes, TimeUnit.MINUTES)
                        .setConstraints(networkConstraint)
                        .build()
                )
            }
            UpdateFrequency.NEVER -> workManager.cancelUniqueWork(UNIQUE_WORK)
        }
    }
}
