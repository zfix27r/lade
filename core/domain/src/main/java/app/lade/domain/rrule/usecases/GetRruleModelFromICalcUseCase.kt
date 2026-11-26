package app.lade.domain.rrule.usecases

import app.lade.domain.rrule.RruleFlags
import app.lade.domain.rrule.RruleDays
import app.lade.domain.rrule.RruleModel
import app.lade.domain.rrule.RrulePreset
import javax.inject.Inject

class GetRruleModelFromICalcUseCase @Inject constructor() {
    fun execute(rrule: String?): RruleModel {
        if (rrule.isNullOrBlank()) return RruleModel()

        if (rrule.contains("biweekly.util.Recurrence@")) return RruleModel()

        val body = rrule.trim().removePrefix("RRULE:").removePrefix("rrule:")
        val parts = parseParts(body)

        val freq = parts["FREQ"]?.uppercase().orEmpty()

        val interval = parts["INTERVAL"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1

        val days = RruleDays.fromByDay(parts["BYDAY"].orEmpty())

        return when (freq) {
            "DAILY" -> if (interval == 1) {
                RruleModel(RrulePreset.Daily, 1, RruleFlags.ALL)
            } else {
                RruleModel(RrulePreset.EveryNDays, interval, RruleFlags.ALL)
            }
            "WEEKLY" -> {
                if (days == RruleFlags.WEEKDAYS && interval == 1) {
                    RruleModel(RrulePreset.Weekdays, 1, days)
                } else {
                    RruleModel(RrulePreset.Weekly, interval, days)
                }
            }
            "MONTHLY" -> RruleModel(RrulePreset.Monthly, interval)
            "YEARLY" -> RruleModel(RrulePreset.Yearly, interval)
            else -> RruleModel()
        }
    }

    private fun parseParts(body: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()

        if (body.isBlank()) return result

        body.split(';').forEach { part ->
            val idx = part.indexOf('=')
            if (idx < 0) return@forEach
            val key = part.substring(0, idx).uppercase()
            val value = part.substring(idx + 1)
            result.putIfAbsent(key, value)
        }
        return result
    }
}