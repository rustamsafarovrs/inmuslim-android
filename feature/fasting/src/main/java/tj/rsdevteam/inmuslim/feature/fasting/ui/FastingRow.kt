package tj.rsdevteam.inmuslim.feature.fasting.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdev.uicomponents.StarBadge
import tj.rsdev.uicomponents.UiConst.TABULAR_NUMBERS
import tj.rsdev.uicomponents.isDarkScheme
import tj.rsdevteam.inmuslim.core.router.theme.Light14
import tj.rsdevteam.inmuslim.core.router.theme.Medium16
import tj.rsdevteam.inmuslim.core.router.theme.Medium22
import tj.rsdevteam.inmuslim.core.router.theme.Regular14
import tj.rsdevteam.inmuslim.core.router.theme.Regular16
import tj.rsdevteam.inmuslim.core.router.theme.SemiBold16
import tj.rsdevteam.inmuslim.core.utils.DateUtils
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.rememberIs24HourFormat
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.EID_BORDER_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.EID_NIGHT_ROW_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.EID_ROW_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_CHANGE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_FADE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_ROW_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_ROW_HIGHLIGHT_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GoldDark
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GoldLight
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.OnGoldDark
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SUN_RISE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SUN_SET_MILLIS
import tj.rsdevteam.inmuslim.res.R

@Composable
internal fun FastingRow(fasting: Fasting) {
    val scheme = MaterialTheme.colorScheme
    val gold = if (isDarkScheme()) GoldDark else GoldLight
    val isEid = fasting.tomorrow == null
    val container = animateRowColor(
        when {
            isEid -> gold.copy(alpha = if (fasting.isOver) EID_NIGHT_ROW_ALPHA else EID_ROW_ALPHA)
            fasting.today == null || fasting.isOver -> scheme.primaryContainer.copy(alpha = FASTING_ROW_HIGHLIGHT_ALPHA)
            else -> scheme.surfaceContainerHigh.copy(alpha = FASTING_ROW_ALPHA)
        },
    )
    val border = animateRowColor(gold.copy(alpha = if (isEid) EID_BORDER_ALPHA else 0f))
    AnimatedContent(
        targetState = fasting,
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .rowBackground(container, border)
            .semantics(mergeDescendants = true) {},
        transitionSpec = { fastingFade() },
        contentAlignment = Alignment.CenterStart,
        contentKey = { target -> target.tomorrow?.let { target.isOver } },
        label = "row",
    ) { target ->
        val date = dayAndMonth(target.tomorrowDate)
        when {
            target.tomorrow == null -> EidRow(isEidNight = target.isOver, date = date)
            target.today == null -> EveRow(target.tomorrow)
            else -> TomorrowRow(target.tomorrow, date, isLarge = target.isOver)
        }
    }
}

@Composable
private fun TomorrowRow(tomorrow: FastingTimes, date: String, isLarge: Boolean) {
    val scheme = MaterialTheme.colorScheme
    DayTimes(
        times = tomorrow,
        label = stringResource(R.string.base_other_tomorrow, date),
        timeStyle = if (isLarge) {
            Medium22.copy(color = scheme.onPrimaryContainer, lineHeight = 30.sp)
        } else {
            Regular16.copy(color = scheme.onSurface)
        },
        labelColor = if (isLarge) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        modifier = Modifier
            .heightIn(min = if (isLarge) 56.dp else 44.dp)
            .wrapContentHeight()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun EidRow(isEidNight: Boolean, date: String) {
    val scheme = MaterialTheme.colorScheme
    val isDark = isDarkScheme()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(start = 6.dp, top = 6.dp, end = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StarBadge(color = if (isDark) GoldDark else GoldLight, filled = true, size = 32.dp, corner = 3.dp) {
            Icon(
                painter = painterResource(R.drawable.ic_isha_filled_24),
                contentDescription = null,
                tint = if (isDark) OnGoldDark else Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
        AnimatedContent(
            targetState = isEidNight,
            modifier = Modifier.weight(1f),
            transitionSpec = { fadeIn(tween(FASTING_FADE_MILLIS)) togetherWith fadeOut(tween(FASTING_FADE_MILLIS)) },
            contentAlignment = Alignment.CenterStart,
            label = "eid",
        ) { isNight ->
            Text(
                text = stringResource(
                    if (isNight) R.string.base_title_eid_mubarak else R.string.base_title_eid_tomorrow,
                ),
                style = if (isNight) SemiBold16 else Medium16,
                color = scheme.onSurface,
            )
        }
        Text(text = date, style = Regular14, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun EveRow(tomorrow: FastingTimes) {
    val is24Hour = rememberIs24HourFormat()
    val color = MaterialTheme.colorScheme.onPrimaryContainer
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
    ) {
        EveTime(R.string.base_title_fast_start, TimeUtils.formatTime(tomorrow.start, is24Hour), color)
        EveTime(R.string.base_title_iftar, TimeUtils.formatTime(tomorrow.end, is24Hour), color)
    }
}

@Composable
private fun EveTime(@StringRes labelResId: Int, time: String, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(text = stringResource(labelResId), style = Light14, color = color, modifier = Modifier.alignByBaseline())
        Text(
            text = time,
            style = Medium16.copy(letterSpacing = (-0.3).sp, fontFeatureSettings = TABULAR_NUMBERS),
            color = color,
            maxLines = 1,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

private fun Modifier.rowBackground(color: State<Color>, border: State<Color>) = drawBehind {
    val line = 1.dp.toPx()
    drawRoundRect(color.value, cornerRadius = CornerRadius(16.dp.toPx()))
    drawRoundRect(
        color = border.value,
        topLeft = Offset(line / 2, line / 2),
        size = Size(size.width - line, size.height - line),
        cornerRadius = CornerRadius(16.dp.toPx() - line / 2),
        style = Stroke(line),
    )
}

@Composable
private fun animateRowColor(color: Color): State<Color> =
    animateColorAsState(targetValue = color, animationSpec = tween(FASTING_CHANGE_MILLIS), label = "row")

internal fun fastingFade() = ContentTransform(
    targetContentEnter = fadeIn(tween(SUN_RISE_MILLIS, delayMillis = SUN_SET_MILLIS)),
    initialContentExit = fadeOut(tween(SUN_SET_MILLIS)),
    sizeTransform = SizeTransform(clip = false) { _, _ -> tween(FASTING_CHANGE_MILLIS) },
)

internal fun dayAndMonth(isoDate: String): String = DateUtils.formatDateTime(
    dateTime = isoDate,
    resultPattern = DateUtils.HUMAN_DAY_AND_MONTH,
    dateTimePattern = DateUtils.ISO_DATE,
).orEmpty()
