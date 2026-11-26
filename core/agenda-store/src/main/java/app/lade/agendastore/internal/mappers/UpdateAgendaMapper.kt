package app.lade.agendastore.internal.mappers

import app.lade.agendastore.api.agenda.update.UpdateEntryModel
import app.lade.agendastore.api.agenda.update.UpdateGoalModel
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.GoalEntity

internal fun EntryEntity.applyUpdate(input: UpdateEntryModel, nowSec: Long): EntryEntity =
    copy(
        title = input.title,
        kind = input.kind.storage,
        startEpochDay = input.startDate.toEpochDay(),
        finishEpochDay = input.finishDate?.toEpochDay(),
        startTimeSec = input.startTime?.toSecondOfDay(),
        finishTimeSec = input.finishTime?.toSecondOfDay(),
        rrule = input.rrule,
        state = input.state.storage,
        updatedAtSec = nowSec,
    )

internal fun UpdateGoalModel.applyUpdate(current: GoalEntity, nowSec: Long): GoalEntity =
    current.copy(
        title = title,
        targetValue = targetValue,
        unit = unit.storage,
        sets = sets,
        valuePerSet = valuePerSet,
        weight = weight,
        updatedAtSec = nowSec,
    )

internal fun UpdateGoalModel.toEntity(entryId: Long, nowSec: Long): GoalEntity =
    GoalEntity(
        entryId = entryId,
        title = title,
        targetValue = targetValue,
        unit = unit.storage,
        sets = sets,
        valuePerSet = valuePerSet,
        weight = weight,
        updatedAtSec = nowSec,
        createdAtSec = nowSec,
    )