package app.lade.agendastore.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Цель — количественный показатель, привязанный к [EntryEntity].
 *
 * [amount] — плановое значение. [unit] — единица измерения
 * (times, minutes, reps, kg, liters, pages).
 *
 * [repeat] — период в днях. null = однократная цель.
 * 1 = ежедневно, 7 = еженедельно, 30 = ежемесячно.
 *
 * [weight] — вес в статистике. Для расчёта относительной важности целей.
 *
 * [createdAt] — время создания (epochMs). Заполняется один раз при вставке.
 * [updatedAt] — время последнего изменения (epochMs). Обновляется при любой записи.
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

    val title: String,
    val amount: Int,
    val unit: String,

    val repeat: Int? = null,
    val weight: Double? = null,

    val updatedAt: Long,
    val createdAt: Long,
)