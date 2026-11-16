# Слои и поток данных

Как запрос идёт от экрана до Room и где что может врать. Границы импорта — в `architecture.md`.

## Направление

```
UI  →  ViewModel  →  UseCase / Api  →  data (Impl)  →  DAO  →  Room
                                        ↑
                              domain (интерфейсы, модели)
```

Зависимости только вправо. `domain` не знает про Compose и Room. UI не знает про DAO.

## Правило: данные пользователя неизменяемы

В системе три класса данных. Путать их — источник большинства «дыр».

| Класс | Пример | Что с ним делает программа |
|-------|--------|-----------------------------|
| **Правило** | `entries.rrule`, `date`, `time`, `goals.amount` | Только читает. Меняет только пользователь через UI. |
| **Факт** | `logs` после `DONE` / `SKIPPED` / goal-факта | Пишет один раз, потом не переписывает. |
| **Состояние «сейчас»** | активный таймер, «сегодня» | Вычисляет при чтении из факта + текущего времени. |

**Главное правило:** программа **не переписывает** `Entry` и `Goal` ради удобства фич. Это зона ответственности пользователя. Всё, что программа фиксирует сама, живёт в `Log`.

Следствия:

- Нет «заполнения БД» повторениями на будущее. Правило генерируется на лету (`CalendarDayProjector`).
- Нет фоновой инвалидации. Прошлое не переписывается — исправил правило, изменилось только будущее.
- Длительность таймера не копируется в `entries`: она уже там, в `entries.duration`.
- Активное состояние (таймер в `RUNNING`/`PAUSED`) **не привязано к `epochDay` как к адресу**. День определяется при завершении.

## Кто чем владеет

| Слой | Где живёт | Что можно | Что нельзя |
|------|-----------|-----------|------------|
| UI | `feature/*/internal/**/ui`, `*Screen.kt` | Compose, `@Composable`, читать `ViewModel` | `@Inject` DAO, вызывать `UseCase` напрямую |
| Состояние | `ViewModel`, `*State`, `*Holder` | `StateFlow`, маппинг в UI-модели | тяжёлая работа вне `viewModelScope` |
| Сценарий | `feature/*/api/*UseCase.kt` | оркестрация, `suspend` / `Flow`, `Result` | Compose, `Context`, UI-строки |
| Контракт | `feature/*/domain/*.kt` | интерфейсы + модели | реализация, Android-типы |
| Данные | `feature/*/data/*Impl.kt` | DAO, мапперы, gateway | UI, Compose |
| Хранилище | `db/*-store/*Entity.kt`, `*Dao.kt` | Room-запросы | бизнес-логика, use-case |
| Каркас | `project/main`, `app/` | навигация, Hilt-граф, DI-модули | фичевая логика |

## Пример: календарь на день

```
CalendarScreen                (feature/calendar/internal)
  └ CalendarViewModel         StateFlow<CalendarUiState>
      └ …Api / UseCase        (feature/calendar-data/api)
          └ CalendarDayProjector    Entry применим к дате? (RRULE)
              └ EntryDao / GoalDao / LogDao   (db/agenda-store)
                  └ Room: entries / goals / logs
```

`ObserveCalendarUseCase` собирает три `Flow` через `combine` и на каждый день недели
проецирует `Entry` → `CalendarDayModel`. Проекция `CalendarDayProjector` — единственное
место, где решается «показывать ли entry на эту дату».

## Где может врать

| Симптом | Куда смотреть |
|---------|---------------|
| Данные в Room есть, в UI нет | `CalendarDayProjector.appliesTo` — RRULE/`kind` отфильтровал |
| Факт не тот | `logs.planned*` (снимок плана) vs `logs.actual*` (факт) — это разные поля |
| Таймер не гаснет | открытый `Log` ищется по `goalId == null && actualAmount == null` |
| Правка в UI не долетела до БД | `data`-Impl → маппер → DAO; `domain`-модель ≠ entity |
| Дубли после импорта | gateway не затирает `manual` / schedule — см. `architecture.md` → Room = SSOT |
| Несколько источников пишут одно | SSOT = Room. Интеграции идут только через gateway, не в обход |

## Проверка при правке

1. Слой правится тот, где лежит проблема? (не «в UI, чтобы быстрее»)
2. Если меняется доменная модель — есть ли `doc/` фичи-владельца?
3. Если меняется entity — обновлены ли `docs/glossary.md` и `version` в `LadeDatabase`?
4. Импорт идёт только через `*.api` / `*.domain` / явные UI-виджеты?
