package app.lade.domain.rrule.usecases

import app.lade.domain.rrule.RruleFlags
import app.lade.domain.rrule.RruleModel
import app.lade.domain.rrule.RrulePreset
import javax.inject.Inject

class CoerceRrulePresetUseCase @Inject constructor() {
    fun execute(rrule: RruleModel, allowed: List<RrulePreset>): RruleModel {
        if (rrule.preset in allowed) return rrule
        val fallback = allowed.firstOrNull() ?: RrulePreset.None
        return when {
            RrulePreset.None in allowed -> RruleModel(RrulePreset.None)
            RrulePreset.Weekdays in allowed && rrule.daysOfWeek == RruleFlags.WEEKDAYS ->
                rrule.copy(preset = RrulePreset.Weekdays, interval = 1)
            RrulePreset.Daily in allowed &&
                    (rrule.daysOfWeek == RruleFlags.ALL || rrule.daysOfWeek == 0) ->
                rrule.copy(preset = RrulePreset.Daily, interval = 1)
            RrulePreset.Weekly in allowed ->
                rrule.copy(
                    preset = RrulePreset.Weekly,
                    daysOfWeek = rrule.daysOfWeek.ifZero(RruleFlags.WEEKDAYS),
                )
            else -> RruleModel(fallback)
        }
    }

    private fun Int.ifZero(fallback: Int) = if (this == 0) fallback else this
}