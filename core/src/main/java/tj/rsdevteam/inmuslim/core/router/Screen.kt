package tj.rsdevteam.inmuslim.core.router

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Created by Rustam Safarov on 2/28/26.
 * github.com/rustamsafarovrs
 */

sealed class Screen : NavKey {

    @Serializable
    data object Main : Screen()

    @Serializable
    data object Settings : Screen()

    @Serializable
    data object Notifications : Screen()

    @Serializable
    data object Onboarding : Screen()

    @Serializable
    data object Regions : Screen()

    @Serializable
    data object TasbihList : Screen()

    @Serializable
    data class TasbihCalculator(val tasbihId: Long) : Screen()

    @Serializable
    data class TasbihEntryHistory(val tasbihId: Long) : Screen()

    @Serializable
    data object TasbihHistory : Screen()
}
