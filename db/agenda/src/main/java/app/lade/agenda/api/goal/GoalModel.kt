package app.lade.agenda.api.goal

data class GoalModel(
    val id: Long = 0,
    val entryId: Long,

    val title: String,

    val amount: Int = 0,
    val unit: String,

    val repeat: Int?,
    val weight: Double?,

    val updatedAt: Long,
    val createdAt: Long,
)