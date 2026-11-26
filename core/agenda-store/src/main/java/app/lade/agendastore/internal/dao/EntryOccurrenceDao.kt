package app.lade.agendastore.internal.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.lade.agendastore.internal.entities.EntryOccurrenceEntity

@Dao
interface EntryOccurrenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<EntryOccurrenceEntity>)

    @Update
    suspend fun update(entity: EntryOccurrenceEntity)

    @Query("DELETE FROM entry_occurrences WHERE entryId = :entryId")
    suspend fun deleteByEntryId(entryId: Long)
}