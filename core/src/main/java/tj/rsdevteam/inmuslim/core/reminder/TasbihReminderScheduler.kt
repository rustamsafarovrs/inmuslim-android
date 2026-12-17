package tj.rsdevteam.inmuslim.core.reminder

interface TasbihReminderScheduler {

    fun schedule(minuteOfDay: Int)

    fun scheduleIfMissing(minuteOfDay: Int)

    fun cancel()
}
