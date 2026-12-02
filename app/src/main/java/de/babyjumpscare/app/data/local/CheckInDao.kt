package de.babyjumpscare.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {

    @Query("SELECT * FROM daily_check_ins ORDER BY date ASC")
    fun observeAll(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM daily_check_ins ORDER BY date ASC")
    suspend fun getAll(): List<CheckInEntity>

    @Query("SELECT * FROM daily_check_ins WHERE date = :isoDate LIMIT 1")
    suspend fun get(isoDate: String): CheckInEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(checkIn: CheckInEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(checkIns: List<CheckInEntity>)

    @Query("DELETE FROM daily_check_ins WHERE date = :isoDate")
    suspend fun delete(isoDate: String)

    /** Entfernt Einträge vor einem neuen Geburtsdatum (ISO-Daten sortieren lexikografisch). */
    @Query("DELETE FROM daily_check_ins WHERE date < :isoDate")
    suspend fun deleteBefore(isoDate: String)

    @Query("DELETE FROM daily_check_ins")
    suspend fun clear()
}
