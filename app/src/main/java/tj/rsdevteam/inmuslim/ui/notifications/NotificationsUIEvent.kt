package tj.rsdevteam.inmuslim.ui.notifications

sealed class NotificationsUIEvent {
    object DidToggleKahfReminder : NotificationsUIEvent()
    object DidDenyKahfReminderPermission : NotificationsUIEvent()
    object DidToggleTasbihReminder : NotificationsUIEvent()
    object DidDenyTasbihReminderPermission : NotificationsUIEvent()
    object DidClickTasbihReminderTime : NotificationsUIEvent()
    object DidDismissTimePicker : NotificationsUIEvent()
    data class DidPickTasbihReminderTime(val minuteOfDay: Int) : NotificationsUIEvent()
    object DidClickSystemSettings : NotificationsUIEvent()
}
