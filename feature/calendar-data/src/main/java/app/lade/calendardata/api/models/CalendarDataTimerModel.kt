package app.lade.calendardata.api.models

data class CalendarDataTimerModel(
    val plannedStartMinutes: Int,
    val durationMinutes: Int,
    val state: CalendarDataTimerState?,
    val startedAtMs: Long?,
    val accumulatedSeconds: Int,
    val actualMinutes: Int?,
)
