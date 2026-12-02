package com.yl.focus.data.settings

import android.content.Context
import android.net.Uri
import com.yl.focus.data.FocusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class ImportResult(
    val totalSessions: Int,
    val importedSessions: Int,
    val duplicateSessions: Int,
)

/**
 * File/SAF based backup IO. No storage permission is requested or required: callers should use
 * the system document picker and pass the resulting user-selected [Uri], or a [File] they own.
 */
class FileRepository(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val focusRepository: FocusRepository,
) {
    suspend fun exportToFile(file: File): File = withContext(Dispatchers.IO) {
        val data = snapshot()
        writeBackupToFile(file, serializeBackup(data.planner, data.appearance, data.sessions))
    }

    suspend fun exportToUri(uri: Uri): Unit = withContext(Dispatchers.IO) {
        val data = snapshot()
        val json = serializeBackup(data.planner, data.appearance, data.sessions)
        val output = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Unable to open backup output")
        output.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
    }

    suspend fun importFromFile(file: File): ImportResult = withContext(Dispatchers.IO) {
        importBackup(parseBackup(file.readText(Charsets.UTF_8)))
    }

    suspend fun importFromUri(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open backup input")
        val json = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        importBackup(parseBackup(json))
    }

    /** Writes an already serialized backup without reading preferences or the database. */
    suspend fun writeBackupToFile(file: File, json: String): File = withContext(Dispatchers.IO) {
        require(json.isNotBlank()) { "Backup JSON must not be blank" }
        val destination = file.absoluteFile
        val parent = destination.parentFile ?: throw IOException("Backup file has no parent directory")
        if (!parent.isDirectory && !parent.mkdirs()) {
            throw IOException("Unable to create backup directory: ${parent.absolutePath}")
        }
        val temporary = File.createTempFile("yl-focus-backup-", ".tmp", parent)
        try {
            temporary.writeText(json, Charsets.UTF_8)
            Files.move(
                temporary.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
            )
            destination
        } finally {
            temporary.delete()
        }
    }

    suspend fun readBackupFile(file: File): BackupData = withContext(Dispatchers.IO) {
        parseBackup(file.readText(Charsets.UTF_8))
    }

    private suspend fun snapshot(): BackupData = BackupData(
        planner = settingsRepository.currentPlanner(),
        appearance = settingsRepository.currentAppearance(),
        sessions = focusRepository.observeSessions().first(),
    )

    private suspend fun importBackup(backup: BackupData): ImportResult {
        var imported = 0
        var duplicates = 0
        for (session in backup.sessions) {
            if (focusRepository.exists(session.id)) {
                duplicates++
            } else {
                focusRepository.insertSession(session)
                imported++
            }
        }
        settingsRepository.restoreConfiguration(backup.planner, backup.appearance)
        return ImportResult(
            totalSessions = backup.sessions.size,
            importedSessions = imported,
            duplicateSessions = duplicates,
        )
    }
}
