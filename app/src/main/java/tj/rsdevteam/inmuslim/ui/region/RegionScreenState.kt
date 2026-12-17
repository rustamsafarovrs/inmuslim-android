package tj.rsdevteam.inmuslim.ui.region

import tj.rsdevteam.inmuslim.core.BaseState
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.matching

data class RegionScreenState(
    val base: BaseState = BaseState(),
    val regions: List<Region> = emptyList(),
    val query: String = "",
    val currentRegionId: Long? = null,
    val selectedRegionId: Long? = null,
) {

    val visibleRegions: List<Region>
        get() = regions.matching(query)

    val canSave: Boolean
        get() = selectedRegionId != null && selectedRegionId != currentRegionId
}
