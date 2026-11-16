package app.lade.calendardata.api.models

import java.time.LocalDate

data class CalendarDayModel(
    val date: LocalDate,
    val agendas: List<CalendarDataAgendaModel>,
)