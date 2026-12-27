package tj.rsdevteam.inmuslim.feature.fasting.ui

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdev.uicomponents.UiConst.TABULAR_NUMBERS
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTheme
import tj.rsdevteam.inmuslim.core.router.theme.Light14
import tj.rsdevteam.inmuslim.core.router.theme.Light22
import tj.rsdevteam.inmuslim.core.router.theme.Medium22
import tj.rsdevteam.inmuslim.core.router.theme.Regular15
import tj.rsdevteam.inmuslim.core.router.theme.SemiBold28
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.rememberIs24HourFormat
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_BORDER_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_CARD_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_CHANGE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_FADE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.UntrimmedLineHeight
import tj.rsdevteam.inmuslim.res.R

private enum class TimeStatus { PAST, NEXT, FUTURE }

@Composable
fun FastingCard(fasting: Fasting?, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = fasting,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { fadeIn(tween(FASTING_FADE_MILLIS)) togetherWith fadeOut(tween(FASTING_FADE_MILLIS)) },
        contentKey = { target -> target?.let { it.today == null } },
        label = "fasting",
    ) { target ->
        if (target == null) {
            // Without a width the card also shrinks sideways
            Spacer(modifier = Modifier.fillMaxWidth())
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FastingContent(target, modifier = Modifier.padding(top = 14.dp))
            }
        }
    }
}

@Composable
private fun FastingContent(fasting: Fasting, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val today = fasting.today
    val sunProgress = animateSunProgress(today?.progress ?: 0f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surfaceContainerLow.copy(alpha = FASTING_CARD_ALPHA), shape)
            .border(1.dp, scheme.outlineVariant.copy(alpha = FASTING_BORDER_ALPHA), shape),
    ) {
        Crossfade(
            targetState = fasting.isOver,
            modifier = Modifier
                .matchParentSize()
                .clip(shape),
            animationSpec = tween(FASTING_CHANGE_MILLIS),
            label = "ornament",
        ) { isOver ->
            FastingOrnament(
                isEve = today == null,
                isOver = isOver,
                isGolden = today?.phase != FastingPhase.FASTING,
                sunProgress = { sunProgress.value },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)) {
            AnimatedContent(
                targetState = fasting,
                transitionSpec = { fastingFade() },
                contentKey = { it.isOver },
                label = "day",
            ) { target ->
                Column(modifier = Modifier.padding(bottom = if (target.isTomorrowLarge) 8.dp else 12.dp)) {
                    when {
                        target.today == null -> EveGreeting(target.tomorrowDate)
                        target.isOver -> FinishedDay(target)
                        else -> {
                            SunLine(target.today.phase == FastingPhase.FASTING, sunProgress = { sunProgress.value })
                            TodayTimes(target.today)
                        }
                    }
                }
            }
            FastingRow(fasting)
        }
    }
}

@Composable
private fun animateSunProgress(progress: Float): State<Float> {
    var hasAppeared by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasAppeared = true }
    return animateFloatAsState(
        targetValue = if (hasAppeared) progress else 0f,
        animationSpec = tween(FASTING_CHANGE_MILLIS, easing = FastOutSlowInEasing),
        label = "sun",
    )
}

@Composable
private fun EveGreeting(tomorrowDate: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.base_title_ramadan_mubarak),
            style = SemiBold28.copy(lineHeight = 32.sp, letterSpacing = (-0.3).sp),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.base_other_first_fast, dayAndMonth(tomorrowDate)),
            style = Regular15.copy(lineHeight = 20.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TodayTimes(today: FastingDay) {
    val is24Hour = rememberIs24HourFormat()
    val isFasting = today.phase == FastingPhase.FASTING

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 4.dp, end = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        FastingTime(
            labelResId = R.string.base_title_fast_start,
            time = TimeUtils.formatTime(today.times.start, is24Hour),
            status = if (isFasting) TimeStatus.PAST else TimeStatus.NEXT,
            alignment = Alignment.Start,
        )
        FastingTime(
            labelResId = R.string.base_title_iftar,
            time = TimeUtils.formatTime(today.times.end, is24Hour),
            status = if (isFasting) TimeStatus.NEXT else TimeStatus.FUTURE,
            alignment = Alignment.End,
        )
    }
}

@Composable
private fun FastingTime(
    @StringRes labelResId: Int,
    time: String,
    status: TimeStatus,
    alignment: Alignment.Horizontal,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = alignment) {
        Text(
            text = stringResource(labelResId),
            style = Light14.copy(lineHeight = 18.sp, lineHeightStyle = UntrimmedLineHeight),
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
        AnimatedContent(
            targetState = time to status,
            transitionSpec = { fadeIn(tween(FASTING_FADE_MILLIS)) togetherWith fadeOut(tween(FASTING_FADE_MILLIS)) },
            contentAlignment = if (alignment == Alignment.End) Alignment.TopEnd else Alignment.TopStart,
            label = "time",
        ) { (text, textStatus) ->
            Text(
                text = text,
                style = (if (textStatus == TimeStatus.PAST) Light22 else Medium22).copy(
                    lineHeight = 30.sp,
                    lineHeightStyle = UntrimmedLineHeight,
                    letterSpacing = (-0.3).sp,
                    fontFeatureSettings = TABULAR_NUMBERS,
                ),
                color = when (textStatus) {
                    TimeStatus.NEXT -> scheme.primary
                    TimeStatus.PAST -> scheme.onSurfaceVariant
                    TimeStatus.FUTURE -> scheme.onSurface
                },
                maxLines = 1,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FastingCardBeforeFastDarkPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.BEFORE_FAST,
                    progress = 0f,
                ),
                tomorrow = FastingTimes(start = "05:47:00", end = "16:47:00"),
                todayDate = "2027-02-08",
                tomorrowDate = "2027-02-09",
            ),
        )
    }
}

@Preview
@Composable
private fun FastingCardFastingPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.FASTING,
                    progress = 0.6f,
                ),
                tomorrow = FastingTimes(start = "05:47:00", end = "16:47:00"),
                todayDate = "2027-02-08",
                tomorrowDate = "2027-02-09",
            ),
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FastingCardOverDarkPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.OVER,
                    progress = 1f,
                ),
                tomorrow = FastingTimes(start = "05:47:00", end = "16:47:00"),
                todayDate = "2027-02-08",
                tomorrowDate = "2027-02-09",
            ),
        )
    }
}

@Preview
@Composable
private fun FastingCardEvePreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = null,
                tomorrow = FastingTimes(start = "05:47:00", end = "16:47:00"),
                todayDate = "2027-02-07",
                tomorrowDate = "2027-02-08",
            ),
        )
    }
}

@Preview
@Composable
private fun FastingCardBeforeLastFastPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.BEFORE_FAST,
                    progress = 0f,
                ),
                tomorrow = null,
                todayDate = "2027-03-09",
                tomorrowDate = "2027-03-10",
            ),
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FastingCardLastFastDarkPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.FASTING,
                    progress = 0.6f,
                ),
                tomorrow = null,
                todayDate = "2027-03-09",
                tomorrowDate = "2027-03-10",
            ),
        )
    }
}

@Preview
@Composable
private fun FastingCardEidNightPreview() {
    InmuslimTheme {
        FastingCard(
            fasting = Fasting(
                today = FastingDay(
                    times = FastingTimes(start = "05:46:00", end = "16:47:00"),
                    phase = FastingPhase.OVER,
                    progress = 1f,
                ),
                tomorrow = null,
                todayDate = "2027-03-09",
                tomorrowDate = "2027-03-10",
            ),
        )
    }
}
