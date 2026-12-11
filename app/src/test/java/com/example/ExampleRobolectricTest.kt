package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.world.WorldDirectoryProvider
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherAtmosphere
import com.example.domain.model.WeatherInterpreter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches localized Ajwaa title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("أجواء", appName)
    }

    @Test
    fun `world directory includes all countries and curated governorates`() {
        val countries = WorldDirectoryProvider.allCountries
        assertTrue(countries.size >= 190)
        assertTrue(countries.any { it.isoCode == "IQ" })
        assertTrue(countries.any { it.isoCode == "SA" })
        assertTrue(countries.any { it.isoCode == "EG" })
        assertTrue(countries.any { it.isoCode == "US" })
        assertEquals(18, WorldDirectoryProvider.curatedGovernoratesFor("IQ").size)
        assertEquals(27, WorldDirectoryProvider.curatedGovernoratesFor("EG").size)
    }

    @Test
    fun `weather interpreter formats temperatures and atmospheres accurately`() {
        assertEquals("25°", WeatherInterpreter.formatTemperature(25.2, TemperatureUnit.CELSIUS))
        assertEquals("77°", WeatherInterpreter.formatTemperature(25.0, TemperatureUnit.FAHRENHEIT))
        assertEquals(
            WeatherAtmosphere.THUNDERSTORM,
            WeatherInterpreter.atmosphereFor(95, isDay = true)
        )
        assertEquals(
            WeatherAtmosphere.CLEAR_NIGHT,
            WeatherInterpreter.atmosphereFor(0, isDay = false)
        )
    }
}
