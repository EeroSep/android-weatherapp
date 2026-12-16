package com.example.newweatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.ui.components.updatedText
import com.example.newweatherapp.ui.components.DetailsCard
import com.example.newweatherapp.ui.components.HourlyForecastCard

/**
 * Details of one day. [dayIndex] 0 is today, 1 is tomorrow and so on.
 * Tapping an hour shows that hour's details in the top card.
 */
@Composable
fun DetailsScreen(data: WeatherData, dayIndex: Int, onBackClick: () -> Unit) {
    // data.days starts from tomorrow, so day 1 is data.days[0]
    val day = if (dayIndex > 0) data.days.getOrNull(dayIndex - 1) else null
    val hours = day?.hours ?: data.hours

    // Today starts with "Now" (index 0) selected.
    // Upcoming days start with nothing selected, which shows the whole day.
    var selectedHour by rememberSaveable(dayIndex) { mutableStateOf(if (day == null) 0 else null) }
    val hour = selectedHour?.let { hours.getOrNull(it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                day?.day ?: "Today",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        item {
            when {
                // The selected hour is "Now"
                day == null && selectedHour == 0 && hour != null -> DetailsCard(
                    title = "Now",
                    subtitle = updatedText(data.fetchedAt),
                    details = hour.details,
                    units = data.units,
                    isLive = true
                )
                // Some other hour is selected
                hour != null -> DetailsCard(
                    title = hour.time,
                    subtitle = "${hour.temperature}° · ${hour.condition.label}",
                    details = hour.details,
                    units = data.units,
                    isLive = false
                )
                // Upcoming day with no hour selected
                day != null -> DetailsCard(
                    title = "Whole day",
                    subtitle = "High ${day.high}° · Low ${day.low}°",
                    details = day.details,
                    units = data.units,
                    isLive = false
                )
            }
        }
        item {
            HourlyForecastCard(
                hours = hours,
                selectedHour = selectedHour,
                onHourClick = { index ->
                    // On upcoming days, tapping the selected hour again goes back to the whole day
                    selectedHour = if (index == selectedHour && day != null) null else index
                }
            )
        }
    }
}
