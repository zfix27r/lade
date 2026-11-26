package app.lade.domain.rrule

data class RruleModel(
    val preset: RrulePreset = RrulePreset.None,
    val interval: Int = 1,
    val daysOfWeek: Int = RruleFlags.WEEKDAYS,
)