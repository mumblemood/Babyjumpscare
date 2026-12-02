package de.babyjumpscare.app.domain.prediction

import de.babyjumpscare.app.data.catalog.LeapCatalog
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.DevelopmentLeap
import de.babyjumpscare.app.domain.model.ObservationSign
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/**
 * Berechnet aus Geburtsdatum, Sprung-Katalog und täglichen Beobachtungen die
 * erwarteten Zeitfenster.
 *
 * Die Engine ist absichtlich eine reine Domänenklasse ohne Android-Abhängigkeit:
 * Eingabe sind [LocalDate] und [DailyCheckIn], Ausgabe ist ein [LeapOverview].
 * Dadurch lässt sich die komplette Logik mit schnellen JVM-Unit-Tests prüfen.
 *
 * Ablauf pro Sprung:
 * 1. Standardfenster und Peak aus den Lebenswochen berechnen.
 * 2. In einem Fenster von ±[PredictionConfig.lookbackDays] Tagen um den
 *    Standard-Start nach einer Serie hoher Tageswerte suchen.
 * 3. Bei einer frühen Serie das Fenster nach vorne verschieben, bei einer
 *    späten Serie mit beobachteten ruhigen Tagen nach hinten (jeweils begrenzt
 *    durch [PredictionConfig.maxShiftDays]).
 * 4. Passung aus Timing, durchschnittlicher Intensität der letzten Tage und
 *    Datenabdeckung berechnen.
 *
 * Alle Datumsarithmetik nutzt [LocalDate] und [ChronoUnit.DAYS]. Uhrzeit,
 * Sommer-/Winterzeit und Zeitzonen können dadurch keinen Tag verschieben.
 *
 * @param leaps Katalog; standardmäßig der eingebaute [LeapCatalog].
 * @param clock Quelle für „heute“ inklusive lokaler Zeitzone.
 * @param config transparente Schwellen und Grenzen.
 */
