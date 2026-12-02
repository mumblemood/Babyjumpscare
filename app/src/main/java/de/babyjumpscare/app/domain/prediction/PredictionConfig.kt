package de.babyjumpscare.app.domain.prediction

/**
 * Einstellungen der Vorhersage. Die Standardwerte setzen die Vorgaben der App
 * transparent und an einer Stelle um.
 *
 * @property lookbackDays Anzahl der Kalendertage für Intensität und Analyse
 *   (laut Anforderung 7 bis 10 Tage)
 * @property highIntensityThreshold ab diesem Tageswert (0 bis 1) gilt ein Tag
 *   als „hoch“
 * @property requiredConsecutiveHighDays so viele hohe Tage in Folge bilden eine
 *   relevante Beobachtungsserie
 * @property maxShiftDays maximale Verschiebung des Zeitfensters in Tagen
 * @property earlySignalMaxGapDays eine frühe Serie zählt nur, wenn sie höchstens
 *   so viele Tage vor dem Standard-Start endet
 * @property minimumQuietDaysBeforeDelay so viele beobachtete ruhige Tage vor
 *   einer späten Serie sind nötig, um eine Verzögerung anzunehmen
 * @property minimumObservationDaysForFit ab so vielen beobachteten Tagen ist
 *   die Datenabdeckung für die Passung vollständig
 * @property timingFalloffDays außerhalb des Zeitfensters fällt die
 *   Timing-Passung über so viele Tage auf 0
 */
data class PredictionConfig(
    val lookbackDays: Int = 10,
    val highIntensityThreshold: Double = 0.4,
    val requiredConsecutiveHighDays: Int = 3,
    val maxShiftDays: Int = 10,
    val earlySignalMaxGapDays: Int = 3,
    val minimumQuietDaysBeforeDelay: Int = 2,
    val minimumObservationDaysForFit: Int = 3,
    val timingFalloffDays: Int = 28,
) {
    init {
        require(lookbackDays in 7..10) { "lookbackDays muss zwischen 7 und 10 liegen." }
        require(highIntensityThreshold in 0.0..1.0) {
            "highIntensityThreshold muss zwischen 0 und 1 liegen."
        }
        require(requiredConsecutiveHighDays >= 2) {
            "Eine Serie braucht mindestens zwei Tage."
        }
        require(maxShiftDays >= 0) { "maxShiftDays darf nicht negativ sein." }
        require(earlySignalMaxGapDays >= 0) { "earlySignalMaxGapDays darf nicht negativ sein." }
        require(minimumQuietDaysBeforeDelay >= 0) {
            "minimumQuietDaysBeforeDelay darf nicht negativ sein."
        }
        require(minimumObservationDaysForFit >= 1) {
            "minimumObservationDaysForFit muss mindestens 1 sein."
        }
        require(timingFalloffDays >= 1) { "timingFalloffDays muss mindestens 1 sein." }
    }
}
