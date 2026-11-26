package app.lade.agendastore.api.agenda.update

data class UpdateAgendaModel(
    val entry: UpdateEntryModel,
    val goals: List<UpdateGoalModel>?,
)