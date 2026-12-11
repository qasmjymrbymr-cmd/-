package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedLocationEntity
import com.example.data.local.UserSettings
import com.example.data.world.WorldDirectoryProvider
import com.example.domain.model.DailyForecastItem
import com.example.domain.model.GeoPlace
import com.example.domain.model.HourlyForecastItem
import com.example.domain.model.WeatherAtmosphere
import com.example.domain.model.WeatherInterpreter
import com.example.domain.model.WeatherSnapshot
import com.example.ui.LocationDetectionBanner
import com.example.ui.WeatherContentState
import com.example.ui.components.AirQualityBar
import com.example.ui.components.DynamicWeatherBackground
import com.example.ui.components.HourlyTemperatureCurve
import com.example.ui.components.SunriseSunsetArc
import com.example.ui.components.TemperatureRangeBar
import com.example.ui.components.WeatherConditionIcon
import com.example.ui.components.WindCompassDial
import com.example.ui.theme.AtmosphericPalette
import com.example.ui.theme.atmosphericPaletteFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WeatherDashboardScreen(
    weatherState: WeatherContentState,
    settings: UserSettings,
    savedLocations: List<SavedLocationEntity>,
    detectionBanner: LocationDetectionBanner,
    onOpenExplorer: () -> Unit,
    onOpenSettings: () -> Unit,
    onAutoDetectLocation: () -> Unit,
    onRefreshWeather: () -> Unit,
    onToggleSave: (GeoPlace, WeatherSnapshot?) -> Unit,
    onSelectSavedPlace: (GeoPlace) -> Unit,
    onOpenLocationSettings: () -> Unit,
    onDismissBanner: () -> Unit,
) {
    val atmosphere = when (weatherState) {
        is WeatherContentState.Ready -> WeatherInterpreter.atmosphereFor(
            weatherState.snapshot.weatherCode,
            weatherState.snapshot.isDay
        )
        else -> WeatherAtmosphere.CLEAR_DAY
    }
    val palette = atmosphericPaletteFor(atmosphere)

    Box(modifier = Modifier.fillMaxSize()) {
        DynamicWeatherBackground(atmosphere = atmosphere)

        when (weatherState) {
            WeatherContentState.NeedsLocationSetup -> {
                NeedsLocationSetupView(
                    palette = palette,
                    savedLocations = savedLocations,
                    settings = settings,
                    detectionBanner = detectionBanner,
                    onAutoDetect = onAutoDetectLocation,
                    onOpenExplorer = onOpenExplorer,
                    onOpenSettings = onOpenSettings,
                    onSelectSavedPlace = onSelectSavedPlace,
                    onOpenLocationSettings = onOpenLocationSettings,
                )
            }

            is WeatherContentState.Loading -> {
                LoadingWeatherView(
                    palette = palette,
                    placeName = weatherState.placeName,
                    onOpenExplorer = onOpenExplorer,
                )
            }

            is WeatherContentState.Error -> {
                ErrorWeatherView(
                    palette = palette,
                    message = weatherState.message,
                    onRetry = onRefreshWeather,
                    onOpenExplorer = onOpenExplorer,
                )
            }

            is WeatherContentState.Ready -> {
                val snapshot = weatherState.snapshot
                val isSaved = savedLocations.any { it.id == snapshot.location.id }
                WeatherReadyContent(
                    snapshot = snapshot,
                    isRefreshing = weatherState.isRefreshing,
                    noticeMessage = weatherState.noticeMessage,
                    detectionBanner = detectionBanner,
                    settings = settings,
                    palette = palette,
                    isSaved = isSaved,
                    onOpenExplorer = onOpenExplorer,
                    onOpenSettings = onOpenSettings,
                    onAutoDetect = onAutoDetectLocation,
                    onRefresh = onRefreshWeather,
                    onToggleSave = { onToggleSave(snapshot.location, snapshot) },
                    onOpenLocationSettings = onOpenLocationSettings,
                    onDismissBanner = onDismissBanner,
                )
            }
        }
    }
}

