package de.babyjumpscare.app.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import de.babyjumpscare.app.data.backup.BackupException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Verwaltet die optionalen Tagesfotos im privaten App-Speicher.
 *
 * Beim Auswählen wird das Bild auf eine sinnvolle Größe verkleinert und als
 * JPEG neu gespeichert. Dadurch bleiben die Dateien klein, die Ausrichtung
 * wird korrigiert und die App benötigt weder Zugriff auf die Galerie noch
 * eine Speicherberechtigung. Sicherungen können die Dateien optional
 * mitschicken; der Import schreibt sie in ein temporäres Verzeichnis und
 * übernimmt sie erst nach vollständiger Prüfung.
 */
class CheckInPhotoStore(
    context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    private val appContext = context.applicationContext
    private val contentResolver = appContext.contentResolver
    private val root = File(appContext.filesDir, DIRECTORY)

    /** Liefert die Datei nur, wenn der Name gültig und die Datei vorhanden ist. */
    fun file(name: String?): File? {
        val safeName = name?.takeIf(PhotoNames::isValid) ?: return null
        return File(root, safeName).takeIf { it.isFile }
    }

    /** Vorhandene Fotos für eine Sicherung, ohne fehlende Verweise. */
    fun filesFor(names: Collection<String>): Map<String, File> =
        names.distinct().mapNotNull { name ->
            file(name)?.let { name to it }
        }.toMap()

    /**
     * Kopiert ein ausgewähltes Bild als neues Tagesfoto in den App-Speicher.
     *
     * @return der neue Dateiname für die Datenbank.
     */
    suspend fun save(uri: Uri, date: LocalDate): String = withContext(dispatcher) {
        if (!root.exists() && !root.mkdirs()) {
            throw IOException("Der Foto-Speicher konnte nicht angelegt werden.")
        }

        val name = PhotoNames.create(date)
        val target = File(root, name)
        val temporary = File(root, "$name.part")
        try {
            temporary.writeBytes(encode(uri))
            if (!temporary.renameTo(target)) {
                throw IOException("Das Foto konnte nicht gespeichert werden.")
            }
        } finally {
            temporary.delete()
        }
        name
    }

    suspend fun delete(name: String?) = withContext(dispatcher) {
        name?.takeIf(PhotoNames::isValid)?.let { File(root, it).delete() }
        Unit
    }

    suspend fun deleteAll() = withContext(dispatcher) {
        root.deleteRecursively()
        Unit
    }

    /** Entfernt Fotos, die zu keinem Check-in mehr gehören. */
    suspend fun retainOnly(names: Collection<String>) = withContext(dispatcher) {
        val keep = names.filter(PhotoNames::isValid).toSet()
        root.listFiles()?.forEach { file ->
            if (file.name !in keep) file.delete()
        }
        Unit
    }

    /** Neues temporäres Verzeichnis für einen laufenden Import. */
    fun newStagingDirectory(): File {
        val directory = File(appContext.cacheDir, "photo-import-${UUID.randomUUID()}")
        if (!directory.mkdirs()) {
            throw IOException("Temporärer Speicher konnte nicht angelegt werden.")
        }
        return directory
    }

    /**
     * Ersetzt alle Fotos durch die zuvor geprüften Dateien aus [stagingDirectory].
     *
     * Es werden nur die in [names] genannten Fotos übernommen. Andere Einträge
     * einer ZIP-Sicherung bleiben unberührt.
     */
    suspend fun commitStaging(stagingDirectory: File, names: Set<String>) =
        withContext(dispatcher) {
            val validNames = names.filter(PhotoNames::isValid).toSet()
            if (validNames.size != names.size) {
                throw BackupException("Die Sicherung enthält einen ungültigen Foto-Namen.")
            }
            validNames.forEach { name ->
                if (!File(stagingDirectory, name).isFile) {
                    throw BackupException("Das Foto $name fehlt in der Sicherung.")
                }
            }

            root.deleteRecursively()
            if (validNames.isNotEmpty() && !root.mkdirs()) {
                throw IOException("Der Foto-Speicher konnte nicht angelegt werden.")
            }
            validNames.forEach { name ->
                val source = File(stagingDirectory, name)
                val target = File(root, name)
                if (!source.renameTo(target)) {
                    source.copyTo(target, overwrite = true)
                    source.delete()
                }
            }
            stagingDirectory.deleteRecursively()
        }

    private fun encode(uri: Uri): ByteArray {
        val bitmap = decode(uri)
        try {
            val output = ByteArrayOutputStream()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
                throw IOException("Das Foto konnte nicht umgewandelt werden.")
            }
            if (output.size() > MAX_STORED_BYTES) {
                throw IOException("Das Foto ist zu groß.")
            }
            return output.toByteArray()
        } finally {
            bitmap.recycle()
        }
    }

    private fun decode(uri: Uri): Bitmap =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                decodeModern(uri)
            } else {
                decodeLegacy(uri)
            }
        } catch (error: IOException) {
            throw IOException("Das ausgewählte Bild konnte nicht gelesen werden.", error)
        }

    private fun decodeModern(uri: Uri): Bitmap {
        val source = ImageDecoder.createSource(contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // Software-Bitmaps lassen sich anschließend als JPEG speichern.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val longest = max(width, height)
            if (longest > MAX_DIMENSION) {
                val scale = MAX_DIMENSION.toDouble() / longest
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(1),
                    (height * scale).roundToInt().coerceAtLeast(1),
                )
            }
        }
    }

    private fun decodeLegacy(uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: throw IOException("Das ausgewählte Bild konnte nicht geöffnet werden.")

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("Das ausgewählte Bild konnte nicht gelesen werden.")
        }

        var sampleSize = 1
        while (
            bounds.outWidth / (sampleSize * 2) >= MAX_DIMENSION ||
            bounds.outHeight / (sampleSize * 2) >= MAX_DIMENSION
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: throw IOException("Das ausgewählte Bild konnte nicht gelesen werden.")

        bitmap = rotateLegacy(uri, bitmap)
        return scaleDown(bitmap)
    }

    private fun rotateLegacy(uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = try {
            contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        } catch (error: IOException) {
            null
        }

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap

        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true,
        )
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    private fun scaleDown(bitmap: Bitmap): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= MAX_DIMENSION) return bitmap

        val scale = MAX_DIMENSION.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).roundToInt().coerceAtLeast(1),
            (bitmap.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    companion object {
        private const val DIRECTORY = "checkin-photos"

        /** Längste Kante des gespeicherten Fotos; reicht für Vollbild auf dem Handy. */
        const val MAX_DIMENSION = 1600

        private const val JPEG_QUALITY = 85

        /** Schutzgrenze für ein einzelnes gespeichertes Foto. */
        const val MAX_STORED_BYTES = 6 * 1024 * 1024
    }
}
