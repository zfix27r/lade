package app.lade.calendar.api.config

import app.lade.calendar.api.config.main.CalendarMode
import java.time.LocalDate

data class CalendarMainConfig(
    val today: LocalDate = LocalDate.now(),
    val mode: CalendarMode = CalendarMode.LIST,
    val bufferMonth: Long = 3,
    val bufferYear: Long = 19,
)

val DefaultCalendarMainConfig = CalendarMainConfig()