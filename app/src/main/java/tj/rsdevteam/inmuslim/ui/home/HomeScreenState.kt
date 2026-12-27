package tj.rsdevteam.inmuslim.ui.home

import tj.rsdev.uicomponents.Prayer
import tj.rsdev.uicomponents.bottomsheet.error.ErrorBottomSheetConfig
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.feature.fasting.ui.Fasting

data class HomeScreenState(
    val errorBottomSheetConfig: ErrorBottomSheetConfig? = null,
    val showLoading: Boolean = false,
    val timing: Timing? = null,
    val shouldRequestReview: Boolean = false,
    val hero: PrayerHero? = null,
    val statuses: Map<Prayer, PrayerStatus> = emptyMap(),
    val fasting: Fasting? = null,
)
