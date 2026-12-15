package tj.rsdevteam.inmuslim.core.testing

import tj.rsdevteam.inmuslim.core.reminder.TasbihReminderScheduler

class FakeTasbihReminderScheduler : TasbihReminderScheduler {

    val scheduled = mutableListOf<Int>()
    var cancelCount = 0
        private set

    override fun schedule(minuteOfDay: Int) {
        scheduled += minuteOfDay
    }

    override fun scheduleIfMissing(minuteOfDay: Int) = error("unused")

    override fun cancel() {
        cancelCount++
    }
}
