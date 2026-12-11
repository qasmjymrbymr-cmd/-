package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedLocationEntity
import com.example.data.local.UserSettings
import com.example.data.world.WorldDirectoryProvider
import com.example.domain.model.CountryItem
import com.example.domain.model.GeoPlace
import com.example.domain.model.GovernorateItem
import com.example.domain.model.WeatherInterpreter
import com.example.ui.ExplorerStep
import com.example.ui.ExplorerUiState
import com.example.ui.LocationDetectionBanner
import com.example.ui.components.WeatherConditionIcon

@Composable
fun LocationsExplorerScreen(
    explorerState: ExplorerUiState,
    savedLocations: List<SavedLocationEntity>,
    settings: UserSettings,
    detectionBanner: LocationDetectionBanner,
    onBack: () -> Unit,
    onAutoDetectLocation: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCountryFilterChange: (String) -> Unit,
    onGovernorateFilterChange: (String) -> Unit,
    onSelectCountry: (CountryItem) -> Unit,
    onSelectGovernorate: (GovernorateItem) -> Unit,
    onSelectPlace: (GeoPlace) -> Unit,
    onDeleteSavedLocation: (String) -> Unit,
    onExplorerBack: () -> Boolean,
    onResetToCountries: () -> Unit,
    onOpenLocationSettings: () -> Unit,
) {
    BackHandler(enabled = explorerState.step != ExplorerStep.COUNTRIES) {
        onExplorerBack()
    }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF091B33), Color(0xFF0F2B4D), Color(0xFF173D66))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (!onExplorerBack()) onBack()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("explorer_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المناطق والبحث العالمي",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "فحص تلقائي أو تصفح جميع دول ومحافظات ومناطق العالم",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFBDD8F5),
                    )
                }
            }

            // Global Search Field
            OutlinedTextField(
                value = explorerState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = if (explorerState.selectedCountry != null) {
                            "ابحث داخل ${explorerState.selectedCountry.arabicName} أو أي منطقة…"
                        } else {
                            "ابحث عن مدينة، محافظة، قرية أو دولة…"
                        },
                        color = Color(0xFFA5C4E3),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF7DD3FC))
                },
                trailingIcon = {
                    if (explorerState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث", tint = Color.White)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0x2AFFFFFF),
                    unfocusedContainerColor = Color(0x1DFFFFFF),
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color(0x38FFFFFF),
                    cursorColor = Color(0xFF38BDF8),
                ),
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("global_search_input"),
            )

            val filteredGovs = remember(explorerState.governorates, explorerState.governorateFilter) {
                val q = explorerState.governorateFilter.trim().lowercase()
                val base = explorerState.governorates.distinctBy { "${it.countryCode}_${it.queryName}_${it.arabicName}" }
                if (q.isEmpty()) base
                else base.filter {
                    it.arabicName.lowercase().contains(q) ||
                        it.queryName.lowercase().contains(q)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Auto-detect GPS card
                item {
                    AutoDetectGpsCard(
                        detectionBanner = detectionBanner,
                        onAutoDetect = onAutoDetectLocation,
                        onOpenLocationSettings = onOpenLocationSettings,
                    )
                }

                // Live Global Search Results (when user types >= 2 chars)
                if (explorerState.searchQuery.trim().length >= 2) {
                    item {
                        Text(
                            text = "نتائج البحث المباشر",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    if (explorerState.isSearching) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color(0xFF38BDF8),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("جاري البحث في جميع المناطق…", color = Color(0xFFD0E4FA))
                            }
                        }
                    } else if (explorerState.searchError != null) {
                        item {
                            Surface(
                                color = Color(0x1FFFFFFF),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = explorerState.searchError,
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(explorerState.searchResults, key = { it.id }) { place ->
                            PlaceResultRow(
                                place = place,
                                onClick = { onSelectPlace(place) },
                            )
                        }
                    }
                } else {
                    // Saved Locations Section
                    if (savedLocations.isNotEmpty()) {
                        item {
                            Text(
                                text = "المناطق المحفوظة (${savedLocations.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(savedLocations, key = { it.id }) { saved ->
                                    SavedLocationCard(
                                        entity = saved,
                                        settings = settings,
                                        onClick = { onSelectPlace(saved.toGeoPlace()) },
                                        onDelete = { onDeleteSavedLocation(saved.id) },
                                    )
                                }
                            }
                        }
                    }

                    // Hierarchical World Directory Header + Breadcrumbs
                    item {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "دليل الدول والمحافظات والمناطق",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            BreadcrumbBar(
                                explorerState = explorerState,
                                onResetToCountries = onResetToCountries,
                                onBackToGovernorates = { onExplorerBack() },
                            )
                        }
                    }

                    // Directory Step Content
                    when (explorerState.step) {
                        ExplorerStep.COUNTRIES -> {
                            item {
                                OutlinedTextField(
                                    value = explorerState.countryFilter,
                                    onValueChange = onCountryFilterChange,
                                    placeholder = {
                                        Text("تصفية الدول (عربي / English)…", color = Color(0xFFA5C4E3))
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF7DD3FC))
                                    },
                                    trailingIcon = {
                                        if (explorerState.countryFilter.isNotEmpty()) {
                                            IconButton(onClick = { onCountryFilterChange("") }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = Color.White)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color(0x18FFFFFF),
                                        unfocusedContainerColor = Color(0x12FFFFFF),
                                        focusedBorderColor = Color(0xFF38BDF8),
                                        unfocusedBorderColor = Color(0x2EFFFFFF),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("country_filter_input"),
                                )
                            }

                            val arabCountries = explorerState.countries.filter { it.isArabWorld }
                            val otherCountries = explorerState.countries.filter { !it.isArabWorld }

                            if (arabCountries.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "الدول العربية (${arabCountries.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFFDE047),
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                                items(arabCountries, key = { "ar_${it.isoCode}" }) { country ->
                                    CountryRow(
                                        country = country,
                                        onClick = { onSelectCountry(country) },
                                    )
                                }
                            }

                            if (otherCountries.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "دول العالم (${otherCountries.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF7DD3FC),
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                                items(otherCountries, key = { "gl_${it.isoCode}" }) { country ->
                                    CountryRow(
                                        country = country,
                                        onClick = { onSelectCountry(country) },
                                    )
                                }
                            }
                        }

                        ExplorerStep.GOVERNORATES -> {
                            item {
                                OutlinedTextField(
                                    value = explorerState.governorateFilter,
                                    onValueChange = onGovernorateFilterChange,
                                    placeholder = {
                                        Text("تصفية المحافظات والولايات…", color = Color(0xFFA5C4E3))
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF7DD3FC))
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color(0x18FFFFFF),
                                        unfocusedContainerColor = Color(0x12FFFFFF),
                                        focusedBorderColor = Color(0xFF38BDF8),
                                        unfocusedBorderColor = Color(0x2EFFFFFF),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("governorate_filter_input"),
                                )
                            }

                            if (explorerState.isLoadingGovernorates) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 28.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFF38BDF8))
                                    }
                                }
                            } else {
                                items(
                                    items = filteredGovs,
                                    key = { "${it.countryCode}_${it.queryName}_${it.arabicName}" },
                                ) { gov ->
                                    GovernorateRow(
                                        governorate = gov,
                                        country = explorerState.selectedCountry,
                                        onClick = { onSelectGovernorate(gov) },
                                    )
                                }
                            }
                        }

                        ExplorerStep.REGIONS -> {
                            if (explorerState.isLoadingRegions) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFF38BDF8))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "جاري جلب المناطق والمدن…",
                                            color = Color(0xFFD0E4FA),
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            } else if (explorerState.regionsError != null) {
                                item {
                                    Surface(
                                        color = Color(0x1FFFFFFF),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = explorerState.regionsError,
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    }
                                }
                            } else {
                                items(explorerState.regions, key = { it.id }) { region ->
                                    PlaceResultRow(
                                        place = region,
                                        onClick = { onSelectPlace(region) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoDetectGpsCard(
    detectionBanner: LocationDetectionBanner,
    onAutoDetect: () -> Unit,
    onOpenLocationSettings: () -> Unit,
) {
    Surface(
        color = Color(0x2B38BDF8),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0x557DD3FC)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !detectionBanner.isDetecting) { onAutoDetect() }
            .testTag("explorer_auto_detect_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFF38BDF8),
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (detectionBanner.isDetecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF071324),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = Color(0xFF071324),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (detectionBanner.isDetecting) "جاري فحص منطقتك الحالية…" else "فحص منطقتي تلقائياً (GPS)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "تحديد المحافظة والمنطقة والدولة تلقائياً وعرض طقسها المباشر",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD0EBFF),
                    )
                }
            }
            if (detectionBanner.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = detectionBanner.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFCA5A5),
                )
                if (detectionBanner.gpsDisabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "افتح إعدادات الموقع في الجهاز",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE047),
                        modifier = Modifier
                            .clickable { onOpenLocationSettings() }
                            .padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedLocationCard(
    entity: SavedLocationEntity,
    settings: UserSettings,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        color = Color(0x26FFFFFF),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0x36FFFFFF)),
        modifier = Modifier
            .width(182.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (entity.isCurrentLocation) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Text(
                            text = WorldDirectoryProvider.countryCodeToFlag(entity.countryCode),
                            fontSize = 15.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = entity.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف ${entity.name}",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDelete() },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entity.cachedTempC?.let {
                        WeatherInterpreter.formatTemperature(it, settings.temperatureUnit)
                    } ?: "--°",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                entity.cachedWeatherCode?.let { code ->
                    WeatherConditionIcon(
                        weatherCode = code,
                        isDay = entity.cachedIsDay,
                        size = 32.dp,
                    )
                }
            }
            if (entity.admin1.isNotBlank() || entity.countryName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = listOf(entity.admin1, entity.countryName)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BreadcrumbBar(
    explorerState: ExplorerUiState,
    onResetToCountries: () -> Unit,
    onBackToGovernorates: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            color = if (explorerState.step == ExplorerStep.COUNTRIES) Color(0xFF38BDF8) else Color(0x26FFFFFF),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onResetToCountries() },
        ) {
            Text(
                text = "كل الدول",
                style = MaterialTheme.typography.labelMedium,
                color = if (explorerState.step == ExplorerStep.COUNTRIES) Color(0xFF071324) else Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        explorerState.selectedCountry?.let { country ->
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp),
            )
            Surface(
                color = if (explorerState.step == ExplorerStep.GOVERNORATES) Color(0xFF38BDF8) else Color(0x26FFFFFF),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        if (explorerState.step == ExplorerStep.REGIONS) onBackToGovernorates()
                    },
            ) {
                Text(
                    text = "${country.flagEmoji} ${country.arabicName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (explorerState.step == ExplorerStep.GOVERNORATES) Color(0xFF071324) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        explorerState.selectedGovernorate?.let { gov ->
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp),
            )
            Surface(
                color = Color(0xFF38BDF8),
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = gov.arabicName,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF071324),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun CountryRow(
    country: CountryItem,
    onClick: () -> Unit,
) {
    Surface(
        color = Color(0x18FFFFFF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0x22FFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = country.flagEmoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = country.arabicName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                )
                Text(
                    text = country.englishName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
            )
        }
    }
}

@Composable
private fun GovernorateRow(
    governorate: GovernorateItem,
    country: CountryItem?,
    onClick: () -> Unit,
) {
    Surface(
        color = Color(0x1AFFFFFF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0x24FFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = country?.flagEmoji ?: "📍",
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = governorate.arabicName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                )
                if (governorate.queryName != governorate.arabicName) {
                    Text(
                        text = governorate.queryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                    )
                }
            }
            Text(
                text = "المناطق",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF38BDF8),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
            )
        }
    }
}

@Composable
private fun PlaceResultRow(
    place: GeoPlace,
    onClick: () -> Unit,
) {
    Surface(
        color = Color(0x22FFFFFF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0x2CFFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (place.countryCode.isNotBlank()) {
                Text(
                    text = WorldDirectoryProvider.countryCodeToFlag(place.countryCode),
                    fontSize = 22.sp,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                )
                if (place.subtitle.isNotBlank()) {
                    Text(
                        text = place.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFBDD8F5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.width(0.dp))
            Text(
                text = "عرض الطقس",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFDE047),
            )
        }
    }
}
