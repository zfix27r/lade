package app.lade.more.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lade.backup.api.BackupExportUseCase
import app.lade.backup.api.BackupImportUseCase
import app.lade.more.ui.internal.BackupState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MoreViewModel @Inject constructor(
//    private val agendaApi: AgendaApi,
    private val exportUseCase: BackupExportUseCase,
    private val importUseCase: BackupImportUseCase,
) : ViewModel() {

    private val today = LocalDate.now()

/*    val state: StateFlow<MoreUiState> = agendaApi
        .observeList(today)
        .map { agendas -> agendas.toUiState() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            MoreUiState(),
        )*/

    private val _backupState = MutableStateFlow(BackupState())
    val backupState: StateFlow<BackupState> = _backupState.asStateFlow()

    init {
        viewModelScope.launch {
            exportUseCase.progress.collect { progress ->
                _backupState.update { it.copy(progress = progress) }
            }
        }
        viewModelScope.launch {
            importUseCase.progress.collect { progress ->
                _backupState.update { it.copy(progress = progress) }
            }
        }
    }

/*    fun export(uri: String) = runBackup(uri, isExport = true)

    fun import(uri: String) = runBackup(uri, isExport = false)*/

    fun consumeMessage() {
        _backupState.update { it.copy(message = null) }
    }

/*    private fun runBackup(uri: String, isExport: Boolean) {
        if (_backupState.value.isRunning) return
        viewModelScope.launch {
            _backupState.update { it.copy(isRunning = true, message = null) }
            val result = if (isExport) {
                exportUseCase.export(uri)
            } else {
                importUseCase.import(uri)
            }
            _backupState.update {
                when (result) {
                    BackupResult.Success -> it.copy(
                        isRunning = false,
                        message = R.string.backup_export_success,
                    )
                    is BackupResult.Failure -> it.copy(
                        isRunning = false,
                        message = null,
                    )
                }
            }
        }
    }

    private fun List<AgendaModel>.toUiState(): MoreUiState {
        val open = filter { it.isOpen() }
        val habits = filter { it.entry.entryKind == EntryKind.HABIT }
        val habitDone = habits.count { it.isDone() }
        return MoreUiState(
            openCount = open.size,
            dueHabitTotal = habits.size,
            dueHabitDone = habitDone,
            previewTitles = open.take(3).map { it.entry.title },
        )
    }

    private fun AgendaModel.isOpen(): Boolean = when (entry.entryKind) {
        EntryKind.NOTE -> false
        EntryKind.HABIT -> !isDone() && !isSkipped()
        EntryKind.TASK -> !isDone() && !isCancelled()
        EntryKind.EVENT, EntryKind.SCHEDULE -> true
    }

    private fun AgendaModel.isDone(): Boolean =
        logs.any { (it.actualAmount ?: 0) > 0 }

    private fun AgendaModel.isSkipped(): Boolean =
        logs.isEmpty() && entry.entryKind == EntryKind.HABIT

    private fun AgendaModel.isCancelled(): Boolean = false*/
}