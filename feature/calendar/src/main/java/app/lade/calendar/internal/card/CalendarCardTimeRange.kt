package app.lade.calendar.internal.card

import app.lade.agendastore.api.calendar.CalendarEntryModel

fun CalendarEntryModel.timeRangeString(): String = buildString {
    timeFrom?.let { append(it) }
    timeTo?.let { append("–").append(it) }
}