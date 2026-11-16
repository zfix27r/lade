# Бэклог скриптов

Задачи на автоматизацию проверок проекта. Правила сами себя не проверяют — это работа скрипта, не ИИ.
Правило нейминга: [naming.md](naming.md).

| Task | Описание | Статус |
|------|----------|--------|
| naming-check | Имя файла = `Модуль` + `Путь` + `Минифича` + `Задача` + `Тип`; тип — последнее слово из таблицы. Выход: список несоответствий. | backlog |
| naming-uniqueness | Нет двух одинаковых имён файлов в разных модулях. | backlog |
| naming-exceptions | `internal` и `api` не попали в имя файла. | backlog |
| naming-android-names | Whitelist имён от Android: `MainActivity`, `LadeApplication`, `*Service`, `*Receiver`, `*Provider`, `*Worker` из манифеста — вне проверки. | backlog |
| naming-no-class-files | Файлы без класса (только top-level функции) — тип `Extension` или `Helper`, имя по формуле. | backlog |
| naming-ci-hook | Запуск naming-проверок в Gradle `check` / CI, чтобы дрейф ловился на сборке. | backlog |
