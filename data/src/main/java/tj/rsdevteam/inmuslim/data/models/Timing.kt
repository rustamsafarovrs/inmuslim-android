package tj.rsdevteam.inmuslim.data.models

/**
 * Created by Rustam Safarov on 6/25/24.
 * github.com/rustamsafarovrs
 */

data class Timing(
    val fajr: String,
    val sunrise: String,
    val zuhr: String,
    val asr: String,
    val sunset: String,
    val maghrib: String,
    val isha: String,
    val ramadan: RamadanPeriod? = null,
)
