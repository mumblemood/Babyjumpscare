package de.babyjumpscare.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Lokale SQLite-Datenbank. Es gibt keine Cloud-Verbindung und keine
 * Synchronisierung.
 *
 * Das Schema wird beim Build nach `app/schemas/` exportiert. Dadurch sind
 * spätere Migrationen nachvollziehbar, statt Daten stillschweigend zu löschen.
 */
@Database(
    entities = [
        BabyProfileEntity::class,
        CheckInEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(SignSetConverter::class)
abstract class BabyLeapDatabase : RoomDatabase() {

    abstract fun babyProfileDao(): BabyProfileDao

    abstract fun checkInDao(): CheckInDao

    companion object {
        const val FILE_NAME = "baby-leap-tracker.db"

        fun build(context: Context): BabyLeapDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BabyLeapDatabase::class.java,
                FILE_NAME,
            ).build()
    }
}
