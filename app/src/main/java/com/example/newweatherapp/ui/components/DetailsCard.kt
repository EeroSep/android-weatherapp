package com.example.newweatherapp.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newweatherapp.data.WeatherDetails
import com.example.newweatherapp.data.Units

/**
 * Light blue card with detail values in a 3 x 2 grid and the insights below them.
 * Shows "Now", a selected hour, or a whole day.
 */
@Composable
fun DetailsCard(
    title: String,
    subtitle: String,
    details: WeatherDetails,
    units: Units,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (isLive) LiveBadge()
            }
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))

            // Two rows of three. weight(1f) gives every value the same width,
            // so the columns line up between the rows.
            Row {
                DetailValue("Feels like", "${details.feelsLike}°", Modifier.weight(1f))
                DetailValue("Humidity", "${details.humidity}%", Modifier.weight(1f))
                DetailValue("Wind", "${details.windSpeed} ${units.windSpeedUnit.title}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row {
                DetailValue("UV index", "${details.uvIndex}", Modifier.weight(1f))
                // Air quality is only known for today, otherwise show the rain chance
                if (details.airQuality != null) {
                    DetailValue("Air quality", details.airQuality, Modifier.weight(1f))
                } else {
                    DetailValue("Rain chance", "${details.rainChance}%", Modifier.weight(1f))
                }
                DetailValue("Visibility", "${details.visibility} ${units.unitSystem.distanceLabel}", Modifier.weight(1f))
            }

            // Insights: label on the left, value on the right
            HorizontalDivider(Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)
            InsightRow("Sunrise", details.sunrise)
            InsightRow("Sunset", details.sunset)
            InsightRow("Wind direction", details.windDirection)
            InsightRow("Pressure", "${details.pressure} hPa")
        }
    }
}

@Composable
private fun InsightRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun LiveBadge() {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)) {
        Text(
            "Live",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun DetailValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}
