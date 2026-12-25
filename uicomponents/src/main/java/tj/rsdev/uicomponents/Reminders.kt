package tj.rsdev.uicomponents

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.core.Const.MINUTES_IN_HOUR
import tj.rsdevteam.inmuslim.core.router.theme.Medium12
import tj.rsdevteam.inmuslim.core.utils.areNotificationsEnabled
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.core.utils.openNotificationSettings
import tj.rsdevteam.inmuslim.res.R

@Composable
fun notificationToggle(
    isOn: Boolean,
    snackbarHostState: SnackbarHostState,
    didToggle: () -> Unit,
    didDeny: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.common_description_notifications_blocked)
    val actionLabel = stringResource(R.string.common_action_open_settings)
    val showBlocked: () -> Unit = {
        didDeny()
        scope.launch {
            val result = snackbarHostState.showSnackbar(message, actionLabel, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) context.openNotificationSettings()
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) didToggle() else showBlocked()
    }
    return {
        when {
            isOn || context.areNotificationsEnabled() -> didToggle()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> showBlocked()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimePicker(
    minuteOfDay: Int,
    didPick: (Int) -> Unit,
    didDismiss: () -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = minuteOfDay / MINUTES_IN_HOUR,
        initialMinute = minuteOfDay % MINUTES_IN_HOUR,
        is24Hour = LocalContext.current.is24HourFormat(),
    )
    TimePickerDialog(
        onDismissRequest = didDismiss,
        title = { Text(text = stringResource(R.string.tasbih_title_reminder_time), style = Medium12) },
        confirmButton = {
            TextButton(title = stringResource(R.string.common_action_ok)) {
                didPick(pickerState.hour * MINUTES_IN_HOUR + pickerState.minute)
            }
        },
        dismissButton = {
            TextButton(title = stringResource(R.string.common_action_cancel), clicked = didDismiss)
        },
    ) {
        TimePicker(state = pickerState)
    }
}
