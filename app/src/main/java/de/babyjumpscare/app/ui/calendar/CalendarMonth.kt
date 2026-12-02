package de.babyjumpscare.app.ui.calendar

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Reine Kalenderlogik für die Monatsansicht.
 *
 * Die Woche beginnt am Montag. [cells] enthält für jede Rasterzelle entweder
 * ein Datum des Monats oder `null` für die Leerzellen davor und danach. Die
 * Klasse hat keine Compose- oder Android-Abhängigkeit und ist dadurch mit
 * schnellen JVM-Tests prüfbar.
 */
data class CalendarMonth(
    val month: YearMonth,
) {
    init {
        require(month.year in 1..9999) { "Ungültiger Monat: $month" }
    }

    val cells: List<LocalDate?> = buildList {
        val firstDay = month.atDay(1)
        val leadingBlanks = firstDay.dayOfWeek.value - 1
        repeat(leadingBlanks) { add(null) }
        for (day in 1..month.lengthOfMonth()) {
            add(month.atDay(day))
        }
        while (size % 7 != 0) {
            add(null)
        }
    }

    val weekCount: Int
        get() = cells.size / 7

    val firstDay: LocalDate
        get() = month.atDay(1)

    val lastDay: LocalDate
        get() = month.atEndOfMonth()

    val title: String
        get() = month.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.GERMAN)
            .replaceFirstChar { it.uppercase(Locale.GERMAN) } + " ${month.year}"

    fun previous(): CalendarMonth = CalendarMonth(month.minusMonths(1))

    fun next(): CalendarMonth = CalendarMonth(month.plusMonths(1))

    companion object {
        /** Montag bis Sonntag, wie in [cells] angeordnet. */
        val weekdayLabels: List<String> = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
    }
}
