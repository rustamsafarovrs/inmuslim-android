package tj.rsdevteam.inmuslim.data.repositories

import tj.rsdevteam.inmuslim.data.models.FastingTimes
import tj.rsdevteam.inmuslim.data.models.Message
import tj.rsdevteam.inmuslim.data.models.RamadanPeriod
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.data.models.User
import tj.rsdevteam.inmuslim.data.models.api.FastingTimesDTO
import tj.rsdevteam.inmuslim.data.models.api.GetTimingDTO
import tj.rsdevteam.inmuslim.data.models.api.MessageDTO
import tj.rsdevteam.inmuslim.data.models.api.RamadanPeriodDTO
import tj.rsdevteam.inmuslim.data.models.api.RegionDTO
import tj.rsdevteam.inmuslim.data.models.api.RegisterUserDTO
import tj.rsdevteam.inmuslim.data.models.api.UpdateMessagingIdDTO

/**
 * Created by Rustam Safarov on 6/25/24.
 * github.com/rustamsafarovrs
 */

fun RegionDTO.toRegion(): Region {
    return Region(
        id = this.id,
        name = this.name,
    )
}

fun RamadanPeriodDTO.toRamadanPeriod(): RamadanPeriod {
    return RamadanPeriod(
        today = this.today?.toFastingTimes(),
        tomorrow = this.tomorrow?.toFastingTimes(),
    )
}

fun FastingTimesDTO.toFastingTimes(): FastingTimes {
    return FastingTimes(
        start = this.fastingStart,
        end = this.fastingEnd,
    )
}

fun GetTimingDTO.toTiming(): Timing {
    return Timing(
        fajr = this.timing.fajr,
        sunrise = this.timing.sunrise,
        zuhr = this.timing.zuhr,
        asr = this.timing.asr,
        sunset = this.timing.sunset,
        maghrib = this.timing.maghrib,
        isha = this.timing.isha,
        ramadan = this.ramadanPeriod?.toRamadanPeriod(),
    )
}

fun MessageDTO.toMessage(): Message {
    return Message(
        message = this.msg,
    )
}

fun RegisterUserDTO.toUser(): User {
    return User(
        id = this.id,
    )
}

fun UpdateMessagingIdDTO.toMessage(): Message {
    return Message(
        message = this.msg,
    )
}