class LeapPredictionEngine(
    private val leaps: List<DevelopmentLeap> = LeapCatalog.leaps,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val config: PredictionConfig = PredictionConfig(),
) {

    /** Heutiges Datum in der Zeitzone der übergebenen [clock]. */
    fun currentDate(): LocalDate = LocalDate.now(clock)

    /**
     * Berechnet alle Sprünge für [today].
     *
     * @throws IllegalArgumentException wenn [birthDate] in der Zukunft liegt.
     */
    fun predictAll(
        birthDate: LocalDate,
        checkIns: Collection<DailyCheckIn>,
        today: LocalDate = currentDate(),
    ): LeapOverview {
        require(!birthDate.isAfter(today)) {
            "Das Geburtsdatum darf nicht in der Zukunft liegen."
        }

        val observations = mergeCheckIns(checkIns)
        val predictions = leaps
            .sortedBy { it.standardStartWeek }
            .map { leap -> predictInternal(leap, birthDate, observations, today) }
        val ageInDays = ChronoUnit.DAYS.between(birthDate, today)

        return LeapOverview(
            birthDate = birthDate,
            today = today,
            ageInDays = ageInDays,
            ageInWeeks = (ageInDays / 7).toInt(),
            ageDaysInWeek = (ageInDays % 7).toInt(),
            predictions = predictions,
        )
    }

    /** Berechnet die Vorhersage für einen einzelnen [leap]. */
    fun predict(
        leap: DevelopmentLeap,
        birthDate: LocalDate,
        checkIns: Collection<DailyCheckIn>,
        today: LocalDate = currentDate(),
    ): LeapPrediction {
        require(!birthDate.isAfter(today)) {
            "Das Geburtsdatum darf nicht in der Zukunft liegen."
        }
        return predictInternal(leap, birthDate, mergeCheckIns(checkIns), today)
    }

    private fun predictInternal(
        leap: DevelopmentLeap,
        birthDate: LocalDate,
        observations: Map<LocalDate, Set<ObservationSign>>,
        today: LocalDate,
    ): LeapPrediction {
        val standardWindow = standardWindow(leap, birthDate)
        val standardPeak = standardWindow.peak()
        val shiftDays = determineShiftDays(standardWindow.start, observations)
        val adjustedWindow = standardWindow.shiftedBy(shiftDays)
        val recent = recentStats(today, observations)
        val probability = probabilityPercent(today, adjustedWindow, recent)

        return LeapPrediction(
            leap = leap,
            standardWindow = standardWindow,
            adjustedWindow = adjustedWindow,
            standardPeak = standardPeak,
            adjustedPeak = standardPeak.plusDays(shiftDays.toLong()),
            status = statusFor(today, adjustedWindow),
            probabilityPercent = probability,
            recentIntensity = recent.averageIntensity,
            observedDays = recent.observedDays,
            highIntensityDays = recent.highIntensityDays,
            shiftDays = shiftDays,
            shiftReason = when {
                shiftDays < 0 -> ShiftReason.EARLY_SIGNS
                shiftDays > 0 -> ShiftReason.DELAYED_SIGNS
                else -> ShiftReason.NONE
            },
        )
    }

    /**
     * Lebenswochen in Kalenderdaten umrechnen.
     *
     * Woche 0 beginnt am Geburtstag. Die Endwoche ist inklusive, deshalb wird
     * am Ende der Woche sechs Tage addiert.
     */
    private fun standardWindow(leap: DevelopmentLeap, birthDate: LocalDate): DateRange =
        DateRange(
            start = birthDate.plusDays(leap.standardStartWeek * 7L),
            endInclusive = birthDate.plusDays(leap.standardEndWeek * 7L + 6L),
        )

    private fun determineShiftDays(
        standardStart: LocalDate,
        observations: Map<LocalDate, Set<ObservationSign>>,
    ): Int {
        val runs = findHighRuns(
            observations = observations,
            from = standardStart.minusDays(config.lookbackDays.toLong()),
            to = standardStart.plusDays(config.lookbackDays.toLong()),
        )

        // Frühe Serie: Sie muss nahe genug am Standard-Start enden, damit nicht
        // Beobachtungen eines weit entfernten früheren Sprungs zählen.
        val earliestAllowedEnd = standardStart.minusDays(config.earlySignalMaxGapDays.toLong())
        val earlyRun = runs
            .filter { it.start.isBefore(standardStart) && !it.end.isBefore(earliestAllowedEnd) }
            .maxByOrNull { it.start }

        if (earlyRun != null) {
            val rawShift = ChronoUnit.DAYS.between(earlyRun.start, standardStart).toInt()
            return -minOf(rawShift, config.maxShiftDays)
        }

        // Späte Serie: Nur verschieben, wenn davor tatsächlich ruhige Tage
        // beobachtet wurden. Fehlende Einträge gelten nicht als „ruhig“.
        val lateRun = runs.firstOrNull { it.start.isAfter(standardStart) } ?: return 0
        val quietDays = countLowObservedDays(
            from = standardStart,
            to = lateRun.start.minusDays(1),
            observations = observations,
        )
        if (quietDays < config.minimumQuietDaysBeforeDelay) return 0

        val rawShift = ChronoUnit.DAYS.between(standardStart, lateRun.start).toInt()
        return minOf(rawShift, config.maxShiftDays)
    }

    private fun findHighRuns(
        observations: Map<LocalDate, Set<ObservationSign>>,
        from: LocalDate,
        to: LocalDate,
    ): List<HighRun> {
        val runs = mutableListOf<HighRun>()
        var runStart: LocalDate? = null
        var runEnd: LocalDate? = null

        fun finishRun() {
            val start = runStart
            val end = runEnd
            if (start != null && end != null) {
                val days = (ChronoUnit.DAYS.between(start, end) + 1).toInt()
                if (days >= config.requiredConsecutiveHighDays) {
                    runs += HighRun(start, end, days)
                }
            }
            runStart = null
            runEnd = null
        }

        var date = from
        while (!date.isAfter(to)) {
            if (isHigh(date, observations)) {
                if (runStart == null) runStart = date
                runEnd = date
            } else {
                finishRun()
            }
            date = date.plusDays(1)
        }
        finishRun()

        return runs
    }

    private fun isHigh(
        date: LocalDate,
        observations: Map<LocalDate, Set<ObservationSign>>,
    ): Boolean {
        val signs = observations[date] ?: return false
        return intensityOf(signs) >= config.highIntensityThreshold
    }

    private fun countLowObservedDays(
        from: LocalDate,
        to: LocalDate,
        observations: Map<LocalDate, Set<ObservationSign>>,
    ): Int {
        if (to.isBefore(from)) return 0

        var count = 0
        var date = from
        while (!date.isAfter(to)) {
            val signs = observations[date]
            if (signs != null && intensityOf(signs) < config.highIntensityThreshold) {
                count++
            }
            date = date.plusDays(1)
        }
        return count
    }

    private fun recentStats(
        today: LocalDate,
        observations: Map<LocalDate, Set<ObservationSign>>,
    ): RecentStats {
        val from = today.minusDays(config.lookbackDays - 1L)
        val recent = observations.filterKeys { date ->
            !date.isBefore(from) && !date.isAfter(today)
        }
        val observedDays = recent.size
        val intensitySum = recent.values.sumOf { intensityOf(it) }

        return RecentStats(
            observedDays = observedDays,
            highIntensityDays = recent.values.count {
                intensityOf(it) >= config.highIntensityThreshold
            },
            averageIntensity = if (observedDays == 0) 0.0 else intensitySum / observedDays,
        )
    }

    private fun probabilityPercent(
        today: LocalDate,
        adjustedWindow: DateRange,
        recent: RecentStats,
    ): Int {
        if (recent.observedDays == 0) return 0

        val timing = timingFit(today, adjustedWindow)
        val coverage = (recent.observedDays.toDouble() / config.minimumObservationDaysForFit)
            .coerceIn(0.0, 1.0)
        val fit = timing * recent.averageIntensity * coverage
        return (fit * 100).roundToInt().coerceIn(0, 100)
    }

    private fun timingFit(today: LocalDate, window: DateRange): Double {
        val distanceDays = when {
            today.isBefore(window.start) -> ChronoUnit.DAYS.between(today, window.start)
            today.isAfter(window.endInclusive) -> ChronoUnit.DAYS.between(window.endInclusive, today)
            else -> 0
        }
        if (distanceDays == 0L) return 1.0
        return (1.0 - distanceDays.toDouble() / config.timingFalloffDays).coerceIn(0.0, 1.0)
    }

    private fun statusFor(today: LocalDate, window: DateRange): LeapStatus = when {
        today.isBefore(window.start) -> LeapStatus.UPCOMING
        today.isAfter(window.endInclusive) -> LeapStatus.PAST
        else -> LeapStatus.ACTIVE
    }

    private fun intensityOf(signs: Set<ObservationSign>): Double =
        signs.size.toDouble() / ObservationSign.entries.size

    /** Mehrfache Einträge am selben Tag werden zusammengeführt, nicht überschrieben. */
    private fun mergeCheckIns(
        checkIns: Collection<DailyCheckIn>,
    ): Map<LocalDate, Set<ObservationSign>> =
        checkIns
            .groupBy { it.date }
            .mapValues { (_, entries) -> entries.flatMap { it.signs }.toSet() }

    private data class HighRun(
        val start: LocalDate,
        val end: LocalDate,
        val days: Int,
    )

    private data class RecentStats(
        val observedDays: Int,
        val highIntensityDays: Int,
        val averageIntensity: Double,
    )
}
