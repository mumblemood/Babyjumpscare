package de.babyjumpscare.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Einzige Profilzeile der App.
 *
 * [birthDate] wird als ISO-Datum (`JJJJ-MM-TT`) gespeichert, damit es
 * unabhängig von Zeitzonen ist und sich lexikografisch sortieren lässt.
 */
@Entity(tableName = "baby_profile")
data class BabyProfileEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val babyName: String? = null,
    val birthDate: String,
    val updatedAt: Long,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
