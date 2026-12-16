package com.example.newweatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.ui.components.DayRow

/** [onDayClick] gets the day index: 1 is tomorrow, 2 the day after and so on. */
@Composable
fun ForecastScreen(data: WeatherData, onDayClick: (Int) -> Unit, onBackClick: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Next days",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        itemsIndexed(data.days) { index, day ->
            // data.days starts from tomorrow, so the list index + 1 is the day index
            DayRow(day, onClick = { onDayClick(index + 1) }, verticalPadding = 18.dp)
        }
    }
}
