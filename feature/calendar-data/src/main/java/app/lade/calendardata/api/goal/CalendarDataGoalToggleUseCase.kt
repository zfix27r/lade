package app.lade.calendardata.api.goal

import app.lade.agendastore.dao.GoalDao
import app.lade.agendastore.dao.LogDao
import app.lade.calendardata.internal.mapper.toLogEntity
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

class CalendarDataGoalToggleUseCase @Inject constructor(
    private val goalDao: GoalDao,
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate, goalId: Long): Result<Unit> =
        runCatching {
            val goal = goalDao.getByEntryId(entryId).firstOrNull { it.id == goalId }
                ?: error("Goal $goalId not found")
            val existing = logDao.getByGoalAndDay(goalId, date.toEpochDay())
            val alreadyDone = existing.any { (it.actualAmount ?: 0) > 0 }
            val log = goal.toLogEntity(
                entryId = entryId,
                epochDay = date.toEpochDay(),
                actualAmount = if (alreadyDone) 0 else (goal.amount ?: 1),
                actualRepeat = if (alreadyDone) 0 else (goal.repeat ?: 0),
                now = clock.millis(),
            )
            logDao.deleteByGoalAndDay(goalId, date.toEpochDay())
            logDao.insertAll(listOf(log))
        }
}
