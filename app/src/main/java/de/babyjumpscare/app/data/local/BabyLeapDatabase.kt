package de.babyjumpscare.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
    exportSchema = true,
)
@TypeConverters(SignSetConverter::class)
abstract class BabyLeapDatabase : RoomDatabase() {

    abstract fun babyProfileDao(): BabyProfileDao

    abstract fun checkInDao(): CheckInDao

    companion object {
        const val FILE_NAME = "baby-leap-tracker.db"

        /**
         * Ergänzt den optionalen Fotoverweis. Bestehende Check-ins behalten
         * ihre Anzeichen und Notizen; das Foto bleibt zunächst leer.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE daily_check_ins ADD COLUMN photoFileName TEXT",
                )
            }
        }

        fun build(context: Context): BabyLeapDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BabyLeapDatabase::class.java,
                FILE_NAME,
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
