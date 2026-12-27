package tj.rsdevteam.inmuslim.ui.region

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tj.rsdev.uicomponents.CitySearchField
import tj.rsdev.uicomponents.MessageState
import tj.rsdev.uicomponents.ProgressIndicator
import tj.rsdev.uicomponents.RegionList
import tj.rsdev.uicomponents.TextButton
import tj.rsdev.uicomponents.safeSidesAndBottom
import tj.rsdev.uicomponents.toErrorText
import tj.rsdevteam.inmuslim.core.BaseState
import tj.rsdevteam.inmuslim.core.resolve
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.router.theme.Medium16
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.res.R
import tj.rsdevteam.inmuslim.ui.settings.SettingsTopBar
import java.net.UnknownHostException

/**
 * Created by Rustam Safarov on 14/08/23.
 * github.com/rustamsafarovrs
 */

@Composable
fun RegionScreen() {
    val router = LocalRouter.current
    val viewModel: RegionViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    RegionScreen(
        state = state,
        handleEvent = viewModel::handleEvent,
        didClickBack = { router.navigateUp() },
        didClickSave = {
            viewModel.handleEvent(RegionUIEvent.DidClickSave)
            router.navigateAsRoot(Screen.Main)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegionScreen(
    state: RegionScreenState,
    handleEvent: (RegionUIEvent) -> Unit = {},
    didClickBack: () -> Unit = {},
    didClickSave: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        topBar = { SettingsTopBar(R.string.base_title_your_city, scrollBehavior, didClickBack) },
        bottomBar = { SaveButton(enabled = state.canSave, didClick = didClickSave) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { safeArea ->
        Column(
            modifier = Modifier
                .padding(safeArea)
                .fillMaxSize(),
        ) {
            CitySearchField(
                query = state.query,
                onQueryChange = { handleEvent(RegionUIEvent.DidChangeQuery(it)) },
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 12.dp),
            )
            RegionContent(state, handleEvent)
        }
    }
}

@Composable
private fun RegionContent(state: RegionScreenState, handleEvent: (RegionUIEvent) -> Unit) {
    val regions = state.visibleRegions
    when {
        state.base.isLoading -> ProgressIndicator()
        state.regions.isEmpty() && state.base.error != null -> MessageState(
            iconResId = R.drawable.ic_brightness_alert_24,
            title = state.base.error.toErrorText().resolve(),
        ) {
            TextButton(title = stringResource(R.string.common_action_retry)) {
                handleEvent(RegionUIEvent.DidClickRetry)
            }
        }

        regions.isEmpty() && state.query.isNotBlank() -> MessageState(
            iconResId = R.drawable.ic_search_24,
            title = stringResource(R.string.base_other_no_city_found),
        )

        else -> {
            // Opens with the saved city in view, a couple of rows below the top
            val currentIndex = regions.indexOfFirst { it.id == state.currentRegionId }
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentIndex - 2).coerceAtLeast(0))
            RegionList(
                regions = regions,
                selectedRegionId = state.selectedRegionId,
                didSelect = { handleEvent(RegionUIEvent.DidSelectRegion(it)) },
                currentRegionId = state.currentRegionId,
                state = listState,
            )
        }
    }
}

@Composable
private fun SaveButton(enabled: Boolean, didClick: () -> Unit) {
    Button(
        onClick = didClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeSidesAndBottom)
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 20.dp)
            .height(56.dp),
    ) {
        Text(text = stringResource(R.string.common_action_save), style = Medium16)
    }
}

@Preview
@Composable
private fun RegionScreenPreview() {
    InmuslimTheme {
        RegionScreen(
            state = RegionScreenState(
                regions = listOf(
                    Region(id = 1, name = "Бохтар"),
                    Region(id = 4, name = "Душанбе"),
                    Region(id = 9, name = "Истаравшан"),
                    Region(id = 12, name = "Кӯлоб"),
                    Region(id = 15, name = "Хуҷанд"),
                ),
                currentRegionId = 4,
                selectedRegionId = 4,
            ),
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegionScreenChangedDarkPreview() {
    InmuslimTheme {
        RegionScreen(
            state = RegionScreenState(
                regions = listOf(
                    Region(id = 1, name = "Бохтар"),
                    Region(id = 4, name = "Душанбе"),
                    Region(id = 9, name = "Истаравшан"),
                    Region(id = 12, name = "Кӯлоб"),
                    Region(id = 15, name = "Хуҷанд"),
                ),
                currentRegionId = 4,
                selectedRegionId = 15,
            ),
        )
    }
}

@Preview
@Composable
private fun RegionScreenErrorPreview() {
    InmuslimTheme {
        RegionScreen(
            state = RegionScreenState(base = BaseState(error = UnknownHostException()), currentRegionId = 4),
        )
    }
}
