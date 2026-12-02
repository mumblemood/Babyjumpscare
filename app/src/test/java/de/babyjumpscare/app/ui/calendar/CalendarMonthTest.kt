package de.babyjumpscare.app.ui.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalendarMonthTest {

    @Test
    fun `Februar 2026 beginnt am Sonntag und nutzt fuenf Wochen`() {
        val calendar = CalendarMonth(YearMonth.of(2026, 2))

        assertEquals(35, calendar.cells.size)
        assertEquals(5, calendar.weekCount)
        assertEquals(6, calendar.cells.indexOf(LocalDate.of(2026, 2, 1)))
        assertNull(calendar.cells.first())
    }

    @Test
    fun `Monat mit sechs Wochen wird vollstaendig aufgefuellt`() {
        val calendar = CalendarMonth(YearMonth.of(2026, 3))

        assertEquals(42, calendar.cells.size)
        assertEquals(6, calendar.weekCount)
        assertEquals(LocalDate.of(2026, 3, 1), calendar.cells[6])
        assertEquals(LocalDate.of(2026, 3, 31), calendar.cells[36])
        assertNull(calendar.cells.last())
    }

    @Test
    fun `Schaltjahr-Februar enthaelt 29 Tage`() {
        val calendar = CalendarMonth(YearMonth.of(2024, 2))

        assertEquals(29, calendar.month.lengthOfMonth())
        assertEquals(35, calendar.cells.size)
        assertEquals(
            LocalDate.of(2024, 2, 29),
            calendar.cells.filterNotNull().last(),
        )
    }

    @Test
    fun `Titel und Monatswechsel sind deutsch und kalendarisch`() {
        val calendar = CalendarMonth(YearMonth.of(2026, 2))

        assertEquals("Februar 2026", calendar.title)
        assertEquals(YearMonth.of(2026, 1), calendar.previous().month)
        assertEquals(YearMonth.of(2026, 3), calendar.next().month)
    }

    @Test
    fun `Wochentagsbeschriftung beginnt am Montag`() {
        assertEquals(
            listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"),
            CalendarMonth.weekdayLabels,
        )
    }
}
