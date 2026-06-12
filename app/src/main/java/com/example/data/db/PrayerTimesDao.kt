package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerTimesDao {
    @Query("SELECT * FROM prayer_times WHERE id = :id LIMIT 1")
    fun getPrayerTimes(id: Int = 1): Flow<PrayerTimesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTimes(prayerTimes: PrayerTimesEntity)
}
