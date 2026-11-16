package app.lade.agenda.data.entry

/*
@Singleton
class EntryStore @Inject constructor(
    private val entryDao: EntryDao,
) {
    fun observeAll(): Flow<List<EntryModel>> =
        entryDao.observeAll().map { list -> list.map { it.toUi() } }

    fun observeArchived(): Flow<List<EntryModel>> =
        entryDao.observeArchived().map { list -> list.map { it.toUi() } }

    suspend fun getById(id: Long): EntryModel? =
        entryDao.getById(id)?.toUi()

    suspend fun save(entry: EntryModel): Long {
        return if (entry.id == 0L) {
            entryDao.insert(entry.toData())
        } else {
            entryDao.update(entry.toData())
            entry.id
        }
    }

    suspend fun archive(entryId: Long) {
        val target = entryDao.getById(entryId) ?: return
        entryDao.update(target.copy(archivedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun restore(entryId: Long) {
        val target = entryDao.getById(entryId) ?: return
        entryDao.update(target.copy(archivedAtEpochMs = null))
    }
}*/
