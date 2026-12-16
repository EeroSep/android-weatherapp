package com.example.newweatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.newweatherapp.data.DayForecast
import com.example.newweatherapp.data.HourForecast
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.ui.components.DayRow
import com.example.newweatherapp.ui.components.HourCard
import com.example.newweatherapp.ui.components.MainCard
import com.example.newweatherapp.ui.components.SectionHeader

/** How many days the home screen shows. The rest are on the Forecast screen. */
private const val HOME_DAY_COUNT = 4

@Composable
fun CurrentWeatherScreen(
    data: WeatherData,
    onForecastClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onDayClick: (Int) -> Unit
) {
    // Which hour card is selected. rememberSaveable keeps it when the screen rotates.
    var selectedHour by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // The main card shows whichever hour is selected below it
        MainCard(
            hour = data.hours[selectedHour],
            isNow = selectedHour == 0,
            today = data.today,
            fetchedAt = data.fetchedAt,
            units = data.units,
            onDetailsClick = onDetailsClick
        )
        TodaySection(
            hours = data.hours,
            selectedHour = selectedHour,
            onSelectHour = { selectedHour = it },
            onMoreInfoClick = onDetailsClick
        )
        NextDaysSection(
            days = data.days.take(HOME_DAY_COUNT),
            onSeeAllClick = onForecastClick,
            onDayClick = onDayClick
        )
    }
}

@Composable
private fun TodaySection(
    hours: List<HourForecast>,
    selectedHour: Int,
    onSelectHour: (Int) -> Unit,
    onMoreInfoClick: () -> Unit
) {
    Column(Modifier.padding(top = 8.dp)) {
        SectionHeader(title = "Today", actionText = "More info", onActionClick = onMoreInfoClick)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(hours) { index, hour ->
                HourCard(
                    hour = hour,
                    selected = index == selectedHour,
                    onClick = { onSelectHour(index) }
                )
            }
        }
    }
}

@Composable
private fun NextDaysSection(
    days: List<DayForecast>,
    onSeeAllClick: () -> Unit,
    onDayClick: (Int) -> Unit
) {
    Column(Modifier.padding(top = 12.dp, bottom = 16.dp)) {
        SectionHeader(title = "Next days", actionText = "7-day forecast", onActionClick = onSeeAllClick)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // The list starts from tomorrow, so the list index + 1 is the day index
            days.forEachIndexed { index, day ->
                DayRow(day, onClick = { onDayClick(index + 1) })
            }
        }
    }
}
