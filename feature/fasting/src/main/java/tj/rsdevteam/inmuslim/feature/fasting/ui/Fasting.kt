package tj.rsdevteam.inmuslim.feature.fasting.ui

import androidx.compose.runtime.Immutable
import tj.rsdevteam.inmuslim.data.models.FastingTimes

enum class FastingPhase { BEFORE_FAST, FASTING, OVER }

@Immutable
data class Fasting(
    val today: FastingDay?,
    val tomorrow: FastingTimes?,
    val todayDate: String,
    val tomorrowDate: String,
) {
    val isOver get() = today?.phase == FastingPhase.OVER
    val isTomorrowLarge get() = isOver && tomorrow != null
}

@Immutable
data class FastingDay(
    val times: FastingTimes,
    val phase: FastingPhase,
    val progress: Float,
)
