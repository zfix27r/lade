package app.lade.calendardata.internal.timer

import app.lade.agendastore.entities.LogEntity

internal fun List<LogEntity>.findTimerLog(): LogEntity? =
    filter { it.goalId == null && it.timerState != null }
        .maxByOrNull { it.createdAtEpochMs }

internal fun LogEntity.elapsedSeconds(nowMs: Long): Int {
    val startedAt = timerStartedAtMs ?: return 0
    return ((nowMs - startedAt) / 1000).toInt().coerceAtLeast(0)
}
