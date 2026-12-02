package de.babyjumpscare.app.domain.prediction

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Ein zusammenhängender, inklusiver Datumsbereich.
 *
 * Alle Berechnungen verwenden [LocalDate] und [ChronoUnit.DAYS]. Dadurch sind
 * sie kalendarisch und unabhängig von Uhrzeiten, Sommer-/Winterzeit oder
 * Zeitzonenverschiebungen.
 */
data class DateRange(
    val start: LocalDate,
    val endInclusive: LocalDate,
) {
    init {
        require(!endInclusive.isBefore(start)) {
            "Das Ende eines Zeitraums darf nicht vor dem Start liegen."
        }
    }

    val lengthInDays: Int
        get() = (ChronoUnit.DAYS.between(start, endInclusive) + 1).toInt()

    fun contains(date: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(endInclusive)

    fun shiftedBy(days: Int): DateRange =
        DateRange(start.plusDays(days.toLong()), endInclusive.plusDays(days.toLong()))

    /** Kalendarische Mitte des Zeitraums. */
    fun peak(): LocalDate =
        start.plusDays(ChronoUnit.DAYS.between(start, endInclusive) / 2)
}
