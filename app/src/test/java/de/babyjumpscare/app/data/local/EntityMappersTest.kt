package de.babyjumpscare.app.data.local

import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.ObservationSign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class EntityMappersTest {

    @Test
    fun `profile entity maps back to domain`() {
        val entity = BabyProfileEntity(
            babyName = "Mia",
            birthDate = "2026-01-01",
            updatedAt = 1_700_000_000_000L,
        )

        val domain = entity.toDomain()

        assertEquals(LocalDate.of(2026, 1, 1), domain.birthDate)
        assertEquals("Mia", domain.babyName)
        assertEquals(Instant.ofEpochMilli(1_700_000_000_000L), domain.updatedAt)
    }

    @Test
    fun `blank name and surrounding spaces are normalized`() {
        val trimmed = BabyProfile(
            birthDate = LocalDate.of(2026, 1, 1),
            babyName = "  Mia  ",
            updatedAt = Instant.EPOCH,
        ).toEntity()

        assertEquals("Mia", trimmed.babyName)

        val blank = BabyProfile(
            birthDate = LocalDate.of(2026, 1, 1),
            babyName = "   ",
            updatedAt = Instant.EPOCH,
        ).toEntity()

        assertNull(blank.babyName)
    }

    @Test
    fun `check-in entity maps both directions with stable signs`() {
        val date = LocalDate.of(2026, 2, 23)
        val updatedAt = Instant.parse("2026-12-02T12:00:00Z")
        val domain = DailyCheckIn(
            date = date,
            signs = setOf(ObservationSign.SLEEP, ObservationSign.FUSSINESS),
            note = "Abends unruhig",
            photoFileName = "2026-02-23-123e4567-e89b-12d3-a456-426614174000.jpg",
        )

        val entity = domain.toEntity(updatedAt)

        assertEquals("2026-02-23", entity.date)
        assertEquals(updatedAt.toEpochMilli(), entity.updatedAt)
        assertEquals(date, entity.toDomain().date)
        assertEquals(domain.signs, entity.toDomain().signs)
        assertEquals(domain.note, entity.toDomain().note)
        assertEquals(domain.photoFileName, entity.toDomain().photoFileName)
    }
}
