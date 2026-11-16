package app.lade.calendardata.internal.mapper

import app.lade.agendastore.entities.EntryEntity
import app.lade.domain.models.EntryKind
import java.time.LocalTime

internal fun EntryEntity.toEntryKind(): EntryKind? =
    EntryKind.fromStorage(kind)

internal fun EntryEntity.toLocalTimeFrom(): LocalTime? =
    time?.let { LocalTime.of(it / 60, it % 60) }

internal fun EntryEntity.toLocalTimeTo(): LocalTime? =
    timeEnd?.let { LocalTime.of(it / 60, it % 60) }