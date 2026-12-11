package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WindUnit

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onWindUnitChange: (WindUnit) -> Unit,
    onPressureUnitChange: (PressureUnit) -> Unit,
    onAutoDetectToggle: (Boolean) -> Unit,
    onClearCache: () -> Unit,
) {
    var cacheCleared by remember { mutableStateOf(false) }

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
            Row(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "الإعدادات والوحدات",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    SettingsCard(title = "وحدة درجة الحرارة") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TemperatureUnit.entries.forEach { unit ->
                                UnitChoiceChip(
                                    label = unit.labelAr,
                                    selected = settings.temperatureUnit == unit,
                                    onClick = { onTemperatureUnitChange(unit) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                item {
                    SettingsCard(title = "وحدة سرعة الرياح") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            WindUnit.entries.forEach { unit ->
                                UnitChoiceChip(
                                    label = unit.labelAr,
                                    selected = settings.windUnit == unit,
                                    onClick = { onWindUnitChange(unit) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                item {
                    SettingsCard(title = "وحدة الضغط الجوي") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PressureUnit.entries.forEach { unit ->
                                UnitChoiceChip(
                                    label = unit.labelAr,
                                    selected = settings.pressureUnit == unit,
                                    onClick = { onPressureUnitChange(unit) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                item {
                    SettingsCard(title = "الموقع والتحديث") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "فحص المنطقة تلقائياً عند التشغيل",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                )
                                Text(
                                    text = "تحديث الطقس حسب موقعك الجغرافي فور فتح التطبيق",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFBDD8F5),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = settings.autoDetectOnLaunch,
                                onCheckedChange = onAutoDetectToggle,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF071324),
                                    checkedTrackColor = Color(0xFF38BDF8),
                                ),
                            )
                        }
                    }
                }

                item {
                    SettingsCard(title = "البيانات المؤقتة ومصادر الطقس") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onClearCache()
                                    cacheCleared = true
                                },
                                border = BorderStroke(1.dp, Color(0x45FFFFFF)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("clear_cache_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (cacheCleared) "تم مسح البيانات المؤقتة بنجاح" else "مسح ذاكرة الطقس المؤقتة")
                            }
                            Text(
                                text = "تُجلب توقعات الطقس وجودة الهواء من Open-Meteo، وبيانات المواقع الجغرافية والدول والمحافظات عبر Open-Meteo Geocoding و OpenStreetMap Nominatim.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBDD8F5),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        color = Color(0x20FFFFFF),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0x30FFFFFF)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF7DD3FC),
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun UnitChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) Color(0xFF38BDF8) else Color(0x18FFFFFF),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (selected) Color(0xFF7DD3FC) else Color(0x2EFFFFFF)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color(0xFF071324) else Color.White,
            )
        }
    }
}
