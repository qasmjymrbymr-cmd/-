package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WindUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajwaa_settings")

data class UserSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windUnit: WindUnit = WindUnit.KMH,
    val pressureUnit: PressureUnit = PressureUnit.HPA,
    val autoDetectOnLaunch: Boolean = true,
    val activeLocationId: String? = null,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val PRESSURE_UNIT = stringPreferencesKey("pressure_unit")
        val AUTO_DETECT = booleanPreferencesKey("auto_detect_on_launch")
        val ACTIVE_LOCATION_ID = stringPreferencesKey("active_location_id")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            temperatureUnit = prefs[Keys.TEMP_UNIT]?.let {
                runCatching { TemperatureUnit.valueOf(it) }.getOrNull()
            } ?: TemperatureUnit.CELSIUS,
            windUnit = prefs[Keys.WIND_UNIT]?.let {
                runCatching { WindUnit.valueOf(it) }.getOrNull()
            } ?: WindUnit.KMH,
            pressureUnit = prefs[Keys.PRESSURE_UNIT]?.let {
                runCatching { PressureUnit.valueOf(it) }.getOrNull()
            } ?: PressureUnit.HPA,
            autoDetectOnLaunch = prefs[Keys.AUTO_DETECT] ?: true,
            activeLocationId = prefs[Keys.ACTIVE_LOCATION_ID],
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setWindUnit(unit: WindUnit) {
        context.dataStore.edit { it[Keys.WIND_UNIT] = unit.name }
    }

    suspend fun setPressureUnit(unit: PressureUnit) {
        context.dataStore.edit { it[Keys.PRESSURE_UNIT] = unit.name }
    }

    suspend fun setAutoDetectOnLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_DETECT] = enabled }
    }

    suspend fun setActiveLocationId(id: String) {
        context.dataStore.edit { it[Keys.ACTIVE_LOCATION_ID] = id }
    }
}
