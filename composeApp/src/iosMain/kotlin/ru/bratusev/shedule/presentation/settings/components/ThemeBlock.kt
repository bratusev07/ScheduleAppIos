package ru.bratusev.shedule.presentation.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.bratusev.shedule.presentation.settings.AppTheme
import ru.bratusev.shedule.presentation.settings.ThemeBlockUi

@Composable
fun ThemeBlock(ui: ThemeBlockUi) {
    Column(Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        Text("Тема приложения", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(8.dp))

        val themes = AppTheme.entries.toTypedArray()
        themes.forEach { theme ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { ui.onThemeChange(theme) }
            ) {
                RadioButton(
                    selected = ui.selectedTheme == theme,
                    onClick = { ui.onThemeChange(theme) }
                )
                Text(theme.localName)
            }
        }
    }
}
