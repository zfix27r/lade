package app.lade.domain.mappers

import app.lade.domain.models.TimerState
import app.lade.domain.models.TimerState.entries

fun String?.toTimerState(): TimerState =
    entries.find { it.storage == this } ?: TimerState.RUNNING
