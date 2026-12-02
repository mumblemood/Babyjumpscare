package de.babyjumpscare.app.data.backup

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Sicherungsdatei, die der Nutzer über den Android-Dateiauswahldialog
 * ausgewählt hat.
 *
 * Der Zugriff läuft über den [ContentResolver]. Dadurch braucht die App weder
 * die Berechtigung für den allgemeinen Speicher noch eine Internetverbindung.
 */
class UriBackupStorage(
    private val contentResolver: ContentResolver,
    private val uri: Uri,
) : BackupStorage {

    override suspend fun readText(): String = withContext(Dispatchers.IO) {
        try {
            contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: throw BackupException("Die Datei konnte nicht geöffnet werden.")
        } catch (error: IOException) {
            throw BackupException("Die Datei konnte nicht gelesen werden.", error)
        }
    }

    override suspend fun writeText(text: String): Unit = withContext(Dispatchers.IO) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                stream.bufferedWriter(Charsets.UTF_8).use { writer -> writer.write(text) }
            } ?: throw BackupException("Die Datei konnte nicht geöffnet werden.")
        } catch (error: IOException) {
            throw BackupException("Die Sicherung konnte nicht geschrieben werden.", error)
        }
    }
}
