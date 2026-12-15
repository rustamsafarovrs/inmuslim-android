package tj.rsdevteam.inmuslim.feature.tasbih.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.feature.tasbih.TasbihConst.REMINDER_WORK_NAME
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class WorkManagerReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : TasbihReminderScheduler {

    override fun schedule(minuteOfDay: Int) = enqueue(minuteOfDay, ExistingWorkPolicy.REPLACE)

    override fun scheduleIfMissing(minuteOfDay: Int) = enqueue(minuteOfDay, ExistingWorkPolicy.KEEP)

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK_NAME)
    }

    private fun enqueue(minuteOfDay: Int, policy: ExistingWorkPolicy) {
        val delay = millisUntilNext(minuteOfDay, System.currentTimeMillis())
        val request = OneTimeWorkRequestBuilder<TasbihReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(REMINDER_WORK_NAME, policy, request)
    }
}
