package com.example.domain.model

enum class TemperatureUnit(val symbol: String, val labelAr: String) {
    CELSIUS("°C", "مئوية (°C)"),
    FAHRENHEIT("°F", "فهرنهايت (°F)"),
}

enum class WindUnit(val symbolAr: String, val labelAr: String) {
    KMH("كم/س", "كيلومتر/ساعة (كم/س)"),
    MS("م/ث", "متر/ثانية (م/ث)"),
    MPH("ميل/س", "ميل/ساعة (ميل/س)"),
}

enum class PressureUnit(val symbolAr: String, val labelAr: String) {
    HPA("هكتوباسكال", "هكتوباسكال (hPa)"),
    MMHG("مم زئبق", "مليمتر زئبق (mmHg)"),
}

enum class WeatherAtmosphere {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    OVERCAST,
    FOG,
    RAIN,
    HEAVY_RAIN,
    THUNDERSTORM,
    SNOW,
}

data class GeoPlace(
    val id: String,
    val name: String,
    val admin1: String = "",
    val admin2: String = "",
    val countryName: String = "",
    val countryCode: String = "",
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val population: Long = 0L,
    val elevation: Double? = null,
    val timezone: String = "",
) {
    val subtitle: String
        get() = listOf(admin2, admin1, countryName)
            .filter { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
            .distinct()
            .joinToString(" • ")
}

data class CountryItem(
    val isoCode: String,
    val arabicName: String,
    val englishName: String,
    val flagEmoji: String,
    val isArabWorld: Boolean = false,
)

data class GovernorateItem(
    val countryCode: String,
    val arabicName: String,
    val queryName: String,
)

data class WeatherSnapshot(
    val location: GeoPlace,
    val timezone: String,
    val utcOffsetSeconds: Int,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val highTempC: Double,
    val lowTempC: Double,
    val humidityPercent: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val precipitationMm: Double,
    val cloudCoverPercent: Int,
    val pressureHpa: Double,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val windGustsKmh: Double,
    val uvIndexNow: Double,
    val visibilityMeters: Double,
    val sunriseIso: String,
    val sunsetIso: String,
    val hourly: List<HourlyForecastItem>,
    val daily: List<DailyForecastItem>,
    val airQuality: AirQualitySnapshot?,
    val fetchedAtMillis: Long,
)

data class HourlyForecastItem(
    val timeIso: String,
    val hourLabel: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val isDay: Boolean,
    val windSpeedKmh: Double,
    val humidityPercent: Int,
    val uvIndex: Double,
)

data class DailyForecastItem(
    val dateIso: String,
    val dayLabelAr: String,
    val dateShortAr: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipitationProbabilityMax: Int,
    val precipitationSumMm: Double,
    val windSpeedMaxKmh: Double,
    val uvIndexMax: Double,
    val sunriseIso: String,
    val sunsetIso: String,
)

data class AirQualitySnapshot(
    val europeanAqi: Int,
    val usAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val ozone: Double,
    val nitrogenDioxide: Double,
) {
    val labelAr: String
        get() = when {
            europeanAqi <= 20 -> "ممتازة"
            europeanAqi <= 40 -> "جيدة"
            europeanAqi <= 60 -> "متوسطة"
            europeanAqi <= 80 -> "منخفضة"
            europeanAqi <= 100 -> "سيئة"
            else -> "خطرة جداً"
        }

    val adviceAr: String
        get() = when {
            europeanAqi <= 20 -> "الهواء نقي ومثالي للأنشطة الخارجية والرياضة."
            europeanAqi <= 40 -> "جودة الهواء جيدة ومناسبة لجميع الأنشطة."
            europeanAqi <= 60 -> "مقبولة عموماً، يُفضل تقليل الجهد الشاق لمرضى الحساسية."
            europeanAqi <= 80 -> "يُنصح أصحاب أمراض الجهاز التنفسي بتقليل البقاء في الخارج."
            else -> "تجنب الأنشطة البدنية في الهواء الطلق وأغلق النوافذ."
        }
}

object WeatherInterpreter {

    fun atmosphereFor(weatherCode: Int, isDay: Boolean): WeatherAtmosphere = when (weatherCode) {
        0, 1 -> if (isDay) WeatherAtmosphere.CLEAR_DAY else WeatherAtmosphere.CLEAR_NIGHT
        2 -> if (isDay) WeatherAtmosphere.PARTLY_CLOUDY_DAY else WeatherAtmosphere.PARTLY_CLOUDY_NIGHT
        3 -> WeatherAtmosphere.OVERCAST
        45, 48 -> WeatherAtmosphere.FOG
        51, 53, 55, 56, 57, 61, 63, 80, 81 -> WeatherAtmosphere.RAIN
        65, 66, 67, 82 -> WeatherAtmosphere.HEAVY_RAIN
        71, 73, 75, 77, 85, 86 -> WeatherAtmosphere.SNOW
        95, 96, 99 -> WeatherAtmosphere.THUNDERSTORM
        else -> if (isDay) WeatherAtmosphere.PARTLY_CLOUDY_DAY else WeatherAtmosphere.PARTLY_CLOUDY_NIGHT
    }

    fun conditionNameAr(weatherCode: Int, isDay: Boolean = true): String = when (weatherCode) {
        0 -> if (isDay) "سماء صافية ومشمسة" else "سماء صافية"
        1 -> if (isDay) "صافي غالباً" else "هادئ وصافي غالباً"
        2 -> "غائم جزئياً"
        3 -> "غائم كلياً"
        45 -> "ضباب"
        48 -> "ضباب متجمد"
        51 -> "رذاذ خفيف"
        53 -> "رذاذ متوسط"
        55 -> "رذاذ كثيف"
        56, 57 -> "رذاذ متجمد"
        61 -> "أمطار خفيفة"
        63 -> "أمطار متوسطة"
        65 -> "أمطار غزيرة"
        66, 67 -> "أمطار متجمدة"
        71 -> "ثلوج خفيفة"
        73 -> "ثلوج متوسطة"
        75 -> "ثلوج كثيفة"
        77 -> "حبيبات ثلجية"
        80 -> "زخات مطر خفيفة"
        81 -> "زخات مطر متوسطة"
        82 -> "زخات مطر غزيرة"
        85, 86 -> "زخات ثلجية"
        95 -> "عواصف رعدية"
        96, 99 -> "عواصف رعدية مع بَرَد"
        else -> "أجواء متقلبة"
    }

    fun windDirectionAr(degrees: Int): String {
        val normalized = ((degrees % 360) + 360) % 360
        return when {
            normalized < 23 || normalized >= 338 -> "شمالية"
            normalized < 68 -> "شمالية شرقية"
            normalized < 113 -> "شرقية"
            normalized < 158 -> "جنوبية شرقية"
            normalized < 203 -> "جنوبية"
            normalized < 248 -> "جنوبية غربية"
            normalized < 293 -> "غربية"
            else -> "شمالية غربية"
        }
    }

    fun uvLabelAr(uv: Double): String = when {
        uv < 3.0 -> "منخفض"
        uv < 6.0 -> "متوسط"
        uv < 8.0 -> "مرتفع"
        uv < 11.0 -> "مرتفع جداً"
        else -> "شديد الخطورة"
    }

    fun contextualTipAr(snapshot: WeatherSnapshot): String {
        val code = snapshot.weatherCode
        return when {
            code in listOf(95, 96, 99) -> "تحذير من عواصف رعدية — يُفضل البقاء في أماكن مغلقة وتجنب المناطق المكشوفة."
            code in listOf(65, 66, 67, 82) -> "أمطار غزيرة متوقعة — احرص على حمل مظلة والقيادة بحذر على الطرق."
            code in listOf(51, 53, 55, 61, 63, 80, 81) -> "فرصة هطول أمطار — يُنصح باصطحاب معطف مقاوم للماء أو مظلة."
            code in listOf(71, 73, 75, 77, 85, 86) -> "أجواء مثلجة وباردة — ارتدِ ملابس شتوية دافئة وانتبه من الانزلاق."
            code in listOf(45, 48) -> "رؤية أفقية منخفضة بسبب الضباب — توخَّ الحذر أثناء القيادة."
            snapshot.windSpeedKmh >= 40.0 -> "رياح نشطة وقوية قد تثير الغبار — ثبّت المقتنيات الخارجية."
            snapshot.uvIndexNow >= 7.0 && snapshot.isDay -> "أشعة شمسية قوية — استخدم واقي الشمس والنظارة وتجنب التعرض المباشر ظهراً."
            snapshot.temperatureC >= 40.0 -> "أجواء شديدة الحرارة — أكثر من شرب الماء وتجنب الشمس وقت الذروة."
            snapshot.temperatureC <= 8.0 -> "طقس بارد — ارتدِ ملابس دافئة خاصة خلال ساعات الليل والصباح الباكر."
            (snapshot.airQuality?.europeanAqi ?: 0) > 80 -> "جودة الهواء منخفضة حالياً — قلل الأنشطة المجهدة في الخارج."
            else -> "الأجواء مستقرة ومناسبة للخروج وممارسة الأنشطة اليومية."
        }
    }

    fun formatTemperature(tempC: Double, unit: TemperatureUnit): String {
        val value = when (unit) {
            TemperatureUnit.CELSIUS -> tempC
            TemperatureUnit.FAHRENHEIT -> (tempC * 9.0 / 5.0) + 32.0
        }
        return "${kotlin.math.round(value).toInt()}°"
    }

    fun convertTemperatureValue(tempC: Double, unit: TemperatureUnit): Double = when (unit) {
        TemperatureUnit.CELSIUS -> tempC
        TemperatureUnit.FAHRENHEIT -> (tempC * 9.0 / 5.0) + 32.0
    }

    fun formatWind(kmh: Double, unit: WindUnit): String {
        val value = when (unit) {
            WindUnit.KMH -> kmh
            WindUnit.MS -> kmh / 3.6
            WindUnit.MPH -> kmh * 0.621371
        }
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        val numStr = if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
        return "$numStr ${unit.symbolAr}"
    }

    fun formatPressure(hpa: Double, unit: PressureUnit): String = when (unit) {
        PressureUnit.HPA -> "${kotlin.math.round(hpa).toInt()} ${unit.symbolAr}"
        PressureUnit.MMHG -> "${kotlin.math.round(hpa * 0.750062).toInt()} ${unit.symbolAr}"
    }
}
