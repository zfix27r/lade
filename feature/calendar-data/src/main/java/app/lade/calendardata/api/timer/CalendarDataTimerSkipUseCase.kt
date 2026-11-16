package app.lade.calendardata.api.timer

import app.lade.agendastore.dao.LogDao
import app.lade.agendastore.entities.LogEntity
import app.lade.calendardata.api.models.CalendarDataTimerState
import app.lade.calendardata.internal.timer.findTimerLog
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

/**
 * Помечает таймер задачи (entry) как пропущенный: факт = 0, накопленное сбрасывается.
 */
class CalendarDataTimerSkipUseCase @Inject constructor(
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate): Result<Unit> = runCatching {
        val now = clock.millis()
        val epochDay = date.toEpochDay()
        val timer = logDao.getByEntryAndDay(entryId, epochDay).findTimerLog()

        val log = timer?.copy(
            timerState = CalendarDataTimerState.SKIPPED.storage,
            timerStartedAtMs = null,
            accumulatedSeconds = 0,
            actualAmount = 0,
        ) ?: LogEntity(
            entryId = entryId,
            epochDay = epochDay,
            goalId = null,
            timerState = CalendarDataTimerState.SKIPPED.storage,
            accumulatedSeconds = 0,
            actualAmount = 0,
            createdAtEpochMs = now,
        )

        logDao.upsert(log)
    }
}
