package tj.rsdevteam.inmuslim.data.models

data class RamadanPeriod(
    val today: FastingTimes?,
    val tomorrow: FastingTimes?,
)

data class FastingTimes(
    val start: String,
    val end: String,
)
