package app.lade.agendastore.api.agenda.create

import app.lade.domain.models.EntryKind
import app.lade.domain.models.EntryState
import java.time.LocalDate
import java.time.LocalTime

data class CreateEntryModel(
    val title: String,
    val kind: EntryKind,

    val startDate: LocalDate,
    val finishDate: LocalDate?,

    val startTime: LocalTime?,
    val finishTime: LocalTime?,

    val rrule: String?,
    val state: EntryState,
)