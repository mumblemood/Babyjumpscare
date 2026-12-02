package de.babyjumpscare.app.data.photo

import java.time.LocalDate
import java.util.UUID

/**
 * Regeln für die Dateinamen der Tagesfotos.
 *
 * Fotos liegen ausschließlich im privaten App-Speicher. Der Dateiname enthält
 * Datum und eine zufällige Kennung, damit ein ersetztes Foto nicht mit einem
 * veralteten Bild im Zwischenspeicher verwechselt wird. Importierte Namen
 * werden streng geprüft, damit keine Pfade aus einer Sicherung ausbrechen
 * können.
 */
object PhotoNames {

    /** Erlaubt nur kleingeschriebene Namen mit `.jpg`-Endung, ohne Pfadtrenner. */
    private val PATTERN = Regex("^[0-9a-z-]{10,80}\\.jpg$")

    fun isValid(name: String): Boolean = PATTERN.matches(name)

    fun create(date: LocalDate, random: UUID = UUID.randomUUID()): String =
        "$date-$random.jpg"
}
