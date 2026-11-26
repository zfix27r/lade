package app.lade.agendastore.internal.emdedded

import androidx.room.Embedded
import app.lade.agendastore.internal.entities.EntryEntity

data class EntryWithOccurrenceRow(
    @Embedded val entry: EntryEntity,
    val epochDay: Long,
)