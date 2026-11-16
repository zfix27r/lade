package app.lade.calendardata.api.timer

import app.lade.agendastore.dao.LogDao
import app.lade.calendardata.api.models.CalendarDataTimerState
import app.lade.calendardata.internal.timer.elapsedSeconds
import app.lade.calendardata.internal.timer.findTimerLog
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

/**
 * Завершает таймер задачи (entry) и фиксирует итоговую длительность в минутах.
 *
 * Итог = накопленные секунды + текущий отрезок (если таймер идёт).
 * Теряет результат, если таймер за этот день не найден.
 */
class CalendarDataTimerFinishUseCase @Inject constructor(
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate): Result<Unit> = runCatching {
        val timer = logDao.getByEntryAndDay(entryId, date.toEpochDay()).findTimerLog()
            ?: error("Timer for entry $entryId not found")

        val totalSeconds = (timer.accumulatedSeconds ?: 0) + timer.elapsedSeconds(clock.millis())

        logDao.update(
            timer.copy(
                timerState = CalendarDataTimerState.DONE.storage,
                timerStartedAtMs = null,
                accumulatedSeconds = totalSeconds,
                actualAmount = totalSeconds / 60,
            )
        )
    }
}
