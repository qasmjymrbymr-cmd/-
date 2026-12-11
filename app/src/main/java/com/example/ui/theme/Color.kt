package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.domain.model.WeatherAtmosphere

val SkyPrimary = Color(0xFF38BDF8)
val SkySecondary = Color(0xFFFBBF24)
val SkyTertiary = Color(0xFF818CF8)

val DarkBg = Color(0xFF071324)
val DarkSurface = Color(0xFF0F223D)
val DarkSurfaceVariant = Color(0xFF173154)

val LightBg = Color(0xFFF0F6FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE1EDF8)

data class AtmosphericPalette(
    val skyTop: Color,
    val skyMiddle: Color,
    val skyBottom: Color,
    val accent: Color,
    val cardFill: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val pillFill: Color,
)

fun atmosphericPaletteFor(atmosphere: WeatherAtmosphere): AtmosphericPalette = when (atmosphere) {
    WeatherAtmosphere.CLEAR_DAY -> AtmosphericPalette(
        skyTop = Color(0xFF0D4E9E),
        skyMiddle = Color(0xFF1D74C9),
        skyBottom = Color(0xFF56AEE8),
        accent = Color(0xFFFFD166),
        cardFill = Color(0x3009264A),
        cardBorder = Color(0x38FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFDCEEFF),
        pillFill = Color(0x3DFFFFFF),
    )
    WeatherAtmosphere.CLEAR_NIGHT -> AtmosphericPalette(
        skyTop = Color(0xFF050B18),
        skyMiddle = Color(0xFF0B1C38),
        skyBottom = Color(0xFF162F59),
        accent = Color(0xFF93C5FD),
        cardFill = Color(0x420A152B),
        cardBorder = Color(0x2B93C5FD),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFBBD3F2),
        pillFill = Color(0x2A93C5FD),
    )
    WeatherAtmosphere.PARTLY_CLOUDY_DAY -> AtmosphericPalette(
        skyTop = Color(0xFF1D4E89),
        skyMiddle = Color(0xFF3D74AD),
        skyBottom = Color(0xFF7CA7CE),
        accent = Color(0xFFFDE047),
        cardFill = Color(0x330F2A4D),
        cardBorder = Color(0x36FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFE0ECFA),
        pillFill = Color(0x33FFFFFF),
    )
    WeatherAtmosphere.PARTLY_CLOUDY_NIGHT -> AtmosphericPalette(
        skyTop = Color(0xFF0B1324),
        skyMiddle = Color(0xFF1A2945),
        skyBottom = Color(0xFF2B4166),
        accent = Color(0xFFA5B4FC),
        cardFill = Color(0x450C1629),
        cardBorder = Color(0x2BFFFFFF),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFC7D7EE),
        pillFill = Color(0x2BFFFFFF),
    )
    WeatherAtmosphere.OVERCAST -> AtmosphericPalette(
        skyTop = Color(0xFF28384A),
        skyMiddle = Color(0xFF42566D),
        skyBottom = Color(0xFF647B94),
        accent = Color(0xFF7DD3FC),
        cardFill = Color(0x381B2736),
        cardBorder = Color(0x33FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFD6E2EE),
        pillFill = Color(0x2EFFFFFF),
    )
    WeatherAtmosphere.FOG -> AtmosphericPalette(
        skyTop = Color(0xFF3A4958),
        skyMiddle = Color(0xFF5A6B7D),
        skyBottom = Color(0xFF8395A7),
        accent = Color(0xFFBAE6FD),
        cardFill = Color(0x3D253240),
        cardBorder = Color(0x38FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFE2EBF3),
        pillFill = Color(0x30FFFFFF),
    )
    WeatherAtmosphere.RAIN -> AtmosphericPalette(
        skyTop = Color(0xFF11263B),
        skyMiddle = Color(0xFF1F405E),
        skyBottom = Color(0xFF335D80),
        accent = Color(0xFF38BDF8),
        cardFill = Color(0x450B1B2E),
        cardBorder = Color(0x337DD3FC),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFC5E1F5),
        pillFill = Color(0x2B38BDF8),
    )
    WeatherAtmosphere.HEAVY_RAIN -> AtmosphericPalette(
        skyTop = Color(0xFF0A1929),
        skyMiddle = Color(0xFF15304B),
        skyBottom = Color(0xFF234B6E),
        accent = Color(0xFF22D3EE),
        cardFill = Color(0x4D071320),
        cardBorder = Color(0x3638BDF8),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFBCE3F7),
        pillFill = Color(0x2B22D3EE),
    )
    WeatherAtmosphere.THUNDERSTORM -> AtmosphericPalette(
        skyTop = Color(0xFF110F24),
        skyMiddle = Color(0xFF221E42),
        skyBottom = Color(0xFF373263),
        accent = Color(0xFFFACC15),
        cardFill = Color(0x4D0B0A1A),
        cardBorder = Color(0x38A78BFA),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFD6D3F5),
        pillFill = Color(0x30FACC15),
    )
    WeatherAtmosphere.SNOW -> AtmosphericPalette(
        skyTop = Color(0xFF294666),
        skyMiddle = Color(0xFF4B7196),
        skyBottom = Color(0xFF7FA4C4),
        accent = Color(0xFFE0F2FE),
        cardFill = Color(0x381A334D),
        cardBorder = Color(0x45FFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFE5F2FC),
        pillFill = Color(0x38FFFFFF),
    )
}
