package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AladhanResponse(
    @Json(name = "code") val code: Int,
    @Json(name = "status") val status: String,
    @Json(name = "data") val data: AladhanData
)

@JsonClass(generateAdapter = true)
data class AladhanData(
    @Json(name = "timings") val timings: Map<String, String>,
    @Json(name = "date") val date: AladhanDate
)

@JsonClass(generateAdapter = true)
data class AladhanDate(
    @Json(name = "readable") val readable: String,
    @Json(name = "timestamp") val timestamp: String,
    @Json(name = "gregorian") val gregorian: GregorianDate,
    @Json(name = "hijri") val hijri: HijriDate
)

@JsonClass(generateAdapter = true)
data class GregorianDate(
    @Json(name = "date") val date: String,
    @Json(name = "day") val day: String,
    @Json(name = "weekday") val weekday: Weekday,
    @Json(name = "month") val month: GregorianMonth,
    @Json(name = "year") val year: String
)

@JsonClass(generateAdapter = true)
data class GregorianMonth(
    @Json(name = "number") val number: Int,
    @Json(name = "en") val en: String
)

@JsonClass(generateAdapter = true)
data class HijriDate(
    @Json(name = "date") val date: String,
    @Json(name = "day") val day: String,
    @Json(name = "weekday") val weekday: HijriWeekday,
    @Json(name = "month") val month: HijriMonth,
    @Json(name = "year") val year: String
)

@JsonClass(generateAdapter = true)
data class Weekday(
    @Json(name = "en") val en: String
)

@JsonClass(generateAdapter = true)
data class HijriWeekday(
    @Json(name = "en") val en: String,
    @Json(name = "ar") val ar: String
)

@JsonClass(generateAdapter = true)
data class HijriMonth(
    @Json(name = "number") val number: Int,
    @Json(name = "en") val en: String,
    @Json(name = "ar") val ar: String
)
