package de.babyjumpscare.app.data.local

import de.babyjumpscare.app.domain.model.ObservationSign
import org.junit.Assert.assertEquals
import org.junit.Test

class SignSetConverterTest {

    private val converter = SignSetConverter()

    @Test
    fun `signs are stored as sorted stable ids`() {
        val raw = converter.fromSigns(
            setOf(ObservationSign.SLEEP, ObservationSign.CLINGINESS),
        )

        assertEquals("clinginess,sleep", raw)
    }

    @Test
    fun `stored ids are read back as signs`() {
        val signs = converter.toSigns("new_skills,appetite,nope")

        assertEquals(
            setOf(ObservationSign.NEW_SKILLS, ObservationSign.APPETITE),
            signs,
        )
    }

    @Test
    fun `blank column becomes an empty set`() {
        assertEquals(emptySet<ObservationSign>(), converter.toSigns(""))
        assertEquals(emptySet<ObservationSign>(), converter.toSigns("   "))
    }

    @Test
    fun `all five signs survive a round trip`() {
        val all = ObservationSign.entries.toSet()

        assertEquals(all, converter.toSigns(converter.fromSigns(all)))
    }
}
