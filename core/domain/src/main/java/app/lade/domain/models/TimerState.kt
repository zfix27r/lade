package app.lade.domain.models

enum class TimerState(val storage: String) {
    RUNNING("running"),
    PAUSED("paused"),
    DONE("done"),
    SKIPPED("skipped"),
}
