package app.lade.calendardata.internal.mapper

import app.lade.agendastore.entities.GoalEntity
import app.lade.agendastore.entities.LogEntity

internal fun GoalEntity.isDone(log: LogEntity?): Boolean {
    val targetAmount = amount
    val actual = log?.actualAmount ?: 0
    val amountReached = when {
        targetAmount == null -> actual > 0
        else -> actual >= targetAmount
    }
    val repeatTarget = repeat
    val actualRepeat = log?.actualRepeat ?: 0
    val repeatReached = when {
        repeatTarget == null -> true
        else -> actualRepeat >= repeatTarget
    }
    return amountReached && repeatReached
}

internal fun GoalEntity.toLogEntity(
    entryId: Long,
    epochDay: Long,
    actualAmount: Int,
    actualRepeat: Int,
    now: Long,
): LogEntity = LogEntity(
    entryId = entryId,
    epochDay = epochDay,
    goalId = id,
    title = title,
    unit = unit,
    plannedAmount = amount,
    plannedRepeat = repeat,
    plannedWeight = weight,
    actualAmount = actualAmount,
    actualRepeat = actualRepeat,
    actualWeight = weight,
    createdAtEpochMs = now,
)