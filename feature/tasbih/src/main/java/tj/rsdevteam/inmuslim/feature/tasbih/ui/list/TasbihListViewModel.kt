package tj.rsdevteam.inmuslim.feature.tasbih.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.AddTasbihUseCase
import tj.rsdevteam.inmuslim.feature.tasbih.domain.usecases.ObserveTasbihsUseCase
import javax.inject.Inject

@HiltViewModel
class TasbihListViewModel @Inject constructor(
    private val analytics: AnalyticsTracker,
    private val observeTasbihsUseCase: ObserveTasbihsUseCase,
    private val addTasbihUseCase: AddTasbihUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TasbihListScreenState())
    val state = _state.asStateFlow()

    init {
        observeTasbihs()
    }

    private fun observeTasbihs() {
        viewModelScope.launch {
            observeTasbihsUseCase().collect { rs ->
                _state.update {
                    when (rs) {
                        is Resource.InProgress -> it.copy(base = it.base.copy(isLoading = true))
                        is Resource.Success -> it.copy(
                            tasbihs = rs.data,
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

    fun handleEvent(event: TasbihListUIEvent) {
        when (event) {
            is TasbihListUIEvent.DidClickShowAddDialog -> {
                analytics.log(AnalyticsEvent.TasbihAddDialogShown)
                _state.update { it.copy(showAddDialog = true) }
            }

            is TasbihListUIEvent.DidDismissAddDialog -> _state.update { it.copy(showAddDialog = false) }
            is TasbihListUIEvent.DidClickAdd -> addTasbih(event.name)
        }
    }

    private fun addTasbih(name: String) {
        _state.update { it.copy(showAddDialog = false) }
        viewModelScope.launch {
            addTasbihUseCase(name).collect { rs ->
                when (rs) {
                    is Resource.InProgress -> Unit
                    is Resource.Success -> analytics.log(AnalyticsEvent.TasbihAdded(name.length))
                    is Resource.Error -> _state.update { it.copy(base = it.base.copy(error = rs.error)) }
                }
            }
        }
    }
}
