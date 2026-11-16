package app.lade.calendardata.api.models

enum class CalendarDataTimerState(val storage: String) {
    RUNNING("running"),
    PAUSED("paused"),
    DONE("done"),
    SKIPPED("skipped"),
    ;

    companion object {
        fun fromStorage(value: String?): CalendarDataTimerState? =
            entries.find { it.storage == value }
    }
}
