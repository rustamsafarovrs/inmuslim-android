package tj.rsdevteam.inmuslim.ui.region

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsProperty
import tj.rsdevteam.inmuslim.analytics.FakeAnalyticsTracker
import tj.rsdevteam.inmuslim.core.testing.MainDispatcherRule
import tj.rsdevteam.inmuslim.data.api.FakeApi
import tj.rsdevteam.inmuslim.data.exceptions.ConnectionTimeoutException
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.api.GetRegionsDTO
import tj.rsdevteam.inmuslim.data.models.api.RegionDTO
import tj.rsdevteam.inmuslim.data.preferences.inMemoryPreferences
import tj.rsdevteam.inmuslim.data.repositories.ErrorHandler
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import java.net.UnknownHostException

class RegionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeApi()
    private val preferences = inMemoryPreferences()
    private val analytics = FakeAnalyticsTracker()

    private val regionsResponse = Result.success(
        GetRegionsDTO(
            result = 0,
            msg = "",
            regions = listOf(RegionDTO(1, "Dushanbe"), RegionDTO(2, "Khujand"), RegionDTO(3, "Kulob")),
        ),
    )

    private fun viewModel() = RegionViewModel(analytics, RegionRepository(api, preferences, ErrorHandler()))

    private fun RegionViewModel.select(id: Long) {
        handleEvent(RegionUIEvent.DidSelectRegion(state.value.regions.single { it.id == id }))
    }

    @Test
    fun `lists the regions and reports how many loaded`() {
        api.regions = regionsResponse

        val viewModel = viewModel()

        assertEquals(
            listOf(Region(1, "Dushanbe"), Region(2, "Khujand"), Region(3, "Kulob")),
            viewModel.state.value.regions,
        )
        assertFalse(viewModel.state.value.base.isLoading)
        assertEquals(listOf(AnalyticsEvent.RegionsLoaded(3)), analytics.events)
    }

    @Test
    fun `starts with the saved region selected and nothing to save`() {
        preferences.saveRegionId(2)
        api.regions = regionsResponse

        val state = viewModel().state.value

        assertEquals(2L, state.currentRegionId)
        assertEquals(2L, state.selectedRegionId)
        assertFalse(state.canSave)
    }

    @Test
    fun `shows a loader while the regions load`() {
        api.regions = regionsResponse
        api.holdResponses()
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.base.isLoading)

        api.releaseResponses()

        assertFalse(viewModel.state.value.base.isLoading)
    }

    @Test
    fun `keeps a failed load's error until a retry succeeds`() {
        api.regions = Result.failure(UnknownHostException())
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.base.error is ConnectionTimeoutException)
        assertEquals(listOf(AnalyticsEvent.RegionsLoadFailed("No internet connection")), analytics.events)

        api.regions = regionsResponse
        viewModel.handleEvent(RegionUIEvent.DidClickRetry)

        assertNull(viewModel.state.value.base.error)
        assertEquals(3, viewModel.state.value.regions.size)
    }

    @Test
    fun `filters the regions by name, ignoring case and surrounding spaces`() {
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(RegionUIEvent.DidChangeQuery(" KU "))

        assertEquals(listOf(Region(3, "Kulob")), viewModel.state.value.visibleRegions)
    }

    @Test
    fun `picking another region selects it and allows saving`() {
        preferences.saveRegionId(1)
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.select(2)

        assertEquals(2L, viewModel.state.value.selectedRegionId)
        assertTrue(viewModel.state.value.canSave)
        assertEquals(AnalyticsEvent.RegionSelected(2), analytics.events.last())
    }

    @Test
    fun `picking the saved region again leaves nothing to save`() {
        preferences.saveRegionId(1)
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.select(2)
        viewModel.select(1)

        assertFalse(viewModel.state.value.canSave)
    }

    @Test
    fun `saving stores the selected region and tags analytics with it`() {
        preferences.saveRegionId(1)
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.select(2)

        viewModel.handleEvent(RegionUIEvent.DidClickSave)

        assertEquals(2L, preferences.getRegionId())
        assertEquals(2L, viewModel.state.value.currentRegionId)
        assertFalse(viewModel.state.value.canSave)
        assertEquals(AnalyticsEvent.RegionConfirmed(2), analytics.events.last())
        assertEquals("2", analytics.userProperties[AnalyticsProperty.REGION_ID])
    }

    @Test
    fun `saving without a new selection saves nothing`() {
        preferences.saveRegionId(1)
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(RegionUIEvent.DidClickSave)

        assertEquals(1L, preferences.getRegionId())
        assertTrue(analytics.events.none { it is AnalyticsEvent.RegionConfirmed })
        assertTrue(analytics.userProperties.isEmpty())
    }
}
