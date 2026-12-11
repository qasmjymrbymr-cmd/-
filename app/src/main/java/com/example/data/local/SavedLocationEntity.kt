package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.GeoPlace

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val admin1: String = "",
    val admin2: String = "",
    val countryName: String = "",
    val countryCode: String = "",
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val timezone: String = "",
    val cachedTempC: Double? = null,
    val cachedHighC: Double? = null,
    val cachedLowC: Double? = null,
    val cachedWeatherCode: Int? = null,
    val cachedIsDay: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun toGeoPlace(): GeoPlace = GeoPlace(
        id = id,
        name = name,
        admin1 = admin1,
        admin2 = admin2,
        countryName = countryName,
        countryCode = countryCode,
        latitude = latitude,
        longitude = longitude,
        isCurrentLocation = isCurrentLocation,
        timezone = timezone,
    )
}

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val locationId: String,
    val forecastJson: String,
    val airQualityJson: String?,
    val fetchedAtMillis: Long,
)
