package de.babyjumpscare.app.data.repository

import androidx.room.withTransaction
import de.babyjumpscare.app.data.backup.BackupContent
import de.babyjumpscare.app.data.local.BabyLeapDatabase
import de.babyjumpscare.app.data.local.BabyProfileEntity
import de.babyjumpscare.app.data.local.toDomain
import de.babyjumpscare.app.data.local.toEntity
import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

/** Zusammengehöriger Stand aus Profil und Check-ins. */
data class DataSnapshot(
    val profile: BabyProfile?,
    val checkIns: List<DailyCheckIn>,
)

/**
 * Einzige Schnittstelle der Oberfläche zur lokalen Datenbank.
 *
 * Die Klasse kapselt alle Regeln, die auch beim Import gelten müssen:
 * Geburtsdatum nicht in der Zukunft, Check-ins nur zwischen Geburt und heute,
 * höchstens ein Eintrag pro Kalendertag. Die Datenbank bleibt reine
 * Speicherung; die Vorhersage-Engine arbeitet weiter auf den Domänenmodellen.
 */
class BabyLeapRepository(
    private val database: BabyLeapDatabase,
    private val clock: Clock = Clock.systemDefaultZone(),
) {

    private val profileDao = database.babyProfileDao()
    private val checkInDao = database.checkInDao()

    /** Profil als Stream; `null`, solange die Einrichtung nicht abgeschlossen ist. */
    val profile: Flow<BabyProfile?> = profileDao
        .observe(BabyProfileEntity.SINGLETON_ID)
        .map { entity -> entity?.toDomain() }

    /** Alle Check-ins aufsteigend nach Datum. */
    val checkIns: Flow<List<DailyCheckIn>> = checkInDao
        .observeAll()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun getProfile(): BabyProfile? =
        profileDao.get(BabyProfileEntity.SINGLETON_ID)?.toDomain()

    suspend fun getCheckIns(): List<DailyCheckIn> =
        checkInDao.getAll().map { it.toDomain() }

    suspend fun getCheckIn(date: LocalDate): DailyCheckIn? =
        checkInDao.get(date.toString())?.toDomain()

    /** Konsistenter Stand für Export und Anzeige. */
    suspend fun snapshot(): DataSnapshot = database.withTransaction {
        DataSnapshot(
            profile = profileDao.get(BabyProfileEntity.SINGLETON_ID)?.toDomain(),
            checkIns = checkInDao.getAll().map { it.toDomain() },
        )
    }

    /**
     * Legt das Profil an oder aktualisiert es.
     *
     * Wird das Geburtsdatum nach hinten korrigiert, werden Check-ins davor
     * entfernt, damit kein Datensatz vor der Geburt bestehen bleibt.
     */
    suspend fun saveProfile(birthDate: LocalDate, babyName: String? = null) {
        val today = LocalDate.now(clock)
        require(!birthDate.isAfter(today)) {
            "Das Geburtsdatum darf nicht in der Zukunft liegen."
        }
        val cleanedName = babyName?.trim()?.takeIf { it.isNotEmpty() }
        require(cleanedName == null || cleanedName.length <= MAX_NAME_LENGTH) {
            "Der Name ist länger als $MAX_NAME_LENGTH Zeichen."
        }

        val now = Instant.now(clock)
        database.withTransaction {
            profileDao.upsert(
                BabyProfileEntity(
                    id = BabyProfileEntity.SINGLETON_ID,
                    babyName = cleanedName,
                    birthDate = birthDate.toString(),
                    updatedAt = now.toEpochMilli(),
                ),
            )
            checkInDao.deleteBefore(birthDate.toString())
        }
    }

    /**
     * Speichert einen Tages-Check-in. Ein vorhandener Eintrag desselben Tages
     * wird ersetzt.
     */
    suspend fun saveCheckIn(checkIn: DailyCheckIn) {
        val today = LocalDate.now(clock)
        require(!checkIn.date.isAfter(today)) {
            "Ein Check-in darf nicht in der Zukunft liegen."
        }
        require(checkIn.note.length <= MAX_NOTE_LENGTH) {
            "Die Notiz ist länger als $MAX_NOTE_LENGTH Zeichen."
        }

        val profileEntity = profileDao.get(BabyProfileEntity.SINGLETON_ID)
            ?: throw IllegalStateException(
                "Es ist noch kein Geburtsdatum gespeichert. Bitte zuerst die Einrichtung abschließen.",
            )
        val birthDate = LocalDate.parse(profileEntity.birthDate)
        require(!checkIn.date.isBefore(birthDate)) {
            "Ein Check-in darf nicht vor dem Geburtsdatum liegen."
        }

        checkInDao.upsert(checkIn.toEntity(Instant.now(clock)))
    }

    suspend fun deleteCheckIn(date: LocalDate) {
        checkInDao.delete(date.toString())
    }

    /**
     * Ersetzt alle Daten atomar durch eine geprüfte Sicherung.
     *
     * @throws IllegalArgumentException wenn der Inhalt nicht zu den Regeln
     *   passt; die Transaktion wird dann nicht ausgeführt.
     */
    suspend fun replaceAll(content: BackupContent) {
        val today = LocalDate.now(clock)
        val birthDate = content.profile.birthDate
        require(!birthDate.isAfter(today)) {
            "Das Geburtsdatum der Sicherung liegt in der Zukunft."
        }
        require(content.checkIns.all { !it.date.isBefore(birthDate) && !it.date.isAfter(today) }) {
            "Die Sicherung enthält Check-ins außerhalb des gültigen Zeitraums."
        }
        require(content.checkIns.map { it.date }.distinct().size == content.checkIns.size) {
            "Die Sicherung enthält doppelte Check-in-Tage."
        }
        require(content.checkIns.all { it.note.length <= MAX_NOTE_LENGTH }) {
            "Die Sicherung enthält eine zu lange Notiz."
        }
        val name = content.profile.babyName
        require(name == null || name.length <= MAX_NAME_LENGTH) {
            "Der Name der Sicherung ist zu lang."
        }

        database.withTransaction {
            checkInDao.clear()
            profileDao.clear()
            profileDao.upsert(content.profile.toEntity())
            if (content.checkIns.isNotEmpty()) {
                checkInDao.upsertAll(
                    content.checkIns.map { it.toEntity(content.profile.updatedAt) },
                )
            }
        }
    }

    suspend fun clearAll() {
        database.withTransaction {
            checkInDao.clear()
            profileDao.clear()
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 5_000
        const val MAX_NAME_LENGTH = 80
    }
}
