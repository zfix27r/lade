package app.lade.agenda.data.log

import app.lade.agenda.api.log.LogModel
import app.lade.agendastore.entities.LogEntity

fun LogEntity.toApi(): LogModel = LogModel(
    id = id,
    entryId = entryId,
    epochDay = epochDay,
    goalId = goalId,
    name = title,
    unit = unit,
    plannedAmount = plannedAmount,
    plannedRepeat = plannedRepeat,
    plannedWeight = plannedWeight,
    actualAmount = actualAmount,
    actualRepeat = actualRepeat,
    actualWeight = actualWeight,
    createdAtEpochMs = createdAtEpochMs,
)

fun LogModel.toEntity(): LogEntity = LogEntity(
    id = id,
    entryId = entryId,
    epochDay = epochDay,
    goalId = goalId,
    title = name,
    unit = unit,
    plannedAmount = plannedAmount,
    plannedRepeat = plannedRepeat,
    plannedWeight = plannedWeight,
    actualAmount = actualAmount,
    actualRepeat = actualRepeat,
    actualWeight = actualWeight,
    createdAtEpochMs = createdAtEpochMs,
)