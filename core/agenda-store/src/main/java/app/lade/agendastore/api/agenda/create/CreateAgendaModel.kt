package app.lade.agendastore.api.agenda.create

data class CreateAgendaModel(
    val entry: CreateEntryModel,
    val goals: List<CreateGoalModel>?,
)