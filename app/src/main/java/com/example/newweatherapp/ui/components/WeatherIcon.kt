package com.example.newweatherapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.newweatherapp.R
import com.example.newweatherapp.data.WeatherCondition

/** Weather picture from res/drawable. Image keeps the original colors (Icon would tint them). */
@Composable
fun WeatherIcon(condition: WeatherCondition, modifier: Modifier = Modifier) {
    val drawable = when (condition) {
        WeatherCondition.Sunny -> R.drawable.weather_clear
        WeatherCondition.PartlyCloudy -> R.drawable.weather_partly_cloudy
        WeatherCondition.Cloudy -> R.drawable.weather_cloudy
        WeatherCondition.Rain -> R.drawable.weather_rain
        WeatherCondition.Snow -> R.drawable.weather_snow
        WeatherCondition.Unknown -> R.drawable.weather_unknown
    }
    Image(painter = painterResource(drawable), contentDescription = null, modifier = modifier)
}
