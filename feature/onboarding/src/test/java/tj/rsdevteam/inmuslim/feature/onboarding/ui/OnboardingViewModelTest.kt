package tj.rsdevteam.inmuslim.feature.onboarding.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsProperty
import tj.rsdevteam.inmuslim.analytics.FakeAnalyticsTracker
import tj.rsdevteam.inmuslim.core.testing.FakeTasbihReminderScheduler
import tj.rsdevteam.inmuslim.core.testing.MainDispatcherRule
import tj.rsdevteam.inmuslim.core.utils.AppLanguage
import tj.rsdevteam.inmuslim.data.api.FakeApi
import tj.rsdevteam.inmuslim.data.exceptions.ConnectionTimeoutException
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.data.models.api.GetRegionsDTO
import tj.rsdevteam.inmuslim.data.models.api.GetTimingDTO
import tj.rsdevteam.inmuslim.data.models.api.RegionDTO
import tj.rsdevteam.inmuslim.data.models.api.TimingDTO
import tj.rsdevteam.inmuslim.data.preferences.inMemoryPreferences
import tj.rsdevteam.inmuslim.data.repositories.ErrorHandler
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository
import tj.rsdevteam.inmuslim.data.repositories.TimingRepository
import java.net.UnknownHostException

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeApi()
    private val preferences = inMemoryPreferences()
    private val analytics = FakeAnalyticsTracker()
    private val scheduler = FakeTasbihReminderScheduler()

    private val regionsResponse = Result.success(
        GetRegionsDTO(
            result = 0,
            msg = "",
            regions = listOf(RegionDTO(1, "Dushanbe"), RegionDTO(2, "Khujand"), RegionDTO(3, "Kulob")),
        ),
    )

    private val timingResponse = Result.success(
        GetTimingDTO(
            result = 0,
            msg = "",
            region = "Khujand",
            beginDate = "2026-11-27",
            timing = TimingDTO(
                fajr = "05:41",
                sunrise = "07:08",
                zuhr = "12:31",
                asr = "15:12",
                sunset = "17:00",
                maghrib = "17:15",
                isha = "18:43",
            ),
        ),
    )

    private fun viewModel() = OnboardingViewModel(
        analytics,
        RegionRepository(api, preferences, ErrorHandler()),
        TimingRepository(api, ErrorHandler()),
        SettingsRepository(preferences),
        scheduler,
    )

    private fun OnboardingViewModel.goToCity() {
        handleEvent(OnboardingUIEvent.DidClickContinue)
    }

    private fun OnboardingViewModel.goToSetup(regionId: Long) {
        goToCity()
        handleEvent(OnboardingUIEvent.DidSelectRegion(state.value.regions.single { it.id == regionId }))
        handleEvent(OnboardingUIEvent.DidClickContinue)
    }

    @Test
    fun `starts on the welcome step with the regions loaded`() {
        api.regions = regionsResponse

        val viewModel = viewModel()

        assertEquals(OnboardingStep.WELCOME, viewModel.state.value.step)
        assertEquals(3, viewModel.state.value.regions.size)
        assertFalse(viewModel.state.value.base.isLoading)
        assertEquals(
            listOf(AnalyticsEvent.OnboardingStepViewed("welcome"), AnalyticsEvent.RegionsLoaded(3)),
            analytics.events,
        )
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
        assertEquals(AnalyticsEvent.RegionsLoadFailed("No internet connection"), analytics.events.last())

        api.regions = regionsResponse
        viewModel.handleEvent(OnboardingUIEvent.DidClickRetry)

        assertNull(viewModel.state.value.base.error)
        assertEquals(3, viewModel.state.value.regions.size)
    }

    @Test
    fun `search matches part of a name in any case`() {
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(OnboardingUIEvent.DidChangeQuery(" KH "))

        assertEquals(listOf(Region(2, "Khujand")), viewModel.state.value.visibleRegions)
    }

    @Test
    fun `an empty search shows every region`() {
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(OnboardingUIEvent.DidChangeQuery("  "))

        assertEquals(3, viewModel.state.value.visibleRegions.size)
    }

    @Test
    fun `the city step can't be passed without a region`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.goToCity()
        assertFalse(viewModel.state.value.canContinue)

        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)

        assertEquals(OnboardingStep.CITY, viewModel.state.value.step)
    }

    @Test
    fun `selecting a region lets the city step be passed`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.goToCity()

        viewModel.handleEvent(OnboardingUIEvent.DidSelectRegion(viewModel.state.value.regions[1]))

        assertEquals(2L, viewModel.state.value.selectedRegionId)
        assertTrue(viewModel.state.value.canContinue)
        assertEquals(AnalyticsEvent.RegionSelected(2), analytics.events.last())
    }

    @Test
    fun `leaving the city step loads the chosen region's times without saving it`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()

        viewModel.goToSetup(regionId = 2)

        assertEquals(OnboardingStep.SETUP, viewModel.state.value.step)
        assertEquals(listOf(2L), api.timingRequests)
        assertEquals("05:41", viewModel.state.value.timing?.fajr)
        assertEquals(-1L, preferences.getRegionId())
    }

    @Test
    fun `passing the city step again keeps the times of the same region`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)

        viewModel.handleEvent(OnboardingUIEvent.DidClickBack)
        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)

        assertEquals(listOf(2L), api.timingRequests)
    }

    @Test
    fun `changing the region loads its times`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)

        viewModel.handleEvent(OnboardingUIEvent.DidClickBack)
        viewModel.handleEvent(OnboardingUIEvent.DidSelectRegion(viewModel.state.value.regions[2]))
        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)

        assertEquals(listOf(2L, 3L), api.timingRequests)
    }

    @Test
    fun `failing to load the times reports it and still moves on`() {
        api.regions = regionsResponse
        api.timing = Result.failure(UnknownHostException())
        val viewModel = viewModel()

        viewModel.goToSetup(regionId = 2)

        assertEquals(OnboardingStep.SETUP, viewModel.state.value.step)
        assertNull(viewModel.state.value.timing)
        assertTrue(analytics.events.any { it is AnalyticsEvent.TimingLoadFailed })
    }

    @Test
    fun `back returns to the previous step and stops at the first one`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.goToCity()

        viewModel.handleEvent(OnboardingUIEvent.DidClickBack)
        viewModel.handleEvent(OnboardingUIEvent.DidClickBack)

        assertEquals(OnboardingStep.WELCOME, viewModel.state.value.step)
        assertEquals(
            listOf("welcome", "city", "welcome"),
            analytics.events.filterIsInstance<AnalyticsEvent.OnboardingStepViewed>().map { it.step },
        )
    }

    @Test
    fun `haptics and the Kahf reminder start on and can be turned off`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.isHapticEnabled)
        assertTrue(viewModel.state.value.isKahfReminderEnabled)

        viewModel.handleEvent(OnboardingUIEvent.DidToggleHaptic)
        viewModel.handleEvent(OnboardingUIEvent.DidToggleKahfReminder)

        assertFalse(viewModel.state.value.isHapticEnabled)
        assertFalse(viewModel.state.value.isKahfReminderEnabled)
    }

    @Test
    fun `getting started saves the choices and tags analytics with the region`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)
        viewModel.handleEvent(OnboardingUIEvent.DidToggleKahfReminder)
        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)
        assertEquals(OnboardingStep.READY, viewModel.state.value.step)

        viewModel.handleEvent(OnboardingUIEvent.DidClickStart)

        assertEquals(2L, preferences.getRegionId())
        assertTrue(preferences.isHapticEnabled())
        assertFalse(preferences.isKahfReminderEnabled)
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(emptyList<Int>(), scheduler.scheduled)
        assertEquals("2", analytics.userProperties[AnalyticsProperty.REGION_ID])
        assertEquals(
            listOf(
                AnalyticsEvent.RegionConfirmed(2),
                AnalyticsEvent.OnboardingCompleted(
                    regionId = 2,
                    hapticEnabled = true,
                    kahfReminderEnabled = false,
                    tasbihReminderEnabled = false,
                ),
            ),
            analytics.events.takeLast(2),
        )
    }

    @Test
    fun `the tasbih reminder starts off at 8 pm`() {
        api.regions = regionsResponse
        val state = viewModel().state.value

        assertFalse(state.isTasbihReminderEnabled)
        assertEquals(20 * 60, state.tasbihReminderMinutes)
        assertFalse(state.isTimePickerShown)
    }

    @Test
    fun `the tasbih reminder and its time aren't saved before getting started`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)

        viewModel.handleEvent(OnboardingUIEvent.DidToggleTasbihReminder)
        viewModel.handleEvent(OnboardingUIEvent.DidClickTasbihReminderTime)
        assertTrue(viewModel.state.value.isTimePickerShown)
        viewModel.handleEvent(OnboardingUIEvent.DidPickTasbihReminderTime(6 * 60 + 15))

        assertTrue(viewModel.state.value.isTasbihReminderEnabled)
        assertEquals(6 * 60 + 15, viewModel.state.value.tasbihReminderMinutes)
        assertFalse(viewModel.state.value.isTimePickerShown)
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(20 * 60, preferences.tasbihReminderMinutes)
        assertEquals(emptyList<Int>(), scheduler.scheduled)
    }

    @Test
    fun `dismissing the time picker keeps the time`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.handleEvent(OnboardingUIEvent.DidToggleTasbihReminder)
        viewModel.handleEvent(OnboardingUIEvent.DidClickTasbihReminderTime)

        viewModel.handleEvent(OnboardingUIEvent.DidDismissTimePicker)

        assertFalse(viewModel.state.value.isTimePickerShown)
        assertEquals(20 * 60, viewModel.state.value.tasbihReminderMinutes)
    }

    @Test
    fun `getting started with the tasbih reminder on saves and schedules it at the chosen time`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)
        viewModel.handleEvent(OnboardingUIEvent.DidToggleTasbihReminder)
        viewModel.handleEvent(OnboardingUIEvent.DidPickTasbihReminderTime(21 * 60 + 30))
        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)

        viewModel.handleEvent(OnboardingUIEvent.DidClickStart)

        assertTrue(preferences.isTasbihReminderEnabled)
        assertEquals(21 * 60 + 30, preferences.tasbihReminderMinutes)
        assertEquals(listOf(21 * 60 + 30), scheduler.scheduled)
        assertEquals(
            AnalyticsEvent.OnboardingCompleted(
                regionId = 2,
                hapticEnabled = true,
                kahfReminderEnabled = true,
                tasbihReminderEnabled = true,
            ),
            analytics.events.last(),
        )
    }

    @Test
    fun `blocked notifications are reported and leave the tasbih reminder off`() {
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(OnboardingUIEvent.DidDenyTasbihReminderPermission)

        assertFalse(viewModel.state.value.isTasbihReminderEnabled)
        assertEquals(AnalyticsEvent.TasbihReminderPermissionDenied, analytics.events.last())
    }

    @Test
    fun `blocked notifications are reported and leave the Kahf reminder off`() {
        api.regions = regionsResponse
        val viewModel = viewModel()
        viewModel.handleEvent(OnboardingUIEvent.DidToggleKahfReminder)

        viewModel.handleEvent(OnboardingUIEvent.DidDenyKahfReminderPermission)

        assertFalse(viewModel.state.value.isKahfReminderEnabled)
        assertEquals(AnalyticsEvent.KahfReminderPermissionDenied, analytics.events.last())
    }

    @Test
    fun `the ready step shows the times that were loaded`() {
        api.regions = regionsResponse
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.goToSetup(regionId = 2)

        viewModel.handleEvent(OnboardingUIEvent.DidClickContinue)

        assertEquals(Region(2, "Khujand"), viewModel.state.value.selectedRegion)
        assertEquals(
            Timing(
                fajr = "05:41",
                sunrise = "07:08",
                zuhr = "12:31",
                asr = "15:12",
                sunset = "17:00",
                maghrib = "17:15",
                isha = "18:43",
            ),
            viewModel.state.value.timing,
        )
    }

    @Test
    fun `reports the chosen language`() {
        api.regions = regionsResponse
        val viewModel = viewModel()

        viewModel.handleEvent(OnboardingUIEvent.DidSelectLanguage(AppLanguage.RUSSIAN))

        assertEquals(AnalyticsEvent.LanguageSelected("ru"), analytics.events.last())
    }
}
