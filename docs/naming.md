# Нейминг файлов

Правило имён файлов. Для человека и для ИИ. Источник правды: имя не сходится — правится имя.

## Формула

```
<Модуль><Путь><Минифича><Задача><Тип>.kt
```

Все части `PascalCase`, склеены без `_`, `-`, точек.

1. **Путь от модуля.** Gradle-модуль + пакеты от корня модуля до папки файла. Модулей 40+ — по имени видно, откуда файл.
2. **Мини-фича.** Подсистема, которую реализует файл (папка внутри фичи): `timer`, `goal`, `list`, `edit`.
3. **Назначение.** Тип из таблицы ниже — что файл делает.

1–2 отвечают «чей и про что», 3 — «что за файл». Один файл — одна задача.

## Разбор

`feature/calendar-data/.../calendardata/api/timer/FinishUseCase.kt`

- Модуль `feature/calendar-data` → `CalendarData`
- Путь `api` → `Api`
- Мини-фича `timer` → `Timer`
- Задача `finish` → `Finish`
- Тип → `UseCase`

Имя **`CalendarDataTimerFinishUseCase.kt`**, пакет `app.lade.calendardata.api.timer`.

Мини-фича и задача читаются слитно: `Timer` + `Finish` → `TimerFinish`, `Goal` + `SetAmount` → `GoalSetAmount`. Это норма — разделитель не нужен.

Корневой модуль `:app` → префикс `App` (`di/DatabaseModule.kt` → `AppDiDatabaseModule.kt`).

Модуль + путь + мини-фича = путь к папке. Части идут от общего к частному, тип — всегда последним.

## Примеры

| Файл | Имя |
|------|-----|
| `calendardata/api/timer/FinishUseCase.kt` | `CalendarDataTimerFinishUseCase.kt` |
| `calendardata/api/goal/SetAmountUseCase.kt` | `CalendarDataGoalSetAmountUseCase.kt` |
| `calendardata/api/day/ObserveUseCase.kt` | `CalendarDataDayObserveUseCase.kt` |
| `calendardata/internal/mapper/GoalMapper.kt` | `CalendarDataMapperGoalMapper.kt` |
| `categories/data/CategoryRepositoryImpl.kt` | `CategoriesDataCategoryRepositoryImpl.kt` |
| `categories/ui/list/CategoriesListScreen.kt` | `CategoriesUiListScreen.kt` |

## Игнорируется в имени

- `src/main/java`, `app.lade` — корень исходников.
- **`internal` и `api` — исключения, в имя не попадают никогда.** Это маркеры видимости и границы модуля, а не часть мини-фичи. `internal/di/X.kt` и `api/X.kt` дают **одинаковое** имя — это норма, папка уже развела их.
- Части-дубли: мини-фича = весь модуль (`categories/ui/list` → `Categories...ListScreen`), дважды не пишем.
- У файлов «на весь модуль» (DI, конфиг) мини-фичи нет: `Модуль` + `Путь` + `Тип` (`internal/di/CalendarDataModule.kt` → `CalendarDataModule.kt`).

## Тавтология — сигнал, а не повод для терпения

Если мини-фича в имени повторяет имя модуля (`CalendarData` + `Calendar` → `CalendarDataCalendar…`), это ошибка структуры. Два варианта, оба допустимы:

1. **Назвать подсистему честно.** `api/calendar/` внутри `calendar-data` = тавтология; файл там — не «про календарь», он про день/неделю/ленту. Правильное имя папки — по сущности: `day`, `agenda`, `range`.
2. **Хранить в корне.** Если подсистема действительно одна на весь модуль — подпапка не нужна, файл живёт в корне (`api/ObserveUseCase.kt` → `CalendarDataObserveUseCase.kt`).

Не допустимо оставлять тавтологию вроде `CalendarDataCalendarObserveUseCase`.

## Типы

| Тип | Описание |
|-----|----------|
| **Композиция / UI** | |
| `Host` | хост-контроллер контента |
| `Content` | контейнер контента |
| `View` | Composable-точка входа |
| `Row` / `Cell` / `Column` | элемент списка / сетки / столбец |
| `List` / `Item` | Composable-список / элемент общего вида |
| `Sheet` / `Dialog` / `Screen` | bottom sheet / диалог / экран |
| **Жест** | |
| `Tap` / `LongTap` | тап / долгий тап |
| `SwipeHor` / `SwipeVer` | горизонтальный / вертикальный свайп |
| `Scroll` / `Snap` | скролл / доводка до границы |
| **Состояние** | |
| `ViewModel` | UI модель |
| `State` / `States` / `Holder` | SSOT состояния / агрегатор / владелец SSOT |
| `Event` / `Action` | enum событий / события от VM к UI |
| `Condition` / `Sync` | вычисляемое булево / синхронизация состояния |
| **Модели / данные** | |
| `Model` / `Params` / `Result` | модель для UI / параметры / результат |
| `Mode` / `Kind` / `Key` | enum режим / перечисление видов / идентификатор |
| `Entity` | таблица Room |
| **Логика** | |
| `UseCase` / `Calculator` | сценарий / чистое вычисление |
| `Mapper` / `Parser` / `Formatter` | преобразование / разбор / форматирование |
| `Controller` / `Rules` / `Builder` | переходы состояний / доменные правила / сборка без UI |
| `Engine` / `Projector` | алгоритм за портом / проекция нескольких источников в модель |
| **Контракты** | |
| `Api` / `Impl` | контракт (вход/выход) / реализация интерфейса |
| `Gateway` | шлюз к внешнему источнику (Health, Calendar) |
| **Конфиг / стили** | |
| `Module` | модуль Hilt / DI |
| `Config` / `Style` / `Theme` / `Motion` / `Colors` | конфигурация / стили / тема / анимации / палитра |
| **Навигация** | |
| `Router` / `Navigator` | названия маршрутов / реализация навигации |
| **Прочее** | |
| `Repository` / `Store` | источник данных / хранилище |
| `Dao` / `Database` / `Seeder` | запросы Room / база Room / сиды |
| `Factory` / `Helper` / `Extension` | фабрика / хелпер / extension-функции |
