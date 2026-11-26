package app.lade.agendastore.api.calendar

import java.time.LocalDate

data class CalendarModel(
    val date: LocalDate,
    val entry: CalendarEntryModel,
    val goals: CalendarGoalsModel?,
)