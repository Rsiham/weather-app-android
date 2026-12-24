package com.novaweather.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.novaweather.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.novaweather.app.ui.theme.NovaTheme
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.HourlyForecast
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.novaweather.app.domain.model.TemperatureUnit
import com.novaweather.app.domain.model.TemperatureFormatter

@Composable
fun HourlyForecastChart(
    forecast: List<HourlyForecast>,
    temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS
) {
    if (forecast.isEmpty()) return

    val colors = NovaTheme.colors
    val lavender = colors.textSecondary
    val lineColor = colors.chartLine
    val pointColor = colors.highlight

    val min = forecast.minOf { it.temperature } - 2
    val max = forecast.maxOf { it.temperature } + 2
    val range = max - min

    val step = 64.dp
    val chartWidth = step * forecast.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                colors.card,
                RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.hourly_forecast),
            color = colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            stringResource(R.string.next_24_hours),
            color = lavender,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Canvas(
                modifier = Modifier
                    .width(chartWidth)
                    .height(130.dp)
            ) {
                val stepPx = step.toPx()

                val points = forecast.mapIndexed { index, hour ->
                    val x = stepPx * (index + 0.5f)
                    val y = size.height -
                        ((hour.temperature - min) / range)
                            .toFloat() * size.height

                    Offset(x, y)
                }

                repeat(4) { index ->
                    val y = size.height * index / 3f

                    drawLine(
                        color = colors.chartGrid,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)

                    points.drop(1).forEach { point ->
                        lineTo(point.x, point.y)
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            lineColor.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx())
                )

                points.forEach { point ->
                    drawCircle(
                        color = pointColor,
                        radius = 4.dp.toPx(),
                        center = point
                    )
                }
            }

            Row {
                forecast.forEach { hour ->
                    Column(
                        modifier = Modifier.width(step),
                        horizontalAlignment =
                            androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text(
                            TemperatureFormatter.format(hour.temperature, temperatureUnit),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            LocalDateTime.parse(hour.time).format(
                                DateTimeFormatter.ofPattern("HH:mm")
                            ),
                            color = lavender,
                            fontSize = 12.sp
                        )

                        hour.precipitationProbability?.let {
                            Text(
                                "💧 $it%",
                                color = lavender,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
