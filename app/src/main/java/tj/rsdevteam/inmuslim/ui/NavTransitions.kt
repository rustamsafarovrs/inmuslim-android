package tj.rsdevteam.inmuslim.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import tj.rsdevteam.inmuslim.AppConst.NAV_CLOSE_MILLIS
import tj.rsdevteam.inmuslim.AppConst.NAV_DIMMED_ALPHA
import tj.rsdevteam.inmuslim.AppConst.NAV_DIM_MILLIS
import tj.rsdevteam.inmuslim.AppConst.NAV_OPEN_MILLIS
import tj.rsdevteam.inmuslim.AppConst.NavCloseEasing
import tj.rsdevteam.inmuslim.AppConst.NavOpenEasing
import kotlin.math.sign

private typealias NavScope = AnimatedContentTransitionScope<NavBackStackEntry>

internal fun NavScope.pushEnter(): EnterTransition = slideIntoContainer(SlideDirection.Start, openSpec())

internal fun NavScope.pushExit(shift: Int): ExitTransition =
    slideOutOfContainer(SlideDirection.Start, openSpec()) { it.sign * shift } +
        fadeOut(dimSpec(), targetAlpha = NAV_DIMMED_ALPHA)

internal fun NavScope.popEnter(shift: Int): EnterTransition =
    slideIntoContainer(SlideDirection.End, closeSpec()) { it.sign * shift } +
        fadeIn(dimSpec(), initialAlpha = NAV_DIMMED_ALPHA)

internal fun NavScope.popExit(): ExitTransition = slideOutOfContainer(SlideDirection.End, closeSpec())

internal inline fun <reified T : Any> NavGraphBuilder.screen(noinline content: @Composable () -> Unit) {
    composable<T> { OpaqueScreen(content) }
}

@Composable
internal fun OpaqueScreen(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        content()
    }
}

private fun <T> openSpec(): FiniteAnimationSpec<T> = tween(NAV_OPEN_MILLIS, easing = NavOpenEasing)

private fun <T> closeSpec(): FiniteAnimationSpec<T> = tween(NAV_CLOSE_MILLIS, easing = NavCloseEasing)

private fun dimSpec(): FiniteAnimationSpec<Float> = tween(NAV_DIM_MILLIS, easing = LinearEasing)
