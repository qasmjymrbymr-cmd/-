package com.example.data.repository

import android.content.Context
import android.location.Geocoder
import com.example.data.local.SavedLocationEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.local.WeatherDao
import com.example.data.remote.CountriesNowCitiesRequest
import com.example.data.remote.CountriesNowStatesRequest
import com.example.data.remote.NetworkClient
import com.example.data.remote.OpenMeteoAirQualityResponse
import com.example.data.remote.OpenMeteoForecastResponse
import com.example.data.world.WorldDirectoryProvider
import com.example.domain.model.AirQualitySnapshot
import com.example.domain.model.CountryItem
import com.example.domain.model.DailyForecastItem
import com.example.domain.model.GeoPlace
import com.example.domain.model.GovernorateItem
import com.example.domain.model.HourlyForecastItem
import com.example.domain.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class WeatherRepository(
    private val context: Context,
    private val dao: WeatherDao,
) {
    private val forecastApi = NetworkClient.forecastApi
    private val airQualityApi = NetworkClient.airQualityApi
    private val geocodingApi = NetworkClient.geocodingApi
    private val nominatimApi = NetworkClient.nominatimApi
    private val countriesNowApi = NetworkClient.countriesNowApi

    private val forecastAdapter = NetworkClient.moshi.adapter(OpenMeteoForecastResponse::class.java)
    private val aqAdapter = NetworkClient.moshi.adapter(OpenMeteoAirQualityResponse::class.java)

    val savedLocations: Flow<List<SavedLocationEntity>> = dao.observeSavedLocations()

    val savedGeoPlaces: Flow<List<GeoPlace>> = dao.observeSavedLocations().map { list ->
        list.map { it.toGeoPlace() }
    }

    suspend fun getSavedLocationById(id: String): GeoPlace? =
        dao.getLocationById(id)?.toGeoPlace()

    suspend fun getCachedWeather(place: GeoPlace): WeatherSnapshot? = withContext(Dispatchers.IO) {
        val cached = dao.getWeatherCache(place.id) ?: return@withContext null
        val forecast = runCatching { forecastAdapter.fromJson(cached.forecastJson) }.getOrNull()
            ?: return@withContext null
        val aq = cached.airQualityJson?.let {
            runCatching { aqAdapter.fromJson(it) }.getOrNull()
        }
        mapToSnapshot(place, forecast, aq, cached.fetchedAtMillis)
    }

    suspend fun fetchFreshWeather(place: GeoPlace): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val forecastDeferred = async {
                    forecastApi.getForecast(
                        latitude = place.latitude,
                        longitude = place.longitude,
                    )
                }
                val aqDeferred = async {
                    runCatching {
                        airQualityApi.getAirQuality(
                            latitude = place.latitude,
                            longitude = place.longitude,
                        )
                    }.getOrNull()
                }

                val forecast = forecastDeferred.await()
                val airQuality = aqDeferred.await()
                val now = System.currentTimeMillis()

                // Cache JSON locally
                runCatching {
                    val forecastJson = forecastAdapter.toJson(forecast)
                    val aqJson = airQuality?.let { aqAdapter.toJson(it) }
                    dao.upsertWeatherCache(
                        WeatherCacheEntity(
                            locationId = place.id,
                            forecastJson = forecastJson,
                            airQualityJson = aqJson,
                            fetchedAtMillis = now,
                        )
                    )
                }

                val snapshot = mapToSnapshot(place, forecast, airQuality, now)

                // Update saved location summary if already saved or current location
                val existing = dao.getLocationById(place.id)
                if (existing != null || place.isCurrentLocation) {
                    if (place.isCurrentLocation) {
                        dao.deleteOldCurrentLocations(place.id)
                    }
                    dao.upsertLocation(
                        SavedLocationEntity(
                            id = place.id,
                            name = place.name,
                            admin1 = place.admin1,
                            admin2 = place.admin2,
                            countryName = place.countryName,
                            countryCode = place.countryCode,
                            latitude = place.latitude,
                            longitude = place.longitude,
                            isCurrentLocation = place.isCurrentLocation,
                            timezone = snapshot.timezone,
                            cachedTempC = snapshot.temperatureC,
                            cachedHighC = snapshot.highTempC,
                            cachedLowC = snapshot.lowTempC,
                            cachedWeatherCode = snapshot.weatherCode,
                            cachedIsDay = snapshot.isDay,
                            updatedAtMillis = now,
                        )
                    )
                }

                snapshot
            }
        }
    }

    suspend fun saveLocation(place: GeoPlace, snapshot: WeatherSnapshot? = null) = withContext(Dispatchers.IO) {
        val existing = dao.getLocationById(place.id)
        dao.upsertLocation(
            SavedLocationEntity(
                id = place.id,
                name = place.name,
                admin1 = place.admin1,
                admin2 = place.admin2,
                countryName = place.countryName,
                countryCode = place.countryCode,
                latitude = place.latitude,
                longitude = place.longitude,
                isCurrentLocation = place.isCurrentLocation || (existing?.isCurrentLocation == true),
                timezone = snapshot?.timezone ?: place.timezone,
                cachedTempC = snapshot?.temperatureC ?: existing?.cachedTempC,
                cachedHighC = snapshot?.highTempC ?: existing?.cachedHighC,
                cachedLowC = snapshot?.lowTempC ?: existing?.cachedLowC,
                cachedWeatherCode = snapshot?.weatherCode ?: existing?.cachedWeatherCode,
                cachedIsDay = snapshot?.isDay ?: existing?.cachedIsDay ?: true,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun removeSavedLocation(id: String) = withContext(Dispatchers.IO) {
        dao.deleteLocationById(id)
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        dao.clearWeatherCache()
    }

    suspend fun reverseGeocodeCurrentLocation(lat: Double, lon: Double): GeoPlace = withContext(Dispatchers.IO) {
        // 1. Try Nominatim in Arabic for accurate district/governorate/country
        val nominatimResult = runCatching {
            nominatimApi.reverseGeocode(latitude = lat, longitude = lon, acceptLanguage = "ar")
        }.getOrNull()

        if (nominatimResult != null) {
            val addr = nominatimResult.address
            val regionName = listOfNotNull(
                addr?.suburb,
                addr?.neighbourhood,
                addr?.city,
                addr?.town,
                addr?.village,
                addr?.municipality,
                addr?.county,
                nominatimResult.name
            ).firstOrNull { it.isNotBlank() }

            val gov = listOfNotNull(
                addr?.state,
                addr?.province,
                addr?.stateDistrict,
                addr?.region
            ).firstOrNull { it.isNotBlank() }.orEmpty()

            val iso = addr?.countryCode?.uppercase(Locale.US).orEmpty()
            val countryAr = addr?.country?.takeIf { it.isNotBlank() }
                ?: WorldDirectoryProvider.findCountryByCode(iso)?.arabicName
                ?: ""

            if (!regionName.isNullOrBlank()) {
                return@withContext GeoPlace(
                    id = "gps_current",
                    name = regionName,
                    admin1 = gov,
                    admin2 = addr?.county?.takeIf { it != regionName && it != gov }.orEmpty(),
                    countryName = countryAr,
                    countryCode = iso,
                    latitude = lat,
                    longitude = lon,
                    isCurrentLocation = true,
                )
            }
        }

        // 2. Fallback to Android Geocoder
        val androidGeo = runCatching {
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale.forLanguageTag("ar")).getFromLocation(lat, lon, 1)
            addresses?.firstOrNull()
        }.getOrNull()

        if (androidGeo != null) {
            val city = androidGeo.subLocality
                ?: androidGeo.locality
                ?: androidGeo.subAdminArea
                ?: androidGeo.adminArea
                ?: "موقعي الحالي"
            val gov = androidGeo.adminArea.orEmpty()
            val iso = androidGeo.countryCode?.uppercase(Locale.US).orEmpty()
            val country = androidGeo.countryName
                ?: WorldDirectoryProvider.findCountryByCode(iso)?.arabicName
                ?: ""
            return@withContext GeoPlace(
                id = "gps_current",
                name = city,
                admin1 = gov,
                countryName = country,
                countryCode = iso,
                latitude = lat,
                longitude = lon,
                isCurrentLocation = true,
            )
        }

        GeoPlace(
            id = "gps_current",
            name = "موقعي الحالي",
            admin1 = "${(lat * 100).roundToInt() / 100.0}, ${(lon * 100).roundToInt() / 100.0}",
            latitude = lat,
            longitude = lon,
            isCurrentLocation = true,
        )
    }

    suspend fun searchLocationsGlobal(
        query: String,
        countryCodeFilter: String? = null,
    ): List<GeoPlace> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        coroutineScope {
            val arDeferred = async {
                runCatching {
                    geocodingApi.searchLocations(
                        name = trimmed,
                        count = 25,
                        language = "ar",
                        countryCode = countryCodeFilter,
                    ).results.orEmpty()
                }.getOrDefault(emptyList())
            }
            val enDeferred = async {
                runCatching {
                    geocodingApi.searchLocations(
                        name = trimmed,
                        count = 15,
                        language = "en",
                        countryCode = countryCodeFilter,
                    ).results.orEmpty()
                }.getOrDefault(emptyList())
            }

            val arResults = arDeferred.await()
            val enResults = enDeferred.await()

            val combined = (arResults + enResults)
                .map { dto ->
                    val iso = dto.countryCode?.uppercase(Locale.US).orEmpty()
                    val arCountry = WorldDirectoryProvider.findCountryByCode(iso)?.arabicName
                        ?: dto.country.orEmpty()
                    GeoPlace(
                        id = buildPlaceId(dto.latitude, dto.longitude, dto.name),
                        name = dto.name,
                        admin1 = dto.admin1.orEmpty(),
                        admin2 = dto.admin2.orEmpty(),
                        countryName = arCountry,
                        countryCode = iso,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        population = dto.population ?: 0L,
                        elevation = dto.elevation,
                        timezone = dto.timezone.orEmpty(),
                    )
                }
                .distinctBy { "${(it.latitude * 100).roundToInt()}_${(it.longitude * 100).roundToInt()}" }

            if (combined.isNotEmpty()) {
                return@coroutineScope combined.sortedByDescending { it.population }
            }

            // Fallback to Nominatim for small neighborhoods / villages / districts
            val nomResults = runCatching {
                nominatimApi.searchPlaces(
                    query = trimmed,
                    countryCodes = countryCodeFilter?.lowercase(Locale.US),
                    limit = 20,
                )
            }.getOrDefault(emptyList())

            nomResults.mapNotNull { item ->
                val lat = item.lat.toDoubleOrNull() ?: return@mapNotNull null
                val lon = item.lon.toDoubleOrNull() ?: return@mapNotNull null
                val addr = item.address
                val name = item.name?.takeIf { it.isNotBlank() }
                    ?: addr?.suburb
                    ?: addr?.city
                    ?: addr?.town
                    ?: addr?.village
                    ?: addr?.state
                    ?: trimmed
                val iso = addr?.countryCode?.uppercase(Locale.US).orEmpty()
                val countryAr = addr?.country
                    ?: WorldDirectoryProvider.findCountryByCode(iso)?.arabicName
                    ?: ""
                val gov = addr?.state ?: addr?.province ?: addr?.region ?: ""
                GeoPlace(
                    id = buildPlaceId(lat, lon, name),
                    name = name,
                    admin1 = gov,
                    admin2 = addr?.county.orEmpty(),
                    countryName = countryAr,
                    countryCode = iso,
                    latitude = lat,
                    longitude = lon,
                )
            }.distinctBy { "${(it.latitude * 100).roundToInt()}_${(it.longitude * 100).roundToInt()}" }
        }
    }

    suspend fun loadGovernoratesForCountry(country: CountryItem): List<GovernorateItem> =
        withContext(Dispatchers.IO) {
            val curated = WorldDirectoryProvider.curatedGovernoratesFor(country.isoCode)
            if (curated.isNotEmpty()) return@withContext curated

            // Fetch states/provinces dynamically from CountriesNow API for any country worldwide
            val apiStates = runCatching {
                countriesNowApi.getStates(CountriesNowStatesRequest(country.englishName))
                    .data?.states.orEmpty()
            }.getOrDefault(emptyList())

            if (apiStates.isNotEmpty()) {
                return@withContext apiStates
                    .filter { it.name.isNotBlank() }
                    .map { state ->
                        GovernorateItem(
                            countryCode = country.isoCode,
                            arabicName = state.name,
                            queryName = state.name,
                        )
                    }
            }

            // Fallback: fetch major cities/regions for the country via Open-Meteo Geocoding
            val fallbackCities = runCatching {
                geocodingApi.searchLocations(
                    name = country.englishName,
                    count = 25,
                    language = "ar",
                    countryCode = country.isoCode,
                ).results.orEmpty()
            }.getOrDefault(emptyList())

            val admin1s = fallbackCities.mapNotNull { it.admin1?.takeIf { s -> s.isNotBlank() } }.distinct()
            if (admin1s.isNotEmpty()) {
                return@withContext admin1s.map {
                    GovernorateItem(countryCode = country.isoCode, arabicName = it, queryName = it)
                }
            }

            listOf(
                GovernorateItem(
                    countryCode = country.isoCode,
                    arabicName = country.arabicName,
                    queryName = country.englishName,
                )
            )
        }

    suspend fun loadRegionsInGovernorate(
        country: CountryItem,
        governorate: GovernorateItem,
    ): List<GeoPlace> = withContext(Dispatchers.IO) {
        coroutineScope {
            val geoArDeferred = async {
                runCatching {
                    geocodingApi.searchLocations(
                        name = governorate.queryName,
                        count = 30,
                        language = "ar",
                        countryCode = country.isoCode,
                    ).results.orEmpty()
                }.getOrDefault(emptyList())
            }
            val geoArLocalDeferred = async {
                val cleanAr = governorate.arabicName.substringBefore(" (").trim()
                if (cleanAr != governorate.queryName && cleanAr.length >= 2) {
                    runCatching {
                        geocodingApi.searchLocations(
                            name = cleanAr,
                            count = 20,
                            language = "ar",
                            countryCode = country.isoCode,
                        ).results.orEmpty()
                    }.getOrDefault(emptyList())
                } else emptyList()
            }
            val nomDeferred = async {
                runCatching {
                    nominatimApi.searchPlaces(
                        query = "${governorate.queryName}, ${country.englishName}",
                        countryCodes = country.isoCode.lowercase(Locale.US),
                        limit = 20,
                    )
                }.getOrDefault(emptyList())
            }
            val citiesNowDeferred = async {
                runCatching {
                    countriesNowApi.getCitiesInState(
                        CountriesNowCitiesRequest(
                            country = country.englishName,
                            state = governorate.queryName,
                        )
                    ).data
                }.getOrDefault(emptyList())
            }

            val merged = mutableListOf<GeoPlace>()

            val openMeteoHits = (geoArLocalDeferred.await() + geoArDeferred.await())
            openMeteoHits.forEach { dto ->
                merged += GeoPlace(
                    id = buildPlaceId(dto.latitude, dto.longitude, dto.name),
                    name = dto.name,
                    admin1 = dto.admin1?.takeIf { it.isNotBlank() } ?: governorate.arabicName,
                    admin2 = dto.admin2.orEmpty(),
                    countryName = country.arabicName,
                    countryCode = country.isoCode,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    population = dto.population ?: 0L,
                    elevation = dto.elevation,
                    timezone = dto.timezone.orEmpty(),
                )
            }

            nomDeferred.await().forEach { item ->
                val lat = item.lat.toDoubleOrNull() ?: return@forEach
                val lon = item.lon.toDoubleOrNull() ?: return@forEach
                val addr = item.address
                val name = item.name?.takeIf { it.isNotBlank() }
                    ?: addr?.city
                    ?: addr?.town
                    ?: addr?.suburb
                    ?: addr?.village
                    ?: governorate.arabicName
                merged += GeoPlace(
                    id = buildPlaceId(lat, lon, name),
                    name = name,
                    admin1 = addr?.state?.takeIf { it.isNotBlank() } ?: governorate.arabicName,
                    admin2 = addr?.county.orEmpty(),
                    countryName = country.arabicName,
                    countryCode = country.isoCode,
                    latitude = lat,
                    longitude = lon,
                )
            }

            // Also resolve top cities from CountriesNow if list is still sparse
            val existingNames = merged.map { it.name.lowercase(Locale.US) }.toSet()
            val extraCities = citiesNowDeferred.await()
                .filter { it.isNotBlank() && it.lowercase(Locale.US) !in existingNames }
                .take(8)

            extraCities.map { cityName ->
                async {
                    runCatching {
                        geocodingApi.searchLocations(
                            name = cityName,
                            count = 3,
                            language = "ar",
                            countryCode = country.isoCode,
                        ).results?.firstOrNull()
                    }.getOrNull()
                }
            }.forEach { deferred ->
                val dto = deferred.await() ?: return@forEach
                merged += GeoPlace(
                    id = buildPlaceId(dto.latitude, dto.longitude, dto.name),
                    name = dto.name,
                    admin1 = dto.admin1?.takeIf { it.isNotBlank() } ?: governorate.arabicName,
                    admin2 = dto.admin2.orEmpty(),
                    countryName = country.arabicName,
                    countryCode = country.isoCode,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    population = dto.population ?: 0L,
                )
            }

            merged
                .distinctBy { "${(it.latitude * 100).roundToInt()}_${(it.longitude * 100).roundToInt()}" }
                .sortedByDescending { it.population }
        }
    }

    private fun buildPlaceId(lat: Double, lon: Double, name: String): String {
        val latKey = (lat * 1000).roundToInt()
        val lonKey = (lon * 1000).roundToInt()
        return "${latKey}_${lonKey}_${name.hashCode()}"
    }

    private fun mapToSnapshot(
        place: GeoPlace,
        forecast: OpenMeteoForecastResponse,
        aqResponse: OpenMeteoAirQualityResponse?,
        fetchedAtMillis: Long,
    ): WeatherSnapshot {
        val current = forecast.current
        val hourly = forecast.hourly
        val daily = forecast.daily

        val currentIso = current?.time.orEmpty()
        val hourlyItems = buildHourlyItems(hourly, currentIso)
        val dailyItems = buildDailyItems(daily)

        val todayHigh = dailyItems.firstOrNull()?.tempMaxC ?: (current?.temperature2m ?: 20.0)
        val todayLow = dailyItems.firstOrNull()?.tempMinC ?: (current?.temperature2m ?: 12.0)
        val sunriseToday = dailyItems.firstOrNull()?.sunriseIso.orEmpty()
        val sunsetToday = dailyItems.firstOrNull()?.sunsetIso.orEmpty()

        val currentHourIdx = findCurrentHourIndex(hourly?.time.orEmpty(), currentIso)
        val uvNow = hourly?.uvIndex?.getOrNull(currentHourIdx)
            ?: dailyItems.firstOrNull()?.uvIndexMax
            ?: 0.0
        val visibilityNow = hourly?.visibility?.getOrNull(currentHourIdx) ?: 10000.0

        val aqDto = aqResponse?.current
        val airQuality = if (aqDto != null && (aqDto.europeanAqi != null || aqDto.usAqi != null)) {
            AirQualitySnapshot(
                europeanAqi = aqDto.europeanAqi ?: aqDto.usAqi ?: 0,
                usAqi = aqDto.usAqi ?: aqDto.europeanAqi ?: 0,
                pm25 = aqDto.pm25 ?: 0.0,
                pm10 = aqDto.pm10 ?: 0.0,
                ozone = aqDto.ozone ?: 0.0,
                nitrogenDioxide = aqDto.nitrogenDioxide ?: 0.0,
            )
        } else null

        return WeatherSnapshot(
            location = place,
            timezone = forecast.timezone,
            utcOffsetSeconds = forecast.utcOffsetSeconds,
            temperatureC = current?.temperature2m ?: 0.0,
            apparentTemperatureC = current?.apparentTemperature ?: current?.temperature2m ?: 0.0,
            highTempC = todayHigh,
            lowTempC = todayLow,
            humidityPercent = current?.relativeHumidity2m ?: 0,
            weatherCode = current?.weatherCode ?: 0,
            isDay = (current?.isDay ?: 1) == 1,
            precipitationMm = current?.precipitation ?: 0.0,
            cloudCoverPercent = current?.cloudCover ?: 0,
            pressureHpa = current?.pressureMsl ?: 1013.0,
            windSpeedKmh = current?.windSpeed10m ?: 0.0,
            windDirectionDeg = current?.windDirection10m ?: 0,
            windGustsKmh = current?.windGusts10m ?: 0.0,
            uvIndexNow = uvNow,
            visibilityMeters = visibilityNow,
            sunriseIso = sunriseToday,
            sunsetIso = sunsetToday,
            hourly = hourlyItems,
            daily = dailyItems,
            airQuality = airQuality,
            fetchedAtMillis = fetchedAtMillis,
        )
    }

    private fun findCurrentHourIndex(times: List<String>, currentIso: String): Int {
        if (times.isEmpty()) return 0
        val currentHourPrefix = currentIso.take(13) // "YYYY-MM-DDTHH"
        val exact = times.indexOfFirst { it.startsWith(currentHourPrefix) }
        return if (exact >= 0) exact else 0
    }

    private fun buildHourlyItems(
        hourly: com.example.data.remote.HourlyWeatherDto?,
        currentIso: String,
    ): List<HourlyForecastItem> {
        if (hourly == null || hourly.time.isEmpty()) return emptyList()
        val startIdx = findCurrentHourIndex(hourly.time, currentIso)
        val endIdx = (startIdx + 24).coerceAtMost(hourly.time.size)
        return (startIdx until endIdx).mapIndexed { offset, idx ->
            val timeStr = hourly.time[idx]
            val hourLabel = if (offset == 0) "الآن" else formatHourAr(timeStr)
            HourlyForecastItem(
                timeIso = timeStr,
                hourLabel = hourLabel,
                temperatureC = hourly.temperature2m.getOrNull(idx) ?: 0.0,
                weatherCode = hourly.weatherCode.getOrNull(idx) ?: 0,
                precipitationProbability = hourly.precipitationProbability.getOrNull(idx) ?: 0,
                isDay = (hourly.isDay.getOrNull(idx) ?: 1) == 1,
                windSpeedKmh = hourly.windSpeed10m.getOrNull(idx) ?: 0.0,
                humidityPercent = hourly.relativeHumidity2m.getOrNull(idx) ?: 0,
                uvIndex = hourly.uvIndex.getOrNull(idx) ?: 0.0,
            )
        }
    }

    private fun buildDailyItems(daily: com.example.data.remote.DailyWeatherDto?): List<DailyForecastItem> {
        if (daily == null || daily.time.isEmpty()) return emptyList()
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val arLocale = Locale.forLanguageTag("ar")
        val dayFmt = SimpleDateFormat("EEEE", arLocale)
        val dateFmt = SimpleDateFormat("d MMM", arLocale)

        return daily.time.indices.map { idx ->
            val dateStr = daily.time[idx]
            val parsedDate = runCatching { parser.parse(dateStr) }.getOrNull()
            val dayName = when (idx) {
                0 -> "اليوم"
                1 -> "غداً"
                else -> parsedDate?.let { dayFmt.format(it) } ?: dateStr
            }
            val dateShort = parsedDate?.let { dateFmt.format(it) } ?: dateStr

            DailyForecastItem(
                dateIso = dateStr,
                dayLabelAr = dayName,
                dateShortAr = dateShort,
                weatherCode = daily.weatherCode.getOrNull(idx) ?: 0,
                tempMaxC = daily.temperature2mMax.getOrNull(idx) ?: 0.0,
                tempMinC = daily.temperature2mMin.getOrNull(idx) ?: 0.0,
                precipitationProbabilityMax = daily.precipitationProbabilityMax.getOrNull(idx) ?: 0,
                precipitationSumMm = daily.precipitationSum.getOrNull(idx) ?: 0.0,
                windSpeedMaxKmh = daily.windSpeed10mMax.getOrNull(idx) ?: 0.0,
                uvIndexMax = daily.uvIndexMax.getOrNull(idx) ?: 0.0,
                sunriseIso = daily.sunrise.getOrNull(idx).orEmpty(),
                sunsetIso = daily.sunset.getOrNull(idx).orEmpty(),
            )
        }
    }

    private fun formatHourAr(iso: String): String {
        val timePart = iso.substringAfter("T", "")
        val hour24 = timePart.substringBefore(":").toIntOrNull() ?: return iso
        return when {
            hour24 == 0 -> "12 ص"
            hour24 < 12 -> "$hour24 ص"
            hour24 == 12 -> "12 م"
            else -> "${hour24 - 12} م"
        }
    }
}
