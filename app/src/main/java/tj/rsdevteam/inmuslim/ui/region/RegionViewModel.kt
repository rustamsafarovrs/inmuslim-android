package tj.rsdevteam.inmuslim.ui.region

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsProperty
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.data.Const.UNSET_ID
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import javax.inject.Inject

/**
 * Created by Rustam Safarov on 14/08/23.
 * github.com/rustamsafarovrs
 */

@HiltViewModel
class RegionViewModel
@Inject constructor(
    private val analytics: AnalyticsTracker,
    private val regionRepository: RegionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RegionScreenState())
    val state = _state.asStateFlow()

    init {
        val regionId = regionRepository.getRegionId().takeIf { it != UNSET_ID }
        _state.update { it.copy(currentRegionId = regionId, selectedRegionId = regionId) }
        getRegions()
    }

    fun handleEvent(event: RegionUIEvent) {
        when (event) {
            is RegionUIEvent.DidChangeQuery -> _state.update { it.copy(query = event.query) }
            is RegionUIEvent.DidSelectRegion -> selectRegion(event.region)
            is RegionUIEvent.DidClickRetry -> getRegions()
            is RegionUIEvent.DidClickSave -> save()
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

    private fun save() {
        val current = state.value
        val regionId = current.selectedRegionId?.takeIf { current.canSave } ?: return
        regionRepository.saveRegionId(regionId)
        analytics.setUserProperty(AnalyticsProperty.REGION_ID, regionId.toString())
        analytics.log(AnalyticsEvent.RegionConfirmed(regionId))
        _state.update { it.copy(currentRegionId = regionId) }
    }
}
