package com.example.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,rain,weather_code,cloud_cover,pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m",
        @Query("hourly") hourly: String =
            "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation_probability,precipitation,weather_code,cloud_cover,visibility,wind_speed_10m,uv_index,is_day",
        @Query("daily") daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min,apparent_temperature_max,apparent_temperature_min,sunrise,sunset,uv_index_max,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,wind_direction_10m_dominant",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 10,
    ): OpenMeteoForecastResponse
}

interface OpenMeteoAirQualityApi {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "european_aqi,us_aqi,pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,ozone",
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoAirQualityResponse
}

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") name: String,
        @Query("count") count: Int = 30,
        @Query("language") language: String = "ar",
        @Query("format") format: String = "json",
        @Query("countryCode") countryCode: String? = null,
    ): OpenMeteoGeocodingResponse
}

interface NominatimApi {
    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("accept-language") acceptLanguage: String = "ar",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("zoom") zoom: Int = 12,
    ): NominatimPlaceDto

    @GET("search")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("accept-language") acceptLanguage: String = "ar",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("limit") limit: Int = 25,
        @Query("countrycodes") countryCodes: String? = null,
    ): List<NominatimPlaceDto>
}

interface CountriesNowApi {
    @POST("api/v0.1/countries/states")
    suspend fun getStates(
        @Body request: CountriesNowStatesRequest,
    ): CountriesNowStatesResponse

    @POST("api/v0.1/countries/state/cities")
    suspend fun getCitiesInState(
        @Body request: CountriesNowCitiesRequest,
    ): CountriesNowCitiesResponse
}
