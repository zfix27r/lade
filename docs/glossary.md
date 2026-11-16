# Глоссарий и схема БД

Термины домена и таблицы Room в одном месте. Канон полей сущности — в `doc/` фичи-владельца.

## Модель данных

```
Entry (entries) ──┬── Goal (goals)   [1:N, CASCADE]
                  └── Log  (logs)    [1:N, CASCADE]
```

`Entry` — единица плана на день. Всё, что видно в календаре, — это `Entry`.
`Goal` — цель внутри `Entry` (шаблон: «30 мин», «2 раза», «5 кг»).
`Log` — факт по `Entry` на конкретный день; если есть `goalId`, то факт по `Goal`.

## Термины

| Термин | Смысл |
|--------|-------|
| `Entry` | Запись плана: заметка, задача, событие, привычка или расписание. Таблица `entries`. |
| `EntryKind` | Тип `Entry`: `NOTE`, `TASK`, `EVENT`, `HABIT`, `SCHEDULE`. Код — `app.lade.entry.EntryKind`, в БД строка `"note"`, `"task"`, … |
| `Goal` | Цель внутри `Entry`: `amount` + `unit` + опц. `repeat` / `weight`. Живёт только с `Entry`. |
| `Log` | Факт за день. Плановые поля (`planned*`) — снимок цели на дату, фактические (`actual*`) — что реально сделано. |
| `HistoryEvent` | Событие истории по `Entry` (`type` + `payload`). Таблица `history_events`, FK нет — связь по `uniqueTypeId`. |
| `Category` | Тег/категория с `key`, цветом и архивом. Таблица `categories`. |
| `Agenda` | `Entry` + его `Goal` + `Log` на конкретный день, собранные в UI-модель (`CalendarData…Model`). Не таблица. |
| `Projector` | Сборка `Agenda` из `Entry`/`Goal`/`Log` (`CalendarDayProjector`). Не таблица. |
| `RRULE` | Строка повторения (biweekly) в `entries.rrule`, за портом `RecurrenceEngine`. |
| `epochDay` | День как `Long` (`LocalDate.toEpochDay()`). Время внутри дня — минуты от полуночи (`Int`). |
| `DayPart` | Часть дня (утро/день/вечер) для группировки в UI. Своей таблицы нет. |
| `temporal` | Слой повторений и пикеров: `temporal.domain` (RRULE, `RecurrenceDraft`) + `temporal.ui`. |
| `Timer` | Открытый `Log` с `timerStartedAtMs != null`. Закрывается `…TimerFinishUseCase`: `timerStartedAtMs = null`, пишется `actualAmount`. |
| `SSOT` | Единственный источник правды. Для данных — Room; отключение интеграции не удаляет ручные данные. |

## Таблицы

`LadeDatabase` (v15, `exportSchema = false`). FK везде на `entries.id` с `CASCADE`.

### `entries` — `EntryEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `kind` | `String` | `EntryKind.storage` |
| `title` | `String` | |
| `date` | `Long` | начало, epochDay |
| `dateEnd` | `Long?` | конец диапазона, epochDay |
| `time` / `timeEnd` | `Int?` | минуты от полуночи |
| `rrule` | `String?` | повтор |
| `duration` | `Int?` | минуты |

### `goals` — `GoalEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `entryId` | `Long` | FK → `entries.id`, CASCADE, индекс |
| `templateId` | `Long?` | индекс; шаблон, из которого создана цель |
| `title` | `String` | |
| `unit` | `String` | `GoalUnit` |
| `amount` | `Int?` | план |
| `repeat` | `Int?` | |
| `weight` | `Double?` | |
| `archivedAtEpochMs` | `Long?` | архив |

### `logs` — `LogEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `entryId` | `Long` | FK → `entries.id`, CASCADE, индекс |
| `epochDay` | `Long` | день факта, индекс |
| `goalId` | `Long?` | индекс; `null` — факт по всему `Entry` |
| `title` | `String?` | |
| `plannedAmount` / `plannedRepeat` / `plannedWeight` | `Int?` / `Int?` / `Double?` | снимок плана на день |
| `unit` | `String?` | |
| `actualAmount` / `actualRepeat` / `actualWeight` | `Int?` / `Int?` / `Double?` | факт |
| `timerStartedAtMs` | `Long?` | `!= null` — таймер идёт |
| `createdAtEpochMs` | `Long` | |

Открытый таймер: `goalId == null && origin-метка == "timer" && actualAmount == null`.
Составные индексы: `(entryId, epochDay)`, `(goalId, epochDay)`.

### `history_events` — `HistoryEventEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `uniqueTypeId` | `Long` | связь с `Entry` без FK, индекс |
| `type` | `String` | |
| `atMs` | `Long` | индекс |
| `payload` | `String?` | |

### `categories` — `CategoryEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `key` | `String?` | unique-индекс: стабильный ключ |
| `title` | `String` | |
| `color` | `String` | |
| `archivedAtEpochMs` | `Long?` | архив |

### `chat_dicts` — `ChatDictEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `title` | `String` | |
| `kind` | `String` | `EntryKind.storage` |
| `phrasesCsv` | `String` | фразы через запятую |
| `systemKey` | `String?` | |
| `archivedAtEpochMs` | `Long?` | архив |

### `chat_messages` — `ChatMessageEntity`

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | `Long` PK | |
| `kind` | `String` | |
| `text` | `String` | |
| `messageKey` | `String?` | |
| `detail` | `String?` | |
| `createdAtEpochMs` | `Long` | |

## Правила

- DAO — только из `db:*` и `*.data`. Не лезть в DAO из `*.ui` / `*.domain`.
- `database` без UI и use-case. Новое поле — сначала `doc/` фичи-владельца.
- `exportSchema = false`: схема живёт в этом файле, а не в `schemas/`. Меняешь entity — правь таблицу здесь и поднимай `version`.
