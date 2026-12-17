package tj.rsdevteam.inmuslim.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.FakeAnalyticsTracker
import tj.rsdevteam.inmuslim.data.preferences.inMemoryPreferences
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository

class SettingsViewModelTest {

    private val analytics = FakeAnalyticsTracker()
    private val preferences = inMemoryPreferences()

    private fun viewModel() = SettingsViewModel(analytics, SettingsRepository(preferences))

    @Test
    fun `reports which setting was opened`() {
        val viewModel = viewModel()

        viewModel.handleEvent(SettingsUIEvent.DidClickRegion)
        viewModel.handleEvent(SettingsUIEvent.DidClickLanguage)
        viewModel.handleEvent(SettingsUIEvent.DidClickNotifications)

        assertEquals(
            listOf(
                AnalyticsEvent.SettingsRegionClicked,
                AnalyticsEvent.SettingsLanguageClicked,
                AnalyticsEvent.SettingsNotificationsClicked,
            ),
            analytics.events,
        )
    }

    @Test
    fun `shows the saved haptics toggle`() {
        preferences.setHapticEnabled(true)

        assertTrue(viewModel().state.value.isHapticEnabled)
    }

    @Test
    fun `toggling haptics saves and reports it`() {
        val viewModel = viewModel()

        viewModel.handleEvent(SettingsUIEvent.DidToggleHaptic)

        assertTrue(viewModel.state.value.isHapticEnabled)
        assertTrue(preferences.isHapticEnabled())
        assertEquals(listOf(AnalyticsEvent.TasbihHapticToggled(true)), analytics.events)
    }
}
