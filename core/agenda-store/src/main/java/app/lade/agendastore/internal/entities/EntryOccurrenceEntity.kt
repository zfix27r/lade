package app.lade.agendastore.internal.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "entry_occurrences",
    primaryKeys = ["entryId", "epochDay"],
    indices = [Index("epochDay")],
    foreignKeys = [ForeignKey(
        entity = EntryEntity::class,
        parentColumns = ["id"], childColumns = ["entryId"],
        onDelete = ForeignKey.CASCADE,
    )],
)
data class EntryOccurrenceEntity(
    val entryId: Long,
    val epochDay: Long,
)