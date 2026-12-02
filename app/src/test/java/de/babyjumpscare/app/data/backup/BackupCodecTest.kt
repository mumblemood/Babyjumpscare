package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.domain.model.BabyProfile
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

class BackupCodecTest {

    private val fixedInstant = Instant.parse("2026-12-02T12:00:00Z")
    private val clock = Clock.fixed(fixedInstant, ZoneId.of("Europe/Berlin"))
    private val codec = BackupCodec(clock)
    private val today = LocalDate.of(2026, 12, 2)

    private val profile = BabyProfile(
        birthDate = LocalDate.of(2026, 1, 1),
        babyName = "  Mia  ",
        updatedAt = Instant.parse("2026-11-01T09:00:00Z"),
    )

    private val checkIns = listOf(
        DailyCheckIn(
            date = LocalDate.of(2026, 2, 24),
            signs = setOf(ObservationSign.SLEEP, ObservationSign.CLINGINESS),
            note = "Unruhige Nacht",
            photoFileName = "2026-02-24-123e4567-e89b-12d3-a456-426614174000.jpg",
        ),
        DailyCheckIn(
            date = LocalDate.of(2026, 2, 23),
            signs = emptySet(),
            note = "",
        ),
    )

    @Test
    fun `round trip preserves profile and check-ins`() {
        val json = codec.encode(profile, checkIns)
        val content = codec.decode(json, today = today)

        assertEquals(LocalDate.of(2026, 1, 1), content.profile.birthDate)
        assertEquals("Mia", content.profile.babyName)
        assertEquals(fixedInstant, content.profile.updatedAt)
        assertEquals(BackupCodec.CURRENT_VERSION, content.formatVersion)
        assertEquals(fixedInstant, content.exportedAt)

        assertEquals(2, content.checkIns.size)
        assertEquals(LocalDate.of(2026, 2, 23), content.checkIns[0].date)
        assertEquals(emptySet<ObservationSign>(), content.checkIns[0].signs)
        assertEquals(LocalDate.of(2026, 2, 24), content.checkIns[1].date)
        assertEquals(
            setOf(ObservationSign.CLINGINESS, ObservationSign.SLEEP),
            content.checkIns[1].signs,
        )
        assertEquals("Unruhige Nacht", content.checkIns[1].note)
        assertEquals(
            "2026-02-24-123e4567-e89b-12d3-a456-426614174000.jpg",
            content.checkIns[1].photoFileName,
        )
        assertEquals(null, content.checkIns[0].photoFileName)
    }

    @Test
    fun `version 1 backup without photo field is still accepted`() {
        val content = codec.decode(
            documentJson(
                version = 1,
                checkIns = """[
                    {"date": "2026-02-23", "signs": ["sleep"], "note": "Alter Eintrag"}
                ]""",
            ),
            today = today,
        )

        assertEquals(1, content.formatVersion)
        assertEquals(LocalDate.of(2026, 2, 23), content.checkIns.single().date)
        assertEquals(setOf(ObservationSign.SLEEP), content.checkIns.single().signs)
        assertEquals("Alter Eintrag", content.checkIns.single().note)
        assertEquals(null, content.checkIns.single().photoFileName)
    }

