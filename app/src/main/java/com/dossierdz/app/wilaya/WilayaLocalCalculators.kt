package com.dossierdz.app.wilaya

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class PrayerTimesAr(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)

data class WilayaWeatherState(
    val isLoading: Boolean = false,
    val temperatureCelsius: Double? = null,
    val windSpeedKmh: Double? = null,
    val conditionAr: String = "",
    val isOnlineData: Boolean = false
)

object WilayaLocalCalculators {

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }

    /**
     * Offline astronomical calculation of prayer times for Algerian coordinates
     * using Algeria Ministry of Religious Affairs angles (Fajr 18°, Isha 17°, UTC+1).
     */
    fun calculateAlgerianPrayerTimes(lat: Double, lon: Double): PrayerTimesAr {
        val tz = TimeZone.getTimeZone("Africa/Algiers")
        val cal = Calendar.getInstance(tz)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        // Fractional year in radians
        val gamma = 2.0 * Math.PI / 365.0 * (dayOfYear - 1)

        // Equation of time (in minutes)
        val eqTime = 229.18 * (
            0.000075 +
                0.001868 * cos(gamma) -
                0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) -
                0.040849 * sin(2 * gamma)
            )

        // Solar declination (in radians)
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) +
            0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) +
            0.00148 * sin(3 * gamma)

        val latRad = Math.toRadians(lat)
        // Algeria is UTC+1 year-round
        val tzOffsetHours = 1.0
        val dhuhrHours = 12.0 + tzOffsetHours - (lon / 15.0) - (eqTime / 60.0)

        fun hourAngleForAltitude(altDeg: Double): Double {
            val altRad = Math.toRadians(altDeg)
            val cosH = (sin(altRad) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        // Standard Maliki/Shafi'i Asr shadow factor = 1
        val asrAltRad = atan(1.0 / (1.0 + tan(kotlin.math.abs(latRad - decl))))
        val asrOffset = hourAngleForAltitude(Math.toDegrees(asrAltRad))

        val sunriseOffset = hourAngleForAltitude(-0.833)
        val fajrOffset = hourAngleForAltitude(-18.0)
        val ishaOffset = hourAngleForAltitude(-17.0)

        fun formatTime(hoursDecimal: Double): String {
            val normalized = ((hoursDecimal % 24.0) + 24.0) % 24.0
            val totalMinutes = (normalized * 60.0).roundToInt()
            val hh = (totalMinutes / 60) % 24
            val mm = totalMinutes % 60
            return "%02d:%02d".format(hh, mm)
        }

        return PrayerTimesAr(
            fajr = formatTime(dhuhrHours - fajrOffset),
            sunrise = formatTime(dhuhrHours - sunriseOffset),
            dhuhr = formatTime(dhuhrHours + 0.03), // +2 min precaution
            asr = formatTime(dhuhrHours + asrOffset),
            maghrib = formatTime(dhuhrHours + sunriseOffset + 0.03),
            isha = formatTime(dhuhrHours + ishaOffset)
        )
    }

    /**
     * Fetches real current weather for the Wilaya coordinates from Open-Meteo when online.
     * Never invents weather values when offline.
     */
    suspend fun fetchLiveWeather(lat: Double, lon: Double): WilayaWeatherState =
        withContext(Dispatchers.IO) {
            try {
                val url = URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4500
                    readTimeout = 4500
                    requestMethod = "GET"
                }
                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val root = JSONObject(body)
                    val current = root.getJSONObject("current_weather")
                    val temp = current.getDouble("temperature")
                    val wind = current.getDouble("windspeed")
                    val code = current.optInt("weathercode", 0)
                    WilayaWeatherState(
                        isLoading = false,
                        temperatureCelsius = floor(temp * 10) / 10.0,
                        windSpeedKmh = wind,
                        conditionAr = wmoCodeToArabic(code),
                        isOnlineData = true
                    )
                } else {
                    WilayaWeatherState(
                        isLoading = false,
                        conditionAr = "بيانات الطقس المباشرة غير متاحة حالياً",
                        isOnlineData = false
                    )
                }
            } catch (_: Exception) {
                WilayaWeatherState(
                    isLoading = false,
                    conditionAr = "يتطلب عرض حالة الطقس المباشرة اتصالاً بالإنترنت",
                    isOnlineData = false
                )
            }
        }

    private fun wmoCodeToArabic(code: Int): String = when (code) {
        0 -> "سماء صافية ومشمسة"
        1, 2 -> "غائم جزئياً"
        3 -> "غائم"
        45, 48 -> "ضبابي"
        51, 53, 55 -> "رذاذ خفيف"
        61, 63, 65, 80, 81, 82 -> "أمطار"
        71, 73, 75 -> "ثلوج"
        95, 96, 99 -> "عواصف رعدية"
        else -> "معتدل"
    }
}
