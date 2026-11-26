package app.lade.agendastore.internal.dao

import androidx.room.Dao
import androidx.room.Query
import app.lade.agendastore.internal.emdedded.EntryWithOccurrenceRow
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.agendastore.internal.entities.LogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {

    @Query(
        """
        SELECT e.*, o.epochDay AS epochDay FROM entries e
        JOIN entry_occurrences o ON o.entryId = e.id
        WHERE o.epochDay BETWEEN :fromDay AND :toDay
        """
    )
    fun observeEntriesWithOccurrences(
        fromDay: Long,
        toDay: Long,
    ): Flow<List<EntryWithOccurrenceRow>>

    @Query(
        """
        SELECT g.* FROM goals g
        JOIN entry_occurrences o ON o.entryId = g.entryId
        WHERE o.epochDay BETWEEN :fromDay AND :toDay
        GROUP BY g.id
        """
    )
    fun observeGoalsByOccurrences(
        fromDay: Long,
        toDay: Long,
    ): Flow<List<GoalEntity>>

    @Query(
        "SELECT * FROM logs WHERE epochDay BETWEEN :fromDay AND :toDay"
    )
    fun observeLogsInRange(
        fromDay: Long,
        toDay: Long,
    ): Flow<List<LogEntity>>

    @Query(
        "SELECT * FROM entries " +
                "WHERE startEpochDay < :toEpoch " +
                "AND (finishEpochDay IS NULL OR finishEpochDay >= :fromEpoch)"
    )
    fun observeRange(fromEpoch: Long, toEpoch: Long): Flow<List<EntryEntity>>

    @Query(
        "SELECT * FROM entries " +
                "WHERE startEpochDay < :toEpoch " +
                "AND (finishEpochDay IS NULL OR finishEpochDay >= :fromEpoch)"
    )
    suspend fun getOverlapping(fromEpoch: Long, toEpoch: Long): List<EntryEntity>
}