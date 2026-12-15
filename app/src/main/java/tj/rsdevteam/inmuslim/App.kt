package tj.rsdevteam.inmuslim

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository
import tj.rsdevteam.inmuslim.utils.DefaultLocaleInitializer
import javax.inject.Inject

/**
 * Created by Rustam Safarov on 8/14/23.
 * github.com/rustamsafarovrs
 */

@HiltAndroidApp
class App : Application(), Configuration.Provider {

    @Inject
    lateinit var defaultLocaleInitializer: DefaultLocaleInitializer

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var tasbihReminderScheduler: TasbihReminderScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        defaultLocaleInitializer.applyOnFirstLaunch()
        if (settingsRepository.isTasbihReminderEnabled()) {
            tasbihReminderScheduler.scheduleIfMissing(settingsRepository.getTasbihReminderMinutes())
        }
    }
}
