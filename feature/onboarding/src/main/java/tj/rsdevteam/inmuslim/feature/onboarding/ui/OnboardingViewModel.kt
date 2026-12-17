package tj.rsdevteam.inmuslim.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsProperty
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository
import tj.rsdevteam.inmuslim.data.repositories.TimingRepository
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel
@Inject constructor(
    private val analytics: AnalyticsTracker,
    private val regionRepository: RegionRepository,
    private val timingRepository: TimingRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: TasbihReminderScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingScreenState())
    val state = _state.asStateFlow()

    private var timingJob: Job? = null
    private var timingRegionId: Long? = null

    init {
        logStep(state.value.step)
        getRegions()
    }

    fun handleEvent(event: OnboardingUIEvent) {
        when (event) {
            is OnboardingUIEvent.DidSelectLanguage ->
                analytics.log(AnalyticsEvent.LanguageSelected(event.language.code))
            is OnboardingUIEvent.DidChangeQuery -> _state.update { it.copy(query = event.query) }
            is OnboardingUIEvent.DidSelectRegion -> selectRegion(event.region)
            is OnboardingUIEvent.DidClickRetry -> getRegions()
            is OnboardingUIEvent.DidToggleHaptic -> _state.update { it.copy(isHapticEnabled = !it.isHapticEnabled) }
            is OnboardingUIEvent.DidToggleKahfReminder,
            is OnboardingUIEvent.DidDenyKahfReminderPermission,
            is OnboardingUIEvent.DidToggleTasbihReminder,
            is OnboardingUIEvent.DidDenyTasbihReminderPermission,
            is OnboardingUIEvent.DidClickTasbihReminderTime,
            is OnboardingUIEvent.DidDismissTimePicker,
            is OnboardingUIEvent.DidPickTasbihReminderTime,
            -> handleReminderEvent(event)
            is OnboardingUIEvent.DidClickBack -> showStep(state.value.step.ordinal - 1)
            is OnboardingUIEvent.DidClickContinue -> next()
            is OnboardingUIEvent.DidClickStart -> complete()
        }
    }

    private fun handleReminderEvent(event: OnboardingUIEvent) {
        when (event) {
            is OnboardingUIEvent.DidToggleKahfReminder ->
                _state.update { it.copy(isKahfReminderEnabled = !it.isKahfReminderEnabled) }
            is OnboardingUIEvent.DidDenyKahfReminderPermission ->
                analytics.log(AnalyticsEvent.KahfReminderPermissionDenied)
            is OnboardingUIEvent.DidToggleTasbihReminder ->
                _state.update { it.copy(isTasbihReminderEnabled = !it.isTasbihReminderEnabled) }
            is OnboardingUIEvent.DidDenyTasbihReminderPermission ->
                analytics.log(AnalyticsEvent.TasbihReminderPermissionDenied)
            is OnboardingUIEvent.DidClickTasbihReminderTime -> _state.update { it.copy(isTimePickerShown = true) }
            is OnboardingUIEvent.DidDismissTimePicker -> _state.update { it.copy(isTimePickerShown = false) }
            is OnboardingUIEvent.DidPickTasbihReminderTime ->
                _state.update { it.copy(tasbihReminderMinutes = event.minuteOfDay, isTimePickerShown = false) }
            else -> Unit
        }
    }

    private fun getRegions() {
        viewModelScope.launch {
            regionRepository.getRegions().collect { rs ->
                when (rs) {
                    is Resource.InProgress -> _state.update {
                        it.copy(base = it.base.copy(isLoading = true, error = null))
                    }

                    is Resource.Success -> {
                        analytics.log(AnalyticsEvent.RegionsLoaded(rs.data.size))
                        _state.update { it.copy(regions = rs.data, base = it.base.copy(isLoading = false)) }
                    }

                    is Resource.Error -> {
                        analytics.log(AnalyticsEvent.RegionsLoadFailed(rs.error?.message))
                        _state.update { it.copy(base = it.base.copy(isLoading = false, error = rs.error)) }
                    }
                }
            }
        }
    }

    private fun selectRegion(region: Region) {
        analytics.log(AnalyticsEvent.RegionSelected(region.id))
        _state.update { it.copy(selectedRegionId = region.id) }
    }

    private fun next() {
        val current = state.value
        if (!current.canContinue) return
        if (current.step == OnboardingStep.CITY) {
            current.selectedRegionId?.let { getTiming(it) }
        }
        showStep(current.step.ordinal + 1)
    }

    private fun showStep(index: Int) {
        val step = OnboardingStep.entries.getOrNull(index) ?: return
        _state.update { it.copy(step = step) }
        logStep(step)
    }

    private fun logStep(step: OnboardingStep) {
        analytics.log(AnalyticsEvent.OnboardingStepViewed(step.name.lowercase()))
    }

    private fun getTiming(regionId: Long) {
        if (regionId == timingRegionId && state.value.timing != null) return
        timingRegionId = regionId
        _state.update { it.copy(timing = null) }
        timingJob?.cancel()
        timingJob = viewModelScope.launch {
            timingRepository.getTiming(regionId).collect { rs ->
                when (rs) {
                    is Resource.InProgress -> Unit
                    is Resource.Success -> _state.update { it.copy(timing = rs.data) }
                    is Resource.Error -> analytics.log(AnalyticsEvent.TimingLoadFailed(rs.error?.message))
                }
            }
        }
    }

    private fun complete() {
        val current = state.value
        val regionId = current.selectedRegionId ?: return
        settingsRepository.setHapticEnabled(current.isHapticEnabled)
        settingsRepository.setKahfReminderEnabled(current.isKahfReminderEnabled)
        settingsRepository.setTasbihReminderEnabled(current.isTasbihReminderEnabled)
        settingsRepository.setTasbihReminderMinutes(current.tasbihReminderMinutes)
        if (current.isTasbihReminderEnabled) reminderScheduler.schedule(current.tasbihReminderMinutes)
        regionRepository.saveRegionId(regionId)
        analytics.setUserProperty(AnalyticsProperty.REGION_ID, regionId.toString())
        analytics.log(AnalyticsEvent.RegionConfirmed(regionId))
        analytics.log(
            AnalyticsEvent.OnboardingCompleted(
                regionId = regionId,
                hapticEnabled = current.isHapticEnabled,
                kahfReminderEnabled = current.isKahfReminderEnabled,
                tasbihReminderEnabled = current.isTasbihReminderEnabled,
            ),
        )
    }
}
