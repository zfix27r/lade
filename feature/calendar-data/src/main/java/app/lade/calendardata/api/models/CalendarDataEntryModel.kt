package app.lade.calendardata.api.models

import app.lade.domain.models.EntryKind
import java.time.LocalTime

data class CalendarDataEntryModel(
    val id: Long,
    val kind: EntryKind,
    val title: String,
    val timeFrom: LocalTime?,
    val timeTo: LocalTime?,
    val duration: Int?,
)