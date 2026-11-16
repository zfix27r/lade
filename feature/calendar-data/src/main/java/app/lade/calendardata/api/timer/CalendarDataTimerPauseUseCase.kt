package app.lade.calendardata.api.timer

import app.lade.agendastore.dao.LogDao
import app.lade.calendardata.api.models.CalendarDataTimerState
import app.lade.calendardata.internal.timer.elapsedSeconds
import app.lade.calendardata.internal.timer.findTimerLog
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

/**
 * Ставит таймер на паузу, накапливая отработанные секунды.
 *
 * Ничего не делает, если таймер не идёт или у лога нет момента старта.
 */
class CalendarDataTimerPauseUseCase @Inject constructor(
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate): Result<Unit> = runCatching {
        val timer = logDao.getByEntryAndDay(entryId, date.toEpochDay()).findTimerLog()
            ?: return@runCatching
        if (timer.timerState != CalendarDataTimerState.RUNNING.storage) return@runCatching
        if (timer.timerStartedAtMs == null) return@runCatching

        val now = clock.millis()
        logDao.update(
            timer.copy(
                timerState = CalendarDataTimerState.PAUSED.storage,
                timerStartedAtMs = null,
                accumulatedSeconds = (timer.accumulatedSeconds ?: 0) + timer.elapsedSeconds(now),
            )
        )
    }
}
