package de.babyjumpscare.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyProfileDao {

    @Query("SELECT * FROM baby_profile WHERE id = :id LIMIT 1")
    fun observe(id: Int): Flow<BabyProfileEntity?>

    @Query("SELECT * FROM baby_profile WHERE id = :id LIMIT 1")
    suspend fun get(id: Int): BabyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: BabyProfileEntity)

    @Query("DELETE FROM baby_profile")
    suspend fun clear()
}
