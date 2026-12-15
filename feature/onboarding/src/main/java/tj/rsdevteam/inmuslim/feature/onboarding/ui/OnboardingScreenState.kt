package tj.rsdevteam.inmuslim.feature.onboarding.ui

import tj.rsdevteam.inmuslim.core.BaseState
import tj.rsdevteam.inmuslim.data.Const
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing

enum class OnboardingStep { WELCOME, CITY, SETUP, READY }

data class OnboardingScreenState(
    val base: BaseState = BaseState(),
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val regions: List<Region> = emptyList(),
    val query: String = "",
    val selectedRegionId: Long? = null,
    val isHapticEnabled: Boolean = true,
    val isKahfReminderEnabled: Boolean = true,
    val isTasbihReminderEnabled: Boolean = false,
    val tasbihReminderMinutes: Int = Const.DEFAULT_TASBIH_REMINDER_MINUTES,
    val isTimePickerShown: Boolean = false,
    val timing: Timing? = null,
) {

    val visibleRegions: List<Region>
        get() = query.trim().let { q -> if (q.isEmpty()) regions else regions.filter { it.name.contains(q, true) } }

    val selectedRegion: Region?
        get() = regions.firstOrNull { it.id == selectedRegionId }

    val canContinue: Boolean
        get() = step != OnboardingStep.CITY || selectedRegion != null
}
