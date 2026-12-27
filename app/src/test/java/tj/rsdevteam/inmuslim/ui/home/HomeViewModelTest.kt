package tj.rsdevteam.inmuslim.ui.home

import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import tj.rsdev.uicomponents.Prayer
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.FakeAnalyticsTracker
import tj.rsdevteam.inmuslim.core.TextRes
import tj.rsdevteam.inmuslim.core.testing.MainDispatcherRule
import tj.rsdevteam.inmuslim.data.api.FakeApi
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.data.models.api.FastingTimesDTO
import tj.rsdevteam.inmuslim.data.models.api.GetTimingDTO
import tj.rsdevteam.inmuslim.data.models.api.RamadanPeriodDTO
import tj.rsdevteam.inmuslim.data.models.api.TimingDTO
import tj.rsdevteam.inmuslim.data.preferences.inMemoryPreferences
import tj.rsdevteam.inmuslim.data.repositories.ErrorHandler
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import tj.rsdevteam.inmuslim.data.repositories.TimingRepository
import tj.rsdevteam.inmuslim.data.repositories.UserRepository
import tj.rsdevteam.inmuslim.feature.fasting.ui.FastingPhase
import tj.rsdevteam.inmuslim.res.R
import java.net.UnknownHostException
import java.util.Calendar

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeApi()
    private val analytics = FakeAnalyticsTracker()

    // A registered install that already sent its push token, so starting the screen neither registers
    // the device nor asks Firebase for a token, in debug and release builds alike.
    private val preferences = inMemoryPreferences().apply {
        saveUserId(42)
        saveFirebaseToken("token")
    }

    private var now = millisOf(day = 28, hour = 10)

    private val timingResponse = Result.success(
        GetTimingDTO(
            result = 0,
            msg = "",
            region = "Dushanbe",
            beginDate = "2026-04-28",
            timing = TimingDTO(
                fajr = "04:00",
                sunrise = "05:30",
                zuhr = "12:30",
                asr = "16:30",
                sunset = "19:20",
                maghrib = "19:30",
                isha = "21:00",
            ),
        ),
    )

    private val ramadanPeriod = RamadanPeriodDTO(
        today = FastingTimesDTO(fastingStart = "04:00:00", fastingEnd = "19:30:00"),
        tomorrow = FastingTimesDTO(fastingStart = "03:59:00", fastingEnd = "19:31:00"),
    )

    private val timing = Timing(
        fajr = "04:00",
        sunrise = "05:30",
        zuhr = "12:30",
        asr = "16:30",
        sunset = "19:20",
        maghrib = "19:30",
        isha = "21:00",
    )

    private fun viewModel() = HomeViewModel(
        analytics,
        RegionRepository(api, preferences, ErrorHandler()),
        TimingRepository(api, ErrorHandler()),
        UserRepository(api, preferences, ErrorHandler()),
        { now },
    )

    private fun millisOf(day: Int, hour: Int, minute: Int = 0, second: Int = 0): Long {
        return Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.APRIL, day, hour, minute, second)
        }.timeInMillis
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun tickTo(millis: Long) {
        now = millis
        mainDispatcherRule.dispatcher.scheduler.apply {
            advanceTimeBy(1_000)
            runCurrent()
        }
    }

    private fun HomeViewModel.startOn(day: Int) {
        now = millisOf(day = day, hour = 10)
        handleEvent(HomeUIEvent.DidStart)
    }

    @Test
    fun `asks for the times of the saved region`() {
        preferences.saveRegionId(7)
        api.timing = timingResponse

        viewModel()

        assertEquals(listOf(7L), api.timingRequests)
    }

    @Test
    fun `shows the prayer times and where the day is`() {
        api.timing = timingResponse

        val state = viewModel().state.value

        assertEquals(timing, state.timing)
        assertEquals(Prayer.ZUHR, state.hero?.prayer)
        assertEquals(Prayer.entries.toSet(), state.statuses.keys)
        assertFalse(state.showLoading)
        assertNull(state.errorBottomSheetConfig)
    }

    @Test
    fun `shows the fast only during Ramadan`() {
        api.timing = timingResponse
        assertNull(viewModel().state.value.fasting)

        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        val fasting = viewModel().state.value.fasting
        assertEquals(FastingPhase.FASTING, fasting?.today?.phase)
        assertEquals("2026-04-28", fasting?.todayDate)
        assertEquals("2026-04-29", fasting?.tomorrowDate)
    }

    @Test
    fun `the fast stays as it was at midnight until the new day's times load`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        now = millisOf(day = 28, hour = 23, minute = 59, second = 59)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)
        val lastFasting = viewModel.state.value.fasting
        assertEquals(FastingPhase.OVER, lastFasting?.today?.phase)

        tickTo(millisOf(day = 29, hour = 0))
        assertEquals(lastFasting, viewModel.state.value.fasting)

        api.holdResponses()
        tickTo(millisOf(day = 29, hour = 0, minute = 1))
        assertEquals(lastFasting, viewModel.state.value.fasting)

        api.releaseResponses()
        assertEquals(FastingPhase.BEFORE_FAST, viewModel.state.value.fasting?.today?.phase)
        assertEquals("2026-04-29", viewModel.state.value.fasting?.todayDate)
        assertEquals("2026-04-30", viewModel.state.value.fasting?.tomorrowDate)
    }

    @Test
    fun `hides the fast when the new day's times fail to load`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        now = millisOf(day = 28, hour = 23, minute = 59, second = 59)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)

        api.timing = Result.failure(UnknownHostException())
        tickTo(millisOf(day = 29, hour = 0, minute = 1))
        tickTo(millisOf(day = 29, hour = 0, minute = 1, second = 1))

        assertNull(viewModel.state.value.fasting)
        assertEquals(timing.fajr, viewModel.state.value.timing?.fajr)
    }

    @Test
    fun `hides the last fast when the screen comes back on a later day until the new times load`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        val viewModel = viewModel()
        viewModel.startOn(day = 28)
        viewModel.handleEvent(HomeUIEvent.DidStop)

        api.holdResponses()
        viewModel.startOn(day = 29)
        assertNull(viewModel.state.value.fasting)

        api.releaseResponses()
        assertEquals("2026-04-29", viewModel.state.value.fasting?.todayDate)
    }

    @Test
    fun `a slow load from before midnight does not replace the new day's`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        now = millisOf(day = 28, hour = 23, minute = 59, second = 59)
        val slowResponse = api.holdResponses()
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)

        api.holdResponses()
        tickTo(millisOf(day = 29, hour = 0, minute = 1))
        api.releaseResponses()
        slowResponse.complete(Unit)
        tickTo(millisOf(day = 29, hour = 10))

        assertEquals("2026-04-29", viewModel.state.value.fasting?.todayDate)
        assertEquals(FastingPhase.FASTING, viewModel.state.value.fasting?.today?.phase)
    }

    @Test
    fun `keeps the fast when a refresh fails on the same day`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod) }
        val viewModel = viewModel()

        api.timing = Result.failure(UnknownHostException())
        viewModel.handleEvent(HomeUIEvent.Refresh)

        assertEquals(FastingPhase.FASTING, viewModel.state.value.fasting?.today?.phase)
    }

    @Test
    fun `shows a loader only while the first load is pending`() {
        api.timing = timingResponse
        api.holdResponses()
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.showLoading)

        api.releaseResponses()
        assertFalse(viewModel.state.value.showLoading)

        api.holdResponses()
        viewModel.handleEvent(HomeUIEvent.Refresh)
        assertFalse(viewModel.state.value.showLoading)
        api.releaseResponses()
    }

    @Test
    fun `reports a failed load and shows the error`() {
        api.timing = Result.failure(UnknownHostException())

        val state = viewModel().state.value

        assertEquals(TextRes.Res(R.string.common_description_no_connection), state.errorBottomSheetConfig?.msg)
        assertNull(state.errorBottomSheetConfig?.title)
        assertEquals(listOf(AnalyticsEvent.TimingLoadFailed("No internet connection")), analytics.events)
        assertFalse(state.showLoading)
    }

    @Test
    fun `dismissing the error hides it`() {
        api.timing = Result.failure(UnknownHostException())
        val viewModel = viewModel()

        viewModel.handleEvent(HomeUIEvent.DismissDialog)

        assertNull(viewModel.state.value.errorBottomSheetConfig)
    }

    @Test
    fun `refresh loads the times again`() {
        api.timing = Result.failure(UnknownHostException())
        val viewModel = viewModel()

        api.timing = timingResponse
        viewModel.handleEvent(HomeUIEvent.Refresh)

        assertEquals(timing, viewModel.state.value.timing)
        assertEquals(2, api.timingRequests.size)
    }

    @Test
    fun `loads the new day's times a minute after midnight`() {
        api.timing = timingResponse
        now = millisOf(day = 28, hour = 23, minute = 59, second = 59)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)

        tickTo(millisOf(day = 29, hour = 0))
        tickTo(millisOf(day = 29, hour = 0, second = 59))
        assertEquals(1, api.timingRequests.size)

        tickTo(millisOf(day = 29, hour = 0, minute = 1))
        tickTo(millisOf(day = 29, hour = 0, minute = 1, second = 1))
        assertEquals(2, api.timingRequests.size)
    }

    @Test
    fun `replaces yesterday's fast loaded in the first minute after midnight`() {
        api.timing = timingResponse.map { it.copy(ramadanPeriod = ramadanPeriod.copy(tomorrow = null)) }
        now = millisOf(day = 29, hour = 0, second = 2)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)
        assertEquals(1, api.timingRequests.size)

        api.timing = timingResponse
        tickTo(millisOf(day = 29, hour = 0, minute = 1))

        assertEquals(2, api.timingRequests.size)
        assertNull(viewModel.state.value.fasting)
    }

    @Test
    fun `does not reload when the next prayer starts`() {
        api.timing = timingResponse
        now = millisOf(day = 28, hour = 12, minute = 29, second = 59)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)

        tickTo(millisOf(day = 28, hour = 12, minute = 30))

        assertEquals(Prayer.ZUHR, viewModel.state.value.hero?.prayer)
        assertEquals(true, viewModel.state.value.hero?.isActive)
        assertEquals(1, api.timingRequests.size)
    }

    @Test
    fun `a failed reload at midnight is not retried every second`() {
        api.timing = timingResponse
        now = millisOf(day = 28, hour = 23, minute = 59, second = 59)
        val viewModel = viewModel()
        viewModel.handleEvent(HomeUIEvent.DidStart)

        api.timing = Result.failure(UnknownHostException())
        tickTo(millisOf(day = 29, hour = 0, minute = 1))
        tickTo(millisOf(day = 29, hour = 0, minute = 1, second = 1))

        assertEquals(2, api.timingRequests.size)
        assertEquals(timing, viewModel.state.value.timing)
    }

    @Test
    fun `loads the times again when the screen comes back on a later day`() {
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.startOn(day = 28)
        viewModel.handleEvent(HomeUIEvent.DidStop)

        viewModel.startOn(day = 28)
        assertEquals(1, api.timingRequests.size)

        viewModel.handleEvent(HomeUIEvent.DidStop)
        viewModel.startOn(day = 30)
        assertEquals(2, api.timingRequests.size)
    }

    @Test
    fun `loads the new region's times behind a loader when the screen comes back after a region change`() {
        preferences.saveRegionId(7)
        api.timing = timingResponse
        val viewModel = viewModel()
        viewModel.startOn(day = 28)
        viewModel.handleEvent(HomeUIEvent.DidStop)

        preferences.saveRegionId(9)
        api.holdResponses()
        viewModel.startOn(day = 28)
        assertNull(viewModel.state.value.timing)
        assertNull(viewModel.state.value.hero)
        assertTrue(viewModel.state.value.showLoading)

        api.releaseResponses()
        assertEquals(listOf(7L, 9L), api.timingRequests)
        assertEquals(timing, viewModel.state.value.timing)
    }

    @Test
    fun `a slow load of the old region does not replace the new region's times`() {
        preferences.saveRegionId(7)
        val slowResponse = api.holdResponses()
        val viewModel = viewModel()
        viewModel.startOn(day = 28)
        viewModel.handleEvent(HomeUIEvent.DidStop)

        preferences.saveRegionId(9)
        api.timing = timingResponse
        api.holdResponses()
        viewModel.startOn(day = 28)
        api.releaseResponses()

        api.timing = timingResponse.map { it.copy(timing = it.timing.copy(fajr = "04:10")) }
        slowResponse.complete(Unit)

        assertEquals(timing, viewModel.state.value.timing)
    }

    @Test
    fun `retries a failed load when the screen comes back`() {
        api.timing = Result.failure(UnknownHostException())
        val viewModel = viewModel()

        api.timing = timingResponse
        viewModel.handleEvent(HomeUIEvent.DidStart)

        assertEquals(timing, viewModel.state.value.timing)
        assertEquals(2, api.timingRequests.size)
    }

    @Test
    fun `asks for a review from the third day the app is used`() {
        api.timing = timingResponse
        val viewModel = viewModel()

        viewModel.startOn(day = 28)
        viewModel.startOn(day = 28)
        viewModel.startOn(day = 29)
        assertFalse(viewModel.state.value.shouldRequestReview)

        viewModel.startOn(day = 30)
        assertTrue(viewModel.state.value.shouldRequestReview)
    }

    @Test
    fun `remembers that the review was requested`() {
        api.timing = timingResponse
        val viewModel = viewModel()
        listOf(27, 28, 29).forEach { viewModel.startOn(day = it) }

        viewModel.handleEvent(HomeUIEvent.ReviewShowed)
        viewModel.startOn(day = 30)

        assertFalse(viewModel.state.value.shouldRequestReview)
        assertTrue(preferences.isReviewShown())
        assertEquals(listOf(AnalyticsEvent.InAppReviewRequested), analytics.events)
    }
}
