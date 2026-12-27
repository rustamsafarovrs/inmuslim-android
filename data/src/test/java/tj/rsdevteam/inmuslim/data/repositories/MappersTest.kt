package tj.rsdevteam.inmuslim.data.repositories

import com.squareup.moshi.Moshi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.data.models.Message
import tj.rsdevteam.inmuslim.data.models.RamadanPeriod
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.data.models.User
import tj.rsdevteam.inmuslim.data.models.api.GetTimingDTO
import tj.rsdevteam.inmuslim.data.models.api.MessageDTO
import tj.rsdevteam.inmuslim.data.models.api.RegionDTO
import tj.rsdevteam.inmuslim.data.models.api.RegisterUserDTO
import tj.rsdevteam.inmuslim.data.models.api.TimingDTO
import tj.rsdevteam.inmuslim.data.models.api.UpdateMessagingIdDTO

class MappersTest {

    private fun timingOf(ramadanField: String) = Moshi.Builder().build()
        .adapter(GetTimingDTO::class.java)
        .fromJson(
            """
            {"result":0,"msg":"Success","region":"Dushanbe","begin_date":"2027-02-10 00:00:00",
            "timing":{"fajr":"06:03:00","sunrise":"07:39:00","zuhr":"12:40:00","asr":"15:19:00",
            "sunset":"16:56:00","maghrib":"17:17:00","isha":"18:47:00"}$ramadanField}
            """.trimIndent(),
        )!!
        .toTiming()

    @Test
    fun `maps a region`() {
        assertEquals(Region(id = 1, name = "Dushanbe"), RegionDTO(id = 1, name = "Dushanbe").toRegion())
    }

    @Test
    fun `keeps every prayer time in its own field`() {
        val dto = GetTimingDTO(
            result = 0,
            msg = "",
            region = "Dushanbe",
            beginDate = "2026-04-28",
            timing = TimingDTO(
                fajr = "04:00",
                sunrise = "05:30",
                zuhr = "12:30",
                asr = "16:30",
                sunset = "19:20",
                maghrib = "19:30",
                isha = "21:00",
            ),
        )

        assertEquals(
            Timing(
                fajr = "04:00",
                sunrise = "05:30",
                zuhr = "12:30",
                asr = "16:30",
                sunset = "19:20",
                maghrib = "19:30",
                isha = "21:00",
            ),
            dto.toTiming(),
        )
    }

    @Test
    fun `reads the fasting times of today and tomorrow`() {
        val today = """{"fasting_start":"05:46:00","fasting_end":"16:47:00"}"""
        val tomorrow = """{"fasting_start":"05:47:00","fasting_end":"16:48:00"}"""

        assertEquals(
            RamadanPeriod(
                today = FastingTimes(start = "05:46:00", end = "16:47:00"),
                tomorrow = FastingTimes(start = "05:47:00", end = "16:48:00"),
            ),
            timingOf(""","ramadan_period":{"today":$today,"tomorrow":$tomorrow}""").ramadan,
        )
    }

    @Test
    fun `a day outside Ramadan has no fasting times`() {
        val times = """{"fasting_start":"05:46:00","fasting_end":"16:47:00"}"""
        val fast = FastingTimes(start = "05:46:00", end = "16:47:00")

        assertEquals(
            RamadanPeriod(today = null, tomorrow = fast),
            timingOf(""","ramadan_period":{"today":null,"tomorrow":$times}""").ramadan,
        )
        assertEquals(
            RamadanPeriod(today = fast, tomorrow = null),
            timingOf(""","ramadan_period":{"today":$times,"tomorrow":null}""").ramadan,
        )
    }

    @Test
    fun `a response without a Ramadan period is not Ramadan`() {
        assertNull(timingOf("").ramadan)
        assertNull(timingOf(""","ramadan_period":null""").ramadan)
    }

    @Test
    fun `maps a registered user`() {
        assertEquals(User(id = 42), RegisterUserDTO(result = 0, msg = "", id = 42).toUser())
    }

    @Test
    fun `keeps the server message`() {
        assertEquals(Message("ok"), MessageDTO(result = 0, msg = "ok").toMessage())
        assertEquals(Message("updated"), UpdateMessagingIdDTO(result = 0, msg = "updated").toMessage())
    }
}
