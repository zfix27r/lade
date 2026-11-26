package app.lade.agendastore.internal.mappers

import app.lade.agendastore.api.calendar.CalendarEntryModel
import app.lade.agendastore.api.calendar.CalendarGoalModel
import app.lade.agendastore.api.calendar.CalendarGoalsModel
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.agendastore.internal.entities.LogEntity
import app.lade.domain.mappers.toEntryKind
import app.lade.domain.mappers.toEntryState
import app.lade.domain.mappers.toGoalState
import app.lade.domain.mappers.toGoalUnit
import app.lade.domain.mappers.toLocalTimeOfDay
import app.lade.domain.models.GoalState

internal fun EntryEntity.toCalendarEntry(): CalendarEntryModel =
    CalendarEntryModel(
        id = id,
        kind = kind.toEntryKind(),
        title = title,
        state = state.toEntryState(),
        timeFrom = startTimeSec.toLocalTimeOfDay(),
        timeTo = finishTimeSec.toLocalTimeOfDay(),
        isRecurring = rrule != null,
    )

internal fun GoalEntity.toCalendarGoal(logs: List<LogEntity>): CalendarGoalModel {
    val log = logs.firstOrNull()
    val actual = log?.actualValue
    val planned = log?.plannedValue ?: targetValue

    return CalendarGoalModel(
        id = id,
        title = title,
        state = state.toGoalState(),
        isDone = actual != null && actual >= planned,
        actualValue = actual,
        plannedValue = planned,
        unit = unit.toGoalUnit(),
        sets = sets,
        valuePerSet = valuePerSet,
        weight = weight,
    )
}

internal fun List<CalendarGoalModel>.toCalendarGoalsModelOrNull(): CalendarGoalsModel? {
    if (isEmpty()) return null
    val active = filter { it.state == GoalState.ACTIVE }
    return CalendarGoalsModel(
        goals = this,
        total = size,
        totalActive = active.size,
        done = active.count { it.isDone },
    )
}