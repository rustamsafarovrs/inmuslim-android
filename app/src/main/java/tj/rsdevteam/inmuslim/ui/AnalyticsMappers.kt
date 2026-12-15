package tj.rsdevteam.inmuslim.ui

import tj.rsdevteam.inmuslim.analytics.AnalyticsScreen
import tj.rsdevteam.inmuslim.core.router.Screen

/**
 * Created by Rustam Safarov on 8/29/26.
 * github.com/rustamsafarovrs
 */

internal fun Screen.toAnalyticsScreen(): AnalyticsScreen = when (this) {
    Screen.Onboarding -> AnalyticsScreen.ONBOARDING
    Screen.Main -> AnalyticsScreen.HOME
    Screen.Regions -> AnalyticsScreen.REGIONS
    Screen.Settings -> AnalyticsScreen.SETTINGS
    Screen.Notifications -> AnalyticsScreen.NOTIFICATIONS
    Screen.TasbihList -> AnalyticsScreen.TASBIH_LIST
    is Screen.TasbihCalculator -> AnalyticsScreen.TASBIH_CALCULATOR
    Screen.TasbihHistory -> AnalyticsScreen.TASBIH_HISTORY
    is Screen.TasbihEntryHistory -> AnalyticsScreen.TASBIH_ENTRY_HISTORY
}
