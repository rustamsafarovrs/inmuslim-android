package tj.rsdevteam.inmuslim.feature.fasting.ui

import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.data.models.Timing

object FastingSchedule {

    private const val SECONDS_IN_MINUTE = 60

    fun fastingAt(timing: Timing, todayDate: String, tomorrowDate: String, nowInSeconds: Int): Fasting? {
        val ramadan = timing.ramadan ?: return null
        val now = nowInSeconds / SECONDS_IN_MINUTE
        return Fasting(
            today = ramadan.today?.let { fastingDayAt(it, now) },
            tomorrow = ramadan.tomorrow,
            todayDate = todayDate,
            tomorrowDate = tomorrowDate,
        )
    }

    private fun fastingDayAt(times: FastingTimes, now: Int): FastingDay {
        val start = minutesOf(times.start)
        val end = minutesOf(times.end)
        return FastingDay(
            times = times,
            phase = when {
                now < start -> FastingPhase.BEFORE_FAST
                now < end -> FastingPhase.FASTING
                else -> FastingPhase.OVER
            },
            progress = ((now - start).toFloat() / (end - start).coerceAtLeast(1)).coerceIn(0f, 1f),
        )
    }

    private fun minutesOf(time: String) = TimeUtils.timeToMinutes(time)
}
