package de.babyjumpscare.app.domain.model

import java.time.LocalDate

/**
 * Die Beobachtungen eines einzelnen Kalendertags.
 *
 * Ein Eintrag ohne angehakte Anzeichen ist trotzdem eine gültige Beobachtung:
 * Er zählt als ruhiger Tag in die Datenabdeckung, senkt aber die Intensität.
 * Die Notiz hat keinen Einfluss auf die Berechnung.
 */
data class DailyCheckIn(
    val date: LocalDate,
    val signs: Set<ObservationSign> = emptySet(),
    val note: String = "",
    /**
     * Dateiname des optionalen Tagesfotos im privaten App-Speicher.
     *
     * Der Name ist bewusst kein Pfad: Die Oberfläche löst ihn über
     * `CheckInPhotoStore` auf. Dadurch bleiben Datenbank und Sicherung frei von
     * absoluten Pfaden, die sich zwischen Installationen ändern.
     */
    val photoFileName: String? = null,
) {
    /** Tagesintensität zwischen 0 und 1; jedes Anzeichen zählt gleich viel. */
    val intensity: Double
        get() = signs.size.toDouble() / ObservationSign.entries.size
}
