package app.lade.agendastore.usecases


/**
 * АРХИВ (Archive)
 *
 * Намерение пользователя:
 * «Я ЗАКОНЧИЛ. Больше не актуально / бросил / сдал / прошло.
 *  Сохрани историю, но убери из глаз. Возвращаться не планирую
 *  (или очень редко).»
 *
 * Семантика:
 * - УСТОЙЧИВОЕ состояние. Возврат возможен, но НЕ ожидается.
 * - Agenda СКРЫТА из основного списка (уходит в архив).
 * - Не срабатывает вообще (полностью выключена).
 * - История (goals/logs) сохраняется для анализа.
 * - Отличие от паузы: архив = «закончил», пауза = «вернусь».
 *
 * Переходы:
 * - Active → Archived
 * - Paused → Archived
 * - Archived → Active (Unarchive) — редко
 *
 * UI-контракт:
 * - Иконка 📦, бейдж «В архиве».
 * - Agenda НЕ в основном списке — в «Архив» (экран/фильтр/секция — обсудить).
 * - Действие «Вернуть из архива» (не «Возобновить»).
 */

/*
class ArchiveAgendaUseCase @Inject constructor(
    private val entryDao: EntryDao,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long): Result<Unit> = runCatching {
        val entry = entryDao.getById(entryId)
            ?: error("Entry $entryId not found")

        // Уже в архиве — идемпотентно
        if (entry.isArchived) return@runCatching

        entryDao.update(
            entry.copy(
                isArchived = true,
                // Архивирование из паузы снимает паузу — состояние устойчивое
                isPaused = false,
                updatedAt = clock.millis(),
            )
        )

        // Архив не срабатывает вообще
        reminderScheduler.cancel(entryId)
    }
}*/
