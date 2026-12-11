package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.HourlyForecastItem
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherAtmosphere
import com.example.domain.model.WeatherInterpreter
import com.example.ui.theme.atmosphericPaletteFor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DynamicWeatherBackground(
    atmosphere: WeatherAtmosphere,
    modifier: Modifier = Modifier,
) {
    val palette = atmosphericPaletteFor(atmosphere)
    val topColor by animateColorAsState(palette.skyTop, tween(700), label = "skyTop")
    val midColor by animateColorAsState(palette.skyMiddle, tween(700), label = "skyMid")
    val botColor by animateColorAsState(palette.skyBottom, tween(700), label = "skyBot")

    val infinite = rememberInfiniteTransition(label = "skyAnim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skyPhase",
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "twinkle",
    )

    val stars = remember {
        List(38) { idx ->
            val fx = ((idx * 73 + 19) % 100) / 100f
            val fy = ((idx * 41 + 7) % 58) / 100f
            val r = 1.3f + (idx % 3) * 0.9f
            Triple(fx, fy, r)
        }
    }

    val rainDrops = remember {
        List(44) { idx ->
            val fx = ((idx * 37 + 11) % 100) / 100f
            val fyOffset = ((idx * 53 + 23) % 100) / 100f
            val len = 18f + (idx % 4) * 9f
            Triple(fx, fyOffset, len)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, midColor, botColor)
                )
            )

            when (atmosphere) {
                WeatherAtmosphere.CLEAR_DAY -> {
                    val sunCenter = Offset(size.width * 0.82f, size.height * 0.14f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x99FFE082),
                                Color(0x33FFD54F),
                                Color.Transparent,
                            ),
                            center = sunCenter,
                            radius = size.width * 0.62f,
                        ),
                        radius = size.width * 0.62f,
                        center = sunCenter,
                    )
                }

                WeatherAtmosphere.CLEAR_NIGHT, WeatherAtmosphere.PARTLY_CLOUDY_NIGHT -> {
                    stars.forEachIndexed { idx, (fx, fy, radius) ->
                        val alpha = if (idx % 2 == 0) twinkle * 0.85f else (1.25f - twinkle) * 0.65f
                        drawCircle(
                            color = Color.White.copy(alpha = alpha.coerceIn(0.15f, 0.9f)),
                            radius = radius.dp.toPx() * 0.65f,
                            center = Offset(size.width * fx, size.height * fy),
                        )
                    }
                    val moonGlow = Offset(size.width * 0.8f, size.height * 0.15f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x45BFDBFE), Color.Transparent),
                            center = moonGlow,
                            radius = size.width * 0.42f,
                        ),
                        radius = size.width * 0.42f,
                        center = moonGlow,
                    )
                    if (atmosphere == WeatherAtmosphere.PARTLY_CLOUDY_NIGHT) {
                        drawDriftingCloudBands(phase, Color.White.copy(alpha = 0.08f))
                    }
                }

                WeatherAtmosphere.PARTLY_CLOUDY_DAY, WeatherAtmosphere.OVERCAST -> {
                    if (atmosphere == WeatherAtmosphere.PARTLY_CLOUDY_DAY) {
                        val sunCenter = Offset(size.width * 0.8f, size.height * 0.14f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x66FFE082), Color.Transparent),
                                center = sunCenter,
                                radius = size.width * 0.48f,
                            ),
                            radius = size.width * 0.48f,
                            center = sunCenter,
                        )
                    }
                    drawDriftingCloudBands(
                        phase,
                        Color.White.copy(alpha = if (atmosphere == WeatherAtmosphere.OVERCAST) 0.14f else 0.11f)
                    )
                }

                WeatherAtmosphere.FOG -> {
                    for (i in 0..4) {
                        val y = size.height * (0.14f + i * 0.14f)
                        val shift = sin((phase * 2 * PI + i).toDouble()).toFloat() * 24.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.09f),
                            topLeft = Offset(-30.dp.toPx() + shift, y),
                            size = Size(size.width + 60.dp.toPx(), 34.dp.toPx()),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                        )
                    }
                }

                WeatherAtmosphere.RAIN, WeatherAtmosphere.HEAVY_RAIN, WeatherAtmosphere.THUNDERSTORM -> {
                    val speedMult = if (atmosphere == WeatherAtmosphere.RAIN) 4f else 6f
                    rainDrops.forEach { (fx, fyOffset, len) ->
                        val progress = (fyOffset + phase * speedMult) % 1f
                        val x = size.width * fx
                        val y = size.height * progress
                        drawLine(
                            color = Color(0x55BAE6FD),
                            start = Offset(x, y),
                            end = Offset(x - 6.dp.toPx(), y + len.dp.toPx() * 0.65f),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    if (atmosphere == WeatherAtmosphere.THUNDERSTORM && phase in 0.72f..0.76f) {
                        drawRect(color = Color(0x28FEF08A))
                    }
                }

                WeatherAtmosphere.SNOW -> {
                    rainDrops.forEachIndexed { idx, (fx, fyOffset, _) ->
                        val progress = (fyOffset + phase * 1.5f) % 1f
                        val drift = sin((progress * 2 * PI + idx).toDouble()).toFloat() * 14.dp.toPx()
                        val x = size.width * fx + drift
                        val y = size.height * progress
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = (2f + (idx % 3)).dp.toPx() * 0.7f,
                            center = Offset(x, y),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDriftingCloudBands(phase: Float, color: Color) {
    val drift1 = sin(phase * 2 * PI).toFloat() * 22.dp.toPx()
    val drift2 = cos(phase * 2 * PI).toFloat() * 18.dp.toPx()
    drawCircle(
        color = color,
        radius = size.width * 0.28f,
        center = Offset(size.width * 0.22f + drift1, size.height * 0.16f),
    )
    drawCircle(
        color = color,
        radius = size.width * 0.22f,
        center = Offset(size.width * 0.44f + drift1, size.height * 0.18f),
    )
    drawCircle(
        color = color,
        radius = size.width * 0.26f,
        center = Offset(size.width * 0.76f + drift2, size.height * 0.25f),
    )
}

@Composable
fun WeatherConditionIcon(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun drawSun(cx: Float, cy: Float, radius: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFBBF24), Color(0xFFF59E0B)),
                    center = Offset(cx, cy),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(cx, cy),
            )
            for (i in 0 until 8) {
                val angle = i * (PI / 4.0)
                val r1 = radius * 1.24f
                val r2 = radius * 1.52f
                drawLine(
                    color = Color(0xFFFCD34D),
                    start = Offset(cx + cos(angle).toFloat() * r1, cy + sin(angle).toFloat() * r1),
                    end = Offset(cx + cos(angle).toFloat() * r2, cy + sin(angle).toFloat() * r2),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round,
                )
            }
        }

        fun drawMoon(cx: Float, cy: Float, radius: Float) {
            val moonPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        cx - radius, cy - radius, cx + radius, cy + radius
                    )
                )
            }
            val cutPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        cx - radius * 0.35f,
                        cy - radius * 1.15f,
                        cx + radius * 1.25f,
                        cy + radius * 0.55f
                    )
                )
            }
            val crescent = Path().apply {
                op(moonPath, cutPath, androidx.compose.ui.graphics.PathOperation.Difference)
            }
            drawPath(
                path = crescent,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFEF9C3), Color(0xFFFDE047))
                ),
            )
        }

        fun drawCloud(offsetX: Float, offsetY: Float, scale: Float, tint: Color = Color(0xFFF8FAFC)) {
            val cw = w * scale
            val ch = h * scale
            drawCircle(tint, radius = cw * 0.22f, center = Offset(offsetX + cw * 0.34f, offsetY + ch * 0.48f))
            drawCircle(tint, radius = cw * 0.27f, center = Offset(offsetX + cw * 0.54f, offsetY + ch * 0.42f))
            drawCircle(tint, radius = cw * 0.20f, center = Offset(offsetX + cw * 0.72f, offsetY + ch * 0.52f))
            drawRoundRect(
                color = tint,
                topLeft = Offset(offsetX + cw * 0.16f, offsetY + ch * 0.48f),
                size = Size(cw * 0.72f, ch * 0.26f),
                cornerRadius = CornerRadius(cw * 0.14f),
            )
        }

        when (weatherCode) {
            0, 1 -> {
                if (isDay) drawSun(w * 0.5f, h * 0.5f, w * 0.24f)
                else drawMoon(w * 0.5f, h * 0.5f, w * 0.28f)
            }
            2 -> {
                if (isDay) drawSun(w * 0.36f, h * 0.34f, w * 0.17f)
                else drawMoon(w * 0.36f, h * 0.34f, w * 0.20f)
                drawCloud(w * 0.10f, h * 0.16f, 0.85f)
            }
            3 -> {
                drawCloud(w * 0.04f, h * 0.04f, 0.78f, Color(0xFFCBD5E1))
                drawCloud(w * 0.12f, h * 0.16f, 0.84f, Color(0xFFF1F5F9))
            }
            45, 48 -> {
                drawCloud(w * 0.08f, h * 0.04f, 0.80f, Color(0xFFE2E8F0))
                for (i in 0..2) {
                    val y = h * (0.68f + i * 0.11f)
                    drawLine(
                        color = Color(0xFFBAE6FD),
                        start = Offset(w * 0.18f, y),
                        end = Offset(w * 0.82f, y),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> {
                drawCloud(w * 0.08f, h * 0.02f, 0.84f, Color(0xFFE2E8F0))
                val drops = listOf(0.32f, 0.50f, 0.68f)
                drops.forEachIndexed { idx, rx ->
                    val startY = h * 0.66f + (idx % 2) * h * 0.05f
                    drawLine(
                        color = Color(0xFF38BDF8),
                        start = Offset(w * rx, startY),
                        end = Offset(w * (rx - 0.05f), startY + h * 0.16f),
                        strokeWidth = w * 0.065f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            71, 73, 75, 77, 85, 86 -> {
                drawCloud(w * 0.08f, h * 0.02f, 0.84f, Color(0xFFF1F5F9))
                listOf(0.32f, 0.50f, 0.68f).forEachIndexed { idx, rx ->
                    val cy = h * 0.74f + (idx % 2) * h * 0.07f
                    drawCircle(
                        color = Color(0xFFE0F2FE),
                        radius = w * 0.05f,
                        center = Offset(w * rx, cy),
                    )
                }
            }
            95, 96, 99 -> {
                drawCloud(w * 0.08f, h * 0.02f, 0.84f, Color(0xFFCBD5E1))
                val bolt = Path().apply {
                    moveTo(w * 0.53f, h * 0.56f)
                    lineTo(w * 0.40f, h * 0.75f)
                    lineTo(w * 0.52f, h * 0.75f)
                    lineTo(w * 0.44f, h * 0.94f)
                    lineTo(w * 0.64f, h * 0.70f)
                    lineTo(w * 0.51f, h * 0.70f)
                    close()
                }
                drawPath(bolt, color = Color(0xFFFACC15))
            }
            else -> {
                drawSun(w * 0.36f, h * 0.36f, w * 0.18f)
                drawCloud(w * 0.12f, h * 0.16f, 0.84f)
            }
        }
    }
}

@Composable
fun HourlyTemperatureCurve(
    hourly: List<HourlyForecastItem>,
    unit: TemperatureUnit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val slice = remember(hourly) { hourly.take(12) }
    if (slice.size < 2) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val temps = slice.map { WeatherInterpreter.convertTemperatureValue(it.temperatureC, unit) }
        val minT = temps.minOrNull() ?: 0.0
        val maxT = temps.maxOrNull() ?: 1.0
        val range = (maxT - minT).coerceAtLeast(2.0)

        val padX = 24.dp.toPx()
        val topPad = 24.dp.toPx()
        val bottomPad = 14.dp.toPx()
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(20f)
        val stepX = (size.width - padX * 2) / (slice.size - 1)

        val points = temps.mapIndexed { idx, temp ->
            val x = padX + idx * stepX
            val norm = ((temp - minT) / range).toFloat()
            val y = topPad + chartH * (1f - norm)
            Offset(x, y)
        }

        // Precipitation bars at bottom
        slice.forEachIndexed { idx, item ->
            if (item.precipitationProbability > 0) {
                val barW = 8.dp.toPx()
                val barH = (item.precipitationProbability / 100f) * (size.height * 0.28f)
                drawRoundRect(
                    color = Color(0x5538BDF8),
                    topLeft = Offset(points[idx].x - barW / 2f, size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }

        val curvePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(curvePath)
            lineTo(points.last().x, size.height - bottomPad + 4.dp.toPx())
            lineTo(points.first().x, size.height - bottomPad + 4.dp.toPx())
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                startY = topPad,
                endY = size.height,
            ),
        )

        drawPath(
            path = curvePath,
            color = accentColor,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 11.dp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }

        points.forEachIndexed { idx, pt ->
            if (idx % 2 == 0 || idx == points.lastIndex) {
                drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = pt)
                drawCircle(color = accentColor, radius = 2.dp.toPx(), center = pt)
                val label = "${temps[idx].roundToInt()}°"
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    pt.x,
                    pt.y - 8.dp.toPx(),
                    textPaint,
                )
            }
        }
    }
}

@Composable
fun SunriseSunsetArc(
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
    ) {
        val strokeW = 3.dp.toPx()
        val padX = 18.dp.toPx()
        val arcWidth = size.width - padX * 2
        val arcHeight = (size.height - 14.dp.toPx()) * 2f
        val topLeft = Offset(padX, 12.dp.toPx())

        // Horizon baseline
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(0f, size.height - 4.dp.toPx()),
            end = Offset(size.width, size.height - 4.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
        )

        // Full dashed track
        drawArc(
            color = Color.White.copy(alpha = 0.30f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(arcWidth, arcHeight),
            style = Stroke(
                width = strokeW,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                cap = StrokeCap.Round,
            ),
        )

        // Elapsed solar arc
        drawArc(
            color = accentColor,
            startAngle = 180f,
            sweepAngle = 180f * clamped,
            useCenter = false,
            topLeft = topLeft,
            size = Size(arcWidth, arcHeight),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )

        // Sun orb position
        val angleRad = PI * (1.0 - clamped)
        val rx = arcWidth / 2f
        val ry = arcHeight / 2f
        val cx = topLeft.x + rx + (cos(angleRad) * rx).toFloat()
        val cy = topLeft.y + ry - (sin(angleRad) * ry).toFloat()

        drawCircle(
            color = accentColor.copy(alpha = 0.32f),
            radius = 11.dp.toPx(),
            center = Offset(cx, cy),
        )
        drawCircle(
            color = accentColor,
            radius = 5.5.dp.toPx(),
            center = Offset(cx, cy),
        )
    }
}

@Composable
fun WindCompassDial(
    degrees: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(72.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f - 4.dp.toPx()

        drawCircle(
            color = Color.White.copy(alpha = 0.18f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )

        for (i in 0 until 12) {
            val a = i * (PI / 6.0)
            val inner = if (i % 3 == 0) r * 0.78f else r * 0.87f
            drawLine(
                color = Color.White.copy(alpha = if (i % 3 == 0) 0.75f else 0.32f),
                start = Offset(cx + cos(a).toFloat() * inner, cy + sin(a).toFloat() * inner),
                end = Offset(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r),
                strokeWidth = if (i % 3 == 0) 2.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Arrow pointing in wind direction (0 deg = North = -90 deg in canvas coordinates)
        val rad = ((degrees - 90) * PI / 180.0)
        val tip = Offset(cx + cos(rad).toFloat() * (r * 0.65f), cy + sin(rad).toFloat() * (r * 0.65f))
        val tail = Offset(cx - cos(rad).toFloat() * (r * 0.50f), cy - sin(rad).toFloat() * (r * 0.50f))

        drawLine(
            color = accentColor,
            start = tail,
            end = tip,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(color = accentColor, radius = 4.dp.toPx(), center = tip)
        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun AirQualityBar(
    europeanAqi: Int,
    modifier: Modifier = Modifier,
) {
    val norm = (europeanAqi / 120f).coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val barHeight = 6.dp.toPx()
        val topY = (size.height - barHeight) / 2f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF22C55E),
                    Color(0xFFEAB308),
                    Color(0xFFF97316),
                    Color(0xFFEF4444),
                    Color(0xFFA855F7),
                )
            ),
            topLeft = Offset(0f, topY),
            size = Size(size.width, barHeight),
            cornerRadius = CornerRadius(barHeight / 2f),
        )
        val dotX = (size.width * norm).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
        drawCircle(
            color = Color.White,
            radius = 6.dp.toPx(),
            center = Offset(dotX, size.height / 2f),
        )
        drawCircle(
            color = Color(0xFF0F172A),
            radius = 2.5.dp.toPx(),
            center = Offset(dotX, size.height / 2f),
        )
    }
}

@Composable
fun TemperatureRangeBar(
    dayMinC: Double,
    dayMaxC: Double,
    weekMinC: Double,
    weekMaxC: Double,
    modifier: Modifier = Modifier,
) {
    val totalSpan = (weekMaxC - weekMinC).coerceAtLeast(1.0)
    val startFrac = ((dayMinC - weekMinC) / totalSpan).toFloat().coerceIn(0f, 1f)
    val endFrac = ((dayMaxC - weekMinC) / totalSpan).toFloat().coerceIn(startFrac, 1f)

    Canvas(
        modifier = modifier
            .height(6.dp)
    ) {
        val r = size.height / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(r),
        )
        val leftX = size.width * startFrac
        val width = (size.width * (endFrac - startFrac)).coerceAtLeast(size.height)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFFF97316))
            ),
            topLeft = Offset(leftX, 0f),
            size = Size(width.coerceAtMost(size.width - leftX), size.height),
            cornerRadius = CornerRadius(r),
        )
    }
}
