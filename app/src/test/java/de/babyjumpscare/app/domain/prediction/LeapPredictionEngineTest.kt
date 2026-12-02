package de.babyjumpscare.app.domain.prediction

import de.babyjumpscare.app.data.catalog.LeapCatalog
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.ObservationSign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class LeapPredictionEngineTest {

    private val engine = LeapPredictionEngine()
    private val birthDate = LocalDate.of(2026, 1, 1)

    private val leap1 = requireNotNull(LeapCatalog.byId("leap-1"))
    private val leap2 = requireNotNull(LeapCatalog.byId("leap-2"))
    private val leap4 = requireNotNull(LeapCatalog.byId("leap-4"))
    private val leap9 = requireNotNull(LeapCatalog.byId("leap-9"))

    @Test
    fun `standard weeks become correct inclusive calendar dates`() {
        val birth = LocalDate.of(2026, 3, 1)

        val prediction = engine.predict(
            leap = leap1,
            birthDate = birth,
            checkIns = emptyList(),
            today = birth,
        )

        assertEquals(LocalDate.of(2026, 4, 5), prediction.standardWindow.start)
        assertEquals(LocalDate.of(2026, 4, 18), prediction.standardWindow.endInclusive)
        assertEquals(LocalDate.of(2026, 4, 11), prediction.standardPeak)
        assertEquals(14, prediction.standardWindow.lengthInDays)
    }

    @Test
    fun `age and window stay calendar-stable across the DST change`() {
        val berlin = ZoneId.of("Europe/Berlin")
        // 03:30 Uhr Ortszeit am Tag der Zeitumstellung (bereits Sommerzeit).
        val clock = Clock.fixed(Instant.parse("2026-03-29T01:30:00Z"), berlin)
        val dstEngine = LeapPredictionEngine(clock = clock)

        val overview = dstEngine.predictAll(
            birthDate = LocalDate.of(2026, 3, 1),
            checkIns = emptyList(),
        )

        assertEquals(LocalDate.of(2026, 3, 29), overview.today)
        assertEquals(28L, overview.ageInDays)
        assertEquals(4, overview.ageInWeeks)
        assertEquals(0, overview.ageDaysInWeek)

        val firstLeap = overview.predictions.first { it.leap.id == leap1.id }
        assertEquals(LocalDate.of(2026, 4, 5), firstLeap.standardWindow.start)
        assertEquals(LocalDate.of(2026, 4, 18), firstLeap.standardWindow.endInclusive)
    }

    @Test
    fun `current date follows the local timezone of the clock`() {
        val instant = Instant.parse("2026-03-29T00:30:00Z")

        val berlin = LeapPredictionEngine(
            clock = Clock.fixed(instant, ZoneId.of("Europe/Berlin")),
        )
        val losAngeles = LeapPredictionEngine(
            clock = Clock.fixed(instant, ZoneId.of("America/Los_Angeles")),
        )

        assertEquals(LocalDate.of(2026, 3, 29), berlin.currentDate())
        assertEquals(LocalDate.of(2026, 3, 28), losAngeles.currentDate())
    }

    @Test
    fun `future birth date is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.predictAll(
                birthDate = LocalDate.of(2026, 1, 2),
                checkIns = emptyList(),
                today = LocalDate.of(2026, 1, 1),
            )
        }
    }

    @Test
    fun `all leaps are returned with correct statuses`() {
        val today = LocalDate.of(2026, 5, 1)

        val overview = engine.predictAll(birthDate, emptyList(), today)

        assertEquals(9, overview.predictions.size)
        assertEquals("leap-4", overview.activeLeap?.leap?.id)
        assertEquals("leap-5", overview.nextLeap?.leap?.id)
        assertEquals(LeapStatus.PAST, overview.predictions.first { it.leap.id == leap1.id }.status)
        assertEquals(LeapStatus.UPCOMING, overview.predictions.first { it.leap.id == leap9.id }.status)
    }

    @Test
    fun `no observations means zero fit even in an active window`() {
        val prediction = engine.predict(
            leap = leap4,
            birthDate = birthDate,
            checkIns = emptyList(),
            today = LocalDate.of(2026, 5, 1),
        )

        assertEquals(LeapStatus.ACTIVE, prediction.status)
        assertEquals(0, prediction.observedDays)
        assertEquals(0, prediction.probabilityPercent)
        assertEquals(0.0, prediction.recentIntensity, 0.0001)
    }

    @Test
    fun `early high run shifts start and peak forward`() {
        val checkIns = listOf(
            checkIn(LocalDate.of(2026, 2, 23)),
            checkIn(LocalDate.of(2026, 2, 24)),
            checkIn(LocalDate.of(2026, 2, 25)),
        )

        val prediction = engine.predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 2, 25),
        )

        assertEquals(LocalDate.of(2026, 2, 26), prediction.standardWindow.start)
        assertEquals(LocalDate.of(2026, 3, 8), prediction.standardPeak)
        assertEquals(-3, prediction.shiftDays)
        assertEquals(ShiftReason.EARLY_SIGNS, prediction.shiftReason)
        assertEquals(LocalDate.of(2026, 2, 23), prediction.adjustedWindow.start)
        assertEquals(LocalDate.of(2026, 3, 5), prediction.adjustedPeak)
        assertEquals(LeapStatus.ACTIVE, prediction.status)
        assertEquals(40, prediction.probabilityPercent)
    }

    @Test
    fun `late high run after quiet days shifts the window back`() {
        val checkIns = listOf(
            checkIn(LocalDate.of(2026, 2, 26), emptySet()),
            checkIn(LocalDate.of(2026, 2, 27), emptySet()),
            checkIn(LocalDate.of(2026, 2, 28), emptySet()),
            checkIn(LocalDate.of(2026, 3, 1)),
            checkIn(LocalDate.of(2026, 3, 2)),
            checkIn(LocalDate.of(2026, 3, 3)),
        )

        val prediction = engine.predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 3, 3),
        )

        assertEquals(3, prediction.shiftDays)
        assertEquals(ShiftReason.DELAYED_SIGNS, prediction.shiftReason)
        assertEquals(LocalDate.of(2026, 3, 1), prediction.adjustedWindow.start)
        assertEquals(LocalDate.of(2026, 3, 11), prediction.adjustedPeak)
        assertEquals(LeapStatus.ACTIVE, prediction.status)
    }

    @Test
    fun `late high run without observed quiet days does not shift`() {
        val checkIns = listOf(
            checkIn(LocalDate.of(2026, 3, 1)),
            checkIn(LocalDate.of(2026, 3, 2)),
            checkIn(LocalDate.of(2026, 3, 3)),
        )

        val prediction = engine.predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 3, 3),
        )

        assertEquals(0, prediction.shiftDays)
        assertEquals(ShiftReason.NONE, prediction.shiftReason)
        assertEquals(prediction.standardWindow, prediction.adjustedWindow)
        assertFalse(prediction.hasAdjustment)
    }

    @Test
    fun `shift is capped at the configured maximum`() {
        val checkIns = (18..25).map { day ->
            checkIn(LocalDate.of(2026, 2, day))
        }

        val prediction = LeapPredictionEngine(
            config = PredictionConfig(maxShiftDays = 5),
        ).predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 2, 25),
        )

        assertEquals(-5, prediction.shiftDays)
        assertEquals(ShiftReason.EARLY_SIGNS, prediction.shiftReason)
        assertEquals(LocalDate.of(2026, 2, 21), prediction.adjustedWindow.start)
    }

    @Test
    fun `early run too far from standard start is ignored`() {
        val checkIns = (16..18).map { day ->
            checkIn(LocalDate.of(2026, 2, day))
        }

        val prediction = engine.predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 2, 25),
        )

        assertEquals(0, prediction.shiftDays)
        assertEquals(ShiftReason.NONE, prediction.shiftReason)
    }

    @Test
    fun `duplicate entries on one day are merged before scoring`() {
        val checkIns = listOf(
            DailyCheckIn(LocalDate.of(2026, 2, 23), setOf(ObservationSign.CLINGINESS)),
            DailyCheckIn(LocalDate.of(2026, 2, 23), setOf(ObservationSign.SLEEP)),
            DailyCheckIn(LocalDate.of(2026, 2, 24), setOf(ObservationSign.CLINGINESS)),
            DailyCheckIn(LocalDate.of(2026, 2, 24), setOf(ObservationSign.SLEEP)),
            DailyCheckIn(LocalDate.of(2026, 2, 25), setOf(ObservationSign.CLINGINESS)),
            DailyCheckIn(LocalDate.of(2026, 2, 25), setOf(ObservationSign.SLEEP)),
        )

        val prediction = engine.predict(
            leap = leap2,
            birthDate = birthDate,
            checkIns = checkIns,
            today = LocalDate.of(2026, 2, 25),
        )

        assertEquals(3, prediction.observedDays)
        assertEquals(-3, prediction.shiftDays)
        assertEquals(0.4, prediction.recentIntensity, 0.0001)
    }

    @Test
    fun `full recent observations in active window produce full fit`() {
        val today = LocalDate.of(2026, 5, 1)
        val checkIns = listOf(
            fullCheckIn(today.minusDays(2)),
            fullCheckIn(today.minusDays(1)),
            fullCheckIn(today),
        )

        val active = engine.predict(leap4, birthDate, checkIns, today)
        val farAway = engine.predict(leap9, birthDate, checkIns, today)

        assertEquals(LeapStatus.ACTIVE, active.status)
        assertEquals(3, active.observedDays)
        assertEquals(3, active.highIntensityDays)
        assertEquals(1.0, active.recentIntensity, 0.0001)
        assertEquals(100, active.probabilityPercent)
        assertEquals(0, farAway.probabilityPercent)
    }

    @Test
    fun `fit grows with observation coverage`() {
        val today = LocalDate.of(2026, 5, 1)

        val oneDay = engine.predict(leap4, birthDate, listOf(fullCheckIn(today)), today)
        val threeDays = engine.predict(
            leap4,
            birthDate,
            listOf(
                fullCheckIn(today.minusDays(2)),
                fullCheckIn(today.minusDays(1)),
                fullCheckIn(today),
            ),
            today,
        )

        assertEquals(33, oneDay.probabilityPercent)
        assertEquals(100, threeDays.probabilityPercent)
        assertTrue(threeDays.probabilityPercent > oneDay.probabilityPercent)
    }

    @Test
    fun `observations older than the lookback window do not affect intensity`() {
        val today = LocalDate.of(2026, 5, 1)
        val checkIns = listOf(
            fullCheckIn(today.minusDays(10)),
            fullCheckIn(today.minusDays(1)),
        )

        val prediction = engine.predict(leap4, birthDate, checkIns, today)

        assertEquals(1, prediction.observedDays)
        assertEquals(1.0, prediction.recentIntensity, 0.0001)
    }

    private fun checkIn(
        date: LocalDate,
        signs: Set<ObservationSign> = setOf(
            ObservationSign.CLINGINESS,
            ObservationSign.SLEEP,
        ),
    ): DailyCheckIn = DailyCheckIn(date = date, signs = signs)

    private fun fullCheckIn(date: LocalDate): DailyCheckIn =
        DailyCheckIn(date = date, signs = ObservationSign.entries.toSet())
}
