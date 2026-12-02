package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.data.photo.PhotoNames
import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.ObservationSign
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Erzeugt und prüft das JSON-Backup.
 *
 * Die Klasse arbeitet ohne Android-Abhängigkeit und lässt sich deshalb mit
 * JVM-Unit-Tests vollständig prüfen. Beim Import wird jede Angabe validiert,
 * bevor sie die Datenbank erreicht. Eine fehlerhafte Datei kann vorhandene
 * Daten daher nicht teilweise überschreiben.
 */
class BackupCodec(
    private val clock: Clock = Clock.systemDefaultZone(),
) {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = true
        ignoreUnknownKeys = false
    }

    /**
     * Serialisiert Profil und Check-ins. [exportedAt] ist für Tests
     * überschreibbar; im Betrieb kommt der Zeitpunkt aus [clock].
     */
    fun encode(
        profile: BabyProfile,
        checkIns: Collection<DailyCheckIn>,
        exportedAt: Instant = Instant.now(clock),
    ): String {
        val document = BackupDocument(
            format = FORMAT,
            version = CURRENT_VERSION,
            exportedAt = exportedAt.toString(),
            profile = BackupProfile(
                babyName = profile.babyName?.trim()?.takeIf { it.isNotEmpty() },
                birthDate = profile.birthDate.toString(),
            ),
            checkIns = checkIns
                .sortedBy { it.date }
                .map { checkIn ->
                    BackupCheckIn(
                        date = checkIn.date.toString(),
                        signs = checkIn.signs.map { it.id }.sorted(),
                        note = checkIn.note,
                        photoFileName = checkIn.photoFileName,
                    )
                },
        )

        validate(document, today = LocalDate.now(clock))
        return json.encodeToString(BackupDocument.serializer(), document)
    }

    /**
     * Liest und prüft eine Sicherungsdatei.
     *
     * @throws BackupException bei leerer, fremder, beschädigter oder inhaltlich
     *   ungültiger Datei.
     */
    fun decode(
        text: String,
        today: LocalDate = LocalDate.now(clock),
        importedAt: Instant = Instant.now(clock),
    ): BackupContent {
        if (text.isBlank()) {
            throw BackupException("Die ausgewählte Datei ist leer.")
        }

        val document = try {
            json.decodeFromString(BackupDocument.serializer(), text)
        } catch (error: SerializationException) {
            throw BackupException(
                "Die Datei ist keine gültige Baby-Leap-Tracker-Sicherung.",
                error,
            )
        } catch (error: IllegalArgumentException) {
            throw BackupException(
                "Die Datei enthält ungültige Angaben.",
                error,
            )
        }

        validate(document, today)

        val profile = BabyProfile(
            birthDate = parseDate(document.profile.birthDate, "Geburtsdatum"),
            babyName = document.profile.babyName?.trim()?.takeIf { it.isNotEmpty() },
            updatedAt = importedAt,
        )
        val checkIns = document.checkIns.map { checkIn ->
            DailyCheckIn(
                date = parseDate(checkIn.date, "Check-in-Datum"),
                signs = checkIn.signs.mapNotNull { ObservationSign.fromId(it.trim()) }.toSet(),
                note = checkIn.note,
                photoFileName = checkIn.photoFileName,
            )
        }

        return BackupContent(
            profile = profile,
            checkIns = checkIns,
            exportedAt = parseInstant(document.exportedAt),
            formatVersion = document.version,
        )
    }

    private fun validate(document: BackupDocument, today: LocalDate) {
        if (document.format != FORMAT) {
            throw BackupException(
                "Das ist keine Baby-Leap-Tracker-Sicherung. " +
                    "Erwartetes Format: \"$FORMAT\".",
            )
        }
        if (document.version > CURRENT_VERSION) {
            throw BackupException(
                "Die Sicherung stammt aus einer neueren App-Version " +
                    "(Format ${document.version}). Bitte die App aktualisieren.",
            )
        }
        if (document.version < 1) {
            throw BackupException("Die Sicherungsversion ${document.version} ist ungültig.")
        }

        parseInstant(document.exportedAt)

        val name = document.profile.babyName?.trim().orEmpty()
        if (name.length > MAX_NAME_LENGTH) {
            throw BackupException("Der Name ist länger als $MAX_NAME_LENGTH Zeichen.")
        }

        val birthDate = parseDate(document.profile.birthDate, "Geburtsdatum")
        if (birthDate.isAfter(today)) {
            throw BackupException("Das Geburtsdatum liegt in der Zukunft.")
        }

        if (document.checkIns.size > MAX_CHECK_INS) {
            throw BackupException(
                "Die Sicherung enthält mehr als $MAX_CHECK_INS Check-ins.",
            )
        }

        val seenDates = mutableSetOf<LocalDate>()
        document.checkIns.forEachIndexed { index, checkIn ->
            val number = index + 1
            val date = parseDate(checkIn.date, "Check-in $number")
            if (!seenDates.add(date)) {
                throw BackupException(
                    "Der Tag $date kommt in der Sicherung mehrfach vor.",
                )
            }
            if (date.isBefore(birthDate)) {
                throw BackupException(
                    "Der Check-in vom $date liegt vor dem Geburtsdatum.",
                )
            }
            if (date.isAfter(today)) {
                throw BackupException(
                    "Der Check-in vom $date liegt in der Zukunft.",
                )
            }
            if (checkIn.note.length > MAX_NOTE_LENGTH) {
                throw BackupException(
                    "Die Notiz vom $date ist länger als $MAX_NOTE_LENGTH Zeichen.",
                )
            }
            checkIn.signs.forEach { rawId ->
                val id = rawId.trim()
                if (id.isEmpty()) {
                    throw BackupException("Der Check-in vom $date enthält ein leeres Anzeichen.")
                }
                if (ObservationSign.fromId(id) == null) {
                    throw BackupException(
                        "Der Check-in vom $date enthält das unbekannte Anzeichen \"$id\".",
                    )
                }
            }
            checkIn.photoFileName?.let { name ->
                if (!PhotoNames.isValid(name)) {
                    throw BackupException(
                        "Der Check-in vom $date verweist auf ein ungültiges Foto: \"$name\".",
                    )
                }
            }
        }
    }

    private fun parseDate(value: String, field: String): LocalDate =
        try {
            LocalDate.parse(value)
        } catch (error: DateTimeParseException) {
            throw BackupException(
                "$field ist kein gültiges Datum im Format JJJJ-MM-TT: \"$value\".",
                error,
            )
        }

    private fun parseInstant(value: String): Instant =
        try {
            Instant.parse(value)
        } catch (error: DateTimeParseException) {
            throw BackupException(
                "Der Exportzeitpunkt ist ungültig: \"$value\".",
                error,
            )
        }

    companion object {
        /** Kennung im Feld `format`; verhindert das Einlesen fremder JSON-Dateien. */
        const val FORMAT = "baby-leap-tracker-backup"

        /**
         * Aktuell unterstützte Formatversion.
         *
         * Version 2 ergänzt den optionalen Fotoverweis pro Check-in. Version 1
         * bleibt ohne Fotos vollständig lesbar.
         */
        const val CURRENT_VERSION = 2

        /** Schutzgrenze gegen absurd große oder fehlerhafte Dateien. */
        const val MAX_CHECK_INS = 20_000

        const val MAX_NOTE_LENGTH = 5_000

        const val MAX_NAME_LENGTH = 80
    }
}
