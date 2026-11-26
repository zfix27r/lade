package app.lade.agendastore.api.calendar

import app.lade.agendastore.api.agenda.OccurrenceConfig.HORIZON_FORWARD_DAYS
import app.lade.agendastore.internal.dao.CalendarDao
import app.lade.agendastore.internal.dao.EntryOccurrenceDao
import app.lade.agendastore.internal.emdedded.EntryWithOccurrenceRow
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.EntryOccurrenceEntity
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.agendastore.internal.entities.LogEntity
import app.lade.agendastore.internal.mappers.toCalendarEntry
import app.lade.agendastore.internal.mappers.toCalendarGoal
import app.lade.agendastore.internal.mappers.toCalendarGoalsModelOrNull
import app.lade.database.Transaction
import app.lade.recurrence.api.GetRecurrenceDateListUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.LocalDate

/**
 * Наблюдает календарь за `[from, to]` (включительно).
 *
 * - Вхождения берутся из `entry_occurrences` (не `appliesTo` в цикле).
 * - Цели — все (включая ARCHIVED); UI решает, как отображать.
 * - Логи — за конкретный день, привязываются к цели (`goalId + epochDay`).
 * - Возвращает плоский список вхождений: по одному `CalendarModel` на
 *   пару (entry, день).
 * - Перед подпиской достраивает occurrences вперёд, если запрошенный
 *   диапазон выходит за горизонт материализации. Назад не достраивает —
 *   прошлое покрыто при создании/обновлении entry.
 */
class CalendarObserveUseCase @Inject constructor(
    private val transaction: Transaction,
    private val calendarDao: CalendarDao,
    private val entryOccurrenceDao: EntryOccurrenceDao,
    private val getRecurrenceDateListUseCase: GetRecurrenceDateListUseCase,
) {
    operator fun invoke(from: LocalDate, to: LocalDate): Flow<List<CalendarModel>> = flow {
        ensureForwardCoverage(from, to)
        emitAll(observeRange(from, to))
    }

    private fun observeRange(from: LocalDate, to: LocalDate): Flow<List<CalendarModel>> {
        val fromDay = from.toEpochDay()
        val toDay = to.toEpochDay()

        return combine(
            calendarDao.observeEntriesWithOccurrences(fromDay, toDay),
            calendarDao.observeGoalsByOccurrences(fromDay, toDay),
            calendarDao.observeLogsInRange(fromDay, toDay),
        ) { entriesWithDays, goals, logs ->
            buildCalendar(entriesWithDays, goals, logs)
        }
    }

    private suspend fun ensureForwardCoverage(from: LocalDate, to: LocalDate) {
        val horizonLimit = LocalDate.now().toEpochDay() + HORIZON_FORWARD_DAYS - SAFETY_MARGIN_DAYS
        if (to.toEpochDay() <= horizonLimit) return

        transaction.runIn {
            val entries = calendarDao.getOverlapping(from.toEpochDay(), to.toEpochDay())
            entries.forEach { entry -> extendEntryCoverage(entry, to.toEpochDay()) }
        }
    }

    private suspend fun extendEntryCoverage(entry: EntryEntity, untilEpochDay: Long) {
        val horizonForwardDays = untilEpochDay - entry.startEpochDay
        if (horizonForwardDays <= 0) return

        val dates = getRecurrenceDateListUseCase.invoke(
            rrule = entry.rrule,
            startEpochDay = entry.startEpochDay,
            finishEpochDay = entry.finishEpochDay,
            horizonForwardDays = horizonForwardDays,
        )

        entryOccurrenceDao.insertAll(
            dates.map { EntryOccurrenceEntity(entryId = entry.id, epochDay = it) }
        )
    }

    private fun buildCalendar(
        entriesWithDays: List<EntryWithOccurrenceRow>,
        goals: List<GoalEntity>,
        logs: List<LogEntity>,
    ): List<CalendarModel> {
        val goalsByEntryId = goals.groupBy { it.entryId }
        val logsByGoalAndDay = logs.groupBy { it.goalId to it.epochDay }

        return entriesWithDays.map { row ->
            val entryGoals = goalsByEntryId[row.entry.id].orEmpty()
                .map { it.toCalendarGoal(logsByGoalAndDay[it.id to row.epochDay].orEmpty()) }

            CalendarModel(
                date = LocalDate.ofEpochDay(row.epochDay),
                entry = row.entry.toCalendarEntry(),
                goals = entryGoals.toCalendarGoalsModelOrNull(),
            )
        }
    }

    private companion object {
        const val SAFETY_MARGIN_DAYS = 7L
    }
}