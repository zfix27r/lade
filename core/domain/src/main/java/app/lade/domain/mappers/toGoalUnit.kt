package app.lade.domain.mappers

import app.lade.domain.models.GoalUnit
import app.lade.domain.models.GoalUnit.UNKNOWN
import app.lade.domain.models.GoalUnit.entries

fun String?.toGoalUnit(): GoalUnit =
    entries.find { it.storage == this } ?: UNKNOWN