package app.lade.agendastore.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.lade.domain.models.EntryState

/**
 * Диапазон дат, к которому привязана запись.
 * [dateTimeFrom] — начало (обязательно). [dateTimeTo] — конец (null = бессрочно).
 * Для повторяющихся записей ([rrule]) — даты первого вхождения.
 *
 * [rrule] — правило повторения (RRULE). Если задано, запись проецируется
 * на все даты, где срабатывает правило, внутри диапазона от [dateTimeFrom] до [dateTimeTo].
 * Без rrule запись попадает ровно на одну дату ([dateTimeFrom]) или на диапазон.
 *
 * [state] — текущее состояние, строго описано [EntryState].
 * [createdAt] — время создания (epochMs). Заполняется один раз при вставке.
 * [updatedAt] — время последнего изменения (epochMs). Обновляется при любой записи.
 */

@Entity(
    tableName = "entries",
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    val title: String,

    val dateTimeFrom: Long,
    val dateTimeTo: Long? = null,

    val rrule: String? = null,

    val state: Int = EntryState.ACTIVE.storage,

    val updatedAt: Long,
    val createdAt: Long,
)