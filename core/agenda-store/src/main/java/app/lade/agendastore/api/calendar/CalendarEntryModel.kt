package app.lade.agendastore.api.calendar

import app.lade.domain.models.EntryKind
import app.lade.domain.models.EntryState
import java.time.LocalTime

data class CalendarEntryModel(
    val id: Long,
    val kind: EntryKind,
    val title: String,
    val state: EntryState,
    val timeFrom: LocalTime?,
    val timeTo: LocalTime?,
    val isRecurring: Boolean,
)