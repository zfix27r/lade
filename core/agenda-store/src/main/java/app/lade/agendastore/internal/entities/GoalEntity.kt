package app.lade.agendastore.internal.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import app.lade.domain.models.GoalState
import app.lade.domain.models.GoalUnit

/**
 * Цель — количественный показатель, привязанный к [EntryEntity].
 *
 * [title] — Название. null = цель наследует название entry.
 *
 * [targetValue] — Значение. Для целей с подходами равен [valuePerSet] * [sets].
 * [unit] — единица измерения. Строго [GoalUnit].
 *
 * [valuePerSet] / [sets] — значения с подходами: 10х3 = sets 3, valuePerSet 10.
 * [weight] — опциональная нагрузка/значимость (кг в тренировках)
 *
 * [updatedAtSec] — время последнего изменения. UnixEpoch в секундах.
 * [createdAtSec] — время создания. UnixEpoch в секундах. Заполняется единожды.
 */
@Entity(
    tableName = "goals",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("entryId"),
    ],
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryId: Long,

    val title: String? = null,

    val targetValue: Double,
    val unit: String = GoalUnit.UNKNOWN.storage,

    val sets: Int? = null,
    val valuePerSet: Double? = null,
    val weight: Double? = null,

    val state: Int = GoalState.ACTIVE.storage,

    val updatedAtSec: Long,
    val createdAtSec: Long,
)