package de.babyjumpscare.app.data.local

import androidx.room.TypeConverter
import de.babyjumpscare.app.domain.model.ObservationSign

/**
 * Speichert die angehakten Anzeichen als stabile, sortierte IDs.
 *
 * Die Datenbank enthält dadurch keine Klassennamen und bleibt auch dann lesbar,
 * wenn sich Anzeigetexte später ändern. Unbekannte IDs werden beim Lesen
 * ignoriert; neue Anzeichen kommen ohne Datenbank-Migration hinzu.
 */
class SignSetConverter {

    @TypeConverter
    fun fromSigns(signs: Set<ObservationSign>): String =
        signs
            .map { it.id }
            .sorted()
            .joinToString(separator = ",")

    @TypeConverter
    fun toSigns(raw: String): Set<ObservationSign> {
        if (raw.isBlank()) return emptySet()
        return raw
            .split(',')
            .mapNotNull { ObservationSign.fromId(it.trim()) }
            .toSet()
    }
}
