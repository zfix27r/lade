## ObserveRangeUseCase
UseCase раскладывает данные entry+goal+log по дням из диапазона дат. Entry не привязаны к датам жёстко: у них есть `startEpochDay`, опциональные `finishEpochDay` и `rrule`.

```
Request (dateTimeFrom, dateTimeTo)
  │
  ▼
┌───────────────────────────────────────────────────────────┐
│  1. Загрузка данных                                       │
│                                                           │
│  entries — SELECT * FROM entries                          │
│             WHERE dateTimeFrom < :dateTimeTo              │
│               AND (dateTimeTo IS NULL                     │
│                 OR dateTimeTo >= :dateTimeFrom)            │
│                                                           │
│  goals   — SELECT * FROM goals                            │
│             WHERE entryId IN (                            │
│               SELECT id FROM entries                      │
│               WHERE dateTimeFrom < :dateTimeTo            │
│                 AND (dateTimeTo IS NULL                   │
│                   OR dateTimeTo >= :dateTimeFrom)          │
│             )                                             │
│                                                           │
│  logs    — SELECT * FROM logs                             │
│             WHERE dateTime BETWEEN :dateTimeFrom          │
│                                AND :dateTimeTo             │
│                                                           │
│  Все три — Flow. Таймеры — часть logs                     │
│  (timerState, accumulatedSeconds).                        │
└───────────────────────────────────────────────────────────┘
  │
  ▼
┌───────────────────────────────────────────────────────────┐
│  2. Проекция + сборка CalendarDayModel                    │
│                                                           │
│  2.1 Раскладка entry по датам                          │
│  Для каждого entry:                                       │
│    Без rrule, dateTimeTo == null → все дни [dateTimeFrom, dateTimeTo запроса] │
│    Без rrule, dateTimeTo != null → все дни [dateTimeFrom, dateTimeTo entry]   │
│    С rrule → RecurrenceEngine.isDue() на каждый день     │
│                                                           │
│  2.2 Сборка модели                                     │
│  Для каждой даты из [dateTimeFrom, dateTimeTo]:           │
│    берём entry с этой даты                                 │
│    мержим goals[entryId]                                   │
│    мержим logs[entryId][dateTime]                          │
│    → CalendarDayModel(date, agendas)                      │
│                                                           │
│  Результат: Flow<List<CalendarDayModel>>                  │
└───────────────────────────────────────────────────────────┘
```