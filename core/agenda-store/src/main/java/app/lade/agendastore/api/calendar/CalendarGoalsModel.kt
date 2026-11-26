package app.lade.agendastore.api.calendar

data class CalendarGoalsModel(
    val goals: List<CalendarGoalModel>,
    val total: Int,
    val totalActive: Int,
    val done: Int,
) {
    val isAllDone: Boolean = totalActive > 0 && done == totalActive
}