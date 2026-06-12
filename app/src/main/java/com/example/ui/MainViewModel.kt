package com.example.ui

import android.app.Application
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.PrayerTimesEntity
import com.example.data.repository.PrayerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainViewModel(
    application: Application,
    private val repository: PrayerRepository
) : AndroidViewModel(application) {

    private val _currentHour = MutableStateFlow(0)
    val currentHour: StateFlow<Int> = _currentHour.asStateFlow()

    private val _currentMinute = MutableStateFlow(0)
    val currentMinute: StateFlow<Int> = _currentMinute.asStateFlow()

    private val _currentSecond = MutableStateFlow(0)
    val currentSecond: StateFlow<Int> = _currentSecond.asStateFlow()

    private val _gregorianDateString = MutableStateFlow("Memuat Tanggal...")
    val gregorianDateString: StateFlow<String> = _gregorianDateString.asStateFlow()

    private val _hijriDateString = MutableStateFlow("")
    val hijriDateString: StateFlow<String> = _hijriDateString.asStateFlow()

    private val _countdownLabel = MutableStateFlow("Subuh")
    val countdownLabel: StateFlow<String> = _countdownLabel.asStateFlow()

    private val _countdownTimer = MutableStateFlow("-00:00:00")
    val countdownTimer: StateFlow<String> = _countdownTimer.asStateFlow()

    private val _activePrayerKey = MutableStateFlow("fajr")
    val activePrayerKey: StateFlow<String> = _activePrayerKey.asStateFlow()

    private val _showAdzanOverlay = MutableStateFlow(false)
    val showAdzanOverlay: StateFlow<Boolean> = _showAdzanOverlay.asStateFlow()

    private val _adzanPrayerName = MutableStateFlow("")
    val adzanPrayerName: StateFlow<String> = _adzanPrayerName.asStateFlow()

    private val _prayerTimes = MutableStateFlow<PrayerTimesEntity?>(null)
    val prayerTimes: StateFlow<PrayerTimesEntity?> = _prayerTimes.asStateFlow()

    private var clockJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    
    private var lastCheckedAdzanTime = ""
    private var lastCheckedDayOfMonth = -1
    private var adzanPlaying = false

    private val namaBulanIndo = mapOf(
        "January" to "Januari", "February" to "Februari", "March" to "Maret", "April" to "April",
        "May" to "Mei", "June" to "Juni", "July" to "Juli", "August" to "Agustus",
        "September" to "September", "October" to "Oktober", "November" to "November", "December" to "Desember"
    )

    private val bulanHijriahMap = mapOf(
        "Muharram" to "Muharram", "Safar" to "Safar", "Rabi' al-awwal" to "Rabiul Awal", "Rabi' al-thani" to "Rabiul Akhir",
        "Jumada al-awwal" to "Jumadil Awal", "Jumada al-thani" to "Jumadil Akhir", "Rajab" to "Rajab", "Sha'ban" to "Syaban",
        "Ramadan" to "Ramadan", "Shawwal" to "Syawal", "Dhu al-Qi'dah" to "Zulkaidah", "Dhu al-Hijjah" to "Zulhijah"
    )

    init {
        // Observe local cached prayer times in DB
        viewModelScope.launch {
            repository.prayerTimesFlow.collect { entity ->
                _prayerTimes.value = entity
                entity?.let {
                    updateDatesDisplay(it)
                }
            }
        }

        // Trigger manual remote sync on startup
        refreshSchedules()

        // Clock and timer loop
        startClockLoop()
    }

    private fun refreshSchedules() {
        viewModelScope.launch {
            try {
                repository.refreshPrayerTimes()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Gagal memperbarui jadwal: ${e.message}")
            }
        }
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                val calendar = Calendar.getInstance()
                val hour = calendar.get(Calendar.HOUR_OF_DAY)
                val minute = calendar.get(Calendar.MINUTE)
                val second = calendar.get(Calendar.SECOND)
                val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

                _currentHour.value = hour
                _currentMinute.value = minute
                _currentSecond.value = second

                // If date changes on local device, refresh timers & calendar
                if (dayOfMonth != lastCheckedDayOfMonth) {
                    lastCheckedDayOfMonth = dayOfMonth
                    refreshSchedules()
                }

                // If hour hits exactly 0:00 (hourly update as in JS)
                if (minute == 0 && second == 0) {
                    refreshSchedules()
                }

                val currentTimes = _prayerTimes.value
                if (currentTimes != null) {
                    calculateCountdown(hour, minute, second, currentTimes)
                    checkAdzanTimes(hour, minute, currentTimes)
                } else {
                    // Update dates locally if we don't have DB entity yet
                    val dayName = getIndonesianDayName(calendar.get(Calendar.DAY_OF_WEEK))
                    val monthFormat = SimpleDateFormat("MMMM", Locale.US)
                    val monthEn = monthFormat.format(calendar.time)
                    val monthNameIndo = namaBulanIndo[monthEn] ?: monthEn
                    _gregorianDateString.value = "$dayName, $dayOfMonth $monthNameIndo ${calendar.get(Calendar.YEAR)}"
                }

                delay(1000)
            }
        }
    }

    private fun updateDatesDisplay(entity: PrayerTimesEntity) {
        val calendar = Calendar.getInstance()
        val dayName = getIndonesianDayName(calendar.get(Calendar.DAY_OF_WEEK))
        
        val monthIndo = namaBulanIndo[entity.gregorianMonthEn] ?: entity.gregorianMonthEn
        val hijriMonthIndo = bulanHijriahMap[entity.hijriMonthEn] ?: entity.hijriMonthEn

        _gregorianDateString.value = "$dayName, ${entity.gregorianDay} $monthIndo ${entity.gregorianYear}"
        _hijriDateString.value = "${entity.hijriDay} $hijriMonthIndo ${entity.hijriYear} H"
    }

    private fun getIndonesianDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            Calendar.SUNDAY -> "Minggu"
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> ""
        }
    }

    private fun calculateCountdown(hour: Int, min: Int, sec: Int, entity: PrayerTimesEntity) {
        val nowSeconds = hour * 3600L + min * 60 + sec

        val targets = listOf(
            PrayerTarget("Subuh", entity.fajr, "fajr"),
            PrayerTarget("Dzuhur", entity.dhuhr, "dhuhr"),
            PrayerTarget("Ashar", entity.asr, "asr"),
            PrayerTarget("Maghrib", entity.maghrib, "maghrib"),
            PrayerTarget("Isya", entity.isha, "isha")
        )

        var targetedEvent: PrayerTarget? = null
        var targetedSeconds = 0L
        var isNextDay = false

        for (target in targets) {
            val pSeconds = parseTimeToSeconds(target.timeString)
            if (pSeconds > nowSeconds) {
                targetedEvent = target
                targetedSeconds = pSeconds
                break
            }
        }

        if (targetedEvent == null) {
            // Target first slot of next day
            targetedEvent = targets.first()
            targetedSeconds = parseTimeToSeconds(targetedEvent.timeString)
            isNextDay = true
        }

        val totalDiffSeconds = if (isNextDay) {
            (24 * 3600 - nowSeconds) + targetedSeconds
        } else {
            targetedSeconds - nowSeconds
        }

        val diffH = totalDiffSeconds / 3600
        val diffM = (totalDiffSeconds % 3600) / 60
        val diffS = totalDiffSeconds % 60

        _countdownLabel.value = targetedEvent.displayName
        _countdownTimer.value = String.format("-%02d:%02d:%02d", diffH, diffM, diffS)
        _activePrayerKey.value = targetedEvent.keyName
    }

    private fun parseTimeToSeconds(timeStr: String): Long {
        val parts = timeStr.split(":")
        if (parts.size >= 2) {
            val h = parts[0].trim().toIntOrNull() ?: 0
            val m = parts[1].trim().toIntOrNull() ?: 0
            return h * 3600L + m * 60
        }
        return 0L
    }

    private fun checkAdzanTimes(hour: Int, min: Int, entity: PrayerTimesEntity) {
        if (adzanPlaying) return

        val currentTimeString = String.format("%02d:%02d", hour, min)
        if (currentTimeString == lastCheckedAdzanTime) return

        val adzanList = listOf(
            PrayerTarget("SUBUH", entity.fajr, "fajr"),
            PrayerTarget("DZUHUR", entity.dhuhr, "dhuhr"),
            PrayerTarget("ASHAR", entity.asr, "asr"),
            PrayerTarget("MAGHRIB", entity.maghrib, "maghrib"),
            PrayerTarget("ISYA", entity.isha, "isha")
        )

        val matchedTarget = adzanList.find { it.timeString == currentTimeString }
        if (matchedTarget != null) {
            lastCheckedAdzanTime = currentTimeString
            showAdzanScreen(matchedTarget.displayName)
        }
    }

    private fun showAdzanScreen(prayerName: String) {
        _adzanPrayerName.value = prayerName
        _showAdzanOverlay.value = true
        adzanPlaying = true

        // Play sound via coroutine to keep main thread safe
        viewModelScope.launch {
            playAdzanSound()
        }

        // Auto release overlay after 5 minutes (300,000 ms) as specified
        viewModelScope.launch {
            delay(300000)
            if (_showAdzanOverlay.value && _adzanPrayerName.value == prayerName) {
                closeAdzanOverlay()
            }
        }
    }

    fun closeAdzanOverlay() {
        _showAdzanOverlay.value = false
        stopAdzanSound()
        viewModelScope.launch {
            // Wait 1 minute before letting adzan trigger again to prevent double-firing in the same minute
            delay(60000)
            adzanPlaying = false
        }
    }

    private fun playAdzanSound() {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                // High-quality Makkah Adzan audio from archive.org
                setDataSource("https://ia800906.us.archive.org/21/items/makkahmuadhin/makkah.mp3")
                setOnPreparedListener { mp ->
                    mp.start()
                }
                setOnErrorListener { _, _, _ ->
                    // Fallback to system tone if URL connection fails
                    playFallbackTone()
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            playFallbackTone()
        }
    }

    private fun playFallbackTone() {
        try {
            val alert = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?:
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(getApplication(), alert)?.apply {
                isLooping = true
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAdzanSound() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
        stopAdzanSound()
    }

    private data class PrayerTarget(
        val displayName: String,
        val timeString: String,
        val keyName: String
    )
}
