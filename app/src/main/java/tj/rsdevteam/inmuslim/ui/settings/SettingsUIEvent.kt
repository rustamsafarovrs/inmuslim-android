package tj.rsdevteam.inmuslim.ui.settings

sealed class SettingsUIEvent {
    object DidClickRegion : SettingsUIEvent()
    object DidClickLanguage : SettingsUIEvent()
    object DidClickNotifications : SettingsUIEvent()
    object DidToggleHaptic : SettingsUIEvent()
}
