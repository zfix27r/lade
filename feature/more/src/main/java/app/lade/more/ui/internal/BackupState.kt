package app.lade.more.ui.internal

import app.lade.backup.api.BackupProgress

data class BackupState(
    val isRunning: Boolean = false,
    val progress: BackupProgress = BackupProgress.Idle,
    val message: Int? = null,
)