@Composable
private fun NeedsLocationSetupView(
    palette: AtmosphericPalette,
    savedLocations: List<SavedLocationEntity>,
    settings: UserSettings,
    detectionBanner: LocationDetectionBanner,
    onAutoDetect: () -> Unit,
    onOpenExplorer: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectSavedPlace: (GeoPlace) -> Unit,
    onOpenLocationSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "أجواء",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "الإعدادات",
                    tint = palette.textPrimary,
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.6f))

        GlassCard(palette = palette, modifier = Modifier.widthIn(max = 520.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WeatherConditionIcon(weatherCode = 2, isDay = true, size = 84.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "مرحباً بك في تطبيق أجواء",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "افحص منطقتك تلقائياً عبر نظام تحديد المواقع أو ابحث يدوياً عن أي دولة، محافظة، أو منطقة حول العالم.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )

                if (detectionBanner.errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color(0x33EF4444),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0x66FCA5A5)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = detectionBanner.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            )
                            if (detectionBanner.gpsDisabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onOpenLocationSettings,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("فتح إعدادات الموقع")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onAutoDetect,
                    enabled = !detectionBanner.isDetecting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color(0xFF0F172A),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auto_detect_button"),
                ) {
                    if (detectionBanner.isDetecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF0F172A),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("جاري فحص المنطقة…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فحص موقعي تلقائياً", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onOpenExplorer,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_explorer_button"),
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تصفح الدول والمحافظات والبحث", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (savedLocations.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "المناطق المحفوظة",
                style = MaterialTheme.typography.titleSmall,
                color = palette.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(savedLocations, key = { it.id }) { loc ->
                    GlassCard(
                        palette = palette,
                        modifier = Modifier.clickable { onSelectSavedPlace(loc.toGeoPlace()) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = WorldDirectoryProvider.countryCodeToFlag(loc.countryCode),
                                fontSize = 18.sp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = loc.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                            loc.cachedTempC?.let { temp ->
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = WeatherInterpreter.formatTemperature(temp, settings.temperatureUnit),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.accent,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun LoadingWeatherView(
    palette: AtmosphericPalette,
    placeName: String?,
    onOpenExplorer: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = palette.accent,
                strokeWidth = 3.dp,
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (placeName != null) "جاري تحميل طقس $placeName…" else "جاري تحضير حالة الطقس…",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedButton(
                onClick = onOpenExplorer,
                border = BorderStroke(1.dp, palette.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("البحث اليدوي عن منطقة")
            }
        }
    }
}

@Composable
private fun ErrorWeatherView(
    palette: AtmosphericPalette,
    message: String,
    onRetry: () -> Unit,
    onOpenExplorer: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(palette = palette, modifier = Modifier.widthIn(max = 480.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WeatherConditionIcon(weatherCode = 3, isDay = true, size = 64.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = Color(0xFF0F172A),
                        ),
                        modifier = Modifier.testTag("retry_weather_button"),
                    ) {
                        Text("إعادة المحاولة")
                    }
                    OutlinedButton(
                        onClick = onOpenExplorer,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                    ) {
                        Text("تغيير المنطقة")
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherReadyContent(
    snapshot: WeatherSnapshot,
    isRefreshing: Boolean,
    noticeMessage: String?,
    detectionBanner: LocationDetectionBanner,
    settings: UserSettings,
    palette: AtmosphericPalette,
    isSaved: Boolean,
    onOpenExplorer: () -> Unit,
    onOpenSettings: () -> Unit,
    onAutoDetect: () -> Unit,
    onRefresh: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onDismissBanner: () -> Unit,
) {
    var expandedDayIndex by remember(snapshot.location.id) { mutableStateOf<Int?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 860.dp)) {
                    TopLocationHeaderBar(
                        place = snapshot.location,
                        palette = palette,
                        isSaved = isSaved,
                        isDetecting = detectionBanner.isDetecting,
                        onOpenExplorer = onOpenExplorer,
                        onAutoDetect = onAutoDetect,
                        onRefresh = onRefresh,
                        onToggleSave = onToggleSave,
                        onOpenSettings = onOpenSettings,
                    )
                    if (isRefreshing) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .clip(CircleShape),
                            color = palette.accent,
                            trackColor = Color.White.copy(alpha = 0.15f),
                        )
                    }
                }
            }

            if (noticeMessage != null || detectionBanner.errorMessage != null) {
                item {
                    val text = detectionBanner.errorMessage ?: noticeMessage.orEmpty()
                    GlassCard(palette = palette, modifier = Modifier.widthIn(max = 860.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (detectionBanner.gpsDisabled) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تفعيل GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent,
                                    modifier = Modifier
                                        .clickable { onOpenLocationSettings() }
                                        .padding(6.dp),
                                )
                            } else if (detectionBanner.errorMessage != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "إغلاق",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent,
                                    modifier = Modifier
                                        .clickable { onDismissBanner() }
                                        .padding(6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Hero Weather Card
            item {
                HeroWeatherSection(
                    snapshot = snapshot,
                    settings = settings,
                    palette = palette,
                    modifier = Modifier.widthIn(max = 860.dp),
                )
            }

            // Smart Contextual Tip Banner
            item {
                GlassCard(palette = palette, modifier = Modifier.widthIn(max = 860.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = palette.pillFill,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = WeatherInterpreter.contextualTipAr(snapshot),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                        )
                    }
                }
            }

            // Hourly Forecast + Curve
            if (snapshot.hourly.isNotEmpty()) {
                item {
                    HourlyForecastCard(
                        hourly = snapshot.hourly,
                        settings = settings,
                        palette = palette,
                        modifier = Modifier.widthIn(max = 860.dp),
                    )
                }
            }

            // 10-Day Forecast
            if (snapshot.daily.isNotEmpty()) {
                item {
                    DailyForecastCard(
                        daily = snapshot.daily,
                        settings = settings,
                        palette = palette,
                        expandedIndex = expandedDayIndex,
                        onToggleExpand = { idx ->
                            expandedDayIndex = if (expandedDayIndex == idx) null else idx
                        },
                        modifier = Modifier.widthIn(max = 860.dp),
                    )
                }
            }

            // Air Quality Card
            snapshot.airQuality?.let { aq ->
                item {
                    AirQualityCard(
                        aqi = aq,
                        palette = palette,
                        modifier = Modifier.widthIn(max = 860.dp),
                    )
                }
            }

            // Detailed Atmospheric Grid
            item {
                AtmosphericMetricsGrid(
                    snapshot = snapshot,
                    settings = settings,
                    palette = palette,
                    isWide = isWide,
                    modifier = Modifier.widthIn(max = 860.dp),
                )
            }

            // Footer Timestamp
            item {
                val updatedStr = remember(snapshot.fetchedAtMillis) {
                    SimpleDateFormat("hh:mm a", Locale.forLanguageTag("ar"))
                        .format(Date(snapshot.fetchedAtMillis))
                }
                Text(
                    text = "آخر تحديث: $updatedStr • التوقيت المحلي: ${snapshot.timezone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun TopLocationHeaderBar(
    place: GeoPlace,
    palette: AtmosphericPalette,
    isSaved: Boolean,
    isDetecting: Boolean,
    onOpenExplorer: () -> Unit,
    onAutoDetect: () -> Unit,
    onRefresh: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            color = palette.cardFill,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(24.dp))
                .clickable { onOpenExplorer() }
                .testTag("location_selector_pill"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (place.isCurrentLocation) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "الموقع الحالي",
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                } else if (place.countryCode.isNotBlank()) {
                    Text(
                        text = WorldDirectoryProvider.countryCodeToFlag(place.countryCode),
                        fontSize = 18.sp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (place.subtitle.isNotBlank()) {
                        Text(
                            text = place.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "تغيير المنطقة",
                    tint = palette.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onAutoDetect,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("gps_refresh_button"),
        ) {
            if (isDetecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = palette.accent,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "فحص موقعي تلقائياً",
                    tint = palette.textPrimary,
                )
            }
        }

        IconButton(
            onClick = onToggleSave,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("bookmark_location_button"),
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = if (isSaved) "إزالة من المحفوظات" else "حفظ المنطقة",
                tint = if (isSaved) palette.accent else palette.textPrimary,
            )
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("weather_refresh_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "تحديث الطقس",
                tint = palette.textPrimary,
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("settings_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "الإعدادات",
                tint = palette.textPrimary,
            )
        }
    }
}

@Composable
private fun HeroWeatherSection(
    snapshot: WeatherSnapshot,
    settings: UserSettings,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            WeatherConditionIcon(
                weatherCode = snapshot.weatherCode,
                isDay = snapshot.isDay,
                size = 92.dp,
            )
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = WeatherInterpreter.formatTemperature(snapshot.temperatureC, settings.temperatureUnit),
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = WeatherInterpreter.conditionNameAr(snapshot.weatherCode, snapshot.isDay),
            style = MaterialTheme.typography.headlineSmall,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = palette.pillFill,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.cardBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "العظمى ${WeatherInterpreter.formatTemperature(snapshot.highTempC, settings.temperatureUnit)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                )
                Text("•", color = palette.textSecondary)
                Text(
                    text = "الصغرى ${WeatherInterpreter.formatTemperature(snapshot.lowTempC, settings.temperatureUnit)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                )
                Text("•", color = palette.textSecondary)
                Text(
                    text = "المحسوسة ${WeatherInterpreter.formatTemperature(snapshot.apparentTemperatureC, settings.temperatureUnit)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun HourlyForecastCard(
    hourly: List<HourlyForecastItem>,
    settings: UserSettings,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    GlassCard(palette = palette, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader(title = "توقعات الساعات القادمة (24 ساعة)", palette = palette)
            Spacer(modifier = Modifier.height(12.dp))
            HourlyTemperatureCurve(
                hourly = hourly,
                unit = settings.temperatureUnit,
                accentColor = palette.accent,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(hourly) { hour ->
                    Surface(
                        color = Color.White.copy(alpha = if (hour.hourLabel == "الآن") 0.18f else 0.08f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (hour.hourLabel == "الآن") palette.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f)
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = hour.hourLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hour.hourLabel == "الآن") palette.accent else palette.textSecondary,
                                maxLines = 1,
                            )
                            WeatherConditionIcon(
                                weatherCode = hour.weatherCode,
                                isDay = hour.isDay,
                                size = 30.dp,
                            )
                            if (hour.precipitationProbability > 5) {
                                Text(
                                    text = "${hour.precipitationProbability}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7DD3FC),
                                )
                            } else {
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                            Text(
                                text = WeatherInterpreter.formatTemperature(hour.temperatureC, settings.temperatureUnit),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastCard(
    daily: List<DailyForecastItem>,
    settings: UserSettings,
    palette: AtmosphericPalette,
    expandedIndex: Int?,
    onToggleExpand: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val weekMin = remember(daily) { daily.minOfOrNull { it.tempMinC } ?: 0.0 }
    val weekMax = remember(daily) { daily.maxOfOrNull { it.tempMaxC } ?: 40.0 }

    GlassCard(palette = palette, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader(title = "التوقعات لـ ${daily.size} أيام", palette = palette)
            Spacer(modifier = Modifier.height(10.dp))

            daily.forEachIndexed { idx, day ->
                val isExpanded = expandedIndex == idx
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleExpand(idx) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.width(84.dp)) {
                            Text(
                                text = day.dayLabelAr,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = day.dateShortAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                        }

                        Row(
                            modifier = Modifier.width(68.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            WeatherConditionIcon(
                                weatherCode = day.weatherCode,
                                isDay = true,
                                size = 28.dp,
                            )
                            if (day.precipitationProbabilityMax >= 15) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${day.precipitationProbabilityMax}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7DD3FC),
                                )
                            }
                        }

                        Text(
                            text = WeatherInterpreter.formatTemperature(day.tempMinC, settings.temperatureUnit),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.width(38.dp),
                            textAlign = TextAlign.End,
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        TemperatureRangeBar(
                            dayMinC = day.tempMinC,
                            dayMaxC = day.tempMaxC,
                            weekMinC = weekMin,
                            weekMaxC = weekMax,
                            modifier = Modifier.weight(1f),
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = WeatherInterpreter.formatTemperature(day.tempMaxC, settings.temperatureUnit),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            modifier = Modifier.width(38.dp),
                            textAlign = TextAlign.Start,
                        )

                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = WeatherInterpreter.conditionNameAr(day.weatherCode, true),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accent,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "الرياح: ${WeatherInterpreter.formatWind(day.windSpeedMaxKmh, settings.windUnit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = "UV الأقصى: ${day.uvIndexMax.roundToInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = "الهطول: ${((day.precipitationSumMm * 10).roundToInt() / 10.0)} مم",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary,
                                )
                            }
                            if (day.sunriseIso.isNotBlank() && day.sunsetIso.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "الشروق: ${formatSunTime(day.sunriseIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                    )
                                    Text(
                                        text = "الغروب: ${formatSunTime(day.sunsetIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
                if (idx < daily.lastIndex) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                }
            }
        }
    }
}

@Composable
private fun AirQualityCard(
    aqi: com.example.domain.model.AirQualitySnapshot,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    GlassCard(palette = palette, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionHeader(title = "مؤشر جودة الهواء", palette = palette)
                Surface(
                    color = palette.pillFill,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "${aqi.europeanAqi} • ${aqi.labelAr}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            AirQualityBar(europeanAqi = aqi.europeanAqi)

            Text(
                text = aqi.adviceAr,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PollutantChip("PM2.5", "${aqi.pm25.roundToInt()} µg", palette, Modifier.weight(1f))
                PollutantChip("PM10", "${aqi.pm10.roundToInt()} µg", palette, Modifier.weight(1f))
                PollutantChip("O₃", "${aqi.ozone.roundToInt()} µg", palette, Modifier.weight(1f))
                PollutantChip("NO₂", "${aqi.nitrogenDioxide.roundToInt()} µg", palette, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PollutantChip(
    label: String,
    value: String,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            Text(value, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
        }
    }
}

@Composable
private fun AtmosphericMetricsGrid(
    snapshot: WeatherSnapshot,
    settings: UserSettings,
    palette: AtmosphericPalette,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Row 1: Wind Compass + Sunrise/Sunset Arc
        if (isWide) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WindCard(snapshot, settings, palette, Modifier.weight(1f))
                SunCycleCard(snapshot, palette, Modifier.weight(1f))
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WindCard(snapshot, settings, palette, Modifier.weight(1f))
                SunCycleCard(snapshot, palette, Modifier.weight(1f))
            }
        }

        // Row 2: UV Index + Humidity
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile(
                icon = Icons.Rounded.WbSunny,
                title = "الأشعة فوق البنفسجية",
                value = "${snapshot.uvIndexNow.roundToInt()}",
                subtitle = WeatherInterpreter.uvLabelAr(snapshot.uvIndexNow),
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                icon = Icons.Rounded.WaterDrop,
                title = "الرطوبة النسبية",
                value = "${snapshot.humidityPercent}%",
                subtitle = "نقطة راحة مثالية: 40% - 60%",
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }

        // Row 3: Pressure + Visibility
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile(
                icon = Icons.Rounded.Compress,
                title = "الضغط الجوي",
                value = WeatherInterpreter.formatPressure(snapshot.pressureHpa, settings.pressureUnit),
                subtitle = if (snapshot.pressureHpa >= 1013) "ضغط مرتفع ومستقر" else "ضغط منخفض نسبياً",
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            val visKm = ((snapshot.visibilityMeters / 1000.0) * 10).roundToInt() / 10.0
            MetricTile(
                icon = Icons.Rounded.Visibility,
                title = "مدى الرؤية",
                value = "$visKm كم",
                subtitle = if (visKm >= 10.0) "رؤية واضحة تماماً" else "رؤية محدودة نسبياً",
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }

        // Row 4: Cloud Cover + Precipitation
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile(
                icon = Icons.Rounded.Cloud,
                title = "الغطاء السحابي",
                value = "${snapshot.cloudCoverPercent}%",
                subtitle = if (snapshot.cloudCoverPercent < 25) "سماء صافية" else if (snapshot.cloudCoverPercent < 70) "سحب متفرقة" else "غيوم كثيفة",
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                icon = Icons.Rounded.Thermostat,
                title = "الحرارة المحسوسة",
                value = WeatherInterpreter.formatTemperature(snapshot.apparentTemperatureC, settings.temperatureUnit),
                subtitle = "الهطول الحالي: ${snapshot.precipitationMm} مم",
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WindCard(
    snapshot: WeatherSnapshot,
    settings: UserSettings,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    GlassCard(palette = palette, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Air, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("الرياح", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = WeatherInterpreter.formatWind(snapshot.windSpeedKmh, settings.windUnit),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = WeatherInterpreter.windDirectionAr(snapshot.windDirectionDeg),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accent,
                    )
                    Text(
                        text = "هبات: ${WeatherInterpreter.formatWind(snapshot.windGustsKmh, settings.windUnit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                }
                WindCompassDial(
                    degrees = snapshot.windDirectionDeg,
                    accentColor = palette.accent,
                )
            }
        }
    }
}

@Composable
private fun SunCycleCard(
    snapshot: WeatherSnapshot,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    val progress = remember(snapshot.sunriseIso, snapshot.sunsetIso, snapshot.isDay) {
        computeSolarProgress(snapshot.sunriseIso, snapshot.sunsetIso, snapshot.isDay)
    }

    GlassCard(palette = palette, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Explore, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("الشروق والغروب", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            }
            SunriseSunsetArc(progress = progress, accentColor = palette.accent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("الشروق", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Text(formatSunTime(snapshot.sunriseIso), style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("الغروب", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Text(formatSunTime(snapshot.sunsetIso), style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
) {
    GlassCard(palette = palette, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GlassCard(
    palette: AtmosphericPalette,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        color = palette.cardFill,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        content = content,
    )
}

@Composable
private fun SectionHeader(
    title: String,
    palette: AtmosphericPalette,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = palette.textPrimary,
    )
}

private fun formatSunTime(iso: String): String {
    if (iso.isBlank()) return "--:--"
    val timePart = iso.substringAfter("T", "")
    val parts = timePart.split(":")
    if (parts.size < 2) return iso
    val h24 = parts[0].toIntOrNull() ?: return timePart
    val m = parts[1]
    return when {
        h24 == 0 -> "12:$m ص"
        h24 < 12 -> "$h24:$m ص"
        h24 == 12 -> "12:$m م"
        else -> "${h24 - 12}:$m م"
    }
}

private fun computeSolarProgress(sunriseIso: String, sunsetIso: String, isDay: Boolean): Float {
    if (!isDay) return 1f
    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
    val rise = runCatching { fmt.parse(sunriseIso)?.time }.getOrNull() ?: return 0.5f
    val set = runCatching { fmt.parse(sunsetIso)?.time }.getOrNull() ?: return 0.5f
    if (set <= rise) return 0.5f
    val now = System.currentTimeMillis()
    return ((now - rise).toFloat() / (set - rise).toFloat()).coerceIn(0.05f, 0.95f)
}
