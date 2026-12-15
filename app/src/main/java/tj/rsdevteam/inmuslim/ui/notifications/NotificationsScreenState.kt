package tj.rsdevteam.inmuslim.ui.notifications

import tj.rsdevteam.inmuslim.data.Const

data class NotificationsScreenState(
    val isKahfReminderEnabled: Boolean = true,
    val isTasbihReminderEnabled: Boolean = false,
    val tasbihReminderMinutes: Int = Const.DEFAULT_TASBIH_REMINDER_MINUTES,
    val isTimePickerShown: Boolean = false,
)
