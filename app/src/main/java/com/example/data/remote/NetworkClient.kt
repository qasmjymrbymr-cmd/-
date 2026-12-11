package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val userAgentInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("User-Agent", "AjwaaWeatherAndroid/1.0 (https://ajwaa.weather)")
            .header("Accept", "application/json")
            .build()
        chain.proceed(request)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun buildRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val forecastApi: OpenMeteoForecastApi by lazy {
        buildRetrofit("https://api.open-meteo.com/").create(OpenMeteoForecastApi::class.java)
    }

    val airQualityApi: OpenMeteoAirQualityApi by lazy {
        buildRetrofit("https://air-quality-api.open-meteo.com/").create(OpenMeteoAirQualityApi::class.java)
    }

    val geocodingApi: OpenMeteoGeocodingApi by lazy {
        buildRetrofit("https://geocoding-api.open-meteo.com/").create(OpenMeteoGeocodingApi::class.java)
    }

    val nominatimApi: NominatimApi by lazy {
        buildRetrofit("https://nominatim.openstreetmap.org/").create(NominatimApi::class.java)
    }

    val countriesNowApi: CountriesNowApi by lazy {
        buildRetrofit("https://countriesnow.space/").create(CountriesNowApi::class.java)
    }
}
