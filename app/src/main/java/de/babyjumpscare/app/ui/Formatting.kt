package de.babyjumpscare.app.ui

import de.babyjumpscare.app.domain.prediction.DateRange
import de.babyjumpscare.app.domain.prediction.LeapOverview
import de.babyjumpscare.app.domain.prediction.LeapPrediction
import de.babyjumpscare.app.domain.prediction.LeapStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Einheitliche, deutschsprachige Datums- und Statustexte.
 *
 * Bewusst reine Kotlin-Funktionen ohne Android-Abhängigkeit: Datumslogik bleibt
 * dadurch testbar, und die Oberfläche zeigt überall dieselbe Schreibweise.
 */
private val longDateFormatter =
    DateTimeFormatter.ofPattern("d. MMMM yyyy", Locale.GERMAN)

private val shortDateFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMAN)

private val dayMonthFormatter =
    DateTimeFormatter.ofPattern("d. MMM", Locale.GERMAN)

fun LocalDate.germanLong(): String = format(longDateFormatter)

fun LocalDate.germanShort(): String = format(shortDateFormatter)

fun LocalDate.germanDayMonth(): String = format(dayMonthFormatter)

/** „01.02.2026 – 15.02.2026“ oder ein einzelner Tag. */
fun DateRange.germanRange(): String =
    if (start == endInclusive) {
        start.germanShort()
    } else {
        "${start.germanShort()} – ${endInclusive.germanShort()}"
    }

/** Alter als „12 Wochen und 3 Tage“; kleine Kinder bleiben in Wochen. */
fun ageText(overview: LeapOverview): String {
    val weeks = overview.ageInWeeks
    val days = overview.ageDaysInWeek
    return when {
        weeks == 0 && days == 0 -> "heute geboren"
        weeks == 0 -> "$days ${dayWord(days)}"
        days == 0 -> "$weeks ${weekWord(weeks)}"
        else -> "$weeks ${weekWord(weeks)} und $days ${dayWord(days)}"
    }
}

private fun weekWord(count: Int): String = if (count == 1) "Woche" else "Wochen"

private fun dayWord(count: Int): String = if (count == 1) "Tag" else "Tage"

fun LeapStatus.label(): String = when (this) {
    LeapStatus.PAST -> "Vorbei"
    LeapStatus.ACTIVE -> "Gerade aktiv"
    LeapStatus.UPCOMING -> "Bevorstehend"
}

/** Tage bis zum angepassten Start; 0, wenn das Fenster bereits begonnen hat. */
fun LeapPrediction.daysUntilStart(today: LocalDate): Long =
    ChronoUnit.DAYS.between(today, adjustedWindow.start).coerceAtLeast(0)

fun countdownText(prediction: LeapPrediction, today: LocalDate): String {
    val days = prediction.daysUntilStart(today)
    return when (days) {
        0L -> "Startet heute"
        1L -> "Startet morgen"
        else -> "Startet in $days Tagen"
    }
}

/** Kurze, verständliche Erklärung einer Fensterverschiebung. */
fun LeapPrediction.shiftText(): String = when {
    shiftDays < 0 -> "Frühe Anzeichen: $absoluteShiftDays Tage vorgezogen"
    shiftDays > 0 -> "Späte Anzeichen: $absoluteShiftDays Tage nach hinten"
    else -> "Standardfenster ohne Anpassung"
}

private val LeapPrediction.absoluteShiftDays: Int
    get() = kotlin.math.abs(shiftDays)
