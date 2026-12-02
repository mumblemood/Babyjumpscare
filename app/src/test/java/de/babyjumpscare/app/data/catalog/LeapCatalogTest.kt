package de.babyjumpscare.app.data.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LeapCatalogTest {

    @Test
    fun `catalog contains the nine leaps of the first year`() {
        assertEquals(9, LeapCatalog.leaps.size)
    }

    @Test
    fun `ids are unique and resolvable`() {
        val ids = LeapCatalog.leaps.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { id ->
            assertNotNull("Sprung $id muss über byId auffindbar sein", LeapCatalog.byId(id))
        }
    }

    @Test
    fun `week windows are valid and chronologically ordered`() {
        LeapCatalog.leaps.forEach { leap ->
            assertTrue(
                "${leap.id}: Startwoche muss vor oder gleich der Endwoche liegen",
                leap.standardStartWeek <= leap.standardEndWeek,
            )
            assertTrue("${leap.id}: Startwoche darf nicht negativ sein", leap.standardStartWeek >= 0)
            assertTrue("${leap.id}: typische Anzeichen fehlen", leap.typicalSigns.isNotEmpty())
            assertTrue("${leap.id}: Titel fehlt", leap.title.isNotBlank())
            assertTrue("${leap.id}: Beschreibung fehlt", leap.summary.isNotBlank())
        }

        LeapCatalog.leaps.zipWithNext().forEach { (current, next) ->
            assertTrue(
                "${current.id} muss vor ${next.id} liegen",
                current.standardStartWeek < next.standardStartWeek,
            )
        }
    }

    @Test
    fun `all typical signs are written out`() {
        LeapCatalog.leaps.flatMap { it.typicalSigns }.forEach { sign ->
            assertTrue("Leeres typisches Anzeichen gefunden", sign.isNotBlank())
        }
    }
}
