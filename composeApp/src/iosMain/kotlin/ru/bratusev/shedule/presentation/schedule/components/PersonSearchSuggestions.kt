package ru.bratusev.shedule.presentation.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.bratusev.shedule.domain.model.ScheduleEntry

@Composable
internal fun PersonSearchSuggestions(
    query: String,
    people: List<ScheduleEntry>,
    onPersonSelected: (ScheduleEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = remember(query, people) {
        val normalizedQuery = query.trim().lowercase()
        if (normalizedQuery.length < 2) emptyList()
        else people.filter { p ->
            val name = p.name.lowercase()
            name.contains(normalizedQuery) || p.id.lowercase().startsWith(normalizedQuery)
        }.take(20)
    }

    if (suggestions.isNotEmpty()) {
        LazyColumn(
            modifier = modifier.heightIn(max = 240.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(suggestions) { person ->
                PersonSuggestionItem(person = person, onClick = { onPersonSelected(person) })
            }
        }
    }
}