    @Test
    fun `invalid photo file name is rejected`() {
        assertBackupError("ungültiges Foto") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {
                          "date": "2026-02-23",
                          "signs": ["sleep"],
                          "note": "",
                          "photoFileName": "../../etc/passwd.jpg"
                        }
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `encoded file is readable and uses stable sign ids`() {
        val json = codec.encode(profile, checkIns)

        assertTrue(json.contains("\"format\": \"${BackupCodec.FORMAT}\""))
        assertTrue(json.contains("\"version\": ${BackupCodec.CURRENT_VERSION}"))
        assertTrue(json.contains("\"clinginess\""))
        assertTrue(json.contains("\"sleep\""))
        assertFalse(json.contains("Mehr Nähe"))
        assertTrue(json.indexOf("2026-02-23") < json.indexOf("2026-02-24"))
    }

    @Test
    fun `blank baby name is stored as null`() {
        val json = codec.encode(profile.copy(babyName = "   "), emptyList())
        val content = codec.decode(json, today = today)

        assertEquals(null, content.profile.babyName)
        assertTrue(json.contains("\"babyName\": null"))
    }

    @Test
    fun `duplicate signs are normalized to a set`() {
        val json = documentJson(
            checkIns = """[
                {"date": "2026-02-23", "signs": ["sleep", "sleep", "clinginess"], "note": ""}
            ]""",
        )

        val content = codec.decode(json, today = today)

        assertEquals(
            setOf(ObservationSign.SLEEP, ObservationSign.CLINGINESS),
            content.checkIns.single().signs,
        )
    }

    @Test
    fun `missing check-ins default to an empty list`() {
        val json = """
            {
              "format": "${BackupCodec.FORMAT}",
              "version": ${BackupCodec.CURRENT_VERSION},
              "exportedAt": "2026-12-02T12:00:00Z",
              "profile": {"birthDate": "2026-01-01"}
            }
        """.trimIndent()

        val content = codec.decode(json, today = today)

        assertTrue(content.checkIns.isEmpty())
    }

    @Test
    fun `empty file is rejected`() {
        assertBackupError("leer") {
            codec.decode("   ", today = today)
        }
    }

    @Test
    fun `malformed json is rejected`() {
        assertBackupError("keine gültige") {
            codec.decode("""{"format": """, today = today)
        }
    }

    @Test
    fun `foreign file is rejected by format marker`() {
        assertBackupError("keine Baby-Leap-Tracker-Sicherung") {
            codec.decode(documentJson(format = "other-app"), today = today)
        }
    }

    @Test
    fun `missing format marker is rejected`() {
        val json = """
            {
              "version": ${BackupCodec.CURRENT_VERSION},
              "exportedAt": "2026-12-02T12:00:00Z",
              "profile": {"birthDate": "2026-01-01"},
              "checkIns": []
            }
        """.trimIndent()

        assertBackupError("keine gültige") {
            codec.decode(json, today = today)
        }
    }

    @Test
    fun `newer backup version is rejected with a clear hint`() {
        assertBackupError("neueren App-Version") {
            codec.decode(documentJson(version = BackupCodec.CURRENT_VERSION + 1), today = today)
        }
    }

    @Test
    fun `invalid backup version is rejected`() {
        assertBackupError("ungültig") {
            codec.decode(documentJson(version = 0), today = today)
        }
    }

    @Test
    fun `invalid export timestamp is rejected`() {
        assertBackupError("Exportzeitpunkt") {
            codec.decode(documentJson(exportedAt = "gestern"), today = today)
        }
    }

    @Test
    fun `invalid birth date is rejected`() {
        assertBackupError("Geburtsdatum ist kein gültiges Datum") {
            codec.decode(documentJson(birthDate = "01.01.2026"), today = today)
        }
    }

    @Test
    fun `future birth date is rejected`() {
        assertBackupError("Zukunft") {
            codec.decode(documentJson(birthDate = "2026-12-03"), today = today)
        }
    }

    @Test
    fun `check-in before birth is rejected`() {
        assertBackupError("vor dem Geburtsdatum") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2025-12-31", "signs": ["sleep"], "note": ""}
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `future check-in is rejected`() {
        assertBackupError("in der Zukunft") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2026-12-03", "signs": ["sleep"], "note": ""}
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `duplicate check-in dates are rejected`() {
        assertBackupError("mehrfach") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2026-02-23", "signs": ["sleep"], "note": ""},
                        {"date": "2026-02-23", "signs": ["clinginess"], "note": ""}
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `unknown sign is rejected`() {
        assertBackupError("unbekannte Anzeichen") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2026-02-23", "signs": ["sleep", "unbekannt"], "note": ""}
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `empty sign id is rejected`() {
        assertBackupError("leeres Anzeichen") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2026-02-23", "signs": ["sleep", "  "], "note": ""}
                    ]""",
                ),
                today = today,
            )
        }
    }

    @Test
    fun `overlong note is rejected`() {
        val note = "x".repeat(BackupCodec.MAX_NOTE_LENGTH + 1)
        assertBackupError("länger als") {
            codec.decode(
                documentJson(
                    checkIns = """[
                        {"date": "2026-02-23", "signs": [], "note": "$note"}
                    ]""",
                ),
                today = today,
            )
        }
    }

    private fun documentJson(
        format: String = BackupCodec.FORMAT,
        version: Int = BackupCodec.CURRENT_VERSION,
        exportedAt: String = "2026-12-02T12:00:00Z",
        birthDate: String = "2026-01-01",
        checkIns: String = "[]",
    ): String = """
        {
          "format": "$format",
          "version": $version,
          "exportedAt": "$exportedAt",
          "profile": {"babyName": null, "birthDate": "$birthDate"},
          "checkIns": $checkIns
        }
    """.trimIndent()

    private fun assertBackupError(fragment: String, block: () -> Unit) {
        val error = assertThrows(BackupException::class.java) { block() }
        assertTrue(
            "Meldung enthielt nicht \"$fragment\": ${error.message}",
            error.message.orEmpty().contains(fragment),
        )
    }
}
