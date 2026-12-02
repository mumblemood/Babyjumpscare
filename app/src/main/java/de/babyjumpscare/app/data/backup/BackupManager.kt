package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.data.photo.CheckInPhotoStore
import de.babyjumpscare.app.data.repository.BabyLeapRepository
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

/**
 * Verbindet Datenbank, JSON-Codec, Fotos und eine vom Nutzer ausgewählte Datei.
 *
 * Beim Import wird zuerst die gesamte Datei geprüft. Erst danach werden Fotos
 * und Daten ersetzt. Ohne Fotos entsteht eine reine JSON-Datei; mit Fotos eine
 * ZIP-Datei, die dieselbe `backup.json` und die Bilddateien enthält.
 */
class BackupManager(
    private val repository: BabyLeapRepository,
    private val codec: BackupCodec,
    private val photoStore: CheckInPhotoStore,
    private val clock: Clock = Clock.systemDefaultZone(),
) {

    /**
     * Schreibt eine vollständige Sicherung in [storage].
     *
     * @param includePhotos wenn `true`, werden vorhandene Tagesfotos als ZIP
     *   mitgesichert; sonst enthält die JSON-Datei keine Fotoverweise.
     */
    suspend fun exportTo(
        storage: BackupStorage,
        includePhotos: Boolean,
    ): BackupInfo {
        val snapshot = repository.snapshot()
        val profile = snapshot.profile
            ?: throw BackupException(
                "Es ist noch kein Geburtsdatum gespeichert. " +
                    "Bitte zuerst die Einrichtung abschließen.",
            )

        val photos = if (includePhotos) {
            photoStore.filesFor(snapshot.checkIns.mapNotNull { it.photoFileName })
        } else {
            emptyMap()
        }
        val checkIns = snapshot.checkIns.map { checkIn ->
            if (checkIn.photoFileName != null && checkIn.photoFileName !in photos) {
                checkIn.copy(photoFileName = null)
            } else {
                checkIn
            }
        }

        val text = codec.encode(
            profile = profile,
            checkIns = checkIns,
            exportedAt = Instant.now(clock),
        )

        if (includePhotos) {
            storage.write { output ->
                BackupArchive.write(output, text, photos)
            }
        } else {
            storage.writeText(text)
        }

        return BackupInfo(
            birthDate = profile.birthDate,
            babyName = profile.babyName,
            checkInCount = snapshot.checkIns.size,
            photoCount = photos.size,
        )
    }

    /**
     * Liest [storage] und ersetzt die lokalen Daten.
     *
     * @throws BackupException bei ungültiger Datei oder Schreibfehler.
     */
    suspend fun importFrom(storage: BackupStorage): BackupInfo {
        val staging = photoStore.newStagingDirectory()
        try {
            val raw = storage.read { input ->
                readRaw(input, staging)
            }
            val content = codec.decode(
                text = raw.json,
                today = LocalDate.now(clock),
                importedAt = Instant.now(clock),
            )

            val referencedPhotos = content.checkIns
                .mapNotNull { it.photoFileName }
                .toSet()
            val missing = referencedPhotos - raw.photoNames
            if (missing.isNotEmpty()) {
                throw BackupException(
                    "Der Sicherung fehlen ${missing.size} " +
                        "${if (missing.size == 1) "Foto" else "Fotos"}. " +
                        "Bitte eine Sicherung mit Fotos wählen.",
                )
            }

            photoStore.commitStaging(staging, referencedPhotos)
            repository.replaceAll(content)

            return BackupInfo(
                birthDate = content.profile.birthDate,
                babyName = content.profile.babyName,
                checkInCount = content.checkIns.size,
                photoCount = referencedPhotos.size,
            )
        } finally {
            if (staging.exists()) staging.deleteRecursively()
        }
    }

    /**
     * Erkennt JSON oder ZIP an den ersten Bytes. ZIP-Fotos landen direkt im
     * temporären Verzeichnis; die JSON-Datei bleibt klein.
     */
    private fun readRaw(input: InputStream, staging: File): RawBackup {
        val buffered = BufferedInputStream(input)
        buffered.mark(4)
        val header = ByteArray(4)
        val headerLength = buffered.read(header)
        buffered.reset()

        return if (BackupArchive.isZip(header, headerLength)) {
            val archived = BackupArchive.read(buffered, staging)
            RawBackup(archived.json, archived.photoNames)
        } else {
            RawBackup(
                json = readLimited(buffered, BackupArchive.MAX_JSON_BYTES),
                photoNames = emptySet(),
            )
        }
    }

    private fun readLimited(input: InputStream, limit: Long): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) {
                throw BackupException("Die Sicherungsdatei ist zu groß.")
            }
            output.write(buffer, 0, read)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private data class RawBackup(
        val json: String,
        val photoNames: Set<String>,
    )
}
