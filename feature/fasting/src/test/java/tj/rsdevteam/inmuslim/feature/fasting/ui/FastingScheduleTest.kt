package tj.rsdevteam.inmuslim.feature.fasting.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.data.models.RamadanPeriod
import tj.rsdevteam.inmuslim.data.models.Timing

class FastingScheduleTest {

    private val timing = Timing(
        fajr = "04:00:10",
        sunrise = "06:00",
        zuhr = "13:00",
        asr = "16:00",
        sunset = "19:00",
        maghrib = "19:05",
        isha = "21:00",
    )

    private val todayFast = FastingTimes(start = "04:00:00", end = "19:04:00")
    private val tomorrowFast = FastingTimes(start = "03:59:00", end = "19:05:00")

    private fun secondsOf(hours: Int, minutes: Int = 0, seconds: Int = 0) = (hours * 60 + minutes) * 60 + seconds

    private fun fastingAt(hours: Int, minutes: Int = 0, seconds: Int = 0) = FastingSchedule.fastingAt(
        timing.copy(ramadan = RamadanPeriod(today = todayFast, tomorrow = tomorrowFast)),
        todayDate = "2027-02-08",
        tomorrowDate = "2027-02-09",
        nowInSeconds = secondsOf(hours, minutes, seconds),
    )

    @Test
    fun `there is no fast outside Ramadan`() {
        assertNull(FastingSchedule.fastingAt(timing, "2027-02-08", "2027-02-09", nowInSeconds = secondsOf(12)))
    }

    @Test
    fun `carries the times of today and tomorrow`() {
        val fasting = fastingAt(12)

        assertEquals(todayFast, fasting?.today?.times)
        assertEquals(tomorrowFast, fasting?.tomorrow)
        assertEquals("2027-02-08", fasting?.todayDate)
        assertEquals("2027-02-09", fasting?.tomorrowDate)
    }

    @Test
    fun `the sun waits at the start before the fast`() {
        assertEquals(FastingDay(todayFast, FastingPhase.BEFORE_FAST, progress = 0f), fastingAt(3, 59, 59)?.today)
    }

    @Test
    fun `the sun moves from the start of the fast to its end`() {
        assertEquals(FastingDay(todayFast, FastingPhase.FASTING, progress = 0f), fastingAt(4)?.today)
        assertEquals(FastingDay(todayFast, FastingPhase.FASTING, progress = 0.5f), fastingAt(11, 32)?.today)
        assertEquals(FastingPhase.FASTING, fastingAt(19, 3, 59)?.today?.phase)
    }

    @Test
    fun `the fast stays equal within a minute`() {
        assertEquals(fastingAt(11, 32), fastingAt(11, 32, 59))
    }

    @Test
    fun `the fast is over from iftar until midnight`() {
        assertEquals(FastingDay(todayFast, FastingPhase.OVER, progress = 1f), fastingAt(19, 4)?.today)
        assertEquals(true, fastingAt(23, 59, 59)?.isOver)
        assertEquals(false, fastingAt(19, 3, 59)?.isOver)
    }

    @Test
    fun `the day before Ramadan has only tomorrow's fast`() {
        val eve = timing.copy(ramadan = RamadanPeriod(today = null, tomorrow = tomorrowFast))

        assertEquals(
            Fasting(today = null, tomorrow = tomorrowFast, todayDate = "2027-02-07", tomorrowDate = "2027-02-08"),
            FastingSchedule.fastingAt(eve, "2027-02-07", "2027-02-08", nowInSeconds = secondsOf(12)),
        )
    }

    @Test
    fun `the last day of Ramadan has no fast tomorrow`() {
        val lastDay = timing.copy(ramadan = RamadanPeriod(today = todayFast, tomorrow = null))
        val fasting = FastingSchedule.fastingAt(lastDay, "2027-03-09", "2027-03-10", nowInSeconds = secondsOf(12))

        assertEquals(FastingPhase.FASTING, fasting?.today?.phase)
        assertNull(fasting?.tomorrow)
    }
}
