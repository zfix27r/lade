package app.lade.domain.rrule

import app.lade.domain.rrule.RruleFlags.FRIDAY
import app.lade.domain.rrule.RruleFlags.MONDAY
import app.lade.domain.rrule.RruleFlags.SATURDAY
import app.lade.domain.rrule.RruleFlags.SUNDAY
import app.lade.domain.rrule.RruleFlags.THURSDAY
import app.lade.domain.rrule.RruleFlags.TUESDAY
import app.lade.domain.rrule.RruleFlags.WEDNESDAY
import app.lade.domain.rrule.RruleFlags.has

object RruleDays {
    private val ICAL_DAYS = listOf(
        MONDAY to "MO",
        TUESDAY to "TU",
        WEDNESDAY to "WE",
        THURSDAY to "TH",
        FRIDAY to "FR",
        SATURDAY to "SA",
        SUNDAY to "SU",
    )

    fun toByDay(flags: Int): String =
        ICAL_DAYS.filter { has(flags, it.first) }.joinToString(",") { it.second }

    fun fromByDay(byDay: String): Int {
        if (byDay.isBlank()) return 0
        var flags = 0
        byDay.split(',').forEach { token ->
            val t = token.trim().uppercase()
            if (!isSimpleIcalDay(t)) return@forEach
            flags = flags or when (t) {
                "MO" -> MONDAY
                "TU" -> TUESDAY
                "WE" -> WEDNESDAY
                "TH" -> THURSDAY
                "FR" -> FRIDAY
                "SA" -> SATURDAY
                "SU" -> SUNDAY
                else -> 0
            }
        }
        return flags
    }

    private fun isSimpleIcalDay(token: String): Boolean =
        token.length == 2 && token.all { it.isLetter() }
}