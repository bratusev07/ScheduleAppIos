package ru.bratusev.shedule.presentation.schedule.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.bratusev.shedule.domain.model.ScheduleEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleTopAppBar(
    currentPersonId: String,
    people: List<ScheduleEntry>,
    favouritePeople: List<ScheduleEntry>,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onPersonSelected: (ScheduleEntry) -> Unit
) {
    val displayName = remember(currentPersonId, people) {
        people.firstOrNull { it.id == currentPersonId }?.name.orEmpty()
    }

    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { },
        navigationIcon = {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier
                    .padding(4.dp)
                    .clickable {
                        onSettingsClick()
                    })
        },
        actions = {
            if (favouritePeople.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier
                        .padding(end = 12.dp)
                ) {
                    TextField(
                        value = displayName.mapTeacherToUi(),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            disabledIndicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        favouritePeople.forEach { person ->
                            DropdownMenuItem(
                                text = { Text(person.name.mapTeacherToUi()) },
                                onClick = {
                                    onPersonSelected(person)
                                    expanded = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            else {
                if (displayName.isNotBlank()) {
                    Text(
                        text = displayName.mapTeacherToUi(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(12.dp))
                }
            }
        },
        modifier = modifier
    )
}