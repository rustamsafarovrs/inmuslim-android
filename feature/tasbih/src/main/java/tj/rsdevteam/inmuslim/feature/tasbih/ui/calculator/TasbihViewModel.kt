package tj.rsdevteam.inmuslim.feature.tasbih.ui.calculator

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.GetTasbihUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.IncrementTasbihUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.IsHapticEnabledUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.ResetTasbihUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.SetHapticEnabledUseCase
import javax.inject.Inject

@Suppress("LongParameterList")
@HiltViewModel
class TasbihViewModel @Inject constructor(
    private val analytics: AnalyticsTracker,
    private val getTasbihUseCase: GetTasbihUseCase,
    private val incrementTasbihUseCase: IncrementTasbihUseCase,
    private val resetTasbihUseCase: ResetTasbihUseCase,
    private val setHapticEnabledUseCase: SetHapticEnabledUseCase,
    isHapticEnabledUseCase: IsHapticEnabledUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val tasbihId = savedStateHandle.toRoute<Screen.TasbihCalculator>().tasbihId

    private val _state = MutableStateFlow(TasbihScreenState(hapticEnabled = isHapticEnabledUseCase()))
    val state = _state.asStateFlow()

    init {
        analytics.log(AnalyticsEvent.TasbihOpened(tasbihId))
        loadTasbih()
    }

    private fun loadTasbih() {
        viewModelScope.launch {
            getTasbihUseCase(tasbihId).collect { rs ->
                if (rs is Resource.Success) {
                    _state.update { it.copy(name = rs.data.name, count = rs.data.todayCount) }
                }
            }
        }
    }

    fun handleEvent(event: TasbihUIEvent) {
        when (event) {
            is TasbihUIEvent.DidTap -> handleTap()
            is TasbihUIEvent.DidClickReset -> _state.update { it.copy(showResetConfirm = true) }
            is TasbihUIEvent.DidDismissResetConfirm -> _state.update { it.copy(showResetConfirm = false) }
            is TasbihUIEvent.DidConfirmReset -> handleReset()
            is TasbihUIEvent.DidToggleHaptic -> handleToggleHaptic()
        }
    }

    private fun handleToggleHaptic() {
        val enabled = !state.value.hapticEnabled
        setHapticEnabledUseCase(enabled)
        _state.update { it.copy(hapticEnabled = enabled) }
        analytics.log(AnalyticsEvent.TasbihHapticToggled(enabled))
    }

    private fun handleTap() {
        val count = _state.updateAndGet { it.copy(count = it.count + 1) }.count
        if (count % 33 == 0) {
            analytics.log(AnalyticsEvent.TasbihMilestoneReached(tasbihId = tasbihId, count = count))
        }
        viewModelScope.launch { incrementTasbihUseCase(tasbihId).collect {} }
    }

    private fun handleReset() {
        analytics.log(AnalyticsEvent.TasbihReset(tasbihId = tasbihId, count = state.value.count))
        _state.update { it.copy(count = 0, showResetConfirm = false) }
        viewModelScope.launch { resetTasbihUseCase(tasbihId).collect {} }
    }
}
