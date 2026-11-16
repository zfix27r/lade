package app.lade.calendar.internal.main

sealed interface CalendarUiEvent {
    data class Error(val message: String) : CalendarUiEvent
    data object Saved : CalendarUiEvent
    data object Deleted : CalendarUiEvent
    data class Undo(val action: () -> Unit) : CalendarUiEvent
}