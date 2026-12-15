package tj.rsdevteam.inmuslim.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import tj.rsdevteam.inmuslim.analytics.AnalyticsScreen
import tj.rsdevteam.inmuslim.core.router.Screen

class AnalyticsMappersTest {

    @Test
    fun mapsEveryScreenToItsOwnAnalyticsScreen() {
        val screens = listOf(
            Screen.Onboarding,
            Screen.Main,
            Screen.Regions,
            Screen.Settings,
            Screen.Notifications,
            Screen.TasbihList,
            Screen.TasbihCalculator(tasbihId = 1),
            Screen.TasbihHistory,
            Screen.TasbihEntryHistory(tasbihId = 1),
        ).map { it.toAnalyticsScreen() }

        assertEquals(
            listOf(
                AnalyticsScreen.ONBOARDING,
                AnalyticsScreen.HOME,
                AnalyticsScreen.REGIONS,
                AnalyticsScreen.SETTINGS,
                AnalyticsScreen.NOTIFICATIONS,
                AnalyticsScreen.TASBIH_LIST,
                AnalyticsScreen.TASBIH_CALCULATOR,
                AnalyticsScreen.TASBIH_HISTORY,
                AnalyticsScreen.TASBIH_ENTRY_HISTORY,
            ),
            screens,
        )
        assertEquals(AnalyticsScreen.entries.toSet(), screens.toSet())
    }
}
