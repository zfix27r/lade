package app.lade.domain.rrule.usecases

import app.lade.domain.rrule.RruleModel
import app.lade.domain.rrule.RrulePreset
import javax.inject.Inject

class ValidateRruleUseCase @Inject constructor() {
    fun execute(rrule: RruleModel): Boolean = when (rrule.preset) {
        RrulePreset.None -> false
        RrulePreset.Weekly -> rrule.daysOfWeek != 0
        else -> true
    }
}