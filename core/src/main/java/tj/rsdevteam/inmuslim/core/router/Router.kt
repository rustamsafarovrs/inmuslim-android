package tj.rsdevteam.inmuslim.core.router

import androidx.compose.runtime.compositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * Created by Rustam Safarov on 2/28/26.
 * github.com/rustamsafarovrs
 */

class Router(private val stack: NavBackStack<NavKey>) {

    val backStack: List<NavKey> get() = stack

    val currentScreen: Screen get() = stack.last() as Screen

    val canNavigateUp: Boolean get() = stack.size > 1

    fun navigate(route: Screen) {
        // a second tap before the first push settles would put the same key on the stack twice
        if (stack.last() != route) stack.add(route)
    }

    fun navigateUp(): Boolean {
        if (!canNavigateUp) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun navigateAsRoot(route: Screen) {
        stack.add(route)
        stack.subList(0, stack.lastIndex).clear()
    }
}

val LocalRouter = compositionLocalOf<Router> {
    error("Router not provided")
}
