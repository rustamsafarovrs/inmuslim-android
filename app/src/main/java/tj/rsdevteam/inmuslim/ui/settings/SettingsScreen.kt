package tj.rsdevteam.inmuslim.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tj.rsdevteam.inmuslim.core.config.BuildVars
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimShapes
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.router.theme.Light14
import tj.rsdevteam.inmuslim.core.router.theme.Medium11
import tj.rsdevteam.inmuslim.res.R
import tj.rsdevteam.inmuslim.utils.Utils

/**
 * Created by Rustam Safarov on 8/19/23.
 * github.com/rustamsafarovrs
 */

@Composable
fun SettingsScreen() {
    val router = LocalRouter.current
    val context = LocalContext.current
    val viewModel: SettingsViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        handleEvent = viewModel::handleEvent,
        didClickBack = { router.navigateUp() },
        didClickRegion = {
            viewModel.handleEvent(SettingsUIEvent.DidClickRegion)
            router.navigate(Screen.Regions)
        },
        didClickLanguage = {
            viewModel.handleEvent(SettingsUIEvent.DidClickLanguage)
            Utils.openLanguageSettings(context)
        },
        didClickNotifications = {
            viewModel.handleEvent(SettingsUIEvent.DidClickNotifications)
            router.navigate(Screen.Notifications)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    state: SettingsScreenState,
    handleEvent: (SettingsUIEvent) -> Unit = {},
    didClickBack: () -> Unit = {},
    didClickRegion: () -> Unit = {},
    didClickLanguage: () -> Unit = {},
    didClickNotifications: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        topBar = { SettingsTopBar(R.string.common_title_settings, scrollBehavior, didClickBack) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(state = rememberScrollState())
                .fillMaxSize(),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SettingsSection(R.string.common_title_general) {
                SettingItem(
                    iconResId = R.drawable.ic_location_on_24,
                    title = stringResource(R.string.base_action_change_region),
                    desc = stringResource(R.string.base_description_change_region),
                    didClick = didClickRegion,
                    showDivider = true,
                )
                SettingItem(
                    iconResId = R.drawable.ic_dictionary_24,
                    title = stringResource(R.string.common_action_change_language),
                    desc = stringResource(R.string.common_description_change_language),
                    didClick = didClickLanguage,
                    showDivider = true,
                )
                SettingItem(
                    iconResId = R.drawable.ic_notifications_24,
                    title = stringResource(R.string.common_title_notifications),
                    desc = stringResource(R.string.common_description_notifications),
                    didClick = didClickNotifications,
                )
            }
            SettingsSection(R.string.tasbih_title_tasbih) {
                SwitchSettingItem(
                    iconResId = R.drawable.outline_mobile_vibrate_24,
                    titleResId = R.string.tasbih_title_haptic,
                    descResId = R.string.tasbih_description_haptic,
                    checked = state.isHapticEnabled,
                    onToggle = { handleEvent(SettingsUIEvent.DidToggleHaptic) },
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            TimingSourceNote()
            Spacer(modifier = Modifier.height(32.dp))
            VersionLabel(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun VersionLabel(modifier: Modifier = Modifier) {
    Text(
        text = "Version ${BuildVars.VERSION_NAME} (${BuildVars.VERSION_CODE})",
        style = Medium11,
        color = MaterialTheme.colorScheme.outline,
        modifier = modifier.padding(bottom = 16.dp),
    )
}

@Composable
private fun TimingSourceNote() {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = InmuslimShapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_brightness_alert_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.base_description_timing_source),
                style = Light14.copy(
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    InmuslimTheme {
        SettingsScreen(state = SettingsScreenState(isHapticEnabled = true))
    }
}
