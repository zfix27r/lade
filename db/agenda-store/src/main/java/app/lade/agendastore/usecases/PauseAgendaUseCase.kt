package app.lade.agendastore.usecases


/**
 * ПАУЗА (Pause)
 *
 * Намерение пользователя:
 * «Сейчас не могу / не хочу, но ПЛАНИРУЮ ВЕРНУТЬСЯ. Не удаляй, не прячь —
 *  я хочу видеть, что это на паузе. Это ещё в игре.»
 *
 * Семантика:
 * - ВРЕМЕННОЕ состояние. Ожидается возобновление (Resume).
 * - Agenda ОСТАЁТСЯ видимой в основном списке (приглушённой, с бейджем «На паузе»).
 * - Не срабатывает: напоминания/таймеры/повторы приостановлены.
 * - История (goals/logs) сохраняется.
 * - Отличие от архива: пауза = «вернусь», архив = «закончил».
 *
 * Переходы:
 * - Active → Paused
 * - Paused → Active (Resume)
 * - Paused → Archived (Archive)
 *
 * UI-контракт:
 * - Иконка ⏸, бейдж «На паузе».
 * - Карточка приглушена (не скрыта).
 * - Действие «Возобновить» на видном месте.
 */
/*
class PauseAgendaUseCase @Inject constructor(
    private val entryDao: EntryDao,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(entryId: Long): Result<Unit> = runCatching {
        val entry = entryDao.getById(entryId)
            ?: error("Entry $entryId not found")

        // Уже на паузе — идемпотентно, ничего не делаем
        if (entry.isPaused) return@runCatching

        entryDao.update(
            entry.copy(
                isPaused = true,
                updatedAt = clock.millis(),
            )
        )

        // Приостановить напоминания/повторы
        reminderScheduler.cancel(entryId)
    }
}*/
