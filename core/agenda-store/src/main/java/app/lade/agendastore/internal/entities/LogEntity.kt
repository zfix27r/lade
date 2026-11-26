package app.lade.agendastore.internal.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Лог — снимок [GoalEntity] и результата на конкретный день.
 *
 * [goalId] — цель, к которой относится лог.
 * [epochDay] — день, к которому относится лог. UnixEpoch в днях.
 * Пара ([goalId], [epochDay]) уникальна: одна цель — один лог в день.
 *
 * [plannedValue] / [plannedUnit] / [plannedSets] / [plannedValuePerSet] / [plannedWeight] —
 * снимок цели на момент этого дня. Хранится явно, чтобы изменение цели
 * задним числом не искажало историю прогресса..
 *
 * [actualValue] / [actualSets] / [actualValuePerSet] / [actualWeight] — фактический результат.
 *
 * [createdAtSec] — время создания. UnixEpoch в секундах. Заполняется единожды.
 * [updatedAtSec] — время последнего изменения. UnixEpoch в секундах.
 */
@Entity(
    tableName = "logs",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["goalId", "epochDay"], unique = true),
    ],
)
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,

    val epochDay: Long,

    val plannedValue: Double,
    val plannedUnit: String,
    val plannedSets: Int? = null,
    val plannedValuePerSet: Double? = null,
    val plannedWeight: Double? = null,

    val actualValue: Double? = null,
    val actualSets: Int? = null,
    val actualValuePerSet: Double? = null,
    val actualWeight: Double? = null,

    val updatedAtSec: Long,
    val createdAtSec: Long,
)