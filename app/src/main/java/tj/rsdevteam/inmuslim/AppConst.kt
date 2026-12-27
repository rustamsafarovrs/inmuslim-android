package tj.rsdevteam.inmuslim

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.unit.dp
import tj.rsdev.uicomponents.Prayer

internal object AppConst {

    const val KAHF_TAG = "kahf"

    const val REVIEW_VISIT_DAYS = 3

    const val MIDNIGHT_RELOAD_DELAY_MILLIS = 60_000L

    /** Update priority set in the Play Developer API from which the update is forced. */
    const val UPDATE_HIGH_PRIORITY = 4

    /** Days the update may stay uninstalled before it is forced. */
    const val UPDATE_IMMEDIATE_STALE_DAYS = 14

    const val UPDATE_IMMEDIATE_NAME = "immediate"
    const val UPDATE_FLEXIBLE_NAME = "flexible"

    const val PATTERN_ALPHA = 0.2f
    const val PATTERN_DEPTH = 0.62f
    const val FRAME_ALPHA_ACTIVE = 0.28f
    const val FRAME_ALPHA_IDLE = 0.6f
    const val PULSE_ALPHA = 0.6f
    const val PULSE_SCALE = 2.8f
    const val PULSE_MILLIS = 1600
    const val TRACK_ALPHA = 0.28f

    val HeroMinHeight = 344.dp
    val FrameInset = 10.dp
    val FrameStroke = 1.5.dp
    val FrameDashOn = 5.dp
    val FrameDashOff = 6.dp
    val OutlineWidth = 1.5.dp

    val PrayerGroups = listOf(
        listOf(Prayer.FAJR),
        listOf(Prayer.ZUHR, Prayer.ASR),
        listOf(Prayer.MAGHRIB, Prayer.ISHA),
    )
    val SunEvents = listOf(Prayer.SUNRISE, Prayer.SUNSET)

    const val SKELETON_ROWS = 5
    const val SHIMMER_MIN_ALPHA = 0.55f
    const val SHIMMER_HALF_MILLIS = 700
    const val SHIMMER_STAGGER_MILLIS = 80

    const val NAV_OPEN_MILLIS = 450
    const val NAV_CLOSE_MILLIS = 400
    const val NAV_DIM_MILLIS = 150
    const val NAV_DIMMED_ALPHA = 0.82f
    val NavShift = 120.dp
    val NavOpenEasing = CubicBezierEasing(0.22f, 0.5f, 0f, 1f)
    val NavCloseEasing = CubicBezierEasing(0.22f, 0.25f, 0f, 1f)
}
