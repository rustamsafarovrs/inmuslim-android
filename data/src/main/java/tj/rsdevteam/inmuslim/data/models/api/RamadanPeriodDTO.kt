package tj.rsdevteam.inmuslim.data.models.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RamadanPeriodDTO(
    val today: FastingTimesDTO? = null,
    val tomorrow: FastingTimesDTO? = null,
)

@JsonClass(generateAdapter = true)
data class FastingTimesDTO(
    @Json(name = "fasting_start")
    val fastingStart: String,
    @Json(name = "fasting_end")
    val fastingEnd: String,
)
