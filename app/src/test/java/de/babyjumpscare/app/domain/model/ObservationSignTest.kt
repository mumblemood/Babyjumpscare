package de.babyjumpscare.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObservationSignTest {

    @Test
    fun `all sign ids are unique and not blank`() {
        val ids = ObservationSign.entries.map { it.id }

        assertEquals(ids.size, ids.distinct().size)
        assertTrue(ids.all { it.isNotBlank() && it == it.trim() })
    }

    @Test
    fun `labels are present for every sign`() {
        assertTrue(ObservationSign.entries.all { it.label.isNotBlank() })
    }

    @Test
    fun `stable id resolves back to the sign`() {
        ObservationSign.entries.forEach { sign ->
            assertEquals(sign, ObservationSign.fromId(sign.id))
        }
    }

    @Test
    fun `unknown id resolves to null`() {
        assertNull(ObservationSign.fromId("unbekannt"))
    }
}
