package app.lade.agendastore.api.agenda.create

import app.lade.domain.models.GoalUnit

data class CreateGoalModel(
    val title: String?,

    val targetValue: Double,
    val unit: GoalUnit,
    val sets: Int?,
    val valuePerSet: Double?,
    val weight: Double?,
)