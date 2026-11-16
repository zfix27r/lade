package app.lade.calendardata.api.day

import app.lade.agendastore.dao.EntryDao
import app.lade.agendastore.dao.GoalDao
import app.lade.agendastore.dao.LogDao
import app.lade.calendardata.api.models.CalendarDayModel
import app.lade.calendardata.internal.CalendarDayProjector
import app.lade.calendardata.internal.mapper.toAgendaModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class CalendarDataDayObserveUseCase @Inject constructor(
    private val entryDao: EntryDao,
    private val goalDao: GoalDao,
    private val logDao: LogDao,
    private val projector: CalendarDayProjector,
) {
    operator fun invoke(from: LocalDate, to: LocalDate): Flow<List<CalendarDayModel>> {
        val fromEpoch = from.toEpochDay()
        val toEpoch = to.toEpochDay()

        return combine(
            entryDao.observeActive(),
            goalDao.observeAll(),
            logDao.observeBetween(fromEpoch, toEpoch),
            logDao.observeActiveTimers(),
        ) { entries, goals, logs, activeTimers ->
            val goalsByEntry = goals.groupBy { it.entryId }
            val logsByEntry = logs.groupBy { it.entryId }
            val activeTimersByEntry = activeTimers.associateBy { it.entryId }

            buildList {
                var date = from

                while (!date.isAfter(to)) {
                    val epochDay = date.toEpochDay()
                    val data = entries.mapNotNull { entry ->
                        if (!projector.appliesTo(entry, date)) return@mapNotNull null

                        val dayLogs = logsByEntry[entry.id].orEmpty()
                            .filter { it.epochDay == epochDay }
                        val activeTimer = activeTimersByEntry[entry.id]

                        entry.toAgendaModel(
                            goals = goalsByEntry[entry.id].orEmpty(),
                            logs = if (activeTimer == null) dayLogs else dayLogs + activeTimer,
                        )
                    }

                    add(CalendarDayModel(date = date, agendas = data))
                    date = date.plusDays(1)
                }
            }
        }
    }
}
