package app.lade.domain.rrule.labels

import app.lade.domain.R
import app.lade.domain.rrule.RruleFlags

val weekdayLabelRes: List<Pair<Int, Int>> = listOf(
    RruleFlags.MONDAY to R.string.weekday_mon,
    RruleFlags.TUESDAY to R.string.weekday_tue,
    RruleFlags.WEDNESDAY to R.string.weekday_wed,
    RruleFlags.THURSDAY to R.string.weekday_thu,
    RruleFlags.FRIDAY to R.string.weekday_fri,
    RruleFlags.SATURDAY to R.string.weekday_sat,
    RruleFlags.SUNDAY to R.string.weekday_sun,
)
