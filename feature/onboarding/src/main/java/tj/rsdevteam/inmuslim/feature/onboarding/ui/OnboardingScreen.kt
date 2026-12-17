package tj.rsdevteam.inmuslim.feature.onboarding.ui

import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tj.rsdev.uicomponents.notificationToggle
import tj.rsdevteam.inmuslim.core.router.LocalRouter
import tj.rsdevteam.inmuslim.core.router.Screen
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.router.theme.Medium16
import tj.rsdevteam.inmuslim.core.utils.AppLanguage
import tj.rsdevteam.inmuslim.core.utils.setAppLanguage
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.ENTER_DELAY_MILLIS
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.ENTER_MILLIS
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.EXIT_MILLIS
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.EmphasizedDecelerate
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.StepOffset
import tj.rsdevteam.inmuslim.res.R

@Composable
fun OnboardingScreen() {
    val router = LocalRouter.current
    val context = LocalContext.current
    val viewModel: OnboardingViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = AppLanguage.of(LocalConfiguration.current)
    val snackbarHostState = remember { SnackbarHostState() }

    OnboardingScreen(
        state = state,
        language = language,
        canChangeLanguage = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        snackbarHostState = snackbarHostState,
        handleEvent = viewModel::handleEvent,
        didSelectLanguage = {
            if (it != language && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                viewModel.handleEvent(OnboardingUIEvent.DidSelectLanguage(it))
                context.setAppLanguage(it)
            }
        },
        didClickStart = {
            viewModel.handleEvent(OnboardingUIEvent.DidClickStart)
            router.navigateAsRoot(Screen.Main)
        },
        didToggleKahfReminder = notificationToggle(
            isOn = state.isKahfReminderEnabled,
            snackbarHostState = snackbarHostState,
            didToggle = { viewModel.handleEvent(OnboardingUIEvent.DidToggleKahfReminder) },
            didDeny = { viewModel.handleEvent(OnboardingUIEvent.DidDenyKahfReminderPermission) },
        ),
        didToggleTasbihReminder = notificationToggle(
            isOn = state.isTasbihReminderEnabled,
            snackbarHostState = snackbarHostState,
            didToggle = { viewModel.handleEvent(OnboardingUIEvent.DidToggleTasbihReminder) },
            didDeny = { viewModel.handleEvent(OnboardingUIEvent.DidDenyTasbihReminderPermission) },
        ),
    )
}

@Composable
private fun OnboardingScreen(
    state: OnboardingScreenState,
    language: AppLanguage,
    canChangeLanguage: Boolean,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    handleEvent: (OnboardingUIEvent) -> Unit = {},
    didSelectLanguage: (AppLanguage) -> Unit = {},
    didClickStart: () -> Unit = {},
    didToggleKahfReminder: () -> Unit = {},
    didToggleTasbihReminder: () -> Unit = {},
) {
    BackHandler(enabled = state.step != OnboardingStep.WELCOME) { handleEvent(OnboardingUIEvent.DidClickBack) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        OnboardingTopBar(step = state.step, didClickBack = { handleEvent(OnboardingUIEvent.DidClickBack) })
        val offset = with(LocalDensity.current) { StepOffset.roundToPx() }
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { stepTransition(offset) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "step",
        ) { step ->
            when (step) {
                OnboardingStep.WELCOME -> WelcomeStep(language, canChangeLanguage, didSelectLanguage)
                OnboardingStep.CITY -> CityStep(state, handleEvent)
                OnboardingStep.SETUP ->
                    SetupStep(state, handleEvent, didToggleKahfReminder, didToggleTasbihReminder)
                OnboardingStep.READY -> ReadyStep(state.selectedRegion?.name, language, state.timing)
            }
        }
        SnackbarHost(snackbarHostState)
        val isLast = state.step == OnboardingStep.entries.last()
        Button(
            onClick = { if (isLast) didClickStart() else handleEvent(OnboardingUIEvent.DidClickContinue) },
            enabled = state.canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 20.dp)
                .height(56.dp),
        ) {
            Text(
                text = stringResource(
                    if (isLast) R.string.base_action_get_started else R.string.common_action_continue,
                ),
                style = Medium16,
            )
        }
    }
}

private fun AnimatedContentTransitionScope<OnboardingStep>.stepTransition(offset: Int): ContentTransform {
    val direction = if (targetState > initialState) 1 else -1
    val enter = fadeIn(tween(durationMillis = ENTER_MILLIS, delayMillis = ENTER_DELAY_MILLIS)) +
        slideInHorizontally(tween(durationMillis = ENTER_MILLIS, easing = EmphasizedDecelerate)) { direction * offset }
    return enter togetherWith fadeOut(tween(durationMillis = EXIT_MILLIS))
}

@Composable
private fun OnboardingTopBar(step: OnboardingStep, didClickBack: () -> Unit) {
    val steps = OnboardingStep.entries
    val progress = stringResource(R.string.base_other_onboarding_step, step.ordinal + 1, steps.size)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 4.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (step == OnboardingStep.WELCOME) {
            Spacer(modifier = Modifier.size(48.dp))
        } else {
            IconButton(onClick = didClickBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back_24),
                    contentDescription = stringResource(R.string.common_action_back),
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics {
                    contentDescription = progress
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = step.ordinal + 1f,
                        range = 1f..steps.size.toFloat(),
                        steps = steps.size - 2,
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            steps.forEach { item ->
                val color by animateColorAsState(
                    targetValue = if (item <= step) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    label = "segment",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(color, RoundedCornerShape(2.dp)),
                )
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingWelcomePreview() {
    InmuslimTheme {
        OnboardingScreen(
            state = OnboardingScreenState(),
            language = AppLanguage.TAJIK,
            canChangeLanguage = true,
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OnboardingWelcomeDarkPreview() {
    InmuslimTheme {
        OnboardingScreen(
            state = OnboardingScreenState(),
            language = AppLanguage.RUSSIAN,
            canChangeLanguage = true,
        )
    }
}

@Preview
@Composable
private fun OnboardingCityPreview() {
    InmuslimTheme {
        OnboardingScreen(
            state = OnboardingScreenState(
                step = OnboardingStep.CITY,
                regions = listOf(
                    Region(id = 1, name = "Бохтар"),
                    Region(id = 4, name = "Душанбе"),
                    Region(id = 15, name = "Хуҷанд"),
                ),
                selectedRegionId = 4,
            ),
            language = AppLanguage.TAJIK,
            canChangeLanguage = true,
        )
    }
}

@Preview
@Composable
private fun OnboardingSetupPreview() {
    InmuslimTheme {
        OnboardingScreen(
            state = OnboardingScreenState(
                step = OnboardingStep.SETUP,
                isKahfReminderEnabled = false,
                isTasbihReminderEnabled = true,
                tasbihReminderMinutes = 21 * 60,
            ),
            language = AppLanguage.TAJIK,
            canChangeLanguage = true,
        )
    }
}

@Preview
@Composable
private fun OnboardingReadyPreview() {
    InmuslimTheme {
        OnboardingScreen(
            state = OnboardingScreenState(
                step = OnboardingStep.READY,
                regions = listOf(Region(id = 4, name = "Душанбе")),
                selectedRegionId = 4,
                timing = Timing(
                    fajr = "05:41",
                    sunrise = "07:08",
                    zuhr = "12:31",
                    asr = "15:12",
                    sunset = "17:00",
                    maghrib = "17:15",
                    isha = "18:43",
                ),
            ),
            language = AppLanguage.ENGLISH,
            canChangeLanguage = true,
        )
    }
}
