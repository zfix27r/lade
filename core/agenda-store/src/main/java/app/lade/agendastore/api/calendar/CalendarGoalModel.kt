package app.lade.agendastore.api.calendar

import app.lade.domain.models.GoalState
import app.lade.domain.models.GoalUnit

data class CalendarGoalModel(
    val id: Long,
    val title: String?,
    val state: GoalState,

    val isDone: Boolean,

    val actualValue: Double?,
    val plannedValue: Double?,

    val unit: GoalUnit,
    val sets: Int?,
    val valuePerSet: Double?,
    val weight: Double?,
)