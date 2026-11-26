package app.lade.agendastore.internal.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.domain.models.GoalState
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query("SELECT * FROM goals WHERE entryId = :entryId ORDER BY id")
    suspend fun getByEntryId(entryId: Long): List<GoalEntity>

    @Query(
        """
        SELECT g.id FROM goals g
        WHERE g.entryId = :entryId
          AND g.state = :activeState
          AND NOT EXISTS (SELECT 1 FROM logs l WHERE l.goalId = g.id)
        """
    )
    suspend fun activeGoalIdsWithoutLogs(
        entryId: Long,
        activeState: Int = GoalState.ACTIVE.storage,
    ): List<Long>

    @Query("UPDATE goals SET state = :state, updatedAtSec = :nowSec WHERE id IN (:ids)")
    suspend fun updateStateByIds(ids: List<Long>, state: Int, nowSec: Long)

    @Query("DELETE FROM goals WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Update
    suspend fun update(entity: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<GoalEntity>)

    @Query("SELECT * FROM goals WHERE entryId = :entryId ORDER BY id")
    fun observeByEntryId(entryId: Long): Flow<List<GoalEntity>>
}