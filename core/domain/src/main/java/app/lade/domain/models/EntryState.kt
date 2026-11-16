package app.lade.domain.models

/**
 * ACTIVE — полный доступ: редактирование, observe, логи, уведомления.
 *
 * ARCHIVED — только просмотр и возврат в [ACTIVE].
 *   Редактирование, логи, уведомления заблокированы.
 *
 * PAUSED — редактирование доступно. Observe, логи, уведомления заблокированы.
 *   Для временной заморозки без архивации.
 *
 * COMPLETED — только просмотр и возврат в [ACTIVE] (reopen).
 *   Редактирование, логи, уведомления заблокированы.
 *   Для задач и целей с финальным результатом.
 *
 * MISSED — только просмотр и возврат в [ACTIVE] (reopen).
 *   Редактирование, логи, уведомления заблокированы.
 *   Для recurring-дней, где дедлайн прошёл.
 *
 * Все состояния reopen-able: из любого можно вернуться в [ACTIVE].
 */
enum class EntryState(val storage: Int) {
    ACTIVE(0),
    ARCHIVED(1),
    PAUSED(2),
    COMPLETED(3),
    MISSED(4),
    ;

    companion object {
        fun fromStorage(value: Int): EntryState =
            entries.find { it.storage == value } ?: ACTIVE
    }
}