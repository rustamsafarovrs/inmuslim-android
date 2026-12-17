package tj.rsdevteam.inmuslim.feature.tasbih.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class ReminderTimeTest {

    private val dushanbe = TimeZone.getTimeZone("Asia/Dushanbe")
    private val eightPm = 20 * 60

    private fun millisAt(timeZone: TimeZone, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long {
        return Calendar.getInstance(timeZone).apply {
            clear()
            set(2026, month, day, hour, minute, second)
        }.timeInMillis
    }

    @Test
    fun `a time later today is reached today`() {
        val now = millisAt(dushanbe, Calendar.DECEMBER, 14, 19, 30)

        assertEquals(TimeUnit.MINUTES.toMillis(30), millisUntilNext(eightPm, now, dushanbe))
    }

    @Test
    fun `a time already passed today moves to tomorrow`() {
        val now = millisAt(dushanbe, Calendar.DECEMBER, 14, 20, 15)

        assertEquals(TimeUnit.MINUTES.toMillis(23 * 60 + 45), millisUntilNext(eightPm, now, dushanbe))
    }

    @Test
    fun `the exact time moves to tomorrow so a reminder that just fired doesn't repeat`() {
        val now = millisAt(dushanbe, Calendar.DECEMBER, 14, 20, 0)

        assertEquals(TimeUnit.DAYS.toMillis(1), millisUntilNext(eightPm, now, dushanbe))
    }

    @Test
    fun `a run a few seconds late still aims at the time itself`() {
        val now = millisAt(dushanbe, Calendar.DECEMBER, 14, 20, 0, second = 7)

        assertEquals(TimeUnit.DAYS.toMillis(1) - TimeUnit.SECONDS.toMillis(7), millisUntilNext(eightPm, now, dushanbe))
    }

    @Test
    fun `midnight is the start of the next day`() {
        val now = millisAt(dushanbe, Calendar.DECEMBER, 31, 23, 0)

        assertEquals(TimeUnit.HOURS.toMillis(1), millisUntilNext(0, now, dushanbe))
    }

    @Test
    fun `keeps the clock time across a daylight saving change`() {
        val berlin = TimeZone.getTimeZone("Europe/Berlin")
        // Clocks go forward an hour on the night of 29 March 2026
        val now = millisAt(berlin, Calendar.MARCH, 28, 21, 0)

        assertEquals(TimeUnit.HOURS.toMillis(22), millisUntilNext(eightPm, now, berlin))
    }
}
