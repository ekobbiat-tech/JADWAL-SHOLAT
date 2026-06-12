package com.example.data.repository

import com.example.data.api.AladhanApi
import com.example.data.db.PrayerTimesDao
import com.example.data.db.PrayerTimesEntity
import kotlinx.coroutines.flow.Flow

class PrayerRepository(
    private val api: AladhanApi,
    private val dao: PrayerTimesDao
) {
    val prayerTimesFlow: Flow<PrayerTimesEntity?> = dao.getPrayerTimes()

    suspend fun refreshPrayerTimes(address: String = "Siwalan,Pekalongan,Indonesia", method: Int = 11): Result<Unit> {
        return try {
            val response = api.getTimings(address, method)
            if (response.code == 200 && response.status == "OK") {
                val data = response.data
                val timings = data.timings
                val gregorian = data.date.gregorian
                val hijri = data.date.hijri

                val entity = PrayerTimesEntity(
                    id = 1,
                    imsak = timings["Imsak"]?.split(" ")?.get(0) ?: "00:00",
                    fajr = timings["Fajr"]?.split(" ")?.get(0) ?: "00:00",
                    dhuhr = timings["Dhuhr"]?.split(" ")?.get(0) ?: "00:00",
                    asr = timings["Asr"]?.split(" ")?.get(0) ?: "00:00",
                    maghrib = timings["Maghrib"]?.split(" ")?.get(0) ?: "00:00",
                    isha = timings["Isha"]?.split(" ")?.get(0) ?: "00:00",
                    gregorianDay = gregorian.day,
                    gregorianMonthEn = gregorian.month.en,
                    gregorianMonthNum = gregorian.month.number,
                    gregorianYear = gregorian.year,
                    hijriDay = hijri.day,
                    hijriMonthEn = hijri.month.en,
                    hijriMonthNum = hijri.month.number,
                    hijriYear = hijri.year,
                    lastUpdated = System.currentTimeMillis()
                )
                dao.insertPrayerTimes(entity)
                Result.success(Unit)
            } else {
                Result.failure(Exception("API returned code ${response.code}: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
