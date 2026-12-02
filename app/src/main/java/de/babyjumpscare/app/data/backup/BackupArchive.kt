package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.data.photo.PhotoNames
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Ergebnis einer gelesenen ZIP-Sicherung. */
data class ArchivedBackup(
    val json: String,
    val photoNames: Set<String>,
)

/**
 * ZIP-Container für Sicherungen mit Fotos.
 *
 * Die ZIP-Datei enthält `backup.json` und optional einen Ordner `photos/`.
 * Fotos werden beim Import einzeln in ein temporäres Verzeichnis geschrieben.
 * So muss nie die komplette Sicherung gleichzeitig im Arbeitsspeicher liegen.
 * Alle Namen und Größen werden vor dem Übernehmen geprüft.
 */
object BackupArchive {

    const val JSON_ENTRY = "backup.json"
    const val PHOTO_PREFIX = "photos/"

    /** Schutzgrenzen gegen beschädigte oder bösartige Dateien. */
    const val MAX_JSON_BYTES = 64L * 1024 * 1024
    const val MAX_PHOTO_BYTES = 8L * 1024 * 1024
    const val MAX_TOTAL_PHOTO_BYTES = 512L * 1024 * 1024
    const val MAX_ENTRIES = 30_000

    private val ZIP_MAGIC = byteArrayOf(0x50, 0x4B)

    /** Prüft die ersten Bytes; JSON beginnt nie mit `PK`. */
    fun isZip(header: ByteArray, length: Int = header.size): Boolean =
        length >= ZIP_MAGIC.size &&
            header[0] == ZIP_MAGIC[0] &&
            header[1] == ZIP_MAGIC[1]

    /** Schreibt JSON und die übergebenen Fotodateien als ZIP. */
    fun write(
        output: OutputStream,
        json: String,
        photos: Map<String, File>,
    ) {
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(json.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            photos.toSortedMap().forEach { (name, file) ->
                require(PhotoNames.isValid(name)) { "Ungültiger Foto-Dateiname: $name" }
                zip.putNextEntry(ZipEntry(PHOTO_PREFIX + name))
                file.inputStream().use { input -> input.copyTo(zip) }
                zip.closeEntry()
            }
            zip.finish()
        }
    }

    /**
     * Liest eine ZIP-Sicherung und legt die Fotos in [stagingDirectory] ab.
     *
     * @throws BackupException bei unbekannten Einträgen, ungültigen Namen,
     *   doppelten Fotos oder Überschreitung der Größenlimits.
     */
    fun read(input: InputStream, stagingDirectory: File): ArchivedBackup {
        var json: String? = null
        val photoNames = mutableSetOf<String>()
        var entryCount = 0
        var totalPhotoBytes = 0L

        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entryCount += 1
                if (entryCount > MAX_ENTRIES) {
                    throw BackupException("Die Sicherung enthält zu viele Einträge.")
                }

                if (entry.isDirectory) {
                    zip.closeEntry()
                    continue
                }

                when {
                    entry.name == JSON_ENTRY -> {
                        if (json != null) {
                            throw BackupException(
                                "Die Sicherung enthält die Datei $JSON_ENTRY mehrfach.",
                            )
                        }
                        json = readLimited(zip, MAX_JSON_BYTES, JSON_ENTRY)
                            .toString(Charsets.UTF_8)
                    }

                    entry.name.startsWith(PHOTO_PREFIX) -> {
                        val name = entry.name.removePrefix(PHOTO_PREFIX)
                        if (!PhotoNames.isValid(name)) {
                            throw BackupException(
                                "Die Sicherung enthält einen ungültigen Foto-Dateinamen.",
                            )
                        }
                        if (!photoNames.add(name)) {
                            throw BackupException(
                                "Das Foto $name kommt in der Sicherung mehrfach vor.",
                            )
                        }
                        val copied = copyLimited(
                            input = zip,
                            target = File(stagingDirectory, name),
                            limit = MAX_PHOTO_BYTES,
                        )
                        totalPhotoBytes += copied
                        if (totalPhotoBytes > MAX_TOTAL_PHOTO_BYTES) {
                            throw BackupException("Die Fotos der Sicherung sind zu groß.")
                        }
                    }

                    else -> throw BackupException(
                        "Die Sicherung enthält den unbekannten Eintrag \"${entry.name}\".",
                    )
                }

                zip.closeEntry()
            }
        }

        return ArchivedBackup(
            json = json ?: throw BackupException(
                "Die ZIP-Sicherung enthält keine $JSON_ENTRY.",
            ),
            photoNames = photoNames,
        )
    }

    private fun readLimited(
        input: InputStream,
        limit: Long,
        label: String,
    ): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) {
                throw BackupException("Der Eintrag $label ist zu groß.")
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun copyLimited(
        input: InputStream,
        target: File,
        limit: Long,
    ): Long {
        var total = 0L
        target.outputStream().use { output ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > limit) {
                    throw BackupException("Ein Foto in der Sicherung ist zu groß.")
                }
                output.write(buffer, 0, read)
            }
        }
        return total
    }
}
