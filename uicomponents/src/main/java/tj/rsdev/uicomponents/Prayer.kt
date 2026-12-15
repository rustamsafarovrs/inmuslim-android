package tj.rsdev.uicomponents

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.res.R

enum class Prayer(
    @StringRes val nameResId: Int,
    @StringRes val arabicResId: Int,
    @DrawableRes val iconResId: Int,
) {
    FAJR(R.string.base_prayer_fajr, R.string.base_prayer_fajr_arabic, R.drawable.ic_fajr_24),
    SUNRISE(R.string.base_prayer_sunrise, R.string.base_prayer_sunrise_arabic, R.drawable.ic_sunrise_24),
    ZUHR(R.string.base_prayer_zuhr, R.string.base_prayer_zuhr_arabic, R.drawable.ic_zuhr_24),
    ASR(R.string.base_prayer_asr, R.string.base_prayer_asr_arabic, R.drawable.ic_asr_24),
    SUNSET(R.string.base_prayer_sunset, R.string.base_prayer_sunset_arabic, R.drawable.ic_sunset_24),
    MAGHRIB(R.string.base_prayer_maghrib, R.string.base_prayer_maghrib_arabic, R.drawable.ic_maghrib_24),
    ISHA(R.string.base_prayer_isha, R.string.base_prayer_isha_arabic, R.drawable.ic_isha_24),
}

fun Timing.timeOf(prayer: Prayer): String = when (prayer) {
    Prayer.FAJR -> fajr
    Prayer.SUNRISE -> sunrise
    Prayer.ZUHR -> zuhr
    Prayer.ASR -> asr
    Prayer.SUNSET -> sunset
    Prayer.MAGHRIB -> maghrib
    Prayer.ISHA -> isha
}

@Composable
fun PrayerIcon(prayer: Prayer, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(prayer.iconResId),
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(24.dp),
    )
}
