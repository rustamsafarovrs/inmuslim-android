package tj.rsdevteam.inmuslim.ui

import android.graphics.Color.TRANSPARENT
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import tj.rsdev.uicomponents.safeSidesAndBottom
import tj.rsdevteam.inmuslim.AppConst.NavShift
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Const
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.Router
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.feature.onboarding.ui.OnboardingScreen
import tj.rsdevteam.inmuslim.feature.tasbih.ui.calculator.TasbihScreen
import tj.rsdevteam.inmuslim.feature.tasbih.ui.entryhistory.TasbihEntryHistoryScreen
import tj.rsdevteam.inmuslim.feature.tasbih.ui.history.TasbihHistoryScreen
import tj.rsdevteam.inmuslim.feature.tasbih.ui.list.TasbihListScreen
import tj.rsdevteam.inmuslim.res.R
import tj.rsdevteam.inmuslim.ui.home.HomeScreen
import tj.rsdevteam.inmuslim.ui.notifications.NotificationsScreen
import tj.rsdevteam.inmuslim.ui.region.RegionScreen
import tj.rsdevteam.inmuslim.ui.settings.SettingsScreen
import tj.rsdevteam.inmuslim.utils.InAppUpdateManager
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var analytics: AnalyticsTracker

    private lateinit var inAppUpdateManager: InAppUpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            // Below Android 12 the app has no dark theme
            statusBarStyle = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT) {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && it.configuration.isNightModeActive
            },
        )

        val startDestination = getStartDestination()
        val openTasbihList = savedInstanceState == null && startDestination == Screen.Main &&
            intent.getBooleanExtra(Const.FROM_TASBIH_REMINDER, false)
        if (openTasbihList) {
            analytics.log(AnalyticsEvent.TasbihReminderOpened)
        }

        inAppUpdateManager = InAppUpdateManager(this, analytics)
        if (savedInstanceState == null) {
            inAppUpdateManager.checkForUpdate()
        }

        setContent {
            InmuslimTheme {
                val backStack = rememberNavBackStack(startDestination)
                val router = remember(backStack) { Router(backStack) }

                CompositionLocalProvider(LocalRouter provides router) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Navigation(openTasbihList)
                            TrackScreenViews(analytics)
                            UpdateDownloadedSnackbar(
                                isUpdateDownloaded = inAppUpdateManager.isUpdateDownloaded,
                                completeUpdate = { inAppUpdateManager.completeUpdate() },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .windowInsetsPadding(WindowInsets.safeSidesAndBottom),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackScreenViews(analytics: AnalyticsTracker) {
    val router = LocalRouter.current
    LaunchedEffect(key1 = router) {
        snapshotFlow { router.currentScreen }.collect { analytics.logScreenView(it.toAnalyticsScreen()) }
    }
}

@Composable
private fun UpdateDownloadedSnackbar(
    isUpdateDownloaded: Boolean,
    completeUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = stringResource(id = R.string.base_description_update_downloaded)
    val actionLabel = stringResource(id = R.string.base_action_update_install)

    LaunchedEffect(key1 = isUpdateDownloaded) {
        if (isUpdateDownloaded) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Indefinite,
            )
            if (result == SnackbarResult.ActionPerformed) {
                completeUpdate()
            }
        }
    }

    SnackbarHost(hostState = snackbarHostState, modifier = modifier)
}

@Composable
fun Navigation(openTasbihList: Boolean = false) {
    val router = LocalRouter.current
    val shift = with(LocalDensity.current) { NavShift.roundToPx() }
    NavDisplay(
        backStack = router.backStack,
        modifier = Modifier.background(Color.Black),
        onBack = { router.navigateUp() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { push(shift) },
        popTransitionSpec = { pop(shift) },
        predictivePopTransitionSpec = { pop(shift) },
        entryProvider = entryProvider {
            screen<Screen.Onboarding> { OnboardingScreen() }
            screen<Screen.Regions> { RegionScreen() }
            screen<Screen.Main> { HomeScreen() }
            screen<Screen.Settings> { SettingsScreen() }
            screen<Screen.Notifications> { NotificationsScreen() }
            screen<Screen.TasbihList> { TasbihListScreen() }
            screen<Screen.TasbihCalculator> { TasbihScreen(it.tasbihId) }
            screen<Screen.TasbihEntryHistory> { TasbihEntryHistoryScreen(it.tasbihId) }
            screen<Screen.TasbihHistory> { TasbihHistoryScreen() }
        },
    )
    if (openTasbihList) {
        LaunchedEffect(Unit) { router.navigate(Screen.TasbihList) }
    }
}

private fun MainActivity.getStartDestination(): Screen {
    return if (intent.getBooleanExtra(Const.OPEN_ONBOARDING, false)) {
        Screen.Onboarding
    } else {
        Screen.Main
    }
}
