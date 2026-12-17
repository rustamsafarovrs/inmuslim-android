package tj.rsdevteam.inmuslim.ui.notifications

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Const.MINUTES_IN_HOUR
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel
@Inject constructor(
    private val analytics: AnalyticsTracker,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: TasbihReminderScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(
        NotificationsScreenState(
            isKahfReminderEnabled = settingsRepository.isKahfReminderEnabled(),
            isTasbihReminderEnabled = settingsRepository.isTasbihReminderEnabled(),
            tasbihReminderMinutes = settingsRepository.getTasbihReminderMinutes(),
        ),
    )
    val state = _state.asStateFlow()

    fun handleEvent(event: NotificationsUIEvent) {
        when (event) {
            is NotificationsUIEvent.DidToggleKahfReminder -> toggleKahfReminder()
            is NotificationsUIEvent.DidDenyKahfReminderPermission ->
                analytics.log(AnalyticsEvent.KahfReminderPermissionDenied)
            is NotificationsUIEvent.DidToggleTasbihReminder -> toggleTasbihReminder()
            is NotificationsUIEvent.DidDenyTasbihReminderPermission ->
                analytics.log(AnalyticsEvent.TasbihReminderPermissionDenied)
            is NotificationsUIEvent.DidClickTasbihReminderTime -> _state.update { it.copy(isTimePickerShown = true) }
            is NotificationsUIEvent.DidDismissTimePicker -> _state.update { it.copy(isTimePickerShown = false) }
            is NotificationsUIEvent.DidPickTasbihReminderTime -> setTasbihReminderTime(event.minuteOfDay)
            is NotificationsUIEvent.DidClickSystemSettings -> analytics.log(AnalyticsEvent.NotificationSettingsOpened)
        }
    }

    private fun toggleKahfReminder() {
        val enabled = !state.value.isKahfReminderEnabled
        settingsRepository.setKahfReminderEnabled(enabled)
        _state.update { it.copy(isKahfReminderEnabled = enabled) }
        analytics.log(AnalyticsEvent.KahfReminderToggled(enabled))
    }

    private fun toggleTasbihReminder() {
        val enabled = !state.value.isTasbihReminderEnabled
        settingsRepository.setTasbihReminderEnabled(enabled)
        if (enabled) reminderScheduler.schedule(state.value.tasbihReminderMinutes) else reminderScheduler.cancel()
        _state.update { it.copy(isTasbihReminderEnabled = enabled) }
        analytics.log(AnalyticsEvent.TasbihReminderToggled(enabled))
    }

    private fun setTasbihReminderTime(minuteOfDay: Int) {
        settingsRepository.setTasbihReminderMinutes(minuteOfDay)
        if (state.value.isTasbihReminderEnabled) reminderScheduler.schedule(minuteOfDay)
        _state.update { it.copy(tasbihReminderMinutes = minuteOfDay, isTimePickerShown = false) }
        analytics.log(
            AnalyticsEvent.TasbihReminderTimeChanged(
                hour = minuteOfDay / MINUTES_IN_HOUR,
                minute = minuteOfDay % MINUTES_IN_HOUR,
            ),
        )
    }
}
