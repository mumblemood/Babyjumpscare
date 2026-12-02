package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.data.repository.BabyLeapRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

/**
 * Verbindet Datenbank, JSON-Codec und eine vom Nutzer ausgewählte Datei.
 *
 * Beim Import wird zuerst die gesamte Datei geprüft. Erst danach ersetzt
 * [BabyLeapRepository.replaceAll] die lokalen Daten in einer Transaktion.
 */
class BackupManager(
    private val repository: BabyLeapRepository,
    private val codec: BackupCodec,
    private val clock: Clock = Clock.systemDefaultZone(),
) {

    /** Schreibt eine vollständige Sicherung in [storage]. */
    suspend fun exportTo(storage: BackupStorage): BackupInfo {
        val snapshot = repository.snapshot()
        val profile = snapshot.profile
            ?: throw BackupException(
                "Es ist noch kein Geburtsdatum gespeichert. " +
                    "Bitte zuerst die Einrichtung abschließen.",
            )

        val text = codec.encode(
            profile = profile,
            checkIns = snapshot.checkIns,
            exportedAt = Instant.now(clock),
        )
        storage.writeText(text)

        return BackupInfo(
            birthDate = profile.birthDate,
            babyName = profile.babyName,
            checkInCount = snapshot.checkIns.size,
        )
    }

    /**
     * Liest [storage] und ersetzt die lokalen Daten.
     *
     * @throws BackupException bei ungültiger Datei oder Schreibfehler.
     */
    suspend fun importFrom(storage: BackupStorage): BackupInfo {
        val content = codec.decode(
            text = storage.readText(),
            today = LocalDate.now(clock),
            importedAt = Instant.now(clock),
        )
        repository.replaceAll(content)

        return BackupInfo(
            birthDate = content.profile.birthDate,
            babyName = content.profile.babyName,
            checkInCount = content.checkIns.size,
        )
    }
}
