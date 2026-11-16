package app.lade.calendardata.internal.mapper

import app.lade.agendastore.entities.EntryEntity
import app.lade.agendastore.entities.GoalEntity
import app.lade.agendastore.entities.LogEntity
import app.lade.calendardata.api.models.CalendarDataEntryModel
import app.lade.calendardata.api.models.CalendarDataGoalModel
import app.lade.calendardata.api.models.CalendarDataGoalsModel
import app.lade.calendardata.api.models.CalendarDataAgendaModel
import app.lade.calendardata.api.models.CalendarDataTimerModel
import app.lade.calendardata.api.models.CalendarDataTimerState
import app.lade.domain.models.GoalUnit

internal fun EntryEntity.toAgendaModel(
    goals: List<GoalEntity>,
    logs: List<LogEntity>,
): CalendarDataAgendaModel? {
    val kind = toEntryKind() ?: return null
    val logsByGoal = logs.filter { it.goalId != null }.associateBy { it.goalId }
    val cardGoals = goals.map { it.toModel(logsByGoal[it.id]) }

    return CalendarDataAgendaModel(
        entry = CalendarDataEntryModel(
            id = id,
            kind = kind,
            title = title,
            timeFrom = toLocalTimeFrom(),
            timeTo = toLocalTimeTo(),
            duration = duration,
        ),
        goals = if (cardGoals.isEmpty()) null else CalendarDataGoalsModel(
            goals = cardGoals,
            done = cardGoals.count { it.isDone },
            total = cardGoals.size,
        ),
        timer = buildTimer(this, logs),
        notifications = null,
    )
}

internal fun GoalEntity.toModel(log: LogEntity?): CalendarDataGoalModel =
    CalendarDataGoalModel(
        id = id,
        title = title,
        isDone = isDone(log),
        actualAmount = log?.actualAmount,
        plannedAmount = amount,
        unit = GoalUnit.fromStorage(unit),
        repeat = repeat,
        weight = weight,
    )

internal fun buildTimer(entry: EntryEntity, logs: List<LogEntity>): CalendarDataTimerModel? {
    val duration = entry.duration ?: return null
    val startMinutes = entry.time ?: return null

    val lastTimer = logs
        .filter { it.goalId == null && it.timerState != null }
        .maxByOrNull { it.createdAtEpochMs }

    return CalendarDataTimerModel(
        plannedStartMinutes = startMinutes,
        durationMinutes = duration,
        state = CalendarDataTimerState.fromStorage(lastTimer?.timerState),
        startedAtMs = lastTimer?.timerStartedAtMs,
        accumulatedSeconds = lastTimer?.accumulatedSeconds ?: 0,
        actualMinutes = lastTimer?.actualAmount,
    )
}