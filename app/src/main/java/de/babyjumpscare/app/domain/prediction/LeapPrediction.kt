package de.babyjumpscare.app.domain.prediction

import de.babyjumpscare.app.domain.model.DevelopmentLeap
import java.time.LocalDate

/** Zeitliche Einordnung eines Sprungs relativ zu heute. */
enum class LeapStatus {
    PAST,
    ACTIVE,
    UPCOMING,
}

/** Grund für eine Verschiebung des dynamischen Zeitfensters. */
enum class ShiftReason {
    /** Keine ausreichende Beobachtungsserie; Standardfenster bleibt. */
    NONE,

    /** Eine frühe Serie hoher Intensität verschiebt das Fenster nach vorne. */
    EARLY_SIGNS,

    /** Eine späte Serie nach beobachteten ruhigen Tagen verschiebt nach hinten. */
    DELAYED_SIGNS,
}

/**
 * Ergebnis der Vorhersage für einen einzelnen Sprung.
 *
 * [standardWindow], [standardPeak] und die angepassten Werte werden immer
 * gemeinsam ausgegeben, damit die Oberfläche beide Zeiträume transparent zeigen
 * kann. [probabilityPercent] ist keine medizinische Wahrscheinlichkeit, sondern
 * eine Passung aus Timing, beobachteter Intensität und Datenabdeckung.
 */
data class LeapPrediction(
    val leap: DevelopmentLeap,
    val standardWindow: DateRange,
    val adjustedWindow: DateRange,
    val standardPeak: LocalDate,
    val adjustedPeak: LocalDate,
    val status: LeapStatus,
    val probabilityPercent: Int,
    val recentIntensity: Double,
    val observedDays: Int,
    val highIntensityDays: Int,
    val shiftDays: Int,
    val shiftReason: ShiftReason,
) {
    val hasAdjustment: Boolean
        get() = shiftDays != 0
}
