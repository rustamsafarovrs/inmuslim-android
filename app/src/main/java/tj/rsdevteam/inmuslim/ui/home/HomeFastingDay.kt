package tj.rsdevteam.inmuslim.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdev.uicomponents.UiConst.TABULAR_NUMBERS
import tj.rsdevteam.inmuslim.AppConst.UntrimmedLineHeight
import tj.rsdevteam.inmuslim.core.router.theme.Light14
import tj.rsdevteam.inmuslim.core.router.theme.Light20
import tj.rsdevteam.inmuslim.core.router.theme.Regular14
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.res.R
import kotlin.math.max

@Composable
fun FinishedDay(fasting: Fasting) {
    val today = fasting.today ?: return
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = Light14.copy(color = color, lineHeight = 18.sp, lineHeightStyle = UntrimmedLineHeight)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (fasting.isTomorrowLarge) 76.dp else 84.dp)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = stringResource(R.string.base_title_fast_start), style = labelStyle)
            Text(text = stringResource(R.string.base_title_iftar), style = labelStyle)
        }
        DayTimes(
            times = today.times,
            label = stringResource(R.string.base_other_today, dayAndMonth(fasting.todayDate)),
            timeStyle = Light20.copy(color = color, lineHeight = 28.sp),
            labelColor = color,
        )
    }
}

@Composable
fun DayTimes(
    times: FastingTimes,
    label: String,
    timeStyle: TextStyle,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    val is24Hour = LocalContext.current.is24HourFormat()

    Layout(
        content = {
            DayTime(R.string.base_title_fast_start, TimeUtils.formatTime(times.start, is24Hour), timeStyle)
            Text(text = label, style = Regular14, color = labelColor, textAlign = TextAlign.Center)
            DayTime(R.string.base_title_iftar, TimeUtils.formatTime(times.end, is24Hour), timeStyle)
        },
        modifier = modifier.fillMaxWidth(),
    ) { (startText, dateText, endText), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = 8.dp.roundToPx()
        val width = constraints.maxWidth
        val start = startText.measure(loose)
        val end = endText.measure(loose)
        val room = width - start.width - end.width - 2 * gap
        // Large fonts leave no room between the times, the date goes below them
        val isBelow = room < dateText.minIntrinsicWidth(Constraints.Infinity)
        val date = dateText.measure(loose.copy(maxWidth = if (isBelow) width else room))
        val height = if (isBelow) start.height + date.height else max(start.height, date.height)
        layout(width, height) {
            val timeY = if (isBelow) 0 else (height - start.height) / 2
            start.place(0, timeY)
            end.place(width - end.width, timeY)
            if (isBelow) {
                date.place((width - date.width) / 2, start.height)
            } else {
                date.place(start.width + gap + (room - date.width) / 2, (height - date.height) / 2)
            }
        }
    }
}

@Composable
private fun DayTime(@StringRes labelResId: Int, time: String, style: TextStyle) {
    val label = stringResource(labelResId)
    Text(
        text = time,
        style = style.copy(
            lineHeightStyle = UntrimmedLineHeight,
            letterSpacing = (-0.3).sp,
            fontFeatureSettings = TABULAR_NUMBERS,
        ),
        maxLines = 1,
        modifier = Modifier.semantics { contentDescription = "$label $time" },
    )
}
