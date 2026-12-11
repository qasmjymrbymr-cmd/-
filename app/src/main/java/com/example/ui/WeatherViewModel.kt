package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SavedLocationEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.location.LocationDetectionResult
import com.example.data.location.LocationDetector
import com.example.data.repository.WeatherRepository
import com.example.data.world.WorldDirectoryProvider
import com.example.domain.model.CountryItem
import com.example.domain.model.GeoPlace
import com.example.domain.model.GovernorateItem
import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherSnapshot
import com.example.domain.model.WindUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface WeatherContentState {
    data object NeedsLocationSetup : WeatherContentState
    data class Loading(val placeName: String? = null) : WeatherContentState
    data class Ready(
        val snapshot: WeatherSnapshot,
        val isRefreshing: Boolean = false,
        val noticeMessage: String? = null,
    ) : WeatherContentState
    data class Error(
        val message: String,
        val place: GeoPlace? = null,
    ) : WeatherContentState
}

enum class ExplorerStep {
    COUNTRIES,
    GOVERNORATES,
    REGIONS,
}

data class LocationDetectionBanner(
    val isDetecting: Boolean = false,
    val permissionNeeded: Boolean = false,
    val gpsDisabled: Boolean = false,
    val errorMessage: String? = null,
)

data class ExplorerUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<GeoPlace> = emptyList(),
    val searchError: String? = null,
    val step: ExplorerStep = ExplorerStep.COUNTRIES,
    val countryFilter: String = "",
    val countries: List<CountryItem> = WorldDirectoryProvider.allCountries,
    val selectedCountry: CountryItem? = null,
    val governorateFilter: String = "",
    val governorates: List<GovernorateItem> = emptyList(),
    val isLoadingGovernorates: Boolean = false,
    val selectedGovernorate: GovernorateItem? = null,
    val regions: List<GeoPlace> = emptyList(),
    val isLoadingRegions: Boolean = false,
    val regionsError: String? = null,
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = WeatherRepository(application, database.weatherDao())
    private val prefsRepo = UserPreferencesRepository(application)
    private val locationDetector = LocationDetector(application)

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings(),
    )

    val savedLocations: StateFlow<List<SavedLocationEntity>> = repository.savedLocations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _weatherState = MutableStateFlow<WeatherContentState>(WeatherContentState.Loading())
    val weatherState: StateFlow<WeatherContentState> = _weatherState.asStateFlow()

    private val _detectionBanner = MutableStateFlow(LocationDetectionBanner())
    val detectionBanner: StateFlow<LocationDetectionBanner> = _detectionBanner.asStateFlow()

    private val _explorerState = MutableStateFlow(ExplorerUiState())
    val explorerState: StateFlow<ExplorerUiState> = _explorerState.asStateFlow()

    private val _shouldPromptPermissionOnStart = MutableStateFlow(false)
    val shouldPromptPermissionOnStart: StateFlow<Boolean> = _shouldPromptPermissionOnStart.asStateFlow()

    private var activePlace: GeoPlace? = null
    private var searchJob: Job? = null

    init {
        bootstrapInitialLocation()
    }

    private fun bootstrapInitialLocation() {
        viewModelScope.launch {
            val currentSettings = prefsRepo.settingsFlow.first()
            val savedList = repository.savedLocations.first()

            val initialPlace = currentSettings.activeLocationId?.let { id ->
                savedList.firstOrNull { it.id == id }?.toGeoPlace()
            } ?: savedList.firstOrNull()?.toGeoPlace()

            if (initialPlace != null) {
                loadWeatherForPlace(initialPlace, saveToHistory = false)
                if (currentSettings.autoDetectOnLaunch && locationDetector.hasLocationPermission()) {
                    // Refresh current location quietly if it is active
                    if (initialPlace.isCurrentLocation) {
                        detectCurrentLocation(silent = true)
                    }
                }
            } else if (currentSettings.autoDetectOnLaunch) {
                if (locationDetector.hasLocationPermission()) {
                    detectCurrentLocation(silent = false)
                } else {
                    _weatherState.value = WeatherContentState.NeedsLocationSetup
                    _shouldPromptPermissionOnStart.value = true
                }
            } else {
                _weatherState.value = WeatherContentState.NeedsLocationSetup
            }
        }
    }

    fun consumeInitialPermissionPrompt() {
        _shouldPromptPermissionOnStart.value = false
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            _detectionBanner.update { it.copy(permissionNeeded = false, errorMessage = null) }
            detectCurrentLocation(silent = false)
        } else {
            _detectionBanner.update {
                it.copy(
                    isDetecting = false,
                    permissionNeeded = true,
                    errorMessage = "تم رفض إذن الموقع. يمكنك تفعيله أو البحث عن منطقتك يدوياً."
                )
            }
            if (activePlace == null && _weatherState.value is WeatherContentState.Loading) {
                _weatherState.value = WeatherContentState.NeedsLocationSetup
            }
        }
    }

    fun detectCurrentLocation(silent: Boolean = false) {
        viewModelScope.launch {
            if (!locationDetector.hasLocationPermission()) {
                _detectionBanner.update {
                    it.copy(
                        isDetecting = false,
                        permissionNeeded = true,
                        gpsDisabled = false,
                        errorMessage = null,
                    )
                }
                if (!silent && activePlace == null) {
                    _weatherState.value = WeatherContentState.NeedsLocationSetup
                }
                return@launch
            }

            _detectionBanner.update {
                it.copy(
                    isDetecting = true,
                    permissionNeeded = false,
                    gpsDisabled = false,
                    errorMessage = null,
                )
            }
            if (!silent && activePlace == null) {
                _weatherState.value = WeatherContentState.Loading("جاري فحص موقعك الجغرافي…")
            }

            when (val result = locationDetector.detectCurrentCoordinates()) {
                is LocationDetectionResult.Success -> {
                    val resolvedPlace = repository.reverseGeocodeCurrentLocation(
                        result.latitude,
                        result.longitude
                    )
                    _detectionBanner.update { it.copy(isDetecting = false, errorMessage = null) }
                    loadWeatherForPlace(resolvedPlace, saveToHistory = true)
                }
                LocationDetectionResult.PermissionRequired -> {
                    _detectionBanner.update {
                        it.copy(isDetecting = false, permissionNeeded = true)
                    }
                    if (!silent && activePlace == null) {
                        _weatherState.value = WeatherContentState.NeedsLocationSetup
                    }
                }
                LocationDetectionResult.LocationServicesDisabled -> {
                    _detectionBanner.update {
                        it.copy(
                            isDetecting = false,
                            gpsDisabled = true,
                            errorMessage = "خدمة الموقع (GPS) متوقفة على الجهاز. فعّلها أو اختر منطقتك يدوياً."
                        )
                    }
                    if (!silent && activePlace == null) {
                        _weatherState.value = WeatherContentState.NeedsLocationSetup
                    }
                }
                is LocationDetectionResult.Unavailable -> {
                    _detectionBanner.update {
                        it.copy(isDetecting = false, errorMessage = result.messageAr)
                    }
                    if (!silent && activePlace == null) {
                        _weatherState.value = WeatherContentState.NeedsLocationSetup
                    }
                }
            }
        }
    }

    fun refreshCurrentWeather() {
        val place = activePlace ?: return
        loadWeatherForPlace(place, saveToHistory = false, forceLoadingState = false)
    }

    fun selectPlace(place: GeoPlace) {
        loadWeatherForPlace(place, saveToHistory = true)
    }

    private fun loadWeatherForPlace(
        place: GeoPlace,
        saveToHistory: Boolean,
        forceLoadingState: Boolean = true,
    ) {
        activePlace = place
        viewModelScope.launch {
            prefsRepo.setActiveLocationId(place.id)

            val cached = repository.getCachedWeather(place)
            if (cached != null) {
                _weatherState.value = WeatherContentState.Ready(
                    snapshot = cached,
                    isRefreshing = true,
                )
            } else if (forceLoadingState) {
                _weatherState.value = WeatherContentState.Loading(place.name)
            } else {
                val current = _weatherState.value
                if (current is WeatherContentState.Ready) {
                    _weatherState.value = current.copy(isRefreshing = true, noticeMessage = null)
                }
            }

            if (saveToHistory) {
                repository.saveLocation(place, cached)
            }

            repository.fetchFreshWeather(place)
                .onSuccess { fresh ->
                    _weatherState.value = WeatherContentState.Ready(
                        snapshot = fresh,
                        isRefreshing = false,
                        noticeMessage = null,
                    )
                }
                .onFailure { err ->
                    val fallback = cached ?: (_weatherState.value as? WeatherContentState.Ready)?.snapshot
                    if (fallback != null) {
                        _weatherState.value = WeatherContentState.Ready(
                            snapshot = fallback,
                            isRefreshing = false,
                            noticeMessage = "تعذر التحديث المباشر — يتم عرض آخر بيانات محفوظة",
                        )
                    } else {
                        _weatherState.value = WeatherContentState.Error(
                            message = "تعذر تحميل بيانات الطقس (${err.localizedMessage ?: "خطأ في الاتصال"}).",
                            place = place,
                        )
                    }
                }
        }
    }

    fun toggleSaveLocation(place: GeoPlace, snapshot: WeatherSnapshot?) {
        viewModelScope.launch {
            val exists = repository.getSavedLocationById(place.id) != null
            if (exists) {
                repository.removeSavedLocation(place.id)
            } else {
                repository.saveLocation(place, snapshot)
            }
        }
    }

    fun deleteSavedLocation(id: String) {
        viewModelScope.launch {
            repository.removeSavedLocation(id)
        }
    }

    fun dismissDetectionError() {
        _detectionBanner.update { it.copy(errorMessage = null, gpsDisabled = false) }
    }

    // --- Explorer & Search ---

    fun updateSearchQuery(query: String) {
        _explorerState.update {
            it.copy(
                searchQuery = query,
                searchError = null,
                isSearching = query.trim().length >= 2,
            )
        }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _explorerState.update {
                it.copy(searchResults = emptyList(), isSearching = false, searchError = null)
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350)
            val countryCode = _explorerState.value.selectedCountry?.isoCode
            runCatching {
                repository.searchLocationsGlobal(trimmed, countryCodeFilter = countryCode)
            }.onSuccess { results ->
                _explorerState.update {
                    it.copy(
                        isSearching = false,
                        searchResults = results,
                        searchError = if (results.isEmpty()) "لم يتم العثور على نتائج مطابقة لـ \"$trimmed\"" else null,
                    )
                }
            }.onFailure {
                _explorerState.update {
                    it.copy(
                        isSearching = false,
                        searchError = "تعذر إتمام البحث، تحقق من اتصال الإنترنت.",
                    )
                }
            }
        }
    }

    fun updateCountryFilter(filter: String) {
        val clean = filter.trim().lowercase()
        val filtered = if (clean.isEmpty()) {
            WorldDirectoryProvider.allCountries
        } else {
            WorldDirectoryProvider.allCountries.filter {
                it.arabicName.lowercase().contains(clean) ||
                    it.englishName.lowercase().contains(clean) ||
                    it.isoCode.lowercase().contains(clean)
            }
        }
        _explorerState.update {
            it.copy(countryFilter = filter, countries = filtered)
        }
    }

    fun updateGovernorateFilter(filter: String) {
        _explorerState.update { it.copy(governorateFilter = filter) }
    }

    fun selectCountry(country: CountryItem) {
        _explorerState.update {
            it.copy(
                selectedCountry = country,
                step = ExplorerStep.GOVERNORATES,
                governorateFilter = "",
                governorates = emptyList(),
                isLoadingGovernorates = true,
                selectedGovernorate = null,
                regions = emptyList(),
            )
        }
        viewModelScope.launch {
            val govs = repository.loadGovernoratesForCountry(country)
            _explorerState.update {
                it.copy(
                    governorates = govs,
                    isLoadingGovernorates = false,
                )
            }
        }
    }

    fun selectGovernorate(governorate: GovernorateItem) {
        val country = _explorerState.value.selectedCountry ?: return
        _explorerState.update {
            it.copy(
                selectedGovernorate = governorate,
                step = ExplorerStep.REGIONS,
                regions = emptyList(),
                isLoadingRegions = true,
                regionsError = null,
            )
        }
        viewModelScope.launch {
            runCatching {
                repository.loadRegionsInGovernorate(country, governorate)
            }.onSuccess { regions ->
                _explorerState.update {
                    it.copy(
                        regions = regions,
                        isLoadingRegions = false,
                        regionsError = if (regions.isEmpty()) "لم يتم العثور على مناطق إضافية. استخدم البحث اليدوي أعلاه." else null,
                    )
                }
            }.onFailure {
                _explorerState.update {
                    it.copy(
                        isLoadingRegions = false,
                        regionsError = "تعذر جلب مناطق المحافظة، تحقق من الاتصال.",
                    )
                }
            }
        }
    }

    fun navigateExplorerBack(): Boolean {
        val state = _explorerState.value
        return when (state.step) {
            ExplorerStep.REGIONS -> {
                _explorerState.update {
                    it.copy(
                        step = ExplorerStep.GOVERNORATES,
                        selectedGovernorate = null,
                        regions = emptyList(),
                        regionsError = null,
                    )
                }
                true
            }
            ExplorerStep.GOVERNORATES -> {
                _explorerState.update {
                    it.copy(
                        step = ExplorerStep.COUNTRIES,
                        selectedCountry = null,
                        governorates = emptyList(),
                        governorateFilter = "",
                    )
                }
                true
            }
            ExplorerStep.COUNTRIES -> false
        }
    }

    fun resetExplorerToCountries() {
        _explorerState.update {
            it.copy(
                step = ExplorerStep.COUNTRIES,
                selectedCountry = null,
                selectedGovernorate = null,
                governorates = emptyList(),
                regions = emptyList(),
                governorateFilter = "",
            )
        }
    }

    // --- Settings ---

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { prefsRepo.setTemperatureUnit(unit) }
    }

    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch { prefsRepo.setWindUnit(unit) }
    }

    fun setPressureUnit(unit: PressureUnit) {
        viewModelScope.launch { prefsRepo.setPressureUnit(unit) }
    }

    fun setAutoDetectOnLaunch(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoDetectOnLaunch(enabled) }
    }

    fun clearWeatherCache() {
        viewModelScope.launch { repository.clearCache() }
    }
}
