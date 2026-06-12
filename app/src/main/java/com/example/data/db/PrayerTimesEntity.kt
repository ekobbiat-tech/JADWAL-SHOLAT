package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times")
data class PrayerTimesEntity(
    @PrimaryKey val id: Int = 1,
    val imsak: String,
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val gregorianDay: String,
    val gregorianMonthEn: String,
    val gregorianMonthNum: Int,
    val gregorianYear: String,
    val hijriDay: String,
    val hijriMonthEn: String,
    val hijriMonthNum: Int,
    val hijriYear: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
