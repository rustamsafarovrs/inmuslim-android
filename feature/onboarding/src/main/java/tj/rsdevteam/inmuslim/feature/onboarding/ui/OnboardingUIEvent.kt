package tj.rsdevteam.inmuslim.feature.onboarding.ui

import tj.rsdevteam.inmuslim.core.utils.AppLanguage
import tj.rsdevteam.inmuslim.data.models.Region

sealed class OnboardingUIEvent {
    data class DidSelectLanguage(val language: AppLanguage) : OnboardingUIEvent()
    data class DidChangeQuery(val query: String) : OnboardingUIEvent()
    data class DidSelectRegion(val region: Region) : OnboardingUIEvent()
    object DidClickRetry : OnboardingUIEvent()
    object DidToggleHaptic : OnboardingUIEvent()
    object DidToggleKahfReminder : OnboardingUIEvent()
    object DidDenyKahfReminderPermission : OnboardingUIEvent()
    object DidToggleTasbihReminder : OnboardingUIEvent()
    object DidDenyTasbihReminderPermission : OnboardingUIEvent()
    object DidClickTasbihReminderTime : OnboardingUIEvent()
    object DidDismissTimePicker : OnboardingUIEvent()
    data class DidPickTasbihReminderTime(val minuteOfDay: Int) : OnboardingUIEvent()
    object DidClickBack : OnboardingUIEvent()
    object DidClickContinue : OnboardingUIEvent()
    object DidClickStart : OnboardingUIEvent()
}
