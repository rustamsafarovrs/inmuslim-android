package tj.rsdevteam.inmuslim.feature.tasbih.reminder

import tj.rsdevteam.inmuslim.core.Const.MINUTES_IN_HOUR
import java.util.Calendar
import java.util.TimeZone

internal fun millisUntilNext(minuteOfDay: Int, nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
    val now = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    val next = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, minuteOfDay / MINUTES_IN_HOUR)
        set(Calendar.MINUTE, minuteOfDay % MINUTES_IN_HOUR)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
    }
    return next.timeInMillis - nowMillis
}
