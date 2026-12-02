package de.babyjumpscare.app.domain.prediction

import java.time.LocalDate

/**
 * Gesamtergebnis für einen Stichtag: Alter des Kindes und alle Sprünge in
 * chronologischer Reihenfolge.
 */
data class LeapOverview(
    val birthDate: LocalDate,
    val today: LocalDate,
    val ageInDays: Long,
    val ageInWeeks: Int,
    val ageDaysInWeek: Int,
    val predictions: List<LeapPrediction>,
) {
    val activeLeap: LeapPrediction?
        get() = predictions.firstOrNull { it.status == LeapStatus.ACTIVE }

    val nextLeap: LeapPrediction?
        get() = predictions.firstOrNull { it.status == LeapStatus.UPCOMING }
}
