package app.lade.calendardata.api.goal

import app.lade.agendastore.dao.GoalDao
import app.lade.agendastore.dao.LogDao
import app.lade.calendardata.internal.mapper.toLogEntity
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

class CalendarDataGoalSkipAllUseCase @Inject constructor(
    private val goalDao: GoalDao,
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate): Result<Unit> = runCatching {
        val goals = goalDao.getByEntryId(entryId)
        if (goals.isEmpty()) return@runCatching
        val logs = goals.map { goal ->
            goal.toLogEntity(
                entryId = entryId,
                epochDay = date.toEpochDay(),
                actualAmount = 0,
                actualRepeat = 0,
                now = clock.millis(),
            )
        }
        logDao.deleteByGoalIdsAndDay(goals.map { it.id }, date.toEpochDay())
        logDao.insertAll(logs)
    }
}
