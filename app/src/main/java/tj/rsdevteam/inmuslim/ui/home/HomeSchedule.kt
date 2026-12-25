package tj.rsdevteam.inmuslim.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdev.uicomponents.Prayer
import tj.rsdev.uicomponents.PrayerIcon
import tj.rsdev.uicomponents.StarBadge
import tj.rsdev.uicomponents.UiConst.ArabicFontFamily
import tj.rsdev.uicomponents.UiConst.TABULAR_NUMBERS
import tj.rsdev.uicomponents.highlightColors
import tj.rsdev.uicomponents.segmentShape
import tj.rsdev.uicomponents.timeOf
import tj.rsdevteam.inmuslim.AppConst.PrayerGroups
import tj.rsdevteam.inmuslim.AppConst.SunEvents
import tj.rsdevteam.inmuslim.core.router.theme.Light13
import tj.rsdevteam.inmuslim.core.router.theme.Light17
import tj.rsdevteam.inmuslim.core.router.theme.Light20
import tj.rsdevteam.inmuslim.core.router.theme.Medium20
import tj.rsdevteam.inmuslim.core.router.theme.Regular15
import tj.rsdevteam.inmuslim.core.router.theme.Regular17
import tj.rsdevteam.inmuslim.core.router.theme.SemiBold11
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.res.R

@Composable
fun HomeSchedule(
    timing: Timing,
    statuses: Map<Prayer, PrayerStatus>,
    modifier: Modifier = Modifier,
) {
    val is24Hour = LocalContext.current.is24HourFormat()

    Column(modifier = modifier) {
        PrayerGroups.forEachIndexed { index, group ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                group.forEachIndexed { i, prayer ->
                    PrayerRow(
                        prayer = prayer,
                        time = TimeUtils.formatTime(timing.timeOf(prayer), is24Hour),
                        status = statuses[prayer] ?: PrayerStatus.FUTURE,
                        shape = segmentShape(i, group.size),
                    )
                }
            }
            SunEvents.getOrNull(index)?.let { SunEvent(it, TimeUtils.formatTime(timing.timeOf(it), is24Hour)) }
        }
    }
}

@Composable
private fun SunEvent(prayer: Prayer, time: String) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        PrayerIcon(prayer, tint = color)
        Text(
            text = "${stringResource(prayer.nameResId)} · $time",
            style = Light13.copy(
                lineHeight = 18.sp,
                fontFeatureSettings = TABULAR_NUMBERS,
            ),
            color = color,
        )
    }
}

@Composable
private fun PrayerRow(prayer: Prayer, time: String, status: PrayerStatus, shape: Shape) {
    val scheme = MaterialTheme.colorScheme
    val highlight = highlightColors()
    val isNow = status == PrayerStatus.NOW
    val isPast = status == PrayerStatus.PAST
    val container = if (isNow) highlight.container else scheme.surfaceContainerLow
    val content = when {
        isNow -> highlight.content
        isPast -> scheme.onSurfaceVariant
        else -> scheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (isNow) 72.dp else 64.dp)
            .background(container, shape)
            .then(if (status == PrayerStatus.NEXT) Modifier.border(2.dp, scheme.primary, shape) else Modifier)
            .padding(start = 8.dp, top = 4.dp, end = 20.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RowLead(prayer, status, container, content)
        RowTitle(prayer, status, content, container, modifier = Modifier.weight(1f))
        Text(
            text = time,
            style = (if (isPast) Light20 else Medium20).copy(
                lineHeight = 28.sp,
                letterSpacing = (-0.3).sp,
                fontFeatureSettings = TABULAR_NUMBERS,
            ),
            color = if (status == PrayerStatus.NEXT) scheme.primary else content,
            maxLines = 1,
        )
    }
}

@Composable
private fun RowLead(prayer: Prayer, status: PrayerStatus, container: Color, content: Color) {
    val scheme = MaterialTheme.colorScheme
    when (status) {
        PrayerStatus.NOW -> StarBadge(color = content, filled = true) { PrayerIcon(prayer, tint = container) }
        PrayerStatus.NEXT -> StarBadge(color = scheme.primary, filled = false) {
            PrayerIcon(prayer, tint = scheme.primary)
        }
        else -> Box(
            modifier = Modifier
                .size(48.dp)
                .background(scheme.surfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            PrayerIcon(prayer, tint = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RowTitle(
    prayer: Prayer,
    status: PrayerStatus,
    content: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(prayer.nameResId),
                style = (if (status == PrayerStatus.PAST) Light17 else Regular17).copy(lineHeight = 22.sp),
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            when (status) {
                PrayerStatus.NOW -> StatusTag(R.string.base_other_tag_now, color = content, solidContent = container)
                PrayerStatus.NEXT -> StatusTag(R.string.base_other_tag_next, color = MaterialTheme.colorScheme.primary)
                else -> Unit
            }
        }
        Text(
            text = stringResource(prayer.arabicResId),
            style = Regular15.copy(fontFamily = ArabicFontFamily, lineHeight = 20.sp),
            color = if (status == PrayerStatus.NOW) content else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StatusTag(textResId: Int, color: Color, solidContent: Color? = null) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (solidContent != null) {
        Modifier.background(color, shape)
    } else {
        Modifier.border(1.5.dp, color, shape)
    }
    Box(
        modifier = Modifier
            .height(20.dp)
            .then(background)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(textResId),
            style = SemiBold11.copy(letterSpacing = 0.6.sp),
            color = solidContent ?: color,
            maxLines = 1,
        )
    }
}
