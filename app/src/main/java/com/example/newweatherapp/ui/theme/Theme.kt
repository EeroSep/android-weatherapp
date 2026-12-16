package com.example.newweatherapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The screens never use fixed colors. They ask for a role, e.g. MaterialTheme.colorScheme.onSurface
// ("text on a card"), and the theme gives the light or dark version of it.
//
// Roles used in this app:
//   background             screen background
//   surfaceContainerHigh   cards, rows, search field
//   onSurface              normal text
//   onSurfaceVariant       secondary text, small labels
//   outlineVariant         card borders and dividers
//   primary / onPrimary    accent blue: links, selected hour, buttons
//   primaryContainer       light blue details card

private val LightColorScheme = lightColorScheme(
    primary = CardBlue,
    onPrimary = Color.White,
    primaryContainer = LightBlue,
    onPrimaryContainer = Color(0xFF0B2A40),
    secondaryContainer = LightBlue, // selected tab in the bottom bar
    onSecondaryContainer = Color(0xFF0B2A40),
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF111820),
    surface = Color(0xFFF6F8FB), // top bar, same as the background
    onSurface = Color(0xFF111820),
    onSurfaceVariant = TextSecondary,
    surfaceContainer = Color(0xFFEAF0F6), // bottom bar
    surfaceContainerHigh = Color.White,
    outlineVariant = CardBorder
)

private val DarkColorScheme = darkColorScheme(
    // A lighter blue, so blue text is readable on a dark background
    primary = Color(0xFF7CC0F0),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF15344C),
    onPrimaryContainer = Color(0xFFD6EAFA),
    secondaryContainer = Color(0xFF1E4664),
    onSecondaryContainer = Color(0xFFD6EAFA),
    background = Color(0xFF0E151C),
    onBackground = Color(0xFFE3E9EF),
    surface = Color(0xFF0E151C),
    onSurface = Color(0xFFE3E9EF),
    onSurfaceVariant = Color(0xFF9AA8B5),
    surfaceContainer = Color(0xFF151F28),
    surfaceContainerHigh = Color(0xFF1A2530),
    outlineVariant = Color(0xFF2B3A48)
)

@Composable
fun NewWeatherAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // follows the phone's setting
    content: @Composable () -> Unit
) {
    // No dynamic color: it would take colors from the wallpaper instead of the Figma design
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
