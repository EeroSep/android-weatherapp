package com.example.newweatherapp.ui.components

/** "Updated just now" / "Updated 6 min ago", from when the data was loaded. */
fun updatedText(fetchedAt: Long): String {
    val minutes = ((System.currentTimeMillis() - fetchedAt) / 60_000).toInt()
    return if (minutes < 1) "Updated just now" else "Updated $minutes min ago"
}
