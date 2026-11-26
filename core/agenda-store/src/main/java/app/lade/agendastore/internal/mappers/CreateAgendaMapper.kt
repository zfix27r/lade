package app.lade.agendastore.internal.mappers

import app.lade.agendastore.api.agenda.create.CreateEntryModel
import app.lade.agendastore.api.agenda.create.CreateGoalModel
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.GoalEntity

internal fun CreateEntryModel.toEntity(nowSec: Long): EntryEntity =
    EntryEntity(
        title = title,
        kind = kind.storage,
        startEpochDay = startDate.toEpochDay(),
        finishEpochDay = finishDate?.toEpochDay(),
        startTimeSec = startTime?.toSecondOfDay(),
        finishTimeSec = finishTime?.toSecondOfDay(),
        rrule = rrule,
        state = state.storage,
        updatedAtSec = nowSec,
        createdAtSec = nowSec,
    )

internal fun CreateGoalModel.toEntity(entryId: Long, nowSec: Long): GoalEntity =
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