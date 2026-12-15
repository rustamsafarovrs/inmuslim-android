package tj.rsdevteam.inmuslim.ui.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tj.rsdev.uicomponents.ReminderTimePicker
import tj.rsdev.uicomponents.notificationToggle
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.areNotificationsEnabled
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.core.utils.openNotificationSettings
import tj.rsdevteam.inmuslim.res.R
import tj.rsdevteam.inmuslim.ui.settings.SettingDivider
import tj.rsdevteam.inmuslim.ui.settings.SettingItem
import tj.rsdevteam.inmuslim.ui.settings.SettingsSection
import tj.rsdevteam.inmuslim.ui.settings.SettingsTopBar
import tj.rsdevteam.inmuslim.ui.settings.SwitchSettingItem

@Composable
fun NotificationsScreen() {
    val router = LocalRouter.current
    val context = LocalContext.current
    val viewModel: NotificationsViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var areNotificationsEnabled by remember { mutableStateOf(context.areNotificationsEnabled()) }
    LifecycleResumeEffect(Unit) {
        areNotificationsEnabled = context.areNotificationsEnabled()
        onPauseOrDispose {}
    }

    NotificationsScreen(
        state = state,
        areNotificationsEnabled = areNotificationsEnabled,
        snackbarHostState = snackbarHostState,
        handleEvent = viewModel::handleEvent,
        didClickBack = { router.navigateUp() },
        didToggleKahfReminder = notificationToggle(
            isOn = state.isKahfReminderEnabled,
            snackbarHostState = snackbarHostState,
            didToggle = { viewModel.handleEvent(NotificationsUIEvent.DidToggleKahfReminder) },
            didDeny = { viewModel.handleEvent(NotificationsUIEvent.DidDenyKahfReminderPermission) },
        ),
        didToggleTasbihReminder = notificationToggle(
            isOn = state.isTasbihReminderEnabled,
            snackbarHostState = snackbarHostState,
            didToggle = { viewModel.handleEvent(NotificationsUIEvent.DidToggleTasbihReminder) },
            didDeny = { viewModel.handleEvent(NotificationsUIEvent.DidDenyTasbihReminderPermission) },
        ),
        didClickSystemSettings = {
            viewModel.handleEvent(NotificationsUIEvent.DidClickSystemSettings)
            context.openNotificationSettings()
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsScreen(
    state: NotificationsScreenState,
    areNotificationsEnabled: Boolean,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    handleEvent: (NotificationsUIEvent) -> Unit = {},
    didClickBack: () -> Unit = {},
    didToggleKahfReminder: () -> Unit = {},
    didToggleTasbihReminder: () -> Unit = {},
    didClickSystemSettings: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val is24Hour = LocalContext.current.is24HourFormat()

    Scaffold(
        topBar = { SettingsTopBar(R.string.common_title_notifications, scrollBehavior, didClickBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(state = rememberScrollState())
                .fillMaxSize(),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SystemSection(areNotificationsEnabled, didClickSystemSettings)
            KahfSection(state.isKahfReminderEnabled, didToggleKahfReminder)
            TasbihSection(state, is24Hour, handleEvent, didToggleTasbihReminder)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    if (state.isTimePickerShown) {
        ReminderTimePicker(
            minuteOfDay = state.tasbihReminderMinutes,
            is24Hour = is24Hour,
            didPick = { handleEvent(NotificationsUIEvent.DidPickTasbihReminderTime(it)) },
            didDismiss = { handleEvent(NotificationsUIEvent.DidDismissTimePicker) },
        )
    }
}

@Composable
private fun KahfSection(isEnabled: Boolean, didToggle: () -> Unit) {
    SettingsSection(R.string.base_title_friday) {
        SwitchSettingItem(
            iconResId = R.drawable.ic_book_24,
            titleResId = R.string.base_title_kahf_reminder,
            descResId = R.string.base_description_kahf_reminder,
            checked = isEnabled,
            onToggle = didToggle,
        )
    }
}

@Composable
private fun TasbihSection(
    state: NotificationsScreenState,
    is24Hour: Boolean,
    handleEvent: (NotificationsUIEvent) -> Unit,
    didToggleReminder: () -> Unit,
) {
    SettingsSection(R.string.tasbih_title_tasbih) {
        SwitchSettingItem(
            iconResId = R.drawable.ic_tasbih_24,
            titleResId = R.string.tasbih_title_reminder,
            descResId = R.string.tasbih_description_reminder,
            checked = state.isTasbihReminderEnabled,
            onToggle = didToggleReminder,
        )
        AnimatedVisibility(visible = state.isTasbihReminderEnabled) {
            Column {
                SettingDivider()
                SettingItem(
                    didClick = { handleEvent(NotificationsUIEvent.DidClickTasbihReminderTime) },
                    iconResId = R.drawable.ic_schedule_24,
                    title = stringResource(R.string.tasbih_title_reminder_time),
                    desc = "",
                    value = TimeUtils.formatMinutes(state.tasbihReminderMinutes, is24Hour),
                )
            }
        }
    }
}

@Composable
private fun SystemSection(areNotificationsEnabled: Boolean, didClick: () -> Unit) {
    SettingsSection(R.string.common_title_system) {
        SettingItem(
            didClick = didClick,
            iconResId = R.drawable.ic_notifications_24,
            title = stringResource(R.string.common_action_notification_settings),
            desc = stringResource(
                if (areNotificationsEnabled) {
                    R.string.common_description_notification_settings
                } else {
                    R.string.common_description_notifications_off
                },
            ),
            descColor = if (areNotificationsEnabled) Color.Unspecified else MaterialTheme.colorScheme.error,
        )
    }
}

@Preview
@Composable
private fun NotificationsScreenPreview() {
    InmuslimTheme {
        NotificationsScreen(
            state = NotificationsScreenState(
                isKahfReminderEnabled = true,
                isTasbihReminderEnabled = true,
                tasbihReminderMinutes = 21 * 60,
            ),
            areNotificationsEnabled = true,
        )
    }
}

@Preview
@Composable
private fun NotificationsBlockedPreview() {
    InmuslimTheme {
        NotificationsScreen(
            state = NotificationsScreenState(isKahfReminderEnabled = true, isTasbihReminderEnabled = false),
            areNotificationsEnabled = false,
        )
    }
}
