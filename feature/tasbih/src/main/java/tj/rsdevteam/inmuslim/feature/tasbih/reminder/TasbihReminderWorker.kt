package tj.rsdevteam.inmuslim.feature.tasbih.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository

@HiltWorker
class TasbihReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val settingsRepository: SettingsRepository,
    private val scheduler: TasbihReminderScheduler,
    private val notifier: TasbihReminderNotifier,
    private val analytics: AnalyticsTracker,
) : Worker(context, params) {

    override fun doWork(): Result {
        if (!settingsRepository.isTasbihReminderEnabled()) return Result.success()
        if (runCatching { notifier.show() }.getOrDefault(false)) {
            analytics.log(AnalyticsEvent.TasbihReminderShown)
        }
        // Replacing the unique work also cancels this run, so it has to be the last step
        scheduler.schedule(settingsRepository.getTasbihReminderMinutes())
        return Result.success()
    }
}
