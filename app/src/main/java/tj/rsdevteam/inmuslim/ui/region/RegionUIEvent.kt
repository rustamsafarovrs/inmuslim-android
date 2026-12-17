package tj.rsdevteam.inmuslim.ui.region

import tj.rsdevteam.inmuslim.data.models.Region

sealed class RegionUIEvent {
    data class DidChangeQuery(val query: String) : RegionUIEvent()
    data class DidSelectRegion(val region: Region) : RegionUIEvent()
    object DidClickRetry : RegionUIEvent()
    object DidClickSave : RegionUIEvent()
}
