package tj.rsdevteam.inmuslim.ui.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.FakeAnalyticsTracker
import tj.rsdevteam.inmuslim.core.testing.FakeTasbihReminderScheduler
import tj.rsdevteam.inmuslim.data.preferences.inMemoryPreferences
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository

class NotificationsViewModelTest {

    private val analytics = FakeAnalyticsTracker()
    private val preferences = inMemoryPreferences()
    private val scheduler = FakeTasbihReminderScheduler()

    private fun viewModel() = NotificationsViewModel(analytics, SettingsRepository(preferences), scheduler)

    @Test
    fun `shows the saved reminders`() {
        preferences.isKahfReminderEnabled = false
        preferences.isTasbihReminderEnabled = true
        preferences.tasbihReminderMinutes = 6 * 60 + 30

        val state = viewModel().state.value

        assertFalse(state.isKahfReminderEnabled)
        assertTrue(state.isTasbihReminderEnabled)
        assertEquals(6 * 60 + 30, state.tasbihReminderMinutes)
    }

    @Test
    fun `toggling the Kahf reminder saves and reports it`() {
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidToggleKahfReminder)

        assertFalse(viewModel.state.value.isKahfReminderEnabled)
        assertFalse(preferences.isKahfReminderEnabled)
        assertEquals(listOf(AnalyticsEvent.KahfReminderToggled(false)), analytics.events)
    }

    @Test
    fun `the tasbih reminder is off at 8 pm until turned on`() {
        val state = viewModel().state.value

        assertFalse(state.isTasbihReminderEnabled)
        assertEquals(20 * 60, state.tasbihReminderMinutes)
        assertEquals(emptyList<Int>(), scheduler.scheduled)
    }

    @Test
    fun `turning the tasbih reminder on saves it and schedules it at the saved time`() {
        preferences.tasbihReminderMinutes = 21 * 60
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidToggleTasbihReminder)

        assertTrue(viewModel.state.value.isTasbihReminderEnabled)
        assertTrue(preferences.isTasbihReminderEnabled)
        assertEquals(listOf(21 * 60), scheduler.scheduled)
        assertEquals(listOf(AnalyticsEvent.TasbihReminderToggled(true)), analytics.events)
    }

    @Test
    fun `turning the tasbih reminder off saves it and cancels it`() {
        preferences.isTasbihReminderEnabled = true
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidToggleTasbihReminder)

        assertFalse(viewModel.state.value.isTasbihReminderEnabled)
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(1, scheduler.cancelCount)
        assertEquals(emptyList<Int>(), scheduler.scheduled)
        assertEquals(listOf(AnalyticsEvent.TasbihReminderToggled(false)), analytics.events)
    }

    @Test
    fun `picking a time for a reminder that is on saves it and reschedules`() {
        preferences.isTasbihReminderEnabled = true
        val viewModel = viewModel()
        viewModel.handleEvent(NotificationsUIEvent.DidClickTasbihReminderTime)
        assertTrue(viewModel.state.value.isTimePickerShown)

        viewModel.handleEvent(NotificationsUIEvent.DidPickTasbihReminderTime(6 * 60 + 45))

        assertFalse(viewModel.state.value.isTimePickerShown)
        assertEquals(6 * 60 + 45, viewModel.state.value.tasbihReminderMinutes)
        assertEquals(6 * 60 + 45, preferences.tasbihReminderMinutes)
        assertEquals(listOf(6 * 60 + 45), scheduler.scheduled)
        assertEquals(listOf(AnalyticsEvent.TasbihReminderTimeChanged(hour = 6, minute = 45)), analytics.events)
    }

    @Test
    fun `picking a time for a reminder that is off only saves it`() {
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidPickTasbihReminderTime(5 * 60))

        assertEquals(5 * 60, preferences.tasbihReminderMinutes)
        assertEquals(emptyList<Int>(), scheduler.scheduled)
    }

    @Test
    fun `dismissing the time picker keeps the time`() {
        val viewModel = viewModel()
        viewModel.handleEvent(NotificationsUIEvent.DidClickTasbihReminderTime)

        viewModel.handleEvent(NotificationsUIEvent.DidDismissTimePicker)

        assertFalse(viewModel.state.value.isTimePickerShown)
        assertEquals(20 * 60, preferences.tasbihReminderMinutes)
        assertEquals(emptyList<AnalyticsEvent>(), analytics.events)
    }

    @Test
    fun `blocked notifications are reported and leave the tasbih reminder off`() {
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidDenyTasbihReminderPermission)

        assertFalse(viewModel.state.value.isTasbihReminderEnabled)
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(listOf(AnalyticsEvent.TasbihReminderPermissionDenied), analytics.events)
    }

    @Test
    fun `blocked notifications are reported and leave the Kahf reminder off`() {
        preferences.isKahfReminderEnabled = false
        val viewModel = viewModel()

        viewModel.handleEvent(NotificationsUIEvent.DidDenyKahfReminderPermission)

        assertFalse(viewModel.state.value.isKahfReminderEnabled)
        assertFalse(preferences.isKahfReminderEnabled)
        assertEquals(listOf(AnalyticsEvent.KahfReminderPermissionDenied), analytics.events)
    }

    @Test
    fun `opening the system notification settings is reported`() {
        viewModel().handleEvent(NotificationsUIEvent.DidClickSystemSettings)

        assertEquals(listOf(AnalyticsEvent.NotificationSettingsOpened), analytics.events)
    }
}
