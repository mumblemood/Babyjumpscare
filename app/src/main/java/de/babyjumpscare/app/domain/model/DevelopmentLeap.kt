package de.babyjumpscare.app.domain.model

/**
 * Ein klassisches Entwicklungsfenster („Sprung“) im ersten Lebensjahr.
 *
 * Die Wochen zählen ab der Geburt: Woche 0 ist die Geburtswoche. Start und Ende
 * sind als abgeschlossene Lebenswochen zu verstehen und jeweils **inklusive**.
 * Ein Fenster von 5 bis 6 umfasst also die Tage ab Beginn der fünften bis zum
 * Ende der sechsten Lebenswoche.
 *
 * @property id stabile, eindeutige Kennung (z. B. für Datenbank und Backup)
 * @property title Anzeigename des Sprungs
 * @property standardStartWeek inklusiver Beginn des typischen Zeitfensters
 * @property standardEndWeek inklusives Ende des typischen Zeitfensters
 * @property summary kurze, verständliche Beschreibung der Entwicklung
 * @property typicalSigns typische Auffälligkeiten, die in dieser Phase auftreten
 */
data class DevelopmentLeap(
    val id: String,
    val title: String,
    val standardStartWeek: Int,
    val standardEndWeek: Int,
    val summary: String,
    val typicalSigns: List<String>,
)
