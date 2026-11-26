package app.lade.backup.api

import android.content.Context
import android.net.Uri
import app.lade.backup.api.BackupProgress.Copying
import app.lade.backup.api.BackupProgress.Finalizing
import app.lade.backup.api.BackupProgress.Idle
import app.lade.backup.api.BackupProgress.Preparing
import app.lade.database.DatabaseControl
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

@Singleton
class BackupExportUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val databaseControl: DatabaseControl,
) {

    private val progressFlow = MutableSharedFlow<BackupProgress>(extraBufferCapacity = 16)
    val progress: SharedFlow<BackupProgress> = progressFlow.asSharedFlow()

    suspend fun export(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        try {
            progressFlow.tryEmit(Preparing)
            databaseControl.checkpoint()

            progressFlow.tryEmit(Copying)
            val dbFiles = databaseFiles()
            if (dbFiles.isEmpty()) {
                return@withContext BackupResult.Failure("Database file not found")
            }

            val out = context.contentResolver.openOutputStream(uri)
                ?: return@withContext BackupResult.Failure("Cannot open output stream")

            val md = MessageDigest.getInstance("SHA-256")
            BufferedOutputStream(out).use { buffered ->
                ZipOutputStream(buffered).use { zip ->
                    // Compute checksum over all db files
                    for (file in dbFiles) {
                        file.inputStream().use { md.update(it.readBytes()) }
                    }
                    val checksum = md.digest().joinToString("") { "%02x".format(it) }

                    // Write manifest
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write("""{"version":1,"checksum":"$checksum"}""".toByteArray())
                    zip.closeEntry()

                    // Write database files
                    for (file in dbFiles) {
                        zip.putNextEntry(ZipEntry(file.name))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }

            progressFlow.tryEmit(Finalizing)
            progressFlow.tryEmit(Idle)
            BackupResult.Success
        } catch (t: Throwable) {
            BackupResult.Failure(t.message ?: "Export failed")
        }
    }

    private fun databaseFiles(): List<java.io.File> {
        val name = databaseControl.databaseName()
        val dir = context.getDatabasePath(name).parentFile ?: return emptyList()
        return listOf(
            java.io.File(dir, name),
            java.io.File(dir, "$name-wal"),
            java.io.File(dir, "$name-shm"),
        ).filter { it.exists() }
    }
}