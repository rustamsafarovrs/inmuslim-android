package tj.rsdevteam.inmuslim.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun rememberIs24HourFormat(): Boolean {
    val context = LocalContext.current
    var is24Hour by remember { mutableStateOf(context.is24HourFormat()) }
    // Changing the setting neither recreates the activity nor recomposes anything
    LifecycleResumeEffect(Unit) {
        is24Hour = context.is24HourFormat()
        onPauseOrDispose {}
    }
    return is24Hour
}
