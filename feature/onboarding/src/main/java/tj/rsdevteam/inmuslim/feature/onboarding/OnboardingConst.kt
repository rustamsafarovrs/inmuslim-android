package tj.rsdevteam.inmuslim.feature.onboarding

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tj.rsdev.uicomponents.Prayer

internal object OnboardingConst {

    const val ENTER_MILLIS = 280
    const val ENTER_DELAY_MILLIS = 70
    const val EXIT_MILLIS = 90
    val EmphasizedDecelerate = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StepOffset = 20.dp

    const val PATTERN_ALPHA = 0.2f
    const val PATTERN_DEPTH = 0.7f
    const val FRAME_ALPHA = 0.28f
    const val TIME_PLACEHOLDER = "--:--"

    val ReadyPrayers = listOf(Prayer.FAJR, Prayer.ZUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)

    val RowPadding = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
}
