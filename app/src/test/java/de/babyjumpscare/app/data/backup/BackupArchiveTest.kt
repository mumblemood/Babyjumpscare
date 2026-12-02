package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.data.photo.PhotoNames
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupArchiveTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val photoName =
        "2026-02-23-123e4567-e89b-12d3-a456-426614174000.jpg"

    @Test
    fun `zip round trip keeps json and photo bytes`() {
        val photo = File(folder.root, photoName).apply {
            writeBytes(byteArrayOf(1, 2, 3, 4, 5))
        }
        val output = ByteArrayOutputStream()

        BackupArchive.write(output, """{"format":"test"}""", mapOf(photoName to photo))

        val bytes = output.toByteArray()
        val staging = folder.newFolder("staging")
        val archived = BackupArchive.read(ByteArrayInputStream(bytes), staging)

        assertEquals("""{"format":"test"}""", archived.json)
        assertEquals(setOf(photoName), archived.photoNames)
        assertArrayEquals(byteArrayOf(1, 2, 3, 4, 5), File(staging, photoName).readBytes())
        assertTrue(BackupArchive.isZip(bytes.copyOf(4), 4))
    }

    @Test
    fun `json is not detected as zip`() {
        val bytes = """{"format":"test"}""".toByteArray()

        assertFalse(BackupArchive.isZip(bytes.copyOf(4), 4))
    }

    @Test
    fun `zip without backup json is rejected`() {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(BackupArchive.PHOTO_PREFIX + photoName))
            zip.write(byteArrayOf(1))
            zip.closeEntry()
        }

        assertArchiveError("keine backup.json") {
            BackupArchive.read(
                ByteArrayInputStream(output.toByteArray()),
                folder.newFolder("staging"),
            )
        }
    }

    @Test
    fun `unsafe photo path is rejected`() {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(BackupArchive.JSON_ENTRY))
            zip.write("""{"format":"test"}""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("${BackupArchive.PHOTO_PREFIX}../evil.jpg"))
            zip.write(byteArrayOf(1))
            zip.closeEntry()
        }

        assertArchiveError("ungültigen Foto-Dateinamen") {
            BackupArchive.read(
                ByteArrayInputStream(output.toByteArray()),
                folder.newFolder("staging"),
            )
        }
    }

    @Test
    fun `unknown archive entry is rejected`() {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(BackupArchive.JSON_ENTRY))
            zip.write("""{"format":"test"}""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("notes.txt"))
            zip.write(byteArrayOf(1))
            zip.closeEntry()
        }

        assertArchiveError("unbekannten Eintrag") {
            BackupArchive.read(
                ByteArrayInputStream(output.toByteArray()),
                folder.newFolder("staging"),
            )
        }
    }

    @Test
    fun `photo names are restricted to safe jpg names`() {
        assertTrue(PhotoNames.isValid(photoName))
        assertTrue(PhotoNames.isValid("2026-12-02-abc.jpg"))
        assertFalse(PhotoNames.isValid("../evil.jpg"))
        assertFalse(PhotoNames.isValid("photo.png"))
        assertFalse(PhotoNames.isValid("Foto.JPG"))
    }

    @Test
    fun `generated photo name contains date and jpg suffix`() {
        val name = PhotoNames.create(java.time.LocalDate.of(2026, 2, 23))

        assertTrue(name.startsWith("2026-02-23-"))
        assertTrue(name.endsWith(".jpg"))
        assertTrue(PhotoNames.isValid(name))
    }

    private fun assertArchiveError(fragment: String, block: () -> Unit) {
        val error = assertThrows(BackupException::class.java) { block() }
        assertTrue(
            "Meldung enthielt nicht \"$fragment\": ${error.message}",
            error.message.orEmpty().contains(fragment),
        )
    }
}
