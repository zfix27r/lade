package app.lade.domain.models

enum class GoalState(val storage: Int) {
    ACTIVE(0),
    ARCHIVED(1),
    PAUSED(2),
    COMPLETED(3),
    MISSED(4),
}