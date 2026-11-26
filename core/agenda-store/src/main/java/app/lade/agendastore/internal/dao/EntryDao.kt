package app.lade.agendastore.internal.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import app.lade.agendastore.internal.entities.EntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Query(
        "SELECT * FROM entries " +
                "WHERE startEpochDay < :toEpoch " +
                "AND (finishEpochDay IS NULL OR finishEpochDay >= :fromEpoch)"
    )
    fun observeRange(fromEpoch: Long, toEpoch: Long): Flow<List<EntryEntity>>

    @Insert
    suspend fun insert(entry: EntryEntity): Long

    @Update
    suspend fun update(newEntry: EntryEntity)

    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getById(id: Long): EntryEntity?
}
