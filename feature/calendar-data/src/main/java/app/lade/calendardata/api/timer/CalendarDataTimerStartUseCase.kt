package app.lade.calendardata.api.timer

import app.lade.agendastore.dao.EntryDao
import app.lade.agendastore.dao.LogDao
import app.lade.agendastore.entities.LogEntity
import app.lade.calendardata.api.models.CalendarDataTimerState
import app.lade.calendardata.internal.timer.findTimerLog
import jakarta.inject.Inject
import java.time.Clock
import java.time.LocalDate

/**
 * Запускает или продолжает таймер задачи (entry) на конкретный день.
 *
 * Если сохранённое состояние есть — продолжает от накопленных секунд.
 * Из финальных состояний (DONE, SKIPPED) начинает заново с нуля.
 */
class CalendarDataTimerStartUseCase @Inject constructor(
    private val entryDao: EntryDao,
    private val logDao: LogDao,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long, date: LocalDate): Result<Unit> = runCatching {
        val entry = entryDao.getById(entryId) ?: error("Entry $entryId not found")
        val now = clock.millis()
        val epochDay = date.toEpochDay()
        val existing = logDao.getByEntryAndDay(entryId, epochDay).findTimerLog()

        val keepSeconds = existing?.accumulatedSeconds
            ?.takeIf { existing.timerState != CalendarDataTimerState.DONE.storage }
            ?.takeIf { existing.timerState != CalendarDataTimerState.SKIPPED.storage }
            ?: 0

        val log = existing?.copy(
            timerState = CalendarDataTimerState.RUNNING.storage,
            timerStartedAtMs = now,
            accumulatedSeconds = keepSeconds,
        ) ?: LogEntity(
            entryId = entryId,
            epochDay = epochDay,
            goalId = null,
            title = entry.title,
            timerStartedAtMs = now,
            timerState = CalendarDataTimerState.RUNNING.storage,
            accumulatedSeconds = 0,
            createdAtEpochMs = now,
        )

        logDao.upsert(log)
    }
}
