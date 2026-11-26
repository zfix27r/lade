package app.lade.agendastore.internal.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import app.lade.domain.models.EntryState

/**
 * Запись календаря.
 *
 * Время не зависит от часового пояса устройства.
 * [startEpochDay] — дата начала. UnixEpoch в днях.
 * [finishEpochDay] — дата окончания. UnixEpoch в днях. `null` = бессрочно.
 * [startTimeSec] — время начала. Секунды от полуночи. `null` = весь день.
 * [finishTimeSec] — время окончания. Секунды от полуночи. Используется только в паре с [startTimeSec].
 * [updatedAtSec] — время последнего изменения. UnixEpoch в секундах.
 * [createdAtSec] — время создания. UnixEpoch в секундах. Заполняется единожды.
 *
 * [rrule] — правило повторения. Если задано, запись проецируется
 * на все даты, где срабатывает правило, внутри диапазона от [startEpochDay]
 * до [finishEpochDay].
 *
 * [state] — текущее состояние, строго описано [EntryState].
 */
@Entity(
    tableName = "entries",
    indices = [Index("startEpochDay"), Index("finishEpochDay")],
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    val title: String,
    val kind: String,

    val startEpochDay: Long,
    val finishEpochDay: Long? = null,

    val startTimeSec: Int? = null,
    val finishTimeSec: Int? = null,

    val rrule: String? = null,

    val state: Int = EntryState.ACTIVE.storage,

    val updatedAtSec: Long,
    val createdAtSec: Long,
)