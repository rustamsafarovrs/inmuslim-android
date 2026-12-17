package tj.rsdevteam.inmuslim.feature.tasbih.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.BaseState
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.ObserveHistoryUseCase
import javax.inject.Inject

@HiltViewModel
class TasbihHistoryViewModel @Inject constructor(
    private val analytics: AnalyticsTracker,
    private val observeHistoryUseCase: ObserveHistoryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TasbihHistoryScreenState(base = BaseState(isLoading = true)))
    val state = _state.asStateFlow()

    init {
        analytics.log(AnalyticsEvent.TasbihHistoryOpened)
        observeHistory()
    }

    private fun observeHistory() = viewModelScope.launch {
        observeHistoryUseCase().collect { rs ->
            _state.update {
                when (rs) {
                    is Resource.InProgress -> it.copy(base = it.base.copy(isLoading = true))

                    is Resource.Success -> it.copy(
                        days = rs.data,
                        base = it.base.copy(isLoading = false, error = null),
                    )

                    is Resource.Error -> it.copy(
                        base = it.base.copy(isLoading = false, error = rs.error),
                    )
                }
            }
        }
    }
}
