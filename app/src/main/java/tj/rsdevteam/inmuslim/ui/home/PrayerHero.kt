package tj.rsdevteam.inmuslim.ui.home

import tj.rsdev.uicomponents.Prayer

enum class PrayerStatus { PAST, NOW, NEXT, FUTURE }

data class PrayerHero(
    val prayer: Prayer,
    val isActive: Boolean,
    val startInMinutes: Int,
    val endInMinutes: Int,
    val secondsLeft: Int,
    val progress: Float,
)
