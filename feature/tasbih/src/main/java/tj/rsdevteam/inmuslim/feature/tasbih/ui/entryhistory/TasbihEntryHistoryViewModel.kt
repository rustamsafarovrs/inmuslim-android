package tj.rsdevteam.inmuslim.feature.tasbih.ui.entryhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.BaseState
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.GetTasbihNameUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.ObserveEntryHistoryUseCase

@HiltViewModel(assistedFactory = TasbihEntryHistoryViewModel.Factory::class)
class TasbihEntryHistoryViewModel @AssistedInject constructor(
    @Assisted private val tasbihId: Long,
    private val analytics: AnalyticsTracker,
    private val observeEntryHistoryUseCase: ObserveEntryHistoryUseCase,
    private val getTasbihNameUseCase: GetTasbihNameUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(tasbihId: Long): TasbihEntryHistoryViewModel
    }

    private val _state = MutableStateFlow(TasbihEntryHistoryScreenState(base = BaseState(isLoading = true)))
    val state = _state.asStateFlow()

    init {
        analytics.log(AnalyticsEvent.TasbihEntryHistoryOpened(tasbihId))
        loadName()
        observeEntryHistory()
    }

    private fun loadName() {
        viewModelScope.launch {
            getTasbihNameUseCase(tasbihId).collect { rs ->
                if (rs is Resource.Success) _state.update { it.copy(tasbihName = rs.data) }
            }
        }
    }

    private fun observeEntryHistory() {
        viewModelScope.launch {
            observeEntryHistoryUseCase(tasbihId).collect { rs ->
                when (rs) {
                    is Resource.InProgress -> _state.update {
                        it.copy(base = it.base.copy(isLoading = true))
                    }

                    is Resource.Success -> _state.update {
                        it.copy(
                            records = rs.data,
                            base = it.base.copy(isLoading = false, error = null),
                        )
                    }

                    is Resource.Error -> _state.update {
                        it.copy(base = it.base.copy(isLoading = false, error = rs.error))
                    }
                }
            }
        }
    }
}
