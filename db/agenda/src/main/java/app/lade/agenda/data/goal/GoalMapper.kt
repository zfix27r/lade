package app.lade.agenda.data.goal

import app.lade.agenda.api.goal.GoalModel
import app.lade.agendastore.entities.GoalEntity

fun GoalEntity.toApi(): GoalModel = GoalModel(
    id = id,
    entryId = entryId,
    title = title,
    amount = amount,
    unit = unit,
    repeat = repeat,
    weight = weight,
    updatedAt = updatedAt,
    createdAt = createdAt,
)

fun GoalModel.toEntity(entryId: Long): GoalEntity = GoalEntity(
    id = id,
    entryId = entryId,
    title = title,
    amount = amount,
    unit = unit,
    repeat = repeat,
    weight = weight,
    updatedAt = updatedAt,
    createdAt = createdAt,
)