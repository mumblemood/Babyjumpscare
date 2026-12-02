package de.babyjumpscare.app.data.backup

import java.io.InputStream
import java.io.OutputStream

/**
 * Abstrakter Lese- und Schreibzugriff auf eine Sicherungsdatei.
 *
 * Die Oberfläche übergibt eine über das Android Storage Access Framework
 * ausgewählte Datei. Tests verwenden eine In-Memory-Variante. Der Zugriff
 * erfolgt über Streams, damit auch große ZIP-Sicherungen mit Fotos nicht
 * komplett im Arbeitsspeicher liegen müssen.
 */
interface BackupStorage {

    suspend fun <T> read(block: (InputStream) -> T): T

    suspend fun <T> write(block: (OutputStream) -> T): T

    suspend fun readText(): String =
        read { input -> input.readBytes().toString(Charsets.UTF_8) }

    suspend fun writeText(text: String) {
        write { output -> output.write(text.toByteArray(Charsets.UTF_8)) }
    }
}
