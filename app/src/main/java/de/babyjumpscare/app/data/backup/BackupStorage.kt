package de.babyjumpscare.app.data.backup

/**
 * Abstrakter Lese- und Schreibzugriff auf eine Sicherungsdatei.
 *
 * Die Oberfläche übergibt später eine über das Android Storage Access
 * Framework ausgewählte Datei. Tests verwenden eine In-Memory-Variante.
 */
interface BackupStorage {
    suspend fun readText(): String
    suspend fun writeText(text: String)
}
