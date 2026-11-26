package app.lade.schedule.data

import app.lade.domain.rrule.RrulePreset

data class TemporalOptionsConfig(
    val showDate: Boolean = false,
    val showTime: Boolean = false,
    val showTimeRange: Boolean = false,
    val showDateRange: Boolean = false,
    val showRecurrence: Boolean = false,
    val rrulePresets: List<RrulePreset> = RrulePreset.entries,
    val showAlarm: Boolean = false,
    val showReminder: Boolean = false,
    val useSectionCards: Boolean = false,
)
