package com.example.newweatherapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newweatherapp.data.DayForecast
import com.example.newweatherapp.data.HourForecast
import com.example.newweatherapp.data.Units
import com.example.newweatherapp.ui.theme.CardBlue
import com.example.newweatherapp.ui.theme.CardDarkBlue
import com.example.newweatherapp.ui.theme.SunYellow

private val FadedWhite = Color.White.copy(alpha = 0.8f)

/**
 * Big blue card. Shows the hour that is selected in the Today row.
 * [isNow] is true when the first card ("Now") is selected.
 * [today] gives the whole day's values: high/low and sunset.
 */
@Composable
fun MainCard(
    hour: HourForecast,
    isNow: Boolean,
    today: DayForecast,
    fetchedAt: Long,
    units: Units,
    onDetailsClick: () -> Unit
) {
    Card(
        onClick = onDetailsClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(CardDarkBlue, CardBlue)))
                .padding(20.dp)
        ) {
            // Top part: texts on the left, weather icon on the right
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                // Yellow dot for live data, white for a forecast
                                .background(if (isNow) SunYellow else FadedWhite)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isNow) updatedText(fetchedAt).uppercase() else "FORECAST AT ${hour.time}",
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp,
                            color = FadedWhite
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(text = hour.condition.label, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Row {
                        Text(
                            text = "${hour.temperature}",
                            fontSize = 64.sp,
                            lineHeight = 70.sp,
                            fontWeight = FontWeight.Medium
                        )
                        // Smaller, raised degree sign
                        Text(
                            text = "°",
                            fontSize = 28.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    // "Feels like" is only known for the current weather
                    Text(
                        text = if (isNow) "Feels like ${hour.details.feelsLike}°" else "Chance of rain ${hour.rainChance}%",
                        fontSize = 13.sp,
                        color = FadedWhite
                    )
                }
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    WeatherIcon(hour.condition, Modifier.size(96.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            // Bottom row: high/low and wind on the left, sunset pushed to the right
            Row(verticalAlignment = Alignment.Bottom) {
                CardStat(label = "HIGH / LOW", value = "${today.high}° / ${today.low}°")
                Spacer(Modifier.width(28.dp))
                CardStat(label = "WIND", value = "${hour.details.windSpeed} ${units.windSpeedUnit.title}")
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Outlined.WbTwilight,
                    contentDescription = "Sunset",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(text = today.details.sunset, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CardStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
