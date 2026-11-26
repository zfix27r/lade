package app.lade.agendastore.api.agenda.create

import app.lade.agendastore.api.agenda.OccurrenceConfig.HORIZON_FORWARD_DAYS
import app.lade.agendastore.internal.mappers.toEntity
import app.lade.agendastore.internal.dao.EntryDao
import app.lade.agendastore.internal.dao.EntryOccurrenceDao
import app.lade.agendastore.internal.dao.GoalDao
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.EntryOccurrenceEntity
import app.lade.database.Transaction
import app.lade.recurrence.api.GetRecurrenceDateListUseCase
import jakarta.inject.Inject
import java.time.Instant

/**
 * Создаёт [EntryEntity] + [GoalEntity]'s и материализует вхождения [EntryOccurrenceEntity]
 *
 * ## Вход
 * [CreateAgendaModel]: entry + опциональный список целей.
 * Преобразование UI-типов в хранимый вид — через internal-мапперы.
 *
 * ## Транзакционность
 * entry + goals + occurrences — одна транзакция. Ошибка → откат.
 *
 * ## Запись
 * запись [EntryEntity]
 *
 * ## Цели
 * Если `goals != null` → запись всех [GoalEntity]'s.
 *
 * ## Вхождения
 * - `rrule == null` → одно вхождение по `startEpochDay`.
 * - `rrule != null`:
 *   - окно `[startEpochDay, min(startEpochDay + HORIZON_FORWARD_DAYS, finishEpochDay)]`;
 *   - `dtStart = startEpochDay` — COUNT считается от исходного старта, не от окна;
 *   - `finishEpochDay < startEpochDay` (битые данные) → одно вхождение
 *     по `startEpochDay`;
 *   - иначе — даты из `getRecurrenceDateListUseCase`. Если список пуст
 *     (битый rrule, `COUNT=0`, `UNTIL` в прошлом и т.п.) — occurrences
 *     не вставляются, entry не появится в календаре. Валидация rrule
 *     до создания — отдельная задача.
 */
class AgendaCreateUseCase @Inject constructor(
    private val transaction: Transaction,
    private val entryDao: EntryDao,
    private val goalDao: GoalDao,
    private val entryOccurrenceDao: EntryOccurrenceDao,
    private val getRecurrenceDateListUseCase: GetRecurrenceDateListUseCase,
) {
    suspend operator fun invoke(input: CreateAgendaModel) {
        val nowSec = Instant.now().epochSecond

        transaction.runIn {
            val insertedEntry = insertEntry(input.entry, nowSec)

            input.goals?.let {
                insertGoals(
                    entryId = insertedEntry.id,
                    goals = it,
                    nowSec = nowSec
                )
            }

            insertEntryOccurrence(insertedEntry)
        }
    }

    private suspend fun insertEntry(entry: CreateEntryModel, nowSec: Long): EntryEntity {
        val entryEntity = entry.toEntity(nowSec)
        val entryId = entryDao.insert(entryEntity)

        return entryEntity.copy(id = entryId)
    }

    private suspend fun insertGoals(
        entryId: Long,
        goals: List<CreateGoalModel>,
        nowSec: Long
    ) {
        val goalEntities = goals.map { it.toEntity(entryId, nowSec) }
        goalDao.insertAll(goalEntities)
    }

    private suspend fun insertEntryOccurrence(entry: EntryEntity) {
        val dates = getRecurrenceDateListUseCase.invoke(
            rrule = entry.rrule,
            startEpochDay = entry.startEpochDay,
            finishEpochDay = entry.finishEpochDay,
            horizonForwardDays = HORIZON_FORWARD_DAYS,
        )

        entryOccurrenceDao.insertAll(dates.map { EntryOccurrenceEntity(entry.id, it) })
    }
}