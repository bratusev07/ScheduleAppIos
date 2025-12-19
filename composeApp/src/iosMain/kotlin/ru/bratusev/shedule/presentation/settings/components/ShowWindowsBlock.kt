package ru.bratusev.shedule.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.bratusev.shedule.presentation.settings.ShowWindowsBlockUi

@Composable
fun ShowWindowsBlock(ui: ShowWindowsBlockUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Отображение окон", style = MaterialTheme.typography.titleMedium)
            Text("Показывать пустые окна между парами")
        }

        Switch(
            checked = ui.showWindows,
            onCheckedChange = ui.onToggle
        )
    }
}