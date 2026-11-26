package app.lade.domain.models

enum class EntryKind(val storage: String) {
    NULL("null"),
    NOTE("note"),
    TASK("task"),
    EVENT("event"),
    HABIT("habit"),
    SCHEDULE("schedule"),
}