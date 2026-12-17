package tj.rsdevteam.inmuslim.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferencesTest {

    private val preferences = inMemoryPreferences()

    @Test
    fun `a new install is empty and has nothing set`() {
        assertTrue(preferences.isEmpty)
        assertEquals(-1L, preferences.getRegionId())
        assertEquals(-1L, preferences.getUserId())
        assertEquals("", preferences.getFirebaseToken())
        assertFalse(preferences.isReviewShown())
        assertFalse(preferences.isHapticEnabled())
        assertTrue(preferences.isKahfReminderEnabled)
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(20 * 60, preferences.tasbihReminderMinutes)
        assertFalse(preferences.isDefaultLocaleApplied)
        assertEquals("", preferences.visitDate)
        assertEquals(0, preferences.visitDays)
    }

    @Test
    fun `is no longer empty once anything is saved`() {
        preferences.saveRegionId(3)

        assertFalse(preferences.isEmpty)
    }

    @Test
    fun `keeps what was saved`() {
        preferences.saveRegionId(3)
        preferences.saveUserId(42)
        preferences.saveFirebaseToken("token")
        preferences.saveReviewShown()
        preferences.setHapticEnabled(true)
        preferences.isDefaultLocaleApplied = true
        preferences.visitDate = "2026-04-28"
        preferences.visitDays = 2
        preferences.isKahfReminderEnabled = false
        preferences.isTasbihReminderEnabled = true
        preferences.tasbihReminderMinutes = 5 * 60 + 15

        assertEquals(3L, preferences.getRegionId())
        assertEquals(42L, preferences.getUserId())
        assertEquals("token", preferences.getFirebaseToken())
        assertTrue(preferences.isReviewShown())
        assertTrue(preferences.isHapticEnabled())
        assertTrue(preferences.isDefaultLocaleApplied)
        assertEquals("2026-04-28", preferences.visitDate)
        assertEquals(2, preferences.visitDays)
        assertFalse(preferences.isKahfReminderEnabled)
        assertTrue(preferences.isTasbihReminderEnabled)
        assertEquals(5 * 60 + 15, preferences.tasbihReminderMinutes)
    }

    @Test
    fun `turns haptics back off`() {
        preferences.setHapticEnabled(true)
        preferences.setHapticEnabled(false)

        assertFalse(preferences.isHapticEnabled())
    }

    @Test
    fun `reading the Kahf reminder default writes nothing`() {
        assertTrue(preferences.isKahfReminderEnabled)

        assertTrue(preferences.isEmpty)
    }

    @Test
    fun `reading the tasbih reminder defaults writes nothing`() {
        assertFalse(preferences.isTasbihReminderEnabled)
        assertEquals(20 * 60, preferences.tasbihReminderMinutes)

        assertTrue(preferences.isEmpty)
    }
}
