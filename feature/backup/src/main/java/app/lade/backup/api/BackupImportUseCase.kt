package app.lade.backup.api

import android.content.Context
import android.net.Uri
import app.lade.backup.api.BackupProgress.Copying
import app.lade.backup.api.BackupProgress.Finalizing
import app.lade.backup.api.BackupProgress.Idle
import app.lade.backup.api.BackupProgress.Preparing
import app.lade.database.DatabaseControl
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedInputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

@Singleton
class BackupImportUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val databaseControl: DatabaseControl,
) {

    private val progressFlow = MutableSharedFlow<BackupProgress>(extraBufferCapacity = 16)
    val progress: SharedFlow<BackupProgress> = progressFlow.asSharedFlow()

    suspend fun import(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        try {
            progressFlow.tryEmit(Preparing)
            databaseControl.closeForRestart()

            progressFlow.tryEmit(Copying)
            val targetDir = databaseFile().parentFile
                ?: return@withContext BackupResult.Failure("Database dir not found")
            if (!targetDir.exists()) targetDir.mkdirs()

            deleteExisting(targetDir)

            val input = context.contentResolver.openInputStream(uri)
                ?: return@withContext BackupResult.Failure("Cannot open input stream")

            val md = MessageDigest.getInstance("SHA-256")
            var expectedChecksum: String? = null
            BufferedInputStream(input).use { buffered ->
                ZipInputStream(buffered).use { zip ->
                    var entry: ZipEntry? = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (name == "manifest.json") {
                            val manifest = zip.readBytes().decodeToString()
                            expectedChecksum = parseChecksum(manifest)
                        } else {
                            val outFile = File(targetDir, name)
                            val bytes = zip.readBytes()
                            md.update(bytes)
                            outFile.outputStream().use { it.write(bytes) }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }

            // Validate checksum
            val actualChecksum = md.digest().joinToString("") { "%02x".format(it) }
            if (expectedChecksum != null && expectedChecksum != actualChecksum) {
                return@withContext BackupResult.Failure("Backup corrupted")
            }

            progressFlow.tryEmit(Finalizing)
            progressFlow.tryEmit(Idle)
            BackupResult.Success
        } catch (t: Throwable) {
            // Try to reopen database even on failure
            try { databaseControl.reopen() } catch (_: Throwable) { }
            BackupResult.Failure(t.message ?: "Import failed")
        }
    }

    private fun databaseFile(): File =
        context.getDatabasePath(databaseControl.databaseName())

    private fun deleteExisting(dir: File) {
        val name = databaseControl.databaseName()
        listOf(
            File(dir, name),
            File(dir, "$name-wal"),
            File(dir, "$name-shm"),
        ).forEach { if (it.exists()) it.delete() }
    }

    private fun parseChecksum(manifest: String): String? {
        val csStart = manifest.indexOf("\"checksum\"")
        if (csStart < 0) return null
        val colon = manifest.indexOf(':', csStart)
        val quoteStart = manifest.indexOf('"', colon)
        val quoteEnd = manifest.indexOf('"', quoteStart + 1)
        return if (quoteStart > 0 && quoteEnd > quoteStart) {
            manifest.substring(quoteStart + 1, quoteEnd)
        } else null
    }
}