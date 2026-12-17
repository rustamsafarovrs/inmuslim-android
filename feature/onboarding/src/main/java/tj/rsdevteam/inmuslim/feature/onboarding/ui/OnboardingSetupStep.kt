package tj.rsdevteam.inmuslim.feature.onboarding.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import tj.rsdev.uicomponents.ReminderTimePicker
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.RowPadding
import tj.rsdevteam.inmuslim.res.R

@Composable
internal fun SetupStep(
    state: OnboardingScreenState,
    handleEvent: (OnboardingUIEvent) -> Unit,
    didToggleKahfReminder: () -> Unit,
    didToggleTasbihReminder: () -> Unit,
) {
    val is24Hour = LocalContext.current.is24HourFormat()
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        StepHeader(
            titleResId = R.string.base_title_quick_setup,
            descriptionResId = R.string.base_description_quick_setup,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        )
        SectionLabel(
            textResId = R.string.tasbih_title_tasbih,
            modifier = Modifier.padding(start = 32.dp, top = 4.dp, end = 32.dp, bottom = 10.dp),
        )
        SwitchRow(
            iconResId = if (state.isHapticEnabled) {
                R.drawable.outline_mobile_vibrate_24
            } else {
                R.drawable.outline_mobile_vibrate_off_24
            },
            titleResId = R.string.tasbih_title_haptic,
            descriptionResId = R.string.tasbih_description_haptic,
            checked = state.isHapticEnabled,
            onToggle = { handleEvent(OnboardingUIEvent.DidToggleHaptic) },
            modifier = RowPadding,
        )
        SectionLabel(
            textResId = R.string.base_title_reminders,
            modifier = Modifier.padding(start = 32.dp, top = 12.dp, end = 32.dp, bottom = 10.dp),
        )
        RemindersSetup(state, is24Hour, handleEvent, didToggleKahfReminder, didToggleTasbihReminder)
    }
    if (state.isTimePickerShown) {
        ReminderTimePicker(
            minuteOfDay = state.tasbihReminderMinutes,
            is24Hour = is24Hour,
            didPick = { handleEvent(OnboardingUIEvent.DidPickTasbihReminderTime(it)) },
            didDismiss = { handleEvent(OnboardingUIEvent.DidDismissTimePicker) },
        )
    }
}

@Composable
private fun RemindersSetup(
    state: OnboardingScreenState,
    is24Hour: Boolean,
    handleEvent: (OnboardingUIEvent) -> Unit,
    didToggleKahfReminder: () -> Unit,
    didToggleTasbihReminder: () -> Unit,
) {
    SwitchRow(
        iconResId = R.drawable.ic_book_24,
        titleResId = R.string.base_title_kahf_reminder,
        descriptionResId = R.string.base_description_kahf_reminder,
        checked = state.isKahfReminderEnabled,
        onToggle = didToggleKahfReminder,
        modifier = RowPadding,
    )
    SwitchRow(
        iconResId = R.drawable.ic_tasbih_24,
        titleResId = R.string.tasbih_title_reminder,
        descriptionResId = R.string.tasbih_description_reminder,
        checked = state.isTasbihReminderEnabled,
        onToggle = didToggleTasbihReminder,
        modifier = RowPadding,
    )
    AnimatedVisibility(visible = state.isTasbihReminderEnabled) {
        TimeRow(
            iconResId = R.drawable.ic_schedule_24,
            titleResId = R.string.tasbih_title_reminder_time,
            time = TimeUtils.formatMinutes(state.tasbihReminderMinutes, is24Hour),
            didClick = { handleEvent(OnboardingUIEvent.DidClickTasbihReminderTime) },
            modifier = RowPadding,
        )
    }
}
