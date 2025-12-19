package ru.bratusev.shedule.presentation.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SaveSettingsButton(enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(end = 16.dp, top = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        if(enabled) {
            Text(
                text = "Сохранить",
                modifier = Modifier.clickable(onClick = onClick),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
