package app.lade.agendastore.internal.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.lade.agendastore.internal.entities.LogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {

	@Query("SELECT * FROM logs WHERE goalId = :goalId AND epochDay = :epochDay LIMIT 1")
	suspend fun getByGoalAndDay(goalId: Long, epochDay: Long): LogEntity?

	@Query("SELECT * FROM logs WHERE goalId = :goalId ORDER BY epochDay")
	fun observeByGoal(goalId: Long): Flow<List<LogEntity>>

	@Query("SELECT * FROM logs WHERE epochDay = :epochDay ORDER BY createdAtSec")
	fun observeByDay(epochDay: Long): Flow<List<LogEntity>>

	@Query(
		"SELECT * FROM logs WHERE epochDay BETWEEN :fromEpoch AND :toEpoch " +
				"ORDER BY epochDay, createdAtSec"
	)
	fun observeRange(fromEpoch: Long, toEpoch: Long): Flow<List<LogEntity>>

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun upsert(entity: LogEntity)

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun upsertAll(entities: List<LogEntity>)

	@Update
	suspend fun update(entity: LogEntity)

	@Query("DELETE FROM logs WHERE goalId = :goalId AND epochDay = :epochDay")
	suspend fun deleteByGoalAndDay(goalId: Long, epochDay: Long)

	@Query("DELETE FROM logs WHERE goalId IN (:goalIds) AND epochDay = :epochDay")
	suspend fun deleteByGoalIdsAndDay(goalIds: List<Long>, epochDay: Long)
}