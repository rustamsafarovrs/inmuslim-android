package tj.rsdevteam.inmuslim.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tj.rsdev.uicomponents.bottomsheet.error.ErrorBottomSheet
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.router.theme.Light22
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.data.models.RamadanPeriod
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.feature.fasting.ui.FastingCard
import tj.rsdevteam.inmuslim.feature.fasting.ui.FastingSchedule
import tj.rsdevteam.inmuslim.res.R
import tj.rsdevteam.inmuslim.utils.findActivity
import tj.rsdevteam.inmuslim.utils.launchInAppReview

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

@Composable
fun HomeScreen() {
    val viewModel: HomeViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val router = LocalRouter.current

    val shouldRequestReview = state.shouldRequestReview
    LaunchedEffect(shouldRequestReview) {
        if (shouldRequestReview) {
            context.findActivity().launchInAppReview { viewModel.handleEvent(HomeUIEvent.ReviewShowed) }
        }
    }

    LifecycleStartEffect(viewModel) {
        viewModel.handleEvent(HomeUIEvent.DidStart)
        onStopOrDispose { viewModel.handleEvent(HomeUIEvent.DidStop) }
    }

    HomeScreen(
        state = state,
        didClickSettings = { router.navigate(Screen.Settings) },
        didClickTasbih = { router.navigate(Screen.TasbihList) },
        handleEvent = { viewModel.handleEvent(it) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    state: HomeScreenState,
    didClickSettings: () -> Unit = {},
    didClickTasbih: () -> Unit = {},
    handleEvent: (HomeUIEvent) -> Unit = {},
) {
    val errorState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HomeTopBar(scrollBehavior, didClickTasbih, didClickSettings) },
    ) { safeArea ->
        HomeContent(state = state, contentPadding = safeArea)
    }

    state.errorBottomSheetConfig?.let {
        ErrorBottomSheet(
            sheetState = errorState,
            errorBottomSheetConfig = it,
            dismiss = { handleEvent(HomeUIEvent.DismissDialog) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    didClickTasbih: () -> Unit,
    didClickSettings: () -> Unit,
) {
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.app_name), style = Light22) },
        actions = {
            IconButton(onClick = didClickTasbih) {
                Icon(
                    painter = painterResource(R.drawable.ic_tasbih_24),
                    contentDescription = stringResource(R.string.tasbih_title_tasbih),
                )
            }
            IconButton(onClick = didClickSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_24),
                    contentDescription = stringResource(R.string.common_title_settings),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun HomeContent(state: HomeScreenState, contentPadding: PaddingValues) {
    val timing = state.timing
    val hero = state.hero
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp),
    ) {
        if (timing != null && hero != null) {
            PrayerHeroCard(hero = hero, modifier = Modifier.padding(top = 4.dp))
            FastingCard(fasting = state.fasting)
            HomeSchedule(
                timing = timing,
                statuses = state.statuses,
                modifier = Modifier.padding(top = 14.dp),
            )
        } else if (state.showLoading) {
            HomeSkeleton(modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview
@Composable
private fun HomeScreenActivePreview() {
    val timing = Timing(
        fajr = "05:00",
        sunrise = "06:30",
        zuhr = "12:30",
        asr = "16:00",
        sunset = "18:30",
        maghrib = "18:45",
        isha = "20:00",
    )
    val hero = PrayerSchedule.heroAt(timing = timing, nowInSeconds = 17 * 3600)
    InmuslimTheme {
        HomeScreen(
            state = HomeScreenState(
                timing = timing,
                hero = hero,
                statuses = PrayerSchedule.statusesAt(timing = timing, hero = hero, nowInSeconds = 17 * 3600),
            ),
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenActiveDarkPreview() {
    val timing = Timing(
        fajr = "05:00",
        sunrise = "06:30",
        zuhr = "12:30",
        asr = "16:00",
        sunset = "18:30",
        maghrib = "18:45",
        isha = "20:00",
    )
    val hero = PrayerSchedule.heroAt(timing = timing, nowInSeconds = 17 * 3600)
    InmuslimTheme {
        HomeScreen(
            state = HomeScreenState(
                timing = timing,
                hero = hero,
                statuses = PrayerSchedule.statusesAt(timing = timing, hero = hero, nowInSeconds = 17 * 3600),
            ),
        )
    }
}

@Preview
@Composable
private fun HomeScreenBetweenPrayersPreview() {
    val timing = Timing(
        fajr = "05:00",
        sunrise = "06:30",
        zuhr = "12:30",
        asr = "16:00",
        sunset = "18:30",
        maghrib = "18:45",
        isha = "20:00",
    )
    val hero = PrayerSchedule.heroAt(timing = timing, nowInSeconds = 9 * 3600)
    InmuslimTheme {
        HomeScreen(
            state = HomeScreenState(
                timing = timing,
                hero = hero,
                statuses = PrayerSchedule.statusesAt(timing = timing, hero = hero, nowInSeconds = 9 * 3600),
            ),
        )
    }
}

@Preview
@Composable
private fun HomeScreenRamadanPreview() {
    val timing = Timing(
        fajr = "05:00",
        sunrise = "06:30",
        zuhr = "12:30",
        asr = "16:00",
        sunset = "18:30",
        maghrib = "18:45",
        isha = "20:00",
        ramadan = RamadanPeriod(
            today = FastingTimes(start = "05:00", end = "18:45"),
            tomorrow = FastingTimes(start = "05:01", end = "18:45"),
        ),
    )
    val hero = PrayerSchedule.heroAt(timing = timing, nowInSeconds = 17 * 3600)
    InmuslimTheme {
        HomeScreen(
            state = HomeScreenState(
                timing = timing,
                hero = hero,
                statuses = PrayerSchedule.statusesAt(timing = timing, hero = hero, nowInSeconds = 17 * 3600),
                fasting = FastingSchedule.fastingAt(
                    timing = timing,
                    todayDate = "2027-02-08",
                    tomorrowDate = "2027-02-09",
                    nowInSeconds = 17 * 3600,
                ),
            ),
        )
    }
}

@Preview
@Composable
private fun HomeScreenLoadingPreview() {
    InmuslimTheme {
        HomeScreen(state = HomeScreenState(showLoading = true))
    }
}
