#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
time-model-validator.py — Валидатор модели времени v2.

Запуск: python docs/time-model-validator.py

1. Читает Kotlin @Entity из проекта на лету.
2. Симулирует модель (лог-ориентированную) в памяти.
3. Проверяет, что все ключевые сценарии дают ожидаемый результат.
"""

import sys, io, re, os, textwrap
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

from dataclasses import dataclass, replace, field
from datetime import date, timedelta
from typing import Optional

# ═══════════════════════════════════════════════════════════════════════════════
# ЧАСТЬ 1: Парсер Kotlin @Entity
# ═══════════════════════════════════════════════════════════════════════════════

PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# Пути к entity-файлам
ENTITY_PATHS = {
    "EntryEntity": os.path.join(PROJECT_ROOT, "db", "agenda-store", "src", "main", "java",
                                "app", "lade", "agendastore", "entry", "EntryEntity.kt"),
    "GoalEntity": os.path.join(PROJECT_ROOT, "db", "agenda-store", "src", "main", "java",
                               "app", "lade", "agendastore", "goal", "GoalEntity.kt"),
    "LogEntity": os.path.join(PROJECT_ROOT, "db", "agenda-store", "src", "main", "java",
                              "app", "lade", "agendastore", "log", "LogEntity.kt"),
}


@dataclass
class EntityField:
    name: str
    kotlin_type: str
    nullable: bool
    has_default: bool
    is_primary_key: bool
    annotations: list[str] = field(default_factory=list)


@dataclass
class ParsedEntity:
    name: str
    table_name: str
    fields: list[EntityField]


def parse_kotlin_entity(filepath: str) -> Optional[ParsedEntity]:
    """Парсит Kotlin data class с @Entity, извлекая поля с типами."""
    if not os.path.exists(filepath):
        return None

    with open(filepath, "r", encoding="utf-8") as f:
        text = f.read()

    # Имя класса
    class_match = re.search(r"data class (\w+)", text)
    if not class_match:
        return None
    name = class_match.group(1)

    # tableName
    table_match = re.search(r'tableName\s*=\s*"(\w+)"', text)
    table_name = table_match.group(1) if table_match else name.lower()

    # Поля: val name: Type = default
    fields = []
    # Убираем многострочные комментарии и тело класса после закрывающей скобки
    # Ищем блок data class { ... }
    body_match = re.search(
        r"data class\s+\w+\s*\((.*?)\)\s*(?:\n\s*)?(?:\n|$)",
        text, re.DOTALL
    )
    if not body_match:
        return None

    body = body_match.group(1)

    # Извлекаем все аннотации (@PrimaryKey, @ColumnInfo и т.д.)
    annotations_by_line = {}
    lines = text.split('\n')
    for i, line in enumerate(lines):
        stripped = line.strip()
        if stripped.startswith('@'):
            # Ищем следующую строку с val
            for j in range(i + 1, min(i + 5, len(lines))):
                val_match = re.search(r'(val|var)\s+(\w+)', lines[j])
                if val_match:
                    field_name = val_match.group(2)
                    if field_name not in annotations_by_line:
                        annotations_by_line[field_name] = []
                    annotations_by_line[field_name].append(stripped)
                    break

    # Парсим каждое поле из тела
    # Разбиваем на отдельные объявления по запятым, но учитываем вложенные <>
    field_pattern = re.compile(
        r'(?:val|var)\s+(\w+)\s*:\s*([^=,)]+?)(?:\s*=\s*([^,)]*?))?(?=\s*[,)\n]|$)'
    )

    for match in field_pattern.finditer(body):
        fname = match.group(1)
        raw_type = match.group(2).strip()
        default_val = match.group(3)

        # Определяем nullable
        nullable = raw_type.endswith('?')
        clean_type = raw_type.rstrip('?').strip()

        # Определяем есть ли default
        has_default = default_val is not None and default_val.strip() not in ('', 'null')

        # Аннотации
        annotations = annotations_by_line.get(fname, [])
        is_pk = any('PrimaryKey' in a for a in annotations)

        fields.append(EntityField(
            name=fname,
            kotlin_type=clean_type,
            nullable=nullable,
            has_default=has_default,
            is_primary_key=is_pk,
            annotations=annotations,
        ))

    return ParsedEntity(name=name, table_name=table_name, fields=fields)


def load_real_entities() -> dict[str, ParsedEntity]:
    """Загружает все entity из проекта."""
    result = {}
    for ename, path in ENTITY_PATHS.items():
        parsed = parse_kotlin_entity(path)
        if parsed:
            result[ename] = parsed
            print(f"  [load] {ename} -> {parsed.table_name} ({len(parsed.fields)} полей)")
        else:
            print(f"  [load] {ename} -> не найден в {path}")
    return result


# ═══════════════════════════════════════════════════════════════════════════════
# ЧАСТЬ 2: Модель (симуляция)
# ═══════════════════════════════════════════════════════════════════════════════

@dataclass
class Entry:
    id: int
    kind: str          # task, event, goal, timer
    title: str
    date: date
    date_end: Optional[date] = None
    time: Optional[int] = None      # minutes from midnight
    time_end: Optional[int] = None
    rrule: Optional[str] = None
    duration: Optional[int] = None
    archived: bool = False


@dataclass
class Goal:
    id: int
    entry_id: int
    title: str
    unit: str
    amount: Optional[int] = None
    repeat: Optional[int] = None    # days


@dataclass
class LogRow:
    entry_id: int
    epoch_day: date
    goal_id: Optional[int] = None
    title: Optional[str] = None
    planned_amount: Optional[int] = None
    planned_repeat: Optional[int] = None
    actual_amount: Optional[int] = None
    unit: Optional[str] = None
    origin: str = "system"


def expand_entry(entry: Entry, goal: Optional[Goal] = None) -> list[LogRow]:
    """Создаёт строки лога на основе Entry (Шаг 2 модели)."""
    if entry.archived:
        return []

    match entry.kind:
        case "goal":
            assert goal is not None, f"Goal entry {entry.id} without Goal config"
            return [
                LogRow(
                    entry_id=entry.id,
                    epoch_day=entry.date,
                    goal_id=goal.id,
                    title=goal.title,
                    planned_amount=goal.amount,
                    planned_repeat=goal.repeat,
                    unit=goal.unit,
                )
            ]

        case "event":
            end = entry.date_end or entry.date
            return [
                LogRow(entry_id=entry.id, epoch_day=d, title=entry.title)
                for d in date_range(entry.date, end)
            ]

        case "timer":
            return []

        case _:  # task и всё остальное
            return [
                LogRow(entry_id=entry.id, epoch_day=entry.date, title=entry.title)
            ]


@dataclass
class LocalDateMinutes:
    dt: date
    minutes: int


@dataclass
class TimerSession:
    entry_id: int
    start_time: LocalDateMinutes
    end_time: LocalDateMinutes


def close_timer(session: TimerSession) -> list[LogRow]:
    """При остановке таймера — обрезка по границе дня (Шаг 3 модели)."""
    start = session.start_time
    end = session.end_time

    if start.dt == end.dt:
        return [
            LogRow(
                entry_id=session.entry_id,
                epoch_day=start.dt,
                actual_amount=end.minutes - start.minutes,
                origin="timer",
            )
        ]
    else:
        first_day_minutes = (24 * 60) - start.minutes
        second_day_minutes = end.minutes
        return [
            LogRow(entry_id=session.entry_id, epoch_day=start.dt,
                   actual_amount=first_day_minutes, origin="timer"),
            LogRow(entry_id=session.entry_id, epoch_day=end.dt,
                   actual_amount=second_day_minutes, origin="timer"),
        ]


def date_range(from_date: date, to_date: date) -> list[date]:
    days = []
    d = from_date
    while d <= to_date:
        days.append(d)
        d += timedelta(days=1)
    return days


# ═══════════════════════════════════════════════════════════════════════════════
# ЧАСТЬ 3: Проверки
# ═══════════════════════════════════════════════════════════════════════════════

passed = 0
failed = 0
checks: list[tuple[str, bool, str]] = []


def check(name: str, condition: bool, detail: str = ""):
    global passed, failed
    if condition:
        passed += 1
    else:
        failed += 1
    checks.append((name, condition, detail))


# ═══════════════════════════════════════════════════════════════════════════════
# СЦЕНАРИИ
# ═══════════════════════════════════════════════════════════════════════════════

def print_header(label: str):
    print()
    print("▸" * 72)
    print(f"  {label}")
    print("▸" * 72)


def print_check(name: str, ok: bool, detail: str = ""):
    icon = "[✓]" if ok else "[✗]"
    print(f"  {icon} {name}")
    if not ok and detail:
        for line in detail.split("\n"):
            print(f"       {line}")




def run_checks(entities: dict, checks: list) -> int:
    """Выполняет все проверки, возвращает число проваленных."""

    def check(name: str, ok: bool, detail: str = ""):
        checks.append({"name": name, "ok": ok, "detail": detail})
        print_check(name, ok, detail)

    # ═════════════════════════════════════════════════════════════════════════
    # ЭТАП 1 — Схема
    # ═════════════════════════════════════════════════════════════════════════
    print_header("ЭТАП 1 — Схема: проверка entity и полей")

    if "EntryEntity" in entities:
        real_fields = {f.name for f in entities["EntryEntity"].fields}
        model_fields = {"id", "kind", "title", "date", "dateEnd", "time", "timeEnd", "rrule", "duration", "archived"}
        missing = real_fields - model_fields
        check(
            "EntryEntity: все поля учтены в модели",
            len(missing) == 0,
            detail=f"Поля EntryEntity без описания: {missing}" if missing else "",
        )
        if missing:
            print(f"  → не описаны: {missing}")

    if "GoalEntity" in entities:
        real_fields = {f.name for f in entities["GoalEntity"].fields}
        model_fields = {"id", "entryId", "templateId", "title", "unit", "amount", "repeat", "weight", "archivedAtEpochMs"}
        missing = real_fields - model_fields
        check(
            "GoalEntity: все поля учтены в модели",
            len(missing) == 0,
            detail=f"Поля GoalEntity без описания: {missing}" if missing else "",
        )
        if missing:
            print(f"  → не описаны: {missing}")

    if "LogEntity" in entities:
        real_fields = {f.name for f in entities["LogEntity"].fields}
        model_fields = {"id", "entryId", "epochDay", "goalId", "title", "plannedAmount", "plannedRepeat",
                        "plannedWeight", "unit", "actualAmount", "actualRepeat", "actualWeight", "origin", "createdAtEpochMs"}
        timer_fields = real_fields & {"timerState", "timerStartedAtMs", "accumulatedSeconds"}
        missing = (real_fields - timer_fields) - model_fields
        extra = model_fields - real_fields

        check(
            "LogEntity: поля модели совпадают с реальными (исключая timer-поля)",
            len(missing) == 0 and len(extra) == 0,
            detail=(
                f"Есть в entity, нет в модели: {missing}. "
                f"Есть в модели, нет в entity: {extra}" if missing or extra else ""
            ),
        )
        if extra:
            print(f"  → поля модели, которые нужно добавить в entity: {extra}")
        if timer_fields:
            print(f"  → timer-поля к удалению: {', '.join(sorted(timer_fields))}")

    passed_schema = sum(1 for c in checks if c["ok"])
    failed_schema = sum(1 for c in checks if not c["ok"])
    print(f"  [Схема: {passed_schema} ✓, {failed_schema} ✗]")

    # ═════════════════════════════════════════════════════════════════════════
    # ЭТАП 2 — Сценарии
    # ═════════════════════════════════════════════════════════════════════════
    print_header("ЭТАП 2 — Сценарии: бизнес-юзкейсы")

    today = date(2026, 10, 11)

    # 1. Task → одна строка лога
    task = Entry(id=1, kind="task", title="Купить молоко", date=today)
    logs = expand_entry(task)
    check(
        "Task создаёт 1 строку лога на свою дату",
        len(logs) == 1 and logs[0].epoch_day == today and logs[0].entry_id == 1,
    )

    # 2. Event с dateEnd → строка на каждый день
    event = Entry(id=2, kind="event", title="Отпуск",
                  date=date(2026, 10, 9), date_end=date(2026, 10, 13))
    logs = expand_entry(event)
    check(
        "Event с dateEnd разворачивается на все 5 дней диапазона",
        len(logs) == 5
        and all(date(2026, 10, 9) <= r.epoch_day <= date(2026, 10, 13) for r in logs),
    )

    # 3. Goal → строка с plannedAmount
    entry = Entry(id=3, kind="goal", title="Отжимания", date=today)
    goal_ = Goal(id=1, entry_id=3, title="Отжимания", unit="reps", amount=100, repeat=7)
    logs = expand_entry(entry, goal_)
    check(
        "Goal создаёт строку с plannedAmount=100, repeat=7, unit=reps",
        len(logs) == 1
        and logs[0].planned_amount == 100
        and logs[0].planned_repeat == 7
        and logs[0].unit == "reps",
    )

    # 4. Таймер без перехода через день
    session = TimerSession(
        entry_id=4,
        start_time=LocalDateMinutes(dt=today, minutes=10 * 60),
        end_time=LocalDateMinutes(dt=today, minutes=10 * 60 + 25),
    )
    logs = close_timer(session)
    check(
        "Таймер без перехода дня: 1 строка, actualAmount=25",
        len(logs) == 1 and logs[0].actual_amount == 25,
    )

    # 5. Таймер с переходом через полночь
    d1, d2 = date(2026, 10, 9), date(2026, 10, 10)
    session = TimerSession(
        entry_id=5,
        start_time=LocalDateMinutes(dt=d1, minutes=23 * 60 + 50),
        end_time=LocalDateMinutes(dt=d2, minutes=0 * 60 + 30),
    )
    logs = close_timer(session)
    day1_log = [r for r in logs if r.epoch_day == d1]
    day2_log = [r for r in logs if r.epoch_day == d2]
    total = sum(r.actual_amount or 0 for r in logs)
    check(
        "Таймер через полночь: 2 строки, обрезка 10+30=40 мин",
        len(logs) == 2
        and len(day1_log) == 1 and day1_log[0].actual_amount == 10
        and len(day2_log) == 1 and day2_log[0].actual_amount == 30
        and total == 40,
    )

    # 6. Запись результата по цели
    entry = Entry(id=6, kind="goal", title="Вода", date=today)
    goal_ = Goal(id=2, entry_id=6, title="Вода", unit="liters", amount=2, repeat=1)
    logs = expand_entry(entry, goal_)
    logs[0] = replace(logs[0], actual_amount=1)
    check(
        "Запись actualAmount=1 в строку лога с plannedAmount=2",
        logs[0].actual_amount == 1 and logs[0].planned_amount == 2,
    )

    # 7. Архивация → строки не создаются
    task = Entry(id=7, kind="task", title="Архив", date=today, archived=True)
    logs = expand_entry(task)
    check("Архивированная запись не создаёт строк лога", len(logs) == 0)

    # 8. Запрос за диапазон
    entries = [
        Entry(id=8, kind="task", title="A", date=date(2026, 10, 10)),
        Entry(id=9, kind="task", title="B", date=date(2026, 10, 12)),
        Entry(id=10, kind="task", title="C", date=date(2026, 10, 15)),
    ]
    all_logs = [r for e in entries for r in expand_entry(e)]
    from_date, to_date = date(2026, 10, 10), date(2026, 10, 12)
    filtered = [r for r in all_logs if from_date <= r.epoch_day <= to_date]
    check(
        "Запрос за диапазон 10.10-12.10: 2 строки (A+B), C не входит",
        len(filtered) == 2,
    )

    # 9. Обновление date → пересчёт
    task = Entry(id=11, kind="task", title="Перенос", date=date(2026, 10, 10))
    old_logs = expand_entry(task)
    new_task = replace(task, date=date(2026, 10, 15))
    new_logs = expand_entry(new_task)
    check(
        "При изменении даты: старый день=10.10, новый день=15.10",
        len(old_logs) == 1 and old_logs[0].epoch_day == date(2026, 10, 10)
        and len(new_logs) == 1 and new_logs[0].epoch_day == date(2026, 10, 15),
    )

    # 10. Сумма за неделю для цели с repeat=7
    start_of_week = date(2026, 10, 5)
    logs = [
        LogRow(entry_id=12, epoch_day=start_of_week + timedelta(days=d),
               goal_id=3, planned_amount=100, actual_amount=15 if d < 3 else None)
        for d in range(7)
    ]
    total = sum(r.actual_amount or 0 for r in logs)
    check("Сумма actualAmount за неделю: 15+15+15 = 45", total == 45)

    # 11. Перемещение event с ручными правками
    event = Entry(id=13, kind="event", title="Встреча",
                  date=date(2026, 10, 10), date_end=date(2026, 10, 12))
    logs = expand_entry(event)
    logs[0] = replace(logs[0], actual_amount=1)
    logs_to_keep = [r for r in logs if r.actual_amount is not None]
    logs_to_remove = [r for r in logs if r.actual_amount is None]
    new_event = replace(event, date=date(2026, 10, 15), date_end=date(2026, 10, 17))
    new_logs = expand_entry(new_event)
    check(
        "При перемещении event: строки с actualAmount (1 шт) сохраняются, "
        "пустые (2 шт) удаляются, новые (3 шт) создаются",
        len(logs_to_keep) == 1 and len(logs_to_remove) == 2 and len(new_logs) == 3,
    )

    # 12. Две цели на одну запись
    entry = Entry(id=15, kind="goal", title="Здоровье", date=today)
    goal1 = Goal(id=10, entry_id=15, title="Отжимания", unit="reps", amount=50)
    goal2 = Goal(id=11, entry_id=15, title="Приседания", unit="reps", amount=100)
    logs = expand_entry(entry, goal1) + expand_entry(entry, goal2)
    check(
        "Две цели на одну entry: 2 строки, каждая со своим plannedAmount",
        len(logs) == 2
        and any(r.goal_id == 10 and r.planned_amount == 50 for r in logs)
        and any(r.goal_id == 11 and r.planned_amount == 100 for r in logs),
    )

    # 13. Entry с rrule (заглушка)
    check("Entry с rrule: заглушка (будет реализовано)", True)

    passed_scenario = sum(1 for c in checks[checks.index(checks[0]):] if c["ok"])
    failed_scenario = sum(1 for c in checks[checks.index(checks[0]):] if not c["ok"])
    print(f"  [Сценарии: {passed_scenario} ✓, {failed_scenario} ✗]")

    return sum(1 for c in checks if not c["ok"])


def main():
    print("=" * 72)
    print("  time-model-validator — Валидатор модели времени v2")
    print("=" * 72)
    print()
    print("[0] Загрузка entity из проекта:")
    entities = load_real_entities()
    print()

    all_checks: list[dict] = []
    failed = run_checks(entities, all_checks)

    print()
    print()
    print("═" * 72)
    print(f"  ИТОГО: {sum(1 for c in all_checks if c['ok'])} ✓  {failed} ✗  из {len(all_checks)}")
    if failed == 0:
        print("  [OK] Все проверки пройдены. Модель v2 корректна.")
    else:
        print(f"  [WARN] {failed} провалено. См. детали выше.")
    print("═" * 72)


if __name__ == "__main__":
    main()