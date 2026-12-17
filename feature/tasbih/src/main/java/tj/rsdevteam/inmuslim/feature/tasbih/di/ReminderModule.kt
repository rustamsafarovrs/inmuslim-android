package tj.rsdevteam.inmuslim.feature.tasbih.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.feature.tasbih.reminder.WorkManagerReminderScheduler

@Module
@InstallIn(SingletonComponent::class)
abstract class ReminderModule {

    @Binds
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): TasbihReminderScheduler
}
