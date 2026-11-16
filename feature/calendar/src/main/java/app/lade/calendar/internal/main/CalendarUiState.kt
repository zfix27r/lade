package app.lade.calendar.internal.main

import app.lade.calendar.api.config.main.CalendarMode
import app.lade.calendardata.api.models.CalendarDayModel
import java.time.LocalDate

data class CalendarUiState(
    val mode: CalendarMode,
    val selectedDate: LocalDate,
    val visibleDate: LocalDate,
    val range: ClosedRange<LocalDate>,
    val days: List<CalendarDayModel>,
)