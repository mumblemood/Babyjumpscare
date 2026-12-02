package de.babyjumpscare.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import de.babyjumpscare.app.domain.model.ObservationSign

/**
 * Die Beobachtungen eines Kalendertags.
 *
 * Das ISO-Datum ist Primärschlüssel: Pro Tag existiert höchstens ein Eintrag,
 * wiederholtes Speichern aktualisiert ihn. [signs] wird über
 * [SignSetConverter] als stabile ID-Liste abgelegt.
 */
@Entity(tableName = "daily_check_ins")
data class CheckInEntity(
    @PrimaryKey val date: String,
    val signs: Set<ObservationSign>,
    val note: String,
    val updatedAt: Long,
    /** Optionaler Dateiname des Tagesfotos im privaten App-Speicher. */
    val photoFileName: String? = null,
)
