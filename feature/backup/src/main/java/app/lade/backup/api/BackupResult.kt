package app.lade.backup.api

sealed interface BackupResult {
    data object Success : BackupResult
    data class Failure(val reason: String) : BackupResult
}