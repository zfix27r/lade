package app.lade.agendastore.api.agenda.update

import app.lade.domain.models.GoalUnit

data class UpdateGoalModel(
    val id: Long?,
    val title: String?,
    val targetValue: Double,
    val unit: GoalUnit,
    val sets: Int?,
    val valuePerSet: Double?,
    val weight: Double?,
)