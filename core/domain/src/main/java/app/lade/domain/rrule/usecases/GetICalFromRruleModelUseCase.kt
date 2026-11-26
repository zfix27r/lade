package app.lade.domain.rrule.usecases

import app.lade.domain.rrule.RruleDays
import app.lade.domain.rrule.RruleModel
import app.lade.domain.rrule.RrulePreset
import javax.inject.Inject

class GetICalFromRruleModelUseCase @Inject constructor() {
    fun execute(rrule: RruleModel): String {
        if (rrule.preset == RrulePreset.None) return ""

        val n = rrule.interval.coerceAtLeast(1)
        val intervalPart = if (n == 1) "" else ";INTERVAL=$n"

        return when (rrule.preset) {
            RrulePreset.None -> ""
            RrulePreset.Daily -> "FREQ=DAILY"
            RrulePreset.EveryNDays -> "FREQ=DAILY$intervalPart"
            RrulePreset.Weekdays -> "FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR"
            RrulePreset.Weekly -> {
                val byDay = RruleDays.toByDay(rrule.daysOfWeek)
                if (byDay.isBlank()) "FREQ=WEEKLY$intervalPart"
                else "FREQ=WEEKLY$intervalPart;BYDAY=$byDay"
            }

            RrulePreset.Monthly -> "FREQ=MONTHLY$intervalPart"
            RrulePreset.Yearly -> "FREQ=YEARLY$intervalPart"
        }
    }
}