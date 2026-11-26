package app.lade.agendastore.api.agenda.update

import app.lade.agendastore.api.agenda.OccurrenceConfig.HORIZON_FORWARD_DAYS
import app.lade.agendastore.internal.mappers.applyUpdate
import app.lade.agendastore.internal.mappers.toEntity
import app.lade.agendastore.internal.dao.EntryDao
import app.lade.agendastore.internal.dao.EntryOccurrenceDao
import app.lade.agendastore.internal.dao.GoalDao
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.entities.EntryOccurrenceEntity
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.database.Transaction
import app.lade.domain.models.GoalState
import app.lade.logger.api.Logger
import app.lade.recurrence.api.GetRecurrenceDateListUseCase
import jakarta.inject.Inject
import java.time.Instant

/**
 * Обновляет entry (опционально — с целями) и пересобирает вхождения.
 *
 * - При изменении `rrule`/`startEpochDay`/`finishEpochDay` — все occurrences
 *   entry пересобираются по новому правилу. Логи не трогаются.
 * - Цели: `null` — не трогаем; список — sync по `id`:
 *   - `id == null` → insert;
 *   - `id` есть в БД (ACTIVE) → update;
 *   - `id` есть в БД (ARCHIVED) → unarchive + update;
 *   - `id` нет в БД → warning, пропуск.
 *   Отсутствующие активные: есть логи → ARCHIVED, нет логов → delete.
 * - Нет entry — warning, no-op.
 * - Всё в одной транзакции.
 */
class AgendaUpdateUseCase @Inject constructor(
    private val transaction: Transaction,
    private val entryDao: EntryDao,
    private val goalDao: GoalDao,
    private val entryOccurrenceDao: EntryOccurrenceDao,
    private val getRecurrenceDateListUseCase: GetRecurrenceDateListUseCase,
    private val logger: Logger,
) {
    suspend operator fun invoke(input: UpdateAgendaModel) {
        transaction.runIn {
            val oldEntry = entryDao.getById(input.entry.id)

            if (oldEntry == null) {
                logger.warn { "AgendaUpdate: entry ${input.entry.id} not found" }
                return@runIn
            }

            val nowSec = Instant.now().epochSecond
            val newEntry = oldEntry.applyUpdate(input.entry, nowSec)

            entryDao.update(newEntry)

            if (oldEntry.affectsOccurrences(newEntry)) {
                rebuildOccurrences(newEntry)
            }

            input.goals?.let { goals -> syncGoals(newEntry.id, goals, nowSec) }
        }
    }

    private fun EntryEntity.affectsOccurrences(new: EntryEntity): Boolean =
        rrule != new.rrule ||
                startEpochDay != new.startEpochDay ||
                finishEpochDay != new.finishEpochDay

    private suspend fun rebuildOccurrences(entry: EntryEntity) {
        val dates = getRecurrenceDateListUseCase.invoke(
            rrule = entry.rrule,
            startEpochDay = entry.startEpochDay,
            finishEpochDay = entry.finishEpochDay,
            horizonForwardDays = HORIZON_FORWARD_DAYS,
        )

        entryOccurrenceDao.deleteByEntryId(entry.id)
        entryOccurrenceDao.insertAll(
            dates.map { EntryOccurrenceEntity(entryId = entry.id, epochDay = it) }
        )
    }

    private suspend fun syncGoals(entryId: Long, goals: List<UpdateGoalModel>, nowSec: Long) {
        val existing = goalDao.getByEntryId(entryId)
        val existingById = existing.associateBy { it.id }
        val incomingIds = goals.mapNotNull { it.id }.toSet()

        val missingActiveIds = findMissingActiveIds(existing, incomingIds)
        if (missingActiveIds.isNotEmpty()) {
            removeGoals(entryId, missingActiveIds, nowSec)
        }

        applyIncomingGoals(entryId, goals, existingById, nowSec)
    }

    private fun findMissingActiveIds(
        existing: List<GoalEntity>,
        incomingIds: Set<Long>,
    ): Set<Long> =
        existing
            .asSequence()
            .filter { it.state == GoalState.ACTIVE.storage }
            .map { it.id }
            .filterNot { it in incomingIds }
            .toSet()

    private suspend fun removeGoals(entryId: Long, goalIds: Set<Long>, nowSec: Long) {
        val withLogs = findGoalIdsWithLogs(entryId, goalIds)

        val toDelete = goalIds - withLogs

        if (toDelete.isNotEmpty()) deleteGoals(toDelete)
        if (withLogs.isNotEmpty()) archiveGoals(withLogs, nowSec)
    }

    private suspend fun findGoalIdsWithLogs(entryId: Long, goalIds: Set<Long>): Set<Long> {
        val withoutLogs = goalDao.activeGoalIdsWithoutLogs(entryId).toSet()
        return goalIds - withoutLogs
    }

    private suspend fun deleteGoals(ids: Set<Long>) {
        goalDao.deleteByIds(ids.toList())
    }

    private suspend fun archiveGoals(ids: Set<Long>, nowSec: Long) {
        goalDao.updateStateByIds(
            ids = ids.toList(),
            state = GoalState.ARCHIVED.storage,
            nowSec = nowSec,
        )
    }

    private suspend fun applyIncomingGoals(
        entryId: Long,
        goals: List<UpdateGoalModel>,
        existingById: Map<Long, GoalEntity>,
        nowSec: Long,
    ) {
        val newGoals = mutableListOf<GoalEntity>()

        goals.forEach { goal ->
            val current = goal.id?.let(existingById::get)

            when (current) {
                null -> {
                    if (goal.id == null) {
                        newGoals += goal.toEntity(entryId, nowSec)
                    } else {
                        logger.warn { "AgendaUpdate: goal ${goal.id} not found for entry $entryId" }
                    }
                }
                else -> {
                    if (current.state == GoalState.ARCHIVED.storage) {
                        goalDao.update(unarchive(goal, current, nowSec))
                    } else {
                        goalDao.update(goal.applyUpdate(current, nowSec))
                    }
                }
            }
        }

        if (newGoals.isNotEmpty()) {
            goalDao.insertAll(newGoals)
        }
    }

    private fun unarchive(goal: UpdateGoalModel, current: GoalEntity, nowSec: Long): GoalEntity =
        goal.applyUpdate(current, nowSec).copy(state = GoalState.ACTIVE.storage)
}