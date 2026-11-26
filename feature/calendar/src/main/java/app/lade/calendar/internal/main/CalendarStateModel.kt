package app.lade.calendar.internal.main

import app.lade.calendar.api.config.main.CalendarMode
import java.time.LocalDate

internal data class CalendarStateModel(
    val mode: CalendarMode,
    val currentDate: LocalDate,
    val days: List<CalendarAgendaModel>,
    val marks: Map<LocalDate, CalendarDataMinModel>,
)