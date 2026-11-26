package app.lade.domain.mappers

import app.lade.domain.models.GoalState
import app.lade.domain.models.GoalState.ACTIVE
import app.lade.domain.models.GoalState.entries

fun Int.toGoalState(): GoalState =
    entries.find { it.storage == this } ?: ACTIVE
