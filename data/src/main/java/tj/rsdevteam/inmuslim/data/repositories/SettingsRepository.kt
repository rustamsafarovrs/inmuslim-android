package tj.rsdevteam.inmuslim.data.repositories

import tj.rsdevteam.inmuslim.data.preferences.Preferences
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository
@Inject constructor(
    private val preferences: Preferences,
) {

    fun isHapticEnabled(): Boolean = preferences.isHapticEnabled()

    fun setHapticEnabled(enabled: Boolean) = preferences.setHapticEnabled(enabled)

    fun isKahfReminderEnabled(): Boolean = preferences.isKahfReminderEnabled

    fun setKahfReminderEnabled(enabled: Boolean) {
        preferences.isKahfReminderEnabled = enabled
    }

    fun isTasbihReminderEnabled(): Boolean = preferences.isTasbihReminderEnabled

    fun setTasbihReminderEnabled(enabled: Boolean) {
        preferences.isTasbihReminderEnabled = enabled
    }

    fun getTasbihReminderMinutes(): Int = preferences.tasbihReminderMinutes

    fun setTasbihReminderMinutes(minuteOfDay: Int) {
        preferences.tasbihReminderMinutes = minuteOfDay
    }
}
