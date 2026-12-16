package com.example.newweatherapp.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newweatherapp.data.UnitSystem
import com.example.newweatherapp.data.WindSpeedUnit
import com.example.newweatherapp.viewmodel.SettingsState

@Composable
fun SettingsScreen(
    settings: SettingsState,
    onUnitSystemChange: (UnitSystem) -> Unit,
    onWindSpeedUnitChange: (WindSpeedUnit) -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Settings",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        SettingsSection(
            title = "Units",
            options = UnitSystem.entries,
            selected = settings.unitSystem,
            onSelect = onUnitSystemChange,
            optionTitle = { it.title },
            optionDescription = { it.description }
        )
        SettingsSection(
            title = "Wind speed",
            options = WindSpeedUnit.entries,
            selected = settings.windSpeedUnit,
            onSelect = onWindSpeedUnitChange,
            optionTitle = { it.title },
            optionDescription = { it.description }
        )
    }
}

/**
 * White card with a title and one radio button row per option.
 * Generic (<T>), so the same card works for any list of choices.
 */
@Composable
private fun <T> SettingsSection(
    title: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    optionTitle: (T) -> String,
    optionDescription: (T) -> String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            // selectableGroup tells screen readers these options belong together
            Column(Modifier.selectableGroup()) {
                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    OptionRow(
                        title = optionTitle(option),
                        description = optionDescription(option),
                        selected = option == selected,
                        onSelect = { onSelect(option) }
                    )
                }
            }
        }
    }
}

/** One radio button row. The whole row is clickable, not just the small circle. */
@Composable
private fun OptionRow(title: String, description: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        // onClick = null because the row already handles the click
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
        )
    }
}
