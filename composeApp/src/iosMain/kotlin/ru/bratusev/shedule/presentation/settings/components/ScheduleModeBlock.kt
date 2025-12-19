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
import ru.bratusev.shedule.presentation.settings.ScheduleModeBlockUi

@Composable
fun ScheduleModeBlock(ui: ScheduleModeBlockUi) {
    Column(Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        Text("Режим расписания", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable { ui.onChange(true) }
        ) {
            RadioButton(
                selected = ui.isWeeklyMode,
                onClick = { ui.onChange(true) }
            )
            Text("По неделям")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable { ui.onChange(false) }
        ) {
            RadioButton(
                selected = !ui.isWeeklyMode,
                onClick = { ui.onChange(false) }
            )
            Text("По дням")
        }
    }
